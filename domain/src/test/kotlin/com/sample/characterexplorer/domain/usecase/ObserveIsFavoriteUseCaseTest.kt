package com.sample.characterexplorer.domain.usecase

import app.cash.turbine.test
import com.sample.characterexplorer.domain.testing.FakeFavoritesRepository
import com.sample.characterexplorer.domain.testing.TestCharacters
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveIsFavoriteUseCaseTest {

    @Test
    fun `emits only when the favorite state of the character changes`() = runTest {
        val repository = FakeFavoritesRepository()
        val observeIsFavorite = ObserveIsFavoriteUseCase(repository)

        observeIsFavorite(characterId = 1).test {
            assertFalse(awaitItem())

            repository.addFavorite(TestCharacters.character(id = 2)) // unrelated change, no emission
            repository.addFavorite(TestCharacters.character(id = 1))
            assertTrue(awaitItem())

            repository.removeFavorite(1)
            assertFalse(awaitItem())
        }
    }
}
