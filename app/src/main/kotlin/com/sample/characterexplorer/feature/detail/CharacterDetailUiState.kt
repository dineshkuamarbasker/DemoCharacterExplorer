package com.sample.characterexplorer.feature.detail

import androidx.annotation.StringRes
import com.sample.characterexplorer.domain.model.Character

sealed interface CharacterDetailUiState {

    data object Loading : CharacterDetailUiState

    data class Error(@StringRes val message: Int) : CharacterDetailUiState

    data class Success(
        val character: Character,
        val isFavorite: Boolean,
    ) : CharacterDetailUiState
}
