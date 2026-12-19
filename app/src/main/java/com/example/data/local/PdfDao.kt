package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class BookmarkWithDocument(
    val bookmarkId: Long,
    val documentId: Long,
    val documentTitle: String,
    val fileName: String,
    val pageNumber: Int,
    val totalPages: Int,
    val note: String,
    val createdAt: Long,
)

data class PageSearchRow(
    val documentId: Long,
    val documentTitle: String,
    val fileName: String,
    val category: String,
    val pageCount: Int,
    val fileSizeBytes: Long,
    val isBookmarked: Boolean,
    val pageNumber: Int,
    val content: String,
)

@Dao
interface PdfDao {
    @Query("SELECT * FROM pdf_documents ORDER BY addedAt DESC")
    fun observeAllDocuments(): Flow<List<PdfDocumentEntity>>

    @Query("SELECT * FROM pdf_documents WHERE id = :documentId LIMIT 1")
    suspend fun getDocumentById(documentId: Long): PdfDocumentEntity?

    @Query("SELECT * FROM pdf_documents WHERE id = :documentId LIMIT 1")
    fun observeDocumentById(documentId: Long): Flow<PdfDocumentEntity?>

    @Query("SELECT * FROM pdf_documents WHERE lastOpenedAt > 0 ORDER BY lastOpenedAt DESC LIMIT 20")
    fun observeRecentDocuments(): Flow<List<PdfDocumentEntity>>

    @Query("SELECT * FROM pdf_documents WHERE isBookmarked = 1 ORDER BY addedAt DESC")
    fun observeBookmarkedDocuments(): Flow<List<PdfDocumentEntity>>

    @Query(
        """
        SELECT * FROM pdf_documents
        ORDER BY isPinnedQuickAccess DESC,
                 CASE WHEN lastOpenedAt > 0 THEN lastOpenedAt ELSE addedAt END DESC
        LIMIT 8
        """
    )
    fun observeQuickAccessDocuments(): Flow<List<PdfDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: PdfDocumentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPages(pages: List<PdfPageEntity>)

    @Query("UPDATE pdf_documents SET isBookmarked = :bookmarked WHERE id = :documentId")
    suspend fun updateBookmark(documentId: Long, bookmarked: Boolean)

    @Query("UPDATE pdf_documents SET isPinnedQuickAccess = :pinned WHERE id = :documentId")
    suspend fun updatePinnedQuickAccess(documentId: Long, pinned: Boolean)

    @Query("UPDATE pdf_documents SET lastOpenedAt = :timestamp WHERE id = :documentId")
    suspend fun updateLastOpened(documentId: Long, timestamp: Long)

    @Query("UPDATE pdf_documents SET category = :category WHERE id = :documentId")
    suspend fun updateCategory(documentId: Long, category: String)

    @Query("DELETE FROM pdf_documents WHERE id = :documentId")
    suspend fun deleteDocumentById(documentId: Long)

    @Query("DELETE FROM pdf_documents")
    suspend fun deleteAllDocuments()

    @Query("SELECT COUNT(*) FROM pdf_pages")
    fun observeTotalIndexedPages(): Flow<Int>

    @Query(
        """
        SELECT d.id AS documentId,
               d.title AS documentTitle,
               d.fileName AS fileName,
               d.category AS category,
               d.pageCount AS pageCount,
               d.fileSizeBytes AS fileSizeBytes,
               d.isBookmarked AS isBookmarked,
               p.pageNumber AS pageNumber,
               p.content AS content
        FROM pdf_pages p
        INNER JOIN pdf_documents d ON d.id = p.documentId
        WHERE p.content LIKE '%' || :query || '%'
           OR d.title LIKE '%' || :query || '%'
           OR d.fileName LIKE '%' || :query || '%'
        ORDER BY
            CASE WHEN LOWER(d.title) LIKE '%' || LOWER(:query) || '%' THEN 0 ELSE 1 END,
            d.lastOpenedAt DESC,
            p.pageNumber ASC
        LIMIT 120
        """
    )
    suspend fun searchPages(query: String): List<PageSearchRow>

    @Query("SELECT * FROM pdf_pages WHERE documentId = :documentId ORDER BY pageNumber ASC")
    suspend fun getPagesForDocument(documentId: Long): List<PdfPageEntity>

    @Query(
        """
        SELECT b.id AS bookmarkId,
               b.documentId AS documentId,
               d.title AS documentTitle,
               d.fileName AS fileName,
               b.pageNumber AS pageNumber,
               d.pageCount AS totalPages,
               b.note AS note,
               b.createdAt AS createdAt
        FROM bookmarks b
        INNER JOIN pdf_documents d ON d.id = b.documentId
        ORDER BY b.createdAt DESC
        """
    )
    fun observePageBookmarks(): Flow<List<BookmarkWithDocument>>

    @Query("SELECT * FROM bookmarks WHERE documentId = :documentId AND pageNumber = :pageNumber LIMIT 1")
    suspend fun findPageBookmark(documentId: Long, pageNumber: Int): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :bookmarkId")
    suspend fun deleteBookmarkById(bookmarkId: Long)

    @Query("DELETE FROM bookmarks WHERE documentId = :documentId AND pageNumber = :pageNumber")
    suspend fun deletePageBookmark(documentId: Long, pageNumber: Int)

    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 15")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSearchHistory(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun deleteSearchHistoryItem(query: String)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()
}
