package com.sample.characterexplorer.domain.testing

import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** In-memory [FavoritesRepository] backed by a [MutableStateFlow]. */
class FakeFavoritesRepository(initial: List<Character> = emptyList()) : FavoritesRepository {

    private val favorites = MutableStateFlow(initial.associateBy { it.id })

    val currentFavorites: List<Character> get() = favorites.value.values.sortedBy { it.name }

    override fun observeFavorites(): Flow<List<Character>> =
        favorites.map { map -> map.values.sortedBy { it.name } }

    override fun observeIsFavorite(characterId: Int): Flow<Boolean> =
        favorites.map { characterId in it }

    override suspend fun isFavorite(characterId: Int): Boolean = characterId in favorites.value

    override suspend fun addFavorite(character: Character) {
        favorites.update { it + (character.id to character) }
    }

    override suspend fun removeFavorite(characterId: Int) {
        favorites.update { it - characterId }
    }
}
