package com.example.data.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.local.PdfDao
import com.example.data.local.PdfDocumentEntity
import com.example.data.local.PdfPageEntity
import com.example.data.local.SearchHistoryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Generates real, valid multi-page searchable starter PDF files in app-private storage
 * on first launch so the reference dashboard entries open cleanly in Android PdfRenderer
 * and return real full-text search matches offline.
 */
object StarterPdfSeeder {

    private data class SeedSpec(
        val fileName: String,
        val title: String,
        val category: String,
        val pageCount: Int,
        val subtitle: String,
        val pagesText: List<String>,
        val pinned: Boolean,
        val bookmarked: Boolean,
    )

    private val seeds = listOf(
        SeedSpec(
            fileName = "Bangladesh_Education_System.pdf",
            title = "Bangladesh Education System",
            category = "Education",
            pageCount = 12,
            subtitle = "Complete information about Bangladesh education system, history and development...",
            pagesText = listOf(
                "Complete information about Bangladesh education system, history and development from primary schools to higher universities.",
                "Primary Education Structure in Bangladesh covers grades 1 through 5 with universal enrollment initiatives and curriculum modernization.",
                "Secondary and Higher Secondary education spans grades 6 through 12 including Science, Business Studies, and Humanities tracks.",
                "Higher Education and Universities: public universities, engineering colleges, medical institutes, and private research campuses.",
                "Digital Classroom and Technology Integration: multimedia classrooms, e-learning portals, and offline PDF resource libraries.",
                "Technical and Vocational Education Training (TVET) equips youth with practical engineering, IT, and business skills.",
                "Madrasah Education Modernization blending foundational studies with modern science, mathematics, and digital literacy.",
                "Scholarship Programs and Student Welfare supporting meritorious learners across all divisions of Bangladesh.",
                "National Curriculum Assessment Framework focusing on competency-based learning outcomes and critical thinking.",
                "Teacher Training Institutes and Professional Development workshops across district centers.",
                "Education Budget, Infrastructure Development, and rural school connectivity milestones.",
                "Summary & Future Roadmap for inclusive, technology-driven education across Bangladesh.",
            ),
            pinned = true,
            bookmarked = true,
        ),
        SeedSpec(
            fileName = "Government_Notice_2025.pdf",
            title = "Government Notice 2025",
            category = "Notice",
            pageCount = 8,
            subtitle = "Latest government circular and notice for 2025 academic and administrative updates...",
            pagesText = listOf(
                "Latest government circular and notice for 2025 covering administrative schedules, public announcements, and citizen services.",
                "Section 1: Official Academic Calendar 2025 and examination schedule updates for schools and colleges.",
                "Section 2: Digital Service Portal guidelines for submitting applications and downloading verified PDF notices.",
                "Section 3: Public Recruitment & Examination Notice instructions, eligibility verification, and important dates.",
                "Section 4: Scholarship Renewal Circular for Bangladesh students enrolled in secondary and higher education.",
                "Section 5: Technology & Cybersecurity Compliance notice for institutional document management systems.",
                "Section 6: Business Registration & Trade License renewal timelines for fiscal year 2025.",
                "Section 7: District Office Contact Directory and official verification checklist.",
            ),
            pinned = true,
            bookmarked = false,
        ),
        SeedSpec(
            fileName = "Technology_Trends_Guide.pdf",
            title = "Technology Trends Guide",
            category = "Technology",
            pageCount = 6,
            subtitle = "Practical guide covering AI search, offline apps, cloud security, and mobile engineering...",
            pagesText = listOf(
                "Technology guide covering smart AI search engines, offline-first mobile apps, cloud security, and modern software architecture.",
                "Smart Search Indexing: full-text tokenization, instant snippet ranking, and offline document storage.",
                "Mobile UI Design: adaptive responsive layouts for smartphones, foldables, tablets, and desktop browsers.",
                "Cybersecurity Fundamentals: data encryption, privacy-by-design storage, and safe document access.",
                "Digital Transformation in Bangladesh education, fintech, and e-governance platforms.",
                "Reference checklist for fast, secure, and reliable PDF search systems.",
            ),
            pinned = false,
            bookmarked = true,
        ),
        SeedSpec(
            fileName = "Business_Strategy_Handbook.pdf",
            title = "Business Strategy Handbook",
            category = "Business",
            pageCount = 5,
            subtitle = "Growth frameworks, market planning, and financial operations for growing teams...",
            pagesText = listOf(
                "Business Strategy Handbook: practical frameworks for market analysis, planning, and sustainable growth.",
                "Customer Discovery and Product Positioning for Bangladesh and global digital markets.",
                "Operations & Financial Planning: budgeting, cash flow visibility, and notice compliance.",
                "Team Collaboration using fast shared PDF archives and structured document categories.",
                "Quarterly Review Templates and key performance tracking checklists.",
            ),
            pinned = false,
            bookmarked = false,
        ),
    )

