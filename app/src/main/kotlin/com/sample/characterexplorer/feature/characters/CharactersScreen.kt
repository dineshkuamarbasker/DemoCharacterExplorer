package com.sample.characterexplorer.feature.characters

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sample.characterexplorer.R
import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.ui.components.CharacterCard
import com.sample.characterexplorer.ui.components.EmptyContent
import com.sample.characterexplorer.ui.components.ErrorContent
import com.sample.characterexplorer.ui.components.InlineError
import com.sample.characterexplorer.ui.components.LoadingContent
import com.sample.characterexplorer.ui.components.PreviewData
import com.sample.characterexplorer.ui.theme.CharacterExplorerTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

/** How close to the end of the list (in items) the next page starts loading. */
private const val LOAD_MORE_THRESHOLD = 5

internal const val CHARACTER_LIST_TEST_TAG = "character_list"

/** Stateful entry point: connects the [CharactersViewModel] to the stateless [CharactersContent]. */
@Composable
fun CharactersScreen(
    onCharacterClick: (characterId: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CharactersViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CharactersContent(
        uiState = uiState,
        searchQuery = viewModel.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onStatusFilterSelected = viewModel::onStatusFilterSelected,
        onCharacterClick = { onCharacterClick(it.id) },
        onLoadMore = viewModel::onLoadMore,
        onRetry = viewModel::onRetry,
        onRefresh = viewModel::onRefresh,
        onUserMessageShown = viewModel::onUserMessageShown,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharactersContent(
    uiState: CharactersUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onStatusFilterSelected: (StatusFilter) -> Unit,
    onCharacterClick: (Character) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onUserMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    UserMessageEffect(
        userMessage = uiState.userMessage,
        snackbarHostState = snackbarHostState,
        onUserMessageShown = onUserMessageShown,
    )

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.characters_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            SearchField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
            StatusFilterRow(
                selected = uiState.statusFilter,
                onSelected = onStatusFilterSelected,
            )
            Box(modifier = Modifier.weight(1f)) {
                when {
                    uiState.isLoading -> LoadingContent()
                    uiState.errorMessage != null -> ErrorContent(message = uiState.errorMessage, onRetry = onRetry)
                    uiState.isEmpty -> EmptyContent(message = R.string.characters_empty, icon = Icons.Filled.Search)
                    else -> PullToRefreshBox(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = onRefresh,
                    ) {
                        CharacterList(
                            characters = uiState.characters,
                            isLoadingMore = uiState.isLoadingMore,
                            loadMoreErrorMessage = uiState.loadMoreErrorMessage,
                            onCharacterClick = onCharacterClick,
                            onLoadMore = onLoadMore,
                            onRetry = onRetry,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.clear_search))
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
    )
}

@Composable
private fun StatusFilterRow(
    selected: StatusFilter,
    onSelected: (StatusFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(StatusFilter.entries, key = { it.name }) { filter ->
            val isSelected = filter == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelected(filter) },
                label = { Text(stringResource(filter.labelRes)) },
                leadingIcon = if (isSelected) {
                    { Icon(Icons.Filled.Check, contentDescription = null) }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun CharacterList(
    characters: List<Character>,
    isLoadingMore: Boolean,
    @StringRes loadMoreErrorMessage: Int?,
    onCharacterClick: (Character) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)

    // Ask for the next page when the user scrolls close to the end of the list.
    LaunchedEffect(listState) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisibleIndex to layoutInfo.totalItemsCount
        }
            .distinctUntilChanged()
            .filter { (lastVisibleIndex, totalItems) ->
                totalItems > 0 && lastVisibleIndex >= totalItems - LOAD_MORE_THRESHOLD
            }
            .collect { currentOnLoadMore() }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag(CHARACTER_LIST_TEST_TAG),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = characters, key = { it.id }, contentType = { "character" }) { character ->
            CharacterCard(
                character = character,
                onClick = { onCharacterClick(character) },
                modifier = Modifier.animateItem(),
            )
        }
        if (isLoadingMore) {
            item(key = "loading_more", contentType = "loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }
        if (loadMoreErrorMessage != null) {
            item(key = "load_more_error", contentType = "error") {
                InlineError(message = loadMoreErrorMessage, onRetry = onRetry)
            }
        }
    }
}

@Composable
private fun UserMessageEffect(
    @StringRes userMessage: Int?,
    snackbarHostState: SnackbarHostState,
    onUserMessageShown: () -> Unit,
) {
    val message = userMessage?.let { stringResource(it) }
    val currentOnUserMessageShown by rememberUpdatedState(onUserMessageShown)
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            currentOnUserMessageShown()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CharactersContentPreview() {
    CharacterExplorerTheme {
        CharactersContent(
            uiState = CharactersUiState(characters = PreviewData.characters, isLoadingMore = true),
            searchQuery = "",
            onSearchQueryChange = {},
            onStatusFilterSelected = {},
            onCharacterClick = {},
            onLoadMore = {},
            onRetry = {},
            onRefresh = {},
            onUserMessageShown = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CharactersErrorPreview() {
    CharacterExplorerTheme {
        CharactersContent(
            uiState = CharactersUiState(errorMessage = R.string.error_no_internet),
            searchQuery = "rick",
            onSearchQueryChange = {},
            onStatusFilterSelected = {},
            onCharacterClick = {},
            onLoadMore = {},
            onRetry = {},
            onRefresh = {},
            onUserMessageShown = {},
        )
    }
}
