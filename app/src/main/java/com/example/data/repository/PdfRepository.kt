package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.BookmarkEntity
import com.example.data.local.BookmarkWithDocument
import com.example.data.local.PdfDao
import com.example.data.local.PdfDocumentEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.pdf.PdfImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

data class SearchResultItem(
    val documentId: Long,
    val documentTitle: String,
    val fileName: String,
    val category: String,
    val pageNumber: Int,
    val totalPages: Int,
    val fileSizeBytes: Long,
    val isBookmarked: Boolean,
    val snippet: String,
    val matchedQuery: String,
    val occurrenceCount: Int,
)

class PdfRepository(
    private val context: Context,
    private val dao: PdfDao,
) {
    val allDocuments: Flow<List<PdfDocumentEntity>> = dao.observeAllDocuments()
    val recentDocuments: Flow<List<PdfDocumentEntity>> = dao.observeRecentDocuments()
    val bookmarkedDocuments: Flow<List<PdfDocumentEntity>> = dao.observeBookmarkedDocuments()
    val quickAccessDocuments: Flow<List<PdfDocumentEntity>> = dao.observeQuickAccessDocuments()
    val pageBookmarks: Flow<List<BookmarkWithDocument>> = dao.observePageBookmarks()
    val searchHistory: Flow<List<SearchHistoryEntity>> = dao.observeSearchHistory()
    val totalIndexedPages: Flow<Int> = dao.observeTotalIndexedPages()

    fun observeDocument(documentId: Long): Flow<PdfDocumentEntity?> =
        dao.observeDocumentById(documentId)

    suspend fun getDocument(documentId: Long): PdfDocumentEntity? =
        dao.getDocumentById(documentId)

    suspend fun importPdf(uri: Uri): Result<PdfDocumentEntity> {
        return PdfImporter.importFromUri(context, uri).map { bundle ->
            val newId = dao.insertDocument(bundle.document)
            val pagesWithId = bundle.pages.map { it.copy(documentId = newId) }
            if (pagesWithId.isNotEmpty()) {
                dao.insertPages(pagesWithId)
            }
            bundle.document.copy(id = newId)
        }
    }

    suspend fun search(
        rawQuery: String,
        caseSensitive: Boolean = false,
        categoryFilter: String = "All",
        saveHistory: Boolean = true,
    ): List<SearchResultItem> = withContext(Dispatchers.IO) {
        val query = rawQuery.trim()
        if (query.isEmpty()) return@withContext emptyList()

        val rows = dao.searchPages(query)
        val filtered = rows.filter { row ->
            val matchesCategory = categoryFilter == "All" || row.category == categoryFilter
            if (!matchesCategory) return@filter false
            if (caseSensitive) {
                row.content.contains(query, ignoreCase = false) ||
                    row.documentTitle.contains(query, ignoreCase = false) ||
                    row.fileName.contains(query, ignoreCase = false)
            } else {
                true
            }
        }

        val results = filtered.map { row ->
            val occurrences = countOccurrences(row.content, query, caseSensitive) +
                countOccurrences(row.documentTitle, query, caseSensitive)
            val snippet = buildSnippet(row.content, query, caseSensitive, row.documentTitle)
            SearchResultItem(
                documentId = row.documentId,
                documentTitle = row.documentTitle,
                fileName = row.fileName,
                category = row.category,
                pageNumber = row.pageNumber,
                totalPages = row.pageCount,
                fileSizeBytes = row.fileSizeBytes,
                isBookmarked = row.isBookmarked,
                snippet = snippet,
                matchedQuery = query,
                occurrenceCount = occurrences.coerceAtLeast(1),
            )
        }

        if (saveHistory) {
            dao.upsertSearchHistory(
                SearchHistoryEntity(
                    query = query,
                    matchCount = results.size,
                    searchedAt = System.currentTimeMillis(),
                )
            )
        }

        results.sortedWith(
            compareByDescending<SearchResultItem> { it.occurrenceCount }
                .thenBy { it.documentTitle.lowercase() }
                .thenBy { it.pageNumber }
        )
    }

    suspend fun findMatchesInDocument(documentId: Long, query: String): List<Int> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return@withContext emptyList()
            dao.getPagesForDocument(documentId)
                .filter { it.content.contains(trimmed, ignoreCase = true) }
                .map { it.pageNumber }
        }

    suspend fun markOpened(documentId: Long) {
        dao.updateLastOpened(documentId, System.currentTimeMillis())
    }

    suspend fun toggleDocumentBookmark(documentId: Long, currentlyBookmarked: Boolean) {
        dao.updateBookmark(documentId, !currentlyBookmarked)
    }

    suspend fun toggleQuickAccessPin(documentId: Long, currentlyPinned: Boolean) {
        dao.updatePinnedQuickAccess(documentId, !currentlyPinned)
    }

    suspend fun updateCategory(documentId: Long, category: String) {
        dao.updateCategory(documentId, category)
    }

    suspend fun togglePageBookmark(documentId: Long, pageNumber: Int, note: String = ""): Boolean {
        val existing = dao.findPageBookmark(documentId, pageNumber)
        return if (existing != null) {
            dao.deletePageBookmark(documentId, pageNumber)
            false
        } else {
            dao.insertBookmark(
                BookmarkEntity(
                    documentId = documentId,
                    pageNumber = pageNumber,
                    note = note.trim(),
                    createdAt = System.currentTimeMillis(),
                )
            )
            true
        }
    }

    suspend fun isPageBookmarked(documentId: Long, pageNumber: Int): Boolean {
        return dao.findPageBookmark(documentId, pageNumber) != null
    }

    suspend fun removeBookmark(bookmarkId: Long) {
        dao.deleteBookmarkById(bookmarkId)
    }

    suspend fun deleteDocument(doc: PdfDocumentEntity) = withContext(Dispatchers.IO) {
        dao.deleteDocumentById(doc.id)
        runCatching {
            val file = File(doc.localPath)
            if (file.exists()) file.delete()
        }
    }

    suspend fun deleteSearchHistoryItem(query: String) {
        dao.deleteSearchHistoryItem(query)
    }

    suspend fun clearSearchHistory() {
        dao.clearSearchHistory()
    }

    suspend fun clearAllDocuments() = withContext(Dispatchers.IO) {
        dao.deleteAllDocuments()
        runCatching {
            File(context.filesDir, "pdfs").deleteRecursively()
        }
    }

    private fun countOccurrences(text: String, query: String, caseSensitive: Boolean): Int {
        if (text.isEmpty() || query.isEmpty()) return 0
        var count = 0
        var idx = 0
        while (true) {
            val found = text.indexOf(query, startIndex = idx, ignoreCase = !caseSensitive)
            if (found < 0) break
            count++
            idx = found + query.length
        }
        return count
    }

    private fun buildSnippet(
        content: String,
        query: String,
        caseSensitive: Boolean,
        fallbackTitle: String,
    ): String {
        val clean = content.replace(Regex("\\s+"), " ").trim()
        if (clean.isEmpty()) return "Matched document title: $fallbackTitle"
        val idx = clean.indexOf(query, ignoreCase = !caseSensitive)
        if (idx < 0) {
            val head = clean.take(140)
            return if (clean.length > 140) "$head…" else head
        }
        val start = (idx - 55).coerceAtLeast(0)
        val end = (idx + query.length + 85).coerceAtMost(clean.length)
        val prefix = if (start > 0) "…" else ""
        val suffix = if (end < clean.length) "…" else ""
        return "$prefix${clean.substring(start, end)}$suffix"
    }
}
