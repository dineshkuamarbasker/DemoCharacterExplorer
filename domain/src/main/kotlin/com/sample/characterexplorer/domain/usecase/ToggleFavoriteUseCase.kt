package com.sample.characterexplorer.domain.usecase

import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.domain.repository.FavoritesRepository
import javax.inject.Inject

/**
 * Adds the character to the favorites if it is not one yet, removes it otherwise.
 *
 * @return `true` if the character is a favorite after the call.
 */
class ToggleFavoriteUseCase @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
) {
    suspend operator fun invoke(character: Character): Boolean =
        if (favoritesRepository.isFavorite(character.id)) {
            favoritesRepository.removeFavorite(character.id)
            false
        } else {
            favoritesRepository.addFavorite(character)
            true
        }
}
