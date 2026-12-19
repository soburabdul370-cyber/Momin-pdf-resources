package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.PdfDocumentEntity
import com.example.ui.components.IllustratedEmptyState
import com.example.ui.components.QuickAccessPdfCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.WaveHeroContainer
import com.example.ui.state.MainUiState
import com.example.ui.theme.PureWhite
import com.example.ui.util.formatRelativeTime

@Composable
fun RecentScreen(
    state: MainUiState,
    isCompact: Boolean,
    onOpenDocument: (PdfDocumentEntity) -> Unit,
    onToggleBookmark: (PdfDocumentEntity) -> Unit,
    onTogglePin: (PdfDocumentEntity) -> Unit,
    onHistoryClick: (String) -> Unit,
    onHistoryDelete: (String) -> Unit,
    onClearHistory: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val horizontalPad = if (isCompact) 16.dp else 24.dp

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            WaveHeroContainer(
                cornerRadius = if (isCompact) 0.dp else 24.dp,
                drawBottomCutout = isCompact,
                modifier = Modifier.padding(horizontal = if (isCompact) 0.dp else horizontalPad, vertical = if (isCompact) 0.dp else 12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isCompact) {
                                Modifier
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 36.dp)
                            } else {
                                Modifier.padding(horizontal = 28.dp, vertical = 24.dp)
                            }
                        ),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Recent Activity",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                    )
                    Text(
                        text = "Jump straight back into your recently opened PDFs and past keyword searches.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.85f),
                    )
                }
            }
        }

        // Recently Opened PDFs
        item {
            SectionHeaderRow(
                title = "Recently Opened PDFs",
                badge = state.recentDocuments.size.takeIf { it > 0 }?.toString(),
                modifier = Modifier.padding(horizontal = horizontalPad),
            )
        }

        if (state.recentDocuments.isEmpty()) {
            item {
                IllustratedEmptyState(
                    title = "No recently opened files",
                    body = "Documents you open in the built-in viewer will appear here automatically for quick return.",
                    ctaLabel = if (state.allDocuments.isEmpty()) "Import PDFs" else null,
                    onCtaClick = if (state.allDocuments.isEmpty()) onImportClick else null,
                    showIllustration = false,
                    modifier = Modifier.padding(horizontal = horizontalPad),
                )
            }
        } else {
            items(state.recentDocuments, key = { it.id }) { doc ->
                QuickAccessPdfCard(
                    doc = doc,
                    onOpen = { onOpenDocument(doc) },
                    onToggleBookmark = { onToggleBookmark(doc) },
                    onTogglePin = { onTogglePin(doc) },
                    modifier = Modifier.padding(horizontal = horizontalPad),
                )
            }
        }

        // Recent Search Queries
        if (state.searchHistory.isNotEmpty()) {
            item {
                SectionHeaderRow(
                    title = "Recent Searches",
                    badge = "${state.searchHistory.size}",
                    actionLabel = "Clear All",
                    onActionClick = onClearHistory,
                    modifier = Modifier.padding(horizontal = horizontalPad),
                )
            }

            items(state.searchHistory, key = { it.query }) { entry ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPad)
                        .clickable { onHistoryClick(entry.query) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.query,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${entry.matchCount} match${if (entry.matchCount == 1) "" else "es"} • ${formatRelativeTime(entry.searchedAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onHistoryDelete(entry.query) }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Delete search query",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
