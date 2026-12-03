package com.sample.characterexplorer.feature.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.domain.result.AppResult
import com.sample.characterexplorer.domain.usecase.GetCharacterUseCase
import com.sample.characterexplorer.domain.usecase.ObserveIsFavoriteUseCase
import com.sample.characterexplorer.domain.usecase.ToggleFavoriteUseCase
import com.sample.characterexplorer.ui.common.toMessageRes
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The character id is passed with assisted injection: the ViewModel receives exactly what it needs
 * and stays free of navigation types, which keeps it trivial to unit test.
 */
@HiltViewModel(assistedFactory = CharacterDetailViewModel.Factory::class)
class CharacterDetailViewModel @AssistedInject constructor(
    @Assisted private val characterId: Int,
    private val getCharacter: GetCharacterUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    observeIsFavorite: ObserveIsFavoriteUseCase,
) : ViewModel() {

    /** `null` while loading. */
    private val characterResult = MutableStateFlow<AppResult<Character>?>(null)

    val uiState: StateFlow<CharacterDetailUiState> =
        combine(characterResult, observeIsFavorite(characterId)) { result, isFavorite ->
            when (result) {
                null -> CharacterDetailUiState.Loading
                is AppResult.Failure -> CharacterDetailUiState.Error(result.error.toMessageRes())
                is AppResult.Success -> CharacterDetailUiState.Success(result.data, isFavorite)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CharacterDetailUiState.Loading,
        )

    init {
        loadCharacter()
    }

    fun onRetry() = loadCharacter()

    fun onToggleFavorite() {
        val character = (characterResult.value as? AppResult.Success)?.data ?: return
        viewModelScope.launch { toggleFavorite(character) }
    }

    private fun loadCharacter() {
        viewModelScope.launch {
            characterResult.value = null
            characterResult.value = getCharacter(characterId)
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(characterId: Int): CharacterDetailViewModel
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

