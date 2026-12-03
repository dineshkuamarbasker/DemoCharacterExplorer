package com.sample.characterexplorer.feature.characters

import androidx.annotation.StringRes
import com.sample.characterexplorer.domain.model.Character

/**
 * Everything the characters screen needs to render itself.
 *
 * @property isLoading the first page is loading and there is nothing to show yet.
 * @property isRefreshing a pull-to-refresh is in progress; the current items stay visible.
 * @property isLoadingMore the next page is loading.
 * @property errorMessage the first page failed to load; shown full screen.
 * @property loadMoreErrorMessage the next page failed to load; shown at the end of the list.
 * @property userMessage a transient message (snackbar) that must be acknowledged with
 * [CharactersViewModel.onUserMessageShown].
 */
data class CharactersUiState(
    val statusFilter: StatusFilter = StatusFilter.ALL,
    val characters: List<Character> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    @StringRes val errorMessage: Int? = null,
    @StringRes val loadMoreErrorMessage: Int? = null,
    @StringRes val userMessage: Int? = null,
) {
    val isEmpty: Boolean get() = !isLoading && errorMessage == null && characters.isEmpty()
}
