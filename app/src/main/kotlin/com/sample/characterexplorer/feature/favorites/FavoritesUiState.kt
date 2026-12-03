package com.sample.characterexplorer.feature.favorites

import com.sample.characterexplorer.domain.model.Character

sealed interface FavoritesUiState {

    data object Loading : FavoritesUiState

    data object Empty : FavoritesUiState

    data class Success(val favorites: List<Character>) : FavoritesUiState
}
