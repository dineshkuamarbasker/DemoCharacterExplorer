package com.sample.characterexplorer.domain.repository

import com.sample.characterexplorer.domain.model.Character
import kotlinx.coroutines.flow.Flow

/** Characters the user marked as favorite. Implementations must be main-safe. */
interface FavoritesRepository {

    /** Emits the favorites, sorted by name, every time they change. */
    fun observeFavorites(): Flow<List<Character>>

    fun observeIsFavorite(characterId: Int): Flow<Boolean>

    suspend fun isFavorite(characterId: Int): Boolean

    suspend fun addFavorite(character: Character)

    suspend fun removeFavorite(characterId: Int)
}
