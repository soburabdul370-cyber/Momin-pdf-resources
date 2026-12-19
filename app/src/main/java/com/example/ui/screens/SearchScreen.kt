package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.HeroSearchBar
import com.example.ui.components.IllustratedEmptyState
import com.example.ui.components.SearchResultCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.WaveHeroContainer
import com.example.ui.state.MainUiState
import com.example.ui.theme.PureWhite
import com.example.ui.util.PdfCategories

@Composable
fun SearchScreen(
    state: MainUiState,
    isCompact: Boolean,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onCaseSensitiveToggle: (Boolean) -> Unit,
    onHistoryClick: (String) -> Unit,
    onHistoryDelete: (String) -> Unit,
    onClearHistory: () -> Unit,
    onImportClick: () -> Unit,
    onOpenResult: (Long, Int, String) -> Unit,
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
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Smart PDF Search",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                    )
                    Text(
                        text = "Scan across ${state.allDocuments.size} indexed documents (${state.totalIndexedPages} pages) completely offline.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.85f),
                    )
                    HeroSearchBar(
                        query = state.searchQuery,
                        onQueryChange = onQueryChange,
                        onSearch = onSearch,
                        onClear = onClearSearch,
                    )
                }
            }
        }

        // Filters row
        item {
            Column(
                modifier = Modifier.padding(horizontal = horizontalPad),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PdfCategories) { category ->
                        FilterChip(
                            selected = state.selectedCategory == category,
                            onClick = { onCategorySelected(category) },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = PureWhite,
                            ),
                            modifier = Modifier.testTag("search_category_$category"),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Case-Sensitive Matching",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Match exact uppercase and lowercase letters",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = state.userProfile.caseSensitiveSearch,
                            onCheckedChange = onCaseSensitiveToggle,
                            modifier = Modifier.testTag("search_case_sensitive_switch"),
                        )
                    }
                }
            }
        }

        when {
            state.isSearching -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }
            }

            state.activeSubmittedQuery.isNotBlank() && state.searchResults.isEmpty() -> {
                item {
                    IllustratedEmptyState(
                        title = "No matching passages found",
                        body = "No results matched \"${state.activeSubmittedQuery}\" in ${state.selectedCategory}. Try another keyword or import more PDFs.",
                        ctaLabel = "Import PDFs",
                        onCtaClick = onImportClick,
                        showIllustration = false,
                        modifier = Modifier.padding(horizontal = horizontalPad),
                    )
                }
            }

            state.activeSubmittedQuery.isNotBlank() -> {
                item {
                    SectionHeaderRow(
                        title = "Results for \"${state.activeSubmittedQuery}\"",
                        badge = "${state.searchResults.size}",
                        actionLabel = "Clear",
                        onActionClick = onClearSearch,
                        modifier = Modifier.padding(horizontal = horizontalPad),
                    )
                }
                items(
                    items = state.searchResults,
                    key = { "${it.documentId}_${it.pageNumber}" },
                ) { item ->
                    SearchResultCard(
                        item = item,
                        caseSensitive = state.userProfile.caseSensitiveSearch,
                        onOpen = { onOpenResult(item.documentId, item.pageNumber, item.matchedQuery) },
                        modifier = Modifier.padding(horizontal = horizontalPad),
                    )
                }
            }

            else -> {
                // Show recent search history when idle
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
                                    imageVector = Icons.Filled.History,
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
                                        text = "${entry.matchCount} match${if (entry.matchCount == 1) "" else "es"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { onHistoryDelete(entry.query) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Remove search history item",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item {
                        IllustratedEmptyState(
                            title = if (state.allDocuments.isEmpty()) "Import PDFs to Start Searching" else "Type a Keyword Above",
                            body = if (state.allDocuments.isEmpty()) {
                                "Once you import PDF files, full-text keywords and page snippets will be indexed offline."
                            } else {
                                "Your offline index holds ${state.allDocuments.size} PDFs and ${state.totalIndexedPages} pages ready to search."
                            },
                            ctaLabel = "Import PDFs",
                            onCtaClick = onImportClick,
                            showIllustration = state.allDocuments.isEmpty(),
                            modifier = Modifier.padding(horizontal = horizontalPad),
                        )
                    }
                }
            }
        }
    }
}
