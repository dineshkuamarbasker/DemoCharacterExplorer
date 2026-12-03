package com.sample.characterexplorer.feature.favorites

import app.cash.turbine.test
import com.sample.characterexplorer.domain.testing.FakeFavoritesRepository
import com.sample.characterexplorer.domain.testing.TestCharacters
import com.sample.characterexplorer.domain.usecase.ObserveFavoritesUseCase
import com.sample.characterexplorer.domain.usecase.RemoveFavoriteUseCase
import com.sample.characterexplorer.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FavoritesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `shows favorites and becomes empty when the last one is removed`() = runTest {
        val beth = TestCharacters.character(id = 1, name = "Beth")
        val jerry = TestCharacters.character(id = 2, name = "Jerry")
        val repository = FakeFavoritesRepository(initial = listOf(jerry, beth))
        val viewModel = FavoritesViewModel(ObserveFavoritesUseCase(repository), RemoveFavoriteUseCase(repository))

        viewModel.uiState.test {
            assertEquals(FavoritesUiState.Loading, awaitItem())
            assertEquals(FavoritesUiState.Success(listOf(beth, jerry)), awaitItem())

            viewModel.onRemoveFavorite(beth.id)
            assertEquals(FavoritesUiState.Success(listOf(jerry)), awaitItem())

            viewModel.onRemoveFavorite(jerry.id)
            assertEquals(FavoritesUiState.Empty, awaitItem())
        }
    }
}
