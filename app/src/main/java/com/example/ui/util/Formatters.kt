package com.example.ui.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

val PdfCategories = listOf("All", "Bangladesh", "Education", "Technology", "Business", "Notice")
val PopularSearchTerms = listOf("Bangladesh", "Education", "Government Notice", "Technology")

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
    val mb = kb / 1024.0
    return String.format(Locale.US, "%.1f MB", mb)
}

fun formatRelativeTime(timestamp: Long): String {
    if (timestamp <= 0L) return "Not opened yet"
    val diffMs = System.currentTimeMillis() - timestamp
    val absDiff = abs(diffMs)
    val mins = absDiff / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 1L -> "Just now"
        mins < 60L -> "${mins}m ago"
        hours < 24L -> "${hours}h ago"
        days == 1L -> "Yesterday"
        days < 7L -> "${days}d ago"
        else -> SimpleDateFormat("MMM d", Locale.US).format(Date(timestamp))
    }
}

fun highlightQueryText(
    text: String,
    query: String,
    highlightBg: Color,
    highlightText: Color,
    caseSensitive: Boolean = false,
): AnnotatedString {
    val trimmed = query.trim()
    if (trimmed.isEmpty() || text.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        var startIndex = 0
        while (startIndex < text.length) {
            val found = text.indexOf(trimmed, startIndex = startIndex, ignoreCase = !caseSensitive)
            if (found < 0) break
            addStyle(
                style = SpanStyle(
                    background = highlightBg,
                    color = highlightText,
                    fontWeight = FontWeight.SemiBold,
                ),
                start = found,
                end = (found + trimmed.length).coerceAtMost(text.length),
            )
            startIndex = found + trimmed.length
        }
    }
}
