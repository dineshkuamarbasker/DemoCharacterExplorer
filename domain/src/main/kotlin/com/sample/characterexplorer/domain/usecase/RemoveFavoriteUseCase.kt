package com.sample.characterexplorer.domain.usecase

import com.sample.characterexplorer.domain.repository.FavoritesRepository
import javax.inject.Inject

/** Removes a character from the favorites. Does nothing if it is not a favorite. */
class RemoveFavoriteUseCase @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
) {
    suspend operator fun invoke(characterId: Int) = favoritesRepository.removeFavorite(characterId)
}
