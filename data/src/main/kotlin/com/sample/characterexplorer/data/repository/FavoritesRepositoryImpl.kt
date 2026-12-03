package com.sample.characterexplorer.data.repository

import com.sample.characterexplorer.data.local.FavoriteCharacterDao
import com.sample.characterexplorer.data.mapper.toDomain
import com.sample.characterexplorer.data.mapper.toEntity
import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Room already runs its queries off the main thread, so this class is main-safe as is. */
internal class FavoritesRepositoryImpl @Inject constructor(
    private val dao: FavoriteCharacterDao,
) : FavoritesRepository {

    override fun observeFavorites(): Flow<List<Character>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeIsFavorite(characterId: Int): Flow<Boolean> = dao.observeExists(characterId)

    override suspend fun isFavorite(characterId: Int): Boolean = dao.exists(characterId)

    override suspend fun addFavorite(character: Character) = dao.upsert(character.toEntity())

    override suspend fun removeFavorite(characterId: Int) = dao.deleteById(characterId)
}
