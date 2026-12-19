package com.example.data.pdf

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.example.data.local.PdfDocumentEntity
import com.example.data.local.PdfPageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.InflaterInputStream

data class ImportedPdfBundle(
    val document: PdfDocumentEntity,
    val pages: List<PdfPageEntity>,
)

/**
 * Pure-Kotlin offline PDF importer and text stream indexer.
 * Copies picked PDFs into app-private storage so offline reading and searching work reliably
 * without requesting broad storage permissions.
 */
object PdfImporter {

    private const val MAX_EXTRACT_FILE_BYTES = 24L * 1024L * 1024L // 24 MB stream scan guard
    private const val MAX_PAGE_TEXT_CHARS = 18_000

    suspend fun importFromUri(context: Context, uri: Uri): Result<ImportedPdfBundle> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                var displayName = "Document_${System.currentTimeMillis()}.pdf"
                var fileSize = 0L

                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                    ?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                                displayName = cursor.getString(nameIdx)
                            }
                            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                                fileSize = cursor.getLong(sizeIdx)
                            }
                        }
                    }

                val pdfDir = File(context.filesDir, "pdfs").apply { mkdirs() }
                val safeName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                val destFile = File(pdfDir, "${UUID.randomUUID().toString().take(8)}_$safeName")

                resolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: error("Unable to open the selected PDF file.")

                if (fileSize <= 0L) {
                    fileSize = destFile.length()
                }

                // Read actual page count using Android's built-in PdfRenderer
                val pageCount = runCatching {
                    ParcelFileDescriptor.open(destFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                        PdfRenderer(pfd).use { renderer ->
                            renderer.pageCount.coerceAtLeast(1)
                        }
                    }
                }.getOrDefault(1)

                // Extract readable text streams from PDF bytes for offline full-text search
                val extractedChunks = if (destFile.length() <= MAX_EXTRACT_FILE_BYTES) {
                    extractTextChunks(destFile.readBytes(), pageCount)
                } else {
                    List(pageCount) { "" }
                }

                val cleanTitle = displayName
                    .removeSuffix(".pdf")
                    .removeSuffix(".PDF")
                    .replace('_', ' ')
                    .replace('-', ' ')
                    .trim()
                    .ifEmpty { "Untitled PDF" }

                val category = inferCategory(cleanTitle)

                val entity = PdfDocumentEntity(
                    title = cleanTitle,
                    fileName = displayName,
                    localPath = destFile.absolutePath,
                    fileSizeBytes = fileSize,
                    pageCount = pageCount,
                    category = category,
                    isBookmarked = false,
                    isPinnedQuickAccess = false,
                    lastOpenedAt = 0L,
                    addedAt = System.currentTimeMillis(),
                )

                val pages = (1..pageCount).map { pageNum ->
                    val chunk = extractedChunks.getOrNull(pageNum - 1).orEmpty()
                    val fallback = if (pageNum == 1 && chunk.isBlank()) {
                        cleanTitle
                    } else {
                        chunk
                    }
                    PdfPageEntity(
                        documentId = 0L, // populated after insert
                        pageNumber = pageNum,
                        content = fallback.take(MAX_PAGE_TEXT_CHARS),
                    )
                }

                ImportedPdfBundle(document = entity, pages = pages)
            }
        }

    private fun inferCategory(title: String): String {
        val lower = title.lowercase()
        return when {
            listOf("invoice", "receipt", "bill", "tax", "bank", "statement", "budget").any { it in lower } -> "Finance"
            listOf("report", "proposal", "deck", "contract", "policy", "agreement", "brief").any { it in lower } -> "Work"
            listOf("book", "chapter", "lecture", "notes", "study", "exam", "syllabus", "paper").any { it in lower } -> "Study"
            listOf("manual", "guide", "spec", "handbook", "reference", "doc").any { it in lower } -> "Guides"
            else -> "Documents"
        }
    }

    /**
     * Lightweight offline parser that scans PDF `stream ... endstream` blocks, inflates
     * FlateDecode streams with java.util.zip.InflaterInputStream, and pulls literal/array
     * strings emitted by PDF text operators (`Tj`, `TJ`, `'`).
     */
    private fun extractTextChunks(bytes: ByteArray, pageCount: Int): List<String> {
        val latin = String(bytes, Charsets.ISO_8859_1)
        val extractedStreams = mutableListOf<String>()

        var cursor = 0
        while (cursor < latin.length) {
            val streamIdx = latin.indexOf("stream", startIndex = cursor)
            if (streamIdx < 0) break

            // Skip if part of "endstream"
            if (streamIdx >= 3 && latin.substring(streamIdx - 3, streamIdx) == "end") {
                cursor = streamIdx + 6
                continue
            }

            // Look ahead for newline right after "stream"
            var dataStart = streamIdx + 6
            when {
                dataStart + 1 < latin.length && latin[dataStart] == '\r' && latin[dataStart + 1] == '\n' -> dataStart += 2
                dataStart < latin.length && (latin[dataStart] == '\n' || latin[dataStart] == '\r') -> dataStart += 1
                else -> {
                    cursor = streamIdx + 6
                    continue
                }
            }

            val endStreamIdx = latin.indexOf("endstream", startIndex = dataStart)
            if (endStreamIdx < 0) break

            val headerStart = (streamIdx - 220).coerceAtLeast(0)
            val dictHeader = latin.substring(headerStart, streamIdx)
            val isFlate = dictHeader.contains("/FlateDecode")
            val isImageOrFont = dictHeader.contains("/Subtype /Image") ||
                dictHeader.contains("/Subtype/Image") ||
                dictHeader.contains("/Subtype /Type1C")

            if (!isImageOrFont) {
                var dataEnd = endStreamIdx
                while (dataEnd > dataStart && (bytes[dataEnd - 1] == '\n'.code.toByte() || bytes[dataEnd - 1] == '\r'.code.toByte())) {
                    dataEnd--
                }

                val slice = bytes.copyOfRange(dataStart, dataEnd)
                val decoded = if (isFlate) {
                    inflateBytes(slice)
                } else {
                    String(slice, Charsets.ISO_8859_1)
                }

                if (!decoded.isNullOrBlank()) {
                    val text = extractPdfTextOperators(decoded)
                    if (text.isNotBlank()) {
                        extractedStreams.add(text)
                    }
                }
            }

            cursor = endStreamIdx + 9
            if (extractedStreams.size >= pageCount * 4) break
        }

        if (extractedStreams.isEmpty()) {
            return List(pageCount) { "" }
        }

        // Distribute extracted content streams proportionally across pageCount
        val buckets = MutableList(pageCount) { StringBuilder() }
        extractedStreams.forEachIndexed { idx, chunk ->
            val targetPage = ((idx.toLong() * pageCount) / extractedStreams.size)
                .toInt()
                .coerceIn(0, pageCount - 1)
            if (buckets[targetPage].isNotEmpty()) buckets[targetPage].append('\n')
            buckets[targetPage].append(chunk)
        }
        return buckets.map { normalizeWhitespace(it.toString()) }
    }

    private fun inflateBytes(data: ByteArray): String? {
        return runCatching {
            InflaterInputStream(data.inputStream()).use { inflater ->
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                var total = 0
                while (true) {
                    val read = inflater.read(buffer)
                    if (read <= 0) break
                    total += read
                    if (total > 512_000) break
                    out.write(buffer, 0, read)
                }
                String(out.toByteArray(), Charsets.ISO_8859_1)
            }
        }.getOrNull()
    }

    private fun extractPdfTextOperators(stream: String): String {
        val sb = StringBuilder()
        var i = 0
        val len = stream.length

        while (i < len) {
            val ch = stream[i]
            if (ch == '(') {
                val parsed = readPdfLiteralString(stream, i)
                if (parsed.first.isNotBlank()) {
                    if (sb.isNotEmpty() && sb.last() != ' ' && sb.last() != '\n') sb.append(' ')
                    sb.append(parsed.first)
                }
                i = parsed.second
            } else if (ch == '[') {
                val endBracket = stream.indexOf(']', startIndex = i + 1)
                if (endBracket > i && endBracket - i < 4000) {
                    val after = stream.substring(endBracket + 1, (endBracket + 6).coerceAtMost(len)).trimStart()
                    if (after.startsWith("TJ")) {
                        var j = i + 1
                        while (j < endBracket) {
                            if (stream[j] == '(') {
                                val parsed = readPdfLiteralString(stream, j)
                                sb.append(parsed.first)
                                j = parsed.second
                            } else if (stream[j] == '-' && j + 1 < endBracket && stream[j + 1].isDigit()) {
                                val numStart = j + 1
                                var numEnd = numStart
                                while (numEnd < endBracket && (stream[numEnd].isDigit() || stream[numEnd] == '.')) numEnd++
                                val kerning = stream.substring(numStart, numEnd).toFloatOrNull() ?: 0f
                                if (kerning > 120f) sb.append(' ')
                                j = numEnd
                            } else {
                                j++
                            }
                        }
                        sb.append(' ')
                        i = endBracket + 3
                        continue
                    }
                }
                i++
            } else if (ch == 'T' && i + 1 < len && (stream[i + 1] == '*' || stream[i + 1] == 'd' || stream[i + 1] == 'D')) {
                if (sb.isNotEmpty() && sb.last() != '\n') sb.append('\n')
                i += 2
            } else {
                i++
            }
        }

        // Filter out non-printable binary noise if any leaked in
        val cleaned = buildString(sb.length) {
            for (c in sb) {
                when {
                    c == '\n' || c == ' ' || c == '\t' -> append(c)
                    c.code in 32..126 -> append(c)
                    c.code in 160..255 -> append(c)
                }
            }
        }
        return cleaned.trim()
    }

    private fun readPdfLiteralString(s: String, startIndex: Int): Pair<String, Int> {
        val sb = StringBuilder()
        var i = startIndex + 1
        var depth = 1
        while (i < s.length && depth > 0) {
            val c = s[i]
            when {
                c == '\\' && i + 1 < s.length -> {
                    when (val next = s[i + 1]) {
                        'n' -> sb.append('\n')
                        'r' -> sb.append(' ')
                        't' -> sb.append(' ')
                        '(', ')', '\\' -> sb.append(next)
                        else -> sb.append(next)
                    }
                    i += 2
                }
                c == '(' -> {
                    depth++
                    sb.append(c)
                    i++
                }
                c == ')' -> {
                    depth--
                    if (depth > 0) sb.append(c)
                    i++
                }
                else -> {
                    sb.append(c)
                    i++
                }
            }
        }
        return sb.toString() to i
    }

    private fun normalizeWhitespace(raw: String): String {
        return raw
            .replace(Regex("[\\t ]+"), " ")
            .replace(Regex("\\n{2,}"), "\n")
            .trim()
    }
}
