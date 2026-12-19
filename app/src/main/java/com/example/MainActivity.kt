package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.DesktopDarkSidebar
import com.example.ui.components.DesktopFooterBar
import com.example.ui.components.DesktopTopNavbar
import com.example.ui.components.MobileBottomNavBar
import com.example.ui.components.TabletDarkRail
import com.example.ui.screens.AboutContactScreen
import com.example.ui.screens.BackupRestoreScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PdfViewerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RecentScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.UpdateManagerScreen
import com.example.ui.state.AppDestination
import com.example.ui.state.MainViewModel
import com.example.ui.theme.MominPdfTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            MominPdfTheme(darkTheme = state.userProfile.darkModeEnabled) {
                MominPdfSearchApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun MominPdfSearchApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Zero-permission SAF PDF picker
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importPdfs(uris)
        }
    }

    // Zero-permission Photo Picker for replaceable user avatar
    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.updateAvatarUri(uri)
        }
    }

    // Real Android Speech Recognizer launcher for mobile microphone button
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.submitSearch(queryOverride = spoken)
            }
        }
    }

    val startVoiceSearch: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak keyword to search PDFs…")
        }
        runCatching {
            voiceLauncher.launch(intent)
        }.onFailure {
            viewModel.showMessage("Voice search is unavailable on this device. Please type your query.")
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeSnackbar()
        }
    }

    val openPdfPicker = {
        pdfPickerLauncher.launch(arrayOf("application/pdf"))
    }

    if (state.viewerRequest == null && state.destination != AppDestination.HOME) {
        BackHandler {
            viewModel.navigateTo(AppDestination.HOME)
        }
    }

    val activeViewer = state.viewerRequest
    if (activeViewer != null) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
        ) { _ ->
            PdfViewerScreen(
                documentId = activeViewer.documentId,
                initialPage = activeViewer.initialPage,
                initialQuery = activeViewer.searchQuery,
                repository = viewModel.repository,
                onClose = viewModel::closeViewer,
                onShowMessage = viewModel::showMessage,
            )
        }
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isExpanded = maxWidth >= 840.dp
        val isMedium = maxWidth in 600.dp..839.dp
        val isCompact = !isExpanded && !isMedium

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (isCompact) {
                    MobileBottomNavBar(
                        currentDestination = state.destination,
                        onNavigate = viewModel::navigateTo,
                    )
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (isCompact) innerPadding.calculateBottomPadding() else 0.dp),
            ) {
                // Desktop / Tablet top white navbar spanning full width above sidebar + content
                if (!isCompact) {
                    DesktopTopNavbar(
                        currentDestination = state.destination,
                        isDarkMode = state.userProfile.darkModeEnabled,
                        avatarUri = state.userProfile.avatarUri,
                        onNavigate = viewModel::navigateTo,
                        onToggleDarkMode = { viewModel.setDarkMode(!state.userProfile.darkModeEnabled) },
                    )
                }

                // Middle row: Dark blue sidebar + main content
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                ) {
                    if (isExpanded) {
                        DesktopDarkSidebar(
                            currentDestination = state.destination,
                            onNavigate = viewModel::navigateTo,
                        )
                    } else if (isMedium) {
                        TabletDarkRail(
                            currentDestination = state.destination,
                            onNavigate = viewModel::navigateTo,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    ) {
                        when (state.destination) {
                            AppDestination.HOME -> HomeScreen(
                                state = state,
                                isExpanded = isExpanded,
                                isMedium = isMedium,
                                onQueryChange = viewModel::onSearchQueryChange,
                                onSearch = { viewModel.submitSearch() },
                                onClearSearch = viewModel::clearSearch,
                                onCategorySelected = viewModel::selectCategory,
                                onVoiceSearchClick = startVoiceSearch,
                                onImportClick = openPdfPicker,
                                onNavigate = viewModel::navigateTo,
                                onOpenDocument = { doc, page, q -> viewModel.openDocument(doc.id, page, q) },
                                onHistoryClick = { query -> viewModel.submitSearch(queryOverride = query) },
                            )

                            AppDestination.SEARCH -> SearchScreen(
                                state = state,
                                isCompact = isCompact,
                                onQueryChange = viewModel::onSearchQueryChange,
                                onSearch = { viewModel.submitSearch() },
                                onClearSearch = viewModel::clearSearch,
                                onCategorySelected = viewModel::selectCategory,
                                onCaseSensitiveToggle = viewModel::setCaseSensitiveSearch,
                                onHistoryClick = { query -> viewModel.submitSearch(queryOverride = query) },
                                onHistoryDelete = viewModel::deleteHistoryItem,
                                onClearHistory = viewModel::clearSearchHistory,
                                onImportClick = openPdfPicker,
                                onOpenResult = { docId, page, q -> viewModel.openDocument(docId, page, q) },
                            )

                            AppDestination.LIBRARY -> LibraryScreen(
                                state = state,
                                isCompact = isCompact,
                                onLibraryQueryChange = viewModel::setLibraryQuery,
                                onSortChange = viewModel::setLibrarySort,
                                onImportClick = openPdfPicker,
                                onOpenDocument = { doc -> viewModel.openDocument(doc.id, 1, "") },
                                onToggleBookmark = viewModel::toggleDocumentBookmark,
                                onTogglePin = viewModel::toggleQuickAccessPin,
                                onDeleteDocument = viewModel::deleteDocument,
                                onUpdateCategory = viewModel::updateCategory,
                            )

                            AppDestination.BOOKMARKS -> BookmarksScreen(
                                state = state,
                                isCompact = isCompact,
                                onOpenDocument = { docId, page -> viewModel.openDocument(docId, page, "") },
                                onToggleBookmark = viewModel::toggleDocumentBookmark,
                                onTogglePin = viewModel::toggleQuickAccessPin,
                                onRemovePageBookmark = viewModel::removeBookmark,
                                onImportClick = openPdfPicker,
                            )

                            AppDestination.RECENT -> RecentScreen(
                                state = state,
                                isCompact = isCompact,
                                onOpenDocument = { doc -> viewModel.openDocument(doc.id, 1, "") },
                                onToggleBookmark = viewModel::toggleDocumentBookmark,
                                onTogglePin = viewModel::toggleQuickAccessPin,
                                onHistoryClick = { query ->
                                    viewModel.navigateTo(AppDestination.SEARCH)
                                    viewModel.submitSearch(queryOverride = query)
                                },
                                onHistoryDelete = viewModel::deleteHistoryItem,
                                onClearHistory = viewModel::clearSearchHistory,
                                onImportClick = openPdfPicker,
                            )

                            AppDestination.UPDATE_MANAGER -> UpdateManagerScreen(
                                state = state,
                                isCompact = isCompact,
                                onRefreshIndex = viewModel::refreshIndexAndSeed,
                                onImportClick = openPdfPicker,
                            )

                            AppDestination.BACKUP -> BackupRestoreScreen(
                                state = state,
                                isCompact = isCompact,
                                onImportClick = openPdfPicker,
                                onRestoreStarters = viewModel::refreshIndexAndSeed,
                            )

                            AppDestination.PROFILE -> ProfileScreen(
                                state = state,
                                isCompact = isCompact,
                                onPickAvatarClick = {
                                    avatarPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onResetAvatarClick = { viewModel.updateAvatarUri(null) },
                                onSaveProfile = viewModel::updateUserProfile,
                                onDarkModeToggle = viewModel::setDarkMode,
                                onCaseSensitiveToggle = viewModel::setCaseSensitiveSearch,
                                onClearHistory = viewModel::clearSearchHistory,
                                onClearLibrary = viewModel::clearAllDocuments,
                            )

                            AppDestination.ABOUT -> AboutContactScreen(
                                isContact = false,
                                isCompact = isCompact,
                            )

                            AppDestination.CONTACT -> AboutContactScreen(
                                isContact = true,
                                isCompact = isCompact,
                            )
                        }
                    }
                }

                // Exact dark navy desktop footer bar
                if (!isCompact) {
                    DesktopFooterBar()
                }
            }
        }
    }
}
