package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PdfDocumentEntity
import com.example.data.repository.PdfRepository
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

@Composable
fun PdfViewerScreen(
    documentId: Long,
    initialPage: Int,
    initialQuery: String,
    repository: PdfRepository,
    onClose: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    BackHandler(onBack = onClose)

    val scope = rememberCoroutineScope()
    var document by remember { mutableStateOf<PdfDocumentEntity?>(null) }
    var currentPage by remember { mutableIntStateOf(initialPage.coerceAtLeast(1)) }
    var totalPages by remember { mutableIntStateOf(1) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var renderError by remember { mutableStateOf<String?>(null) }
    var isRendering by remember { mutableStateOf(true) }
    var isPageBookmarked by remember { mutableStateOf(false) }

    var showInDocSearch by remember { mutableStateOf(initialQuery.isNotBlank()) }
    var inDocQuery by remember { mutableStateOf(initialQuery) }
    var matchingPages by remember { mutableStateOf<List<Int>>(emptyList()) }

    var pdfDescriptor by remember { mutableStateOf<ParcelFileDescriptor?>(null) }
    var pdfRenderer by remember { mutableStateOf<PdfRenderer?>(null) }

    LaunchedEffect(documentId) {
        val loaded = repository.getDocument(documentId)
        document = loaded
        if (loaded == null) {
            renderError = "Document not found."
            isRendering = false
            return@LaunchedEffect
        }
        val file = File(loaded.localPath)
        if (!file.exists()) {
            renderError = "PDF file could not be located on device."
            isRendering = false
            return@LaunchedEffect
        }
        withContext(Dispatchers.IO) {
            runCatching {
                val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = PdfRenderer(pfd)
                pdfDescriptor = pfd
                pdfRenderer = renderer
                totalPages = renderer.pageCount.coerceAtLeast(1)
                currentPage = initialPage.coerceIn(1, totalPages)
            }.onFailure { err ->
                renderError = err.message ?: "Unable to render PDF."
                isRendering = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { pdfRenderer?.close() }
            runCatching { pdfDescriptor?.close() }
            renderedBitmap = null
        }
    }

    LaunchedEffect(pdfRenderer, currentPage) {
        val renderer = pdfRenderer ?: return@LaunchedEffect
        isRendering = true
        renderError = null
        val bmp = withContext(Dispatchers.IO) {
            runCatching {
                renderer.openPage((currentPage - 1).coerceIn(0, renderer.pageCount - 1)).use { page ->
                    val targetWidth = (page.width * 2).coerceIn(800, 1800)
                    val targetHeight = ((page.height.toFloat() / page.width.toFloat()) * targetWidth).roundToInt().coerceAtLeast(1)
                    val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(AndroidColor.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap
                }
            }.getOrNull()
        }
        if (bmp != null) {
            renderedBitmap = bmp
        } else {
            renderError = "Unable to render page $currentPage."
        }
        isRendering = false
    }

    LaunchedEffect(documentId, currentPage) {
        isPageBookmarked = repository.isPageBookmarked(documentId, currentPage)
    }

    LaunchedEffect(documentId, inDocQuery) {
        if (inDocQuery.trim().isNotEmpty()) {
            matchingPages = repository.findMatchesInDocument(documentId, inDocQuery)
        } else {
            matchingPages = emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E213D)),
    ) {
        // Top dark blue viewer header
        Surface(
            color = NavyDeep,
            shadowElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("viewer_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PureWhite,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = document?.title ?: "PDF Viewer",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Page $currentPage of $totalPages",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.75f),
                        )
                    }
                    IconButton(
                        onClick = { showInDocSearch = !showInDocSearch },
                        modifier = Modifier.testTag("viewer_search_toggle"),
                    ) {
                        Icon(
                            imageVector = if (showInDocSearch) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = "Search inside PDF",
                            tint = PureWhite,
                        )
                    }
                    IconButton(
                        onClick = {
                            scope.launch {
                                val nowSaved = repository.togglePageBookmark(documentId, currentPage)
                                isPageBookmarked = nowSaved
                                onShowMessage(if (nowSaved) "Pinned page $currentPage to Bookmarks" else "Removed page $currentPage bookmark")
                            }
                        },
                        modifier = Modifier.testTag("viewer_bookmark_page_button"),
                    ) {
                        Icon(
                            imageVector = if (isPageBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark this page",
                            tint = if (isPageBookmarked) Color(0xFFFBBF24) else PureWhite,
                        )
                    }
                }

                if (showInDocSearch) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = inDocQuery,
                            onValueChange = { inDocQuery = it },
                            placeholder = { Text("Find keyword in this PDF…", color = PureWhite.copy(alpha = 0.6f)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                                focusedBorderColor = PureWhite,
                                unfocusedBorderColor = PureWhite.copy(alpha = 0.4f),
                                cursorColor = PureWhite,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("viewer_search_input"),
                        )
                        if (inDocQuery.isNotBlank()) {
                            if (matchingPages.isEmpty()) {
                                Text(
                                    text = "No matching pages found for \"$inDocQuery\".",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.72f),
                                )
                            } else {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(matchingPages) { pageNum ->
                                        FilterChip(
                                            selected = pageNum == currentPage,
                                            onClick = { currentPage = pageNum },
                                            label = { Text("p. $pageNum", fontWeight = FontWeight.SemiBold) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(0xFF2196F3),
                                                selectedLabelColor = PureWhite,
                                                containerColor = PureWhite.copy(alpha = 0.14f),
                                                labelColor = PureWhite,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Main PDF Page Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            when {
                renderError != null -> {
                    Text(
                        text = renderError ?: "Error displaying page.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = PureWhite.copy(alpha = 0.85f),
                        modifier = Modifier.padding(24.dp),
                    )
                }

                isRendering && renderedBitmap == null -> {
                    CircularProgressIndicator(color = PureWhite)
                }

                renderedBitmap != null -> {
                    val bmp = renderedBitmap!!
                    val vScroll = rememberScrollState()
                    val hScroll = rememberScrollState()
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(vScroll)
                            .horizontalScroll(hScroll)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val baseWidth = 360.dp * zoomScale
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "PDF page $currentPage",
                            modifier = Modifier
                                .width(baseWidth)
                                .shadow(12.dp, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .background(PureWhite),
                            contentScale = ContentScale.FillWidth,
                        )
                    }
                }
            }
        }

        // Bottom controls bar
        Surface(
            color = NavyDeep,
            shadowElevation = 10.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (totalPages > 1) {
                    Slider(
                        value = currentPage.toFloat(),
                        onValueChange = { currentPage = it.roundToInt().coerceIn(1, totalPages) },
                        valueRange = 1f..totalPages.toFloat(),
                        steps = (totalPages - 2).coerceAtLeast(0),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { zoomScale = (zoomScale - 0.25f).coerceAtLeast(0.75f) },
                            modifier = Modifier.testTag("viewer_zoom_out"),
                        ) {
                            Icon(Icons.Filled.ZoomOut, contentDescription = "Zoom out", tint = PureWhite)
                        }
                        Text(
                            text = "${(zoomScale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite.copy(alpha = 0.85f),
                        )
                        IconButton(
                            onClick = { zoomScale = (zoomScale + 0.25f).coerceAtMost(2.5f) },
                            modifier = Modifier.testTag("viewer_zoom_in"),
                        ) {
                            Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom in", tint = PureWhite)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (currentPage > 1) currentPage-- },
                            enabled = currentPage > 1,
                            modifier = Modifier.testTag("viewer_prev_page"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.NavigateBefore,
                                contentDescription = "Previous page",
                                tint = if (currentPage > 1) PureWhite else PureWhite.copy(alpha = 0.35f),
                            )
                        }
                        Text(
                            text = "$currentPage / $totalPages",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                        )
                        IconButton(
                            onClick = { if (currentPage < totalPages) currentPage++ },
                            enabled = currentPage < totalPages,
                            modifier = Modifier.testTag("viewer_next_page"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.NavigateNext,
                                contentDescription = "Next page",
                                tint = if (currentPage < totalPages) PureWhite else PureWhite.copy(alpha = 0.35f),
                            )
                        }
                    }
                }
            }
        }
    }
}
