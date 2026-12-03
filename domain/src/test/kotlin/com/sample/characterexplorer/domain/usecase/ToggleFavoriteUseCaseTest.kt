package com.sample.characterexplorer.domain.usecase

import com.sample.characterexplorer.domain.testing.FakeFavoritesRepository
import com.sample.characterexplorer.domain.testing.TestCharacters
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ToggleFavoriteUseCaseTest {

    private val character = TestCharacters.character(id = 7)

    @Test
    fun `adds a character that is not a favorite`() = runTest {
        val repository = FakeFavoritesRepository()

        val isFavorite = ToggleFavoriteUseCase(repository)(character)

        assertTrue(isFavorite)
        assertEquals(listOf(character), repository.currentFavorites)
    }

    @Test
    fun `removes a character that is already a favorite`() = runTest {
        val repository = FakeFavoritesRepository(initial = listOf(character))

        val isFavorite = ToggleFavoriteUseCase(repository)(character)

        assertFalse(isFavorite)
        assertTrue(repository.currentFavorites.isEmpty())
    }
}
