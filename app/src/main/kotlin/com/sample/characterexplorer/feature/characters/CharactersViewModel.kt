package com.sample.characterexplorer.feature.characters

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sample.characterexplorer.domain.model.CharacterFilter
import com.sample.characterexplorer.domain.model.CharacterPage
import com.sample.characterexplorer.domain.result.AppResult
import com.sample.characterexplorer.domain.usecase.GetCharactersUseCase
import com.sample.characterexplorer.ui.common.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharactersViewModel @Inject constructor(
    private val getCharacters: GetCharactersUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    /**
     * Text of the search field. Kept as Compose state (not in a StateFlow) because text fields
     * must be updated synchronously to avoid losing keystrokes or moving the cursor.
     */
    var searchQuery by mutableStateOf(savedStateHandle.get<String>(KEY_SEARCH_QUERY).orEmpty())
        private set

    private val searchQueryFlow = MutableStateFlow(searchQuery)

    private val _uiState = MutableStateFlow(
        CharactersUiState(statusFilter = savedStateHandle.get<StatusFilter>(KEY_STATUS_FILTER) ?: StatusFilter.ALL),
    )
    val uiState: StateFlow<CharactersUiState> = _uiState.asStateFlow()

    private var currentFilter = CharacterFilter()
    private var nextPage: Int? = null
    private var loadJob: Job? = null

    init {
        observeFilter()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        savedStateHandle[KEY_SEARCH_QUERY] = query
        searchQueryFlow.value = query
    }

    fun onStatusFilterSelected(filter: StatusFilter) {
        savedStateHandle[KEY_STATUS_FILTER] = filter
        _uiState.update { it.copy(statusFilter = filter) }
    }

    fun onLoadMore() {
        val page = nextPage ?: return // End of the list reached.
        val state = _uiState.value
        val isBusyOrFailed = loadJob?.isActive == true ||
            state.errorMessage != null || state.loadMoreErrorMessage != null
        if (isBusyOrFailed) return

        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            when (val result = getCharacters(page = page, filter = currentFilter)) {
                is AppResult.Success -> {
                    nextPage = result.data.nextPage
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            characters = (it.characters + result.data.characters).distinctBy { character -> character.id },
                        )
                    }
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(isLoadingMore = false, loadMoreErrorMessage = result.error.toMessageRes())
                }
            }
        }
    }

    fun onRetry() {
        if (_uiState.value.loadMoreErrorMessage != null) {
            _uiState.update { it.copy(loadMoreErrorMessage = null) }
            onLoadMore()
        } else {
            loadFirstPage(isRefresh = false)
        }
    }

    fun onRefresh() = loadFirstPage(isRefresh = true)

    fun onUserMessageShown() {
        _uiState.update { it.copy(userMessage = null) }
    }

    @OptIn(FlowPreview::class)
    private fun observeFilter() {
        val debouncedQuery = searchQueryFlow
            // Wait until the user stops typing, but react immediately when the field is cleared.
            .debounce { query -> if (query.isBlank()) 0L else SEARCH_DEBOUNCE_MILLIS }
            .map(String::trim)
        val status = _uiState.map { it.statusFilter.status }

        combine(debouncedQuery, status) { query, status -> CharacterFilter(name = query, status = status) }
            .distinctUntilChanged()
            .onEach { filter ->
                currentFilter = filter
                loadFirstPage(isRefresh = false)
            }
            .launchIn(viewModelScope)
    }

    private fun loadFirstPage(isRefresh: Boolean) {
        // A new first page always wins over any request in flight (older filter, next page...).
        loadJob?.cancel()
        if (!isRefresh) nextPage = null
        loadJob = viewModelScope.launch {
            _uiState.update {
                if (isRefresh) {
                    it.copy(isRefreshing = true, isLoadingMore = false)
                } else {
                    it.copy(
                        isLoading = true,
                        isRefreshing = false,
                        isLoadingMore = false,
                        characters = emptyList(),
                        errorMessage = null,
                        loadMoreErrorMessage = null,
                    )
                }
            }
            when (val result = getCharacters(page = CharacterPage.FIRST_PAGE, filter = currentFilter)) {
                is AppResult.Success -> {
                    nextPage = result.data.nextPage
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            characters = result.data.characters,
                            errorMessage = null,
                            loadMoreErrorMessage = null,
                        )
                    }
                }
                is AppResult.Failure -> _uiState.update {
                    val message = result.error.toMessageRes()
                    if (it.characters.isEmpty()) {
                        it.copy(isLoading = false, isRefreshing = false, errorMessage = message)
                    } else {
                        // Keep showing the stale content and just inform the user.
                        it.copy(isRefreshing = false, userMessage = message)
                    }
                }
            }
        }
    }

    internal companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 400L
        private const val KEY_SEARCH_QUERY = "search_query"
        private const val KEY_STATUS_FILTER = "status_filter"
    }
}
