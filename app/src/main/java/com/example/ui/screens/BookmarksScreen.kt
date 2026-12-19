package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PdfDocumentEntity
import com.example.ui.components.IllustratedEmptyState
import com.example.ui.components.QuickAccessPdfCard
import com.example.ui.components.WaveHeroContainer
import com.example.ui.state.MainUiState
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberBg
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.util.formatRelativeTime

@Composable
fun BookmarksScreen(
    state: MainUiState,
    isCompact: Boolean,
    onOpenDocument: (Long, Int) -> Unit,
    onToggleBookmark: (PdfDocumentEntity) -> Unit,
    onTogglePin: (PdfDocumentEntity) -> Unit,
    onRemovePageBookmark: (Long) -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val horizontalPad = if (isCompact) 16.dp else 24.dp
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Saved PDFs, 1 = Pinned Pages

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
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
                        text = "Saved Bookmarks",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                    )
                    Text(
                        text = "${state.bookmarkedDocuments.size} PDFs and ${state.pageBookmarks.size} specific pages saved for quick return.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.85f),
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.padding(horizontal = horizontalPad),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Saved PDFs (${state.bookmarkedDocuments.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = PureWhite,
                    ),
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Pinned Pages (${state.pageBookmarks.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = PureWhite,
                    ),
                )
            }
        }

        if (selectedTab == 0) {
            if (state.bookmarkedDocuments.isEmpty()) {
                item {
                    IllustratedEmptyState(
                        title = "No bookmarked PDFs yet",
                        body = "Tap the bookmark icon on any document in your library or Quick Access to keep it handy here.",
                        ctaLabel = if (state.allDocuments.isEmpty()) "Import PDFs" else null,
                        onCtaClick = if (state.allDocuments.isEmpty()) onImportClick else null,
                        showIllustration = false,
                        modifier = Modifier.padding(horizontal = horizontalPad),
                    )
                }
            } else {
                items(state.bookmarkedDocuments, key = { it.id }) { doc ->
                    QuickAccessPdfCard(
                        doc = doc,
                        onOpen = { onOpenDocument(doc.id, 1) },
                        onToggleBookmark = { onToggleBookmark(doc) },
                        onTogglePin = { onTogglePin(doc) },
                        modifier = Modifier.padding(horizontal = horizontalPad),
                    )
                }
            }
        } else {
            if (state.pageBookmarks.isEmpty()) {
                item {
                    IllustratedEmptyState(
                        title = "No pinned pages yet",
                        body = "Open any PDF in the built-in viewer and tap the bookmark icon in the top bar to save an exact page.",
                        showIllustration = false,
                        modifier = Modifier.padding(horizontal = horizontalPad),
                    )
                }
            } else {
                items(state.pageBookmarks, key = { it.bookmarkId }) { bm ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPad)
                            .shadow(7.dp, RoundedCornerShape(16.dp), ambientColor = PrimaryBlue.copy(alpha = 0.06f), spotColor = PrimaryBlue.copy(alpha = 0.1f))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenDocument(bm.documentId, bm.pageNumber) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AccentAmberBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = AccentAmber,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = bm.documentTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Page ${bm.pageNumber} of ${bm.totalPages} • Saved ${formatRelativeTime(bm.createdAt)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            IconButton(onClick = { onRemovePageBookmark(bm.bookmarkId) }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove pinned page",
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
}
