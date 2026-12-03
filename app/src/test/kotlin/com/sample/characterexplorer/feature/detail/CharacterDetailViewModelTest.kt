package com.sample.characterexplorer.feature.detail

import app.cash.turbine.test
import com.sample.characterexplorer.R
import com.sample.characterexplorer.domain.result.AppResult
import com.sample.characterexplorer.domain.result.DataError
import com.sample.characterexplorer.domain.testing.FakeCharacterRepository
import com.sample.characterexplorer.domain.testing.FakeFavoritesRepository
import com.sample.characterexplorer.domain.testing.TestCharacters
import com.sample.characterexplorer.domain.usecase.GetCharacterUseCase
import com.sample.characterexplorer.domain.usecase.ObserveIsFavoriteUseCase
import com.sample.characterexplorer.domain.usecase.ToggleFavoriteUseCase
import com.sample.characterexplorer.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CharacterDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val characterRepository = FakeCharacterRepository()
    private val favoritesRepository = FakeFavoritesRepository()

    private fun createViewModel(characterId: Int = 1) = CharacterDetailViewModel(
        characterId = characterId,
        getCharacter = GetCharacterUseCase(characterRepository),
        toggleFavorite = ToggleFavoriteUseCase(favoritesRepository),
        observeIsFavorite = ObserveIsFavoriteUseCase(favoritesRepository),
    )

    @Test
    fun `shows the character and toggles it as favorite`() = runTest {
        val viewModel = createViewModel(characterId = 5)
        val character = TestCharacters.character(id = 5)

        viewModel.uiState.test {
            assertEquals(CharacterDetailUiState.Loading, awaitItem())
            assertEquals(CharacterDetailUiState.Success(character, isFavorite = false), awaitItem())

            viewModel.onToggleFavorite()
            assertEquals(CharacterDetailUiState.Success(character, isFavorite = true), awaitItem())

            viewModel.onToggleFavorite()
            assertEquals(CharacterDetailUiState.Success(character, isFavorite = false), awaitItem())
        }
    }

    @Test
    fun `shows an error that can be retried`() = runTest {
        characterRepository.characterResult = { AppResult.Failure(DataError.NO_INTERNET) }
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(CharacterDetailUiState.Loading, awaitItem())
            assertEquals(CharacterDetailUiState.Error(R.string.error_no_internet), awaitItem())

            characterRepository.characterResult = { id -> AppResult.Success(TestCharacters.character(id = id)) }
            viewModel.onRetry()

            // StateFlow is conflated, so the transient Loading state may or may not be observed.
            val afterRetry = awaitItem().let { if (it == CharacterDetailUiState.Loading) awaitItem() else it }
            assertEquals(
                CharacterDetailUiState.Success(TestCharacters.character(id = 1), isFavorite = false),
                afterRetry,
            )
        }
    }
}
