package com.example.ui.state

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookmarkWithDocument
import com.example.data.local.MominDatabase
import com.example.data.local.PdfDocumentEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.pdf.StarterPdfSeeder
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserProfilePrefs
import com.example.data.repository.PdfRepository
import com.example.data.repository.SearchResultItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination(val label: String) {
    HOME("Dashboard"),
    LIBRARY("PDF Manager"),
    SEARCH("Search Manager"),
    UPDATE_MANAGER("Update Manager"),
    RECENT("User Activity"),
    BACKUP("Backup & Restore"),
    BOOKMARKS("Categories"),
    PROFILE("Settings"),
    ABOUT("About"),
    CONTACT("Contact"),
}

enum class LibrarySortOption(val label: String) {
    RECENTLY_ADDED("Newest"),
    NAME_ASC("Name A–Z"),
    SIZE_DESC("Largest"),
    PAGES_DESC("Most Pages"),
}

data class ViewerRequest(
    val documentId: Long,
    val initialPage: Int = 1,
    val searchQuery: String = "",
)

data class MainUiState(
    val destination: AppDestination = AppDestination.HOME,
    val searchQuery: String = "",
    val activeSubmittedQuery: String = "",
    val selectedCategory: String = "All",
    val librarySort: LibrarySortOption = LibrarySortOption.RECENTLY_ADDED,
    val libraryQuery: String = "",
    val isSearching: Boolean = false,
    val isImporting: Boolean = false,
    val importStatusText: String? = null,
    val searchResults: List<SearchResultItem> = emptyList(),
    val allDocuments: List<PdfDocumentEntity> = emptyList(),
    val quickAccessDocuments: List<PdfDocumentEntity> = emptyList(),
    val recentDocuments: List<PdfDocumentEntity> = emptyList(),
    val bookmarkedDocuments: List<PdfDocumentEntity> = emptyList(),
    val pageBookmarks: List<BookmarkWithDocument> = emptyList(),
    val searchHistory: List<SearchHistoryEntity> = emptyList(),
    val totalIndexedPages: Int = 0,
    val userProfile: UserProfilePrefs = UserProfilePrefs(),
    val viewerRequest: ViewerRequest? = null,
    val snackbarMessage: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = MominDatabase.getInstance(application)
    val repository = PdfRepository(application, database.pdfDao())
    private val userPreferences = UserPreferences(application)

    private val _destination = MutableStateFlow(AppDestination.HOME)
    private val _searchQuery = MutableStateFlow("")
    private val _activeSubmittedQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")
    private val _librarySort = MutableStateFlow(LibrarySortOption.RECENTLY_ADDED)
    private val _libraryQuery = MutableStateFlow("")
    private val _isSearching = MutableStateFlow(false)
    private val _isImporting = MutableStateFlow(false)
    private val _importStatusText = MutableStateFlow<String?>(null)
    private val _searchResults = MutableStateFlow<List<SearchResultItem>>(emptyList())
    private val _viewerRequest = MutableStateFlow<ViewerRequest?>(null)
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            StarterPdfSeeder.seedIfEmpty(application, database.pdfDao())
        }
    }

    val userProfile: StateFlow<UserProfilePrefs> = userPreferences.profileFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserProfilePrefs(),
    )

    private val baseDataFlow = combine(
        repository.allDocuments,
        repository.quickAccessDocuments,
        repository.recentDocuments,
        repository.bookmarkedDocuments,
        repository.pageBookmarks,
    ) { all, quick, recent, bookmarked, pageBookmarks ->
        BaseDocsBundle(all, quick, recent, bookmarked, pageBookmarks)
    }

    private val secondaryDataFlow = combine(
        repository.searchHistory,
        repository.totalIndexedPages,
        userProfile,
    ) { history, totalPages, profile ->
        SecondaryBundle(history, totalPages, profile)
    }

    private val transientFlow = combine(
        _destination,
        _searchQuery,
        _activeSubmittedQuery,
        _selectedCategory,
        _searchResults,
    ) { dest, query, submitted, cat, results ->
        TransientSearchBundle(dest, query, submitted, cat, results)
    }

    private val metaFlow = combine(
        _librarySort,
        _libraryQuery,
        _isSearching,
        _isImporting,
        _importStatusText,
    ) { sort, libQuery, searching, importing, importText ->
        MetaBundle(sort, libQuery, searching, importing, importText)
    }

    val uiState: StateFlow<MainUiState> = combine(
        baseDataFlow,
        secondaryDataFlow,
        transientFlow,
        metaFlow,
        combine(_viewerRequest, _snackbarMessage) { viewer, snack -> viewer to snack },
    ) { base, secondary, trans, meta, (viewer, snack) ->
        MainUiState(
            destination = trans.destination,
            searchQuery = trans.searchQuery,
            activeSubmittedQuery = trans.activeSubmittedQuery,
            selectedCategory = trans.selectedCategory,
            librarySort = meta.librarySort,
            libraryQuery = meta.libraryQuery,
            isSearching = meta.isSearching,
            isImporting = meta.isImporting,
            importStatusText = meta.importStatusText,
            searchResults = trans.searchResults,
            allDocuments = base.allDocuments,
            quickAccessDocuments = base.quickAccessDocuments,
            recentDocuments = base.recentDocuments,
            bookmarkedDocuments = base.bookmarkedDocuments,
            pageBookmarks = base.pageBookmarks,
            searchHistory = secondary.searchHistory,
            totalIndexedPages = secondary.totalIndexedPages,
            userProfile = secondary.userProfile,
            viewerRequest = viewer,
            snackbarMessage = snack,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(),
    )

    fun navigateTo(destination: AppDestination) {
        _destination.value = destination
        _viewerRequest.value = null
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
        if (newQuery.isBlank()) {
            _activeSubmittedQuery.value = ""
            _searchResults.value = emptyList()
        }
    }

    fun submitSearch(
        queryOverride: String? = null,
        navigateToSearchIfBlank: Boolean = false,
        saveHistory: Boolean = true,
    ) {
        val query = (queryOverride ?: _searchQuery.value).trim()
        if (queryOverride != null) {
            _searchQuery.value = query
        }
        if (query.isEmpty()) {
            _activeSubmittedQuery.value = ""
            _searchResults.value = emptyList()
            if (navigateToSearchIfBlank) {
                _destination.value = AppDestination.SEARCH
            }
            return
        }

        _activeSubmittedQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            val results = repository.search(
                rawQuery = query,
                caseSensitive = userProfile.value.caseSensitiveSearch,
                categoryFilter = if (_selectedCategory.value == "All") "All" else _selectedCategory.value,
                saveHistory = saveHistory,
            )
            _searchResults.value = results
            _isSearching.value = false
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _searchQuery.value = ""
        _activeSubmittedQuery.value = ""
        _searchResults.value = emptyList()
        _isSearching.value = false
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        val active = _activeSubmittedQuery.value
        if (active.isNotBlank()) {
            submitSearch(queryOverride = active, saveHistory = false)
        }
    }

    fun setLibrarySort(sort: LibrarySortOption) {
        _librarySort.value = sort
    }

    fun setLibraryQuery(query: String) {
        _libraryQuery.value = query
    }

    fun refreshIndexAndSeed() {
        viewModelScope.launch {
            _isImporting.value = true
            _importStatusText.value = "Syncing & verifying offline PDF index…"
            StarterPdfSeeder.seedIfEmpty(getApplication(), database.pdfDao())
            _isImporting.value = false
            _importStatusText.value = null
            _snackbarMessage.value = "Offline index is up to date."
        }
    }

    fun importPdfs(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _isImporting.value = true
            var successCount = 0
            var failCount = 0

            uris.forEachIndexed { idx, uri ->
                _importStatusText.value = "Indexing PDF ${idx + 1} of ${uris.size}…"
                val result = repository.importPdf(uri)
                if (result.isSuccess) successCount++ else failCount++
            }

            _isImporting.value = false
            _importStatusText.value = null
            _snackbarMessage.value = when {
                successCount > 0 && failCount == 0 ->
                    if (successCount == 1) "1 PDF imported & indexed offline."
                    else "$successCount PDFs imported & indexed offline."
                successCount > 0 && failCount > 0 ->
                    "Imported $successCount PDFs ($failCount could not be read)."
                else -> "Could not import the selected PDF file."
            }

            val active = _activeSubmittedQuery.value
            if (active.isNotBlank() && successCount > 0) {
                submitSearch(queryOverride = active, saveHistory = false)
            }
        }
    }

    fun openDocument(documentId: Long, page: Int = 1, query: String = "") {
        viewModelScope.launch {
            repository.markOpened(documentId)
        }
        _viewerRequest.value = ViewerRequest(
            documentId = documentId,
            initialPage = page.coerceAtLeast(1),
            searchQuery = query,
        )
    }

    fun closeViewer() {
        _viewerRequest.value = null
    }

    fun toggleDocumentBookmark(doc: PdfDocumentEntity) {
        viewModelScope.launch {
            repository.toggleDocumentBookmark(doc.id, doc.isBookmarked)
            _snackbarMessage.value = if (!doc.isBookmarked) {
                "Added \"${doc.title}\" to Bookmarks"
            } else {
                "Removed from Bookmarks"
            }
        }
    }

    fun toggleQuickAccessPin(doc: PdfDocumentEntity) {
        viewModelScope.launch {
            repository.toggleQuickAccessPin(doc.id, doc.isPinnedQuickAccess)
            _snackbarMessage.value = if (!doc.isPinnedQuickAccess) {
                "Pinned to Quick Access"
            } else {
                "Unpinned from Quick Access"
            }
        }
    }

    fun updateCategory(documentId: Long, category: String) {
        viewModelScope.launch {
            repository.updateCategory(documentId, category)
        }
    }

    fun removeBookmark(bookmarkId: Long) {
        viewModelScope.launch {
            repository.removeBookmark(bookmarkId)
            _snackbarMessage.value = "Bookmark removed"
        }
    }

    fun deleteDocument(doc: PdfDocumentEntity) {
        viewModelScope.launch {
            repository.deleteDocument(doc)
            _snackbarMessage.value = "Deleted \"${doc.title}\""
            val active = _activeSubmittedQuery.value
            if (active.isNotBlank()) {
                submitSearch(queryOverride = active, saveHistory = false)
            }
        }
    }

    fun deleteHistoryItem(query: String) {
        viewModelScope.launch {
            repository.deleteSearchHistoryItem(query)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            repository.clearSearchHistory()
            _snackbarMessage.value = "Search history cleared"
        }
    }

    fun clearAllDocuments() {
        viewModelScope.launch {
            repository.clearAllDocuments()
            _searchResults.value = emptyList()
            _activeSubmittedQuery.value = ""
            _snackbarMessage.value = "Offline PDF library cleared"
        }
    }

    fun updateUserProfile(displayName: String, roleLabel: String) {
        viewModelScope.launch {
            userPreferences.updateProfile(displayName, roleLabel)
            _snackbarMessage.value = "Profile updated"
        }
    }

    fun updateAvatarUri(uri: Uri?) {
        viewModelScope.launch {
            userPreferences.updateAvatarUri(uri?.toString())
            _snackbarMessage.value = if (uri != null) "Profile photo updated" else "Reset to default avatar"
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setDarkMode(enabled)
        }
    }

    fun setCaseSensitiveSearch(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setCaseSensitiveSearch(enabled)
            val active = _activeSubmittedQuery.value
            if (active.isNotBlank()) {
                submitSearch(queryOverride = active, saveHistory = false)
            }
        }
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    private data class BaseDocsBundle(
        val allDocuments: List<PdfDocumentEntity>,
        val quickAccessDocuments: List<PdfDocumentEntity>,
        val recentDocuments: List<PdfDocumentEntity>,
        val bookmarkedDocuments: List<PdfDocumentEntity>,
        val pageBookmarks: List<BookmarkWithDocument>,
    )

    private data class SecondaryBundle(
        val searchHistory: List<SearchHistoryEntity>,
        val totalIndexedPages: Int,
        val userProfile: UserProfilePrefs,
    )

    private data class TransientSearchBundle(
        val destination: AppDestination,
        val searchQuery: String,
        val activeSubmittedQuery: String,
        val selectedCategory: String,
        val searchResults: List<SearchResultItem>,
    )

    private data class MetaBundle(
        val librarySort: LibrarySortOption,
        val libraryQuery: String,
        val isSearching: Boolean,
        val isImporting: Boolean,
        val importStatusText: String?,
    )
}