    suspend fun seedIfEmpty(context: Context, dao: PdfDao) = withContext(Dispatchers.IO) {
        val existing = dao.observeAllDocuments().first()
        if (existing.isNotEmpty()) return@withContext

        val pdfDir = File(context.filesDir, "pdfs").apply { mkdirs() }
        val now = System.currentTimeMillis()

        seeds.forEachIndexed { index, spec ->
            val targetFile = File(pdfDir, spec.fileName)
            if (!targetFile.exists()) {
                generateReadablePdf(targetFile, spec)
            }
            val docId = dao.insertDocument(
                PdfDocumentEntity(
                    title = spec.title,
                    fileName = spec.fileName,
                    localPath = targetFile.absolutePath,
                    fileSizeBytes = targetFile.length().coerceAtLeast(24_576L),
                    pageCount = spec.pageCount,
                    category = spec.category,
                    isBookmarked = spec.bookmarked,
                    isPinnedQuickAccess = spec.pinned,
                    lastOpenedAt = now - (index * 3_600_000L),
                    addedAt = now - (index * 7_200_000L),
                )
            )
            val pageEntities = spec.pagesText.mapIndexed { pageIdx, content ->
                PdfPageEntity(
                    documentId = docId,
                    pageNumber = pageIdx + 1,
                    content = content,
                )
            }
            dao.insertPages(pageEntities)
        }

        // Seed Popular Searches history so chips match reference design
        listOf(
            SearchHistoryEntity("Bangladesh", matchCount = 4, searchedAt = now - 60_000L),
            SearchHistoryEntity("Education", matchCount = 3, searchedAt = now - 120_000L),
            SearchHistoryEntity("Government Notice", matchCount = 1, searchedAt = now - 180_000L),
            SearchHistoryEntity("Technology", matchCount = 2, searchedAt = now - 240_000L),
        ).forEach { dao.upsertSearchHistory(it) }
    }

    private fun generateReadablePdf(file: File, spec: SeedSpec) {
        val pdfDoc = PdfDocument()
        try {
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#042C80")
                style = Paint.Style.FILL
            }
            val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#072154")
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#2B4166")
                textSize = 14f
            }
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1463F3")
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            spec.pagesText.forEachIndexed { idx, text ->
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, idx + 1).create()
                val page = pdfDoc.startPage(pageInfo)
                val canvas: Canvas = page.canvas
                canvas.drawColor(Color.WHITE)

                // Top royal blue strip
                canvas.drawRect(0f, 0f, 595f, 76f, headerPaint)
                canvas.drawText("MOMIN PDF SEARCH", 36f, 45f, brandPaint)
                canvas.drawText(
                    "Page ${idx + 1} / ${spec.pageCount}",
                    470f,
                    45f,
                    Paint(brandPaint).apply { textSize = 13f },
                )

                canvas.drawText(spec.category.uppercase(), 36f, 128f, badgePaint)
                canvas.drawText(spec.title, 36f, 162f, titlePaint)

                // Wrapped paragraph text
                drawWrappedText(canvas, text, 36f, 214f, 520f, bodyPaint, 24f)

                val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#6B84AA")
                    textSize = 11f
                }
                canvas.drawText("Offline archive • Smart Search • Smart Access", 36f, 804f, footerPaint)
                pdfDoc.finishPage(page)
            }

            FileOutputStream(file).use { out -> pdfDoc.writeTo(out) }
        } finally {
            pdfDoc.close()
        }
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        startX: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float,
    ) {
        val words = text.split(" ")
        var line = ""
        var y = startY
        words.forEach { word ->
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) > maxWidth) {
                canvas.drawText(line, startX, y, paint)
                line = word
                y += lineHeight
            } else {
                line = candidate
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line, startX, y, paint)
        }
    }
}
