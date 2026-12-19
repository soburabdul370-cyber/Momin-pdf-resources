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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PdfDocumentEntity
import com.example.ui.components.IllustratedEmptyState
import com.example.ui.components.WaveHeroContainer
import com.example.ui.state.LibrarySortOption
import com.example.ui.state.MainUiState
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.util.PdfCategories
import com.example.ui.util.formatFileSize
import com.example.ui.util.formatRelativeTime

@Composable
fun LibraryScreen(
    state: MainUiState,
    isCompact: Boolean,
    onLibraryQueryChange: (String) -> Unit,
    onSortChange: (LibrarySortOption) -> Unit,
    onImportClick: () -> Unit,
    onOpenDocument: (PdfDocumentEntity) -> Unit,
    onToggleBookmark: (PdfDocumentEntity) -> Unit,
    onTogglePin: (PdfDocumentEntity) -> Unit,
    onDeleteDocument: (PdfDocumentEntity) -> Unit,
    onUpdateCategory: (Long, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val horizontalPad = if (isCompact) 16.dp else 24.dp
    var selectedFilterCategory by remember { mutableStateOf("All") }
    var docToDelete by remember { mutableStateOf<PdfDocumentEntity?>(null) }

    val filteredDocs = remember(state.allDocuments, state.libraryQuery, state.librarySort, selectedFilterCategory) {
        val q = state.libraryQuery.trim()
        val matching = state.allDocuments.filter { doc ->
            val catOk = selectedFilterCategory == "All" || doc.category == selectedFilterCategory
            val qOk = q.isEmpty() || doc.title.contains(q, ignoreCase = true) || doc.fileName.contains(q, ignoreCase = true)
            catOk && qOk
        }
        when (state.librarySort) {
            LibrarySortOption.RECENTLY_ADDED -> matching.sortedByDescending { it.addedAt }
            LibrarySortOption.NAME_ASC -> matching.sortedBy { it.title.lowercase() }
            LibrarySortOption.SIZE_DESC -> matching.sortedByDescending { it.fileSizeBytes }
            LibrarySortOption.PAGES_DESC -> matching.sortedByDescending { it.pageCount }
        }
    }

    val totalBytes = remember(state.allDocuments) { state.allDocuments.sumOf { it.fileSizeBytes } }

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
                Row(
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "My PDF Library",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                        )
                        Text(
                            text = "${state.allDocuments.size} documents • ${state.totalIndexedPages} pages • ${formatFileSize(totalBytes)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.85f),
                        )
                    }
                    Button(
                        onClick = onImportClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PrimaryBlue),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("library_import_button"),
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (state.allDocuments.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = horizontalPad),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = state.libraryQuery,
                        onValueChange = onLibraryQueryChange,
                        placeholder = { Text("Filter library by filename…") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_filter_input"),
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LibrarySortOption.entries) { option ->
                            FilterChip(
                                selected = state.librarySort == option,
                                onClick = { onSortChange(option) },
                                label = { Text(option.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = PureWhite,
                                ),
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PdfCategories) { category ->
                            FilterChip(
                                selected = selectedFilterCategory == category,
                                onClick = { selectedFilterCategory = category },
                                label = { Text(category) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                ),
                            )
                        }
                    }
                }
            }
        }

        if (filteredDocs.isEmpty()) {
            item {
                IllustratedEmptyState(
                    title = if (state.allDocuments.isEmpty()) "No PDFs Imported Yet" else "No Matching Documents",
                    body = if (state.allDocuments.isEmpty()) {
                        "Tap Import to add PDF files from your device into your private offline searchable library."
                    } else {
                        "Try clearing your filter query or choosing the All category."
                    },
                    ctaLabel = "Import PDFs",
                    onCtaClick = onImportClick,
                    showIllustration = state.allDocuments.isEmpty(),
                    modifier = Modifier.padding(horizontal = horizontalPad),
                )
            }
        } else {
            items(filteredDocs, key = { it.id }) { doc ->
                LibraryDocumentCard(
                    doc = doc,
                    onOpen = { onOpenDocument(doc) },
                    onToggleBookmark = { onToggleBookmark(doc) },
                    onTogglePin = { onTogglePin(doc) },
                    onDeleteClick = { docToDelete = doc },
                    onCycleCategory = {
                        val realCats = PdfCategories.filter { it != "All" }
                        val nextIdx = (realCats.indexOf(doc.category) + 1) % realCats.size
                        onUpdateCategory(doc.id, realCats[nextIdx])
                    },
                    modifier = Modifier.padding(horizontal = horizontalPad),
                )
            }
        }
    }

    docToDelete?.let { doc ->
        AlertDialog(
            onDismissRequest = { docToDelete = null },
            title = { Text("Delete PDF?") },
            text = { Text("Remove \"${doc.title}\" and its offline search index from this device? The original file outside this app stays untouched.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteDocument(doc)
                        docToDelete = null
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { docToDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun LibraryDocumentCard(
    doc: PdfDocumentEntity,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit,
    onTogglePin: () -> Unit,
    onDeleteClick: () -> Unit,
    onCycleCategory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = PrimaryBlue.copy(alpha = 0.06f), spotColor = PrimaryBlue.copy(alpha = 0.1f))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpen)
            .testTag("library_doc_${doc.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${doc.pageCount} pages • ${formatFileSize(doc.fileSizeBytes)} • Added ${formatRelativeTime(doc.addedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete PDF",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(onClick = onCycleCategory)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "${doc.category}  ▾",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onTogglePin) {
                        Icon(
                            imageVector = if (doc.isPinnedQuickAccess) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin to Quick Access",
                            tint = if (doc.isPinnedQuickAccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (doc.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark document",
                            tint = if (doc.isBookmarked) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
    }
}
