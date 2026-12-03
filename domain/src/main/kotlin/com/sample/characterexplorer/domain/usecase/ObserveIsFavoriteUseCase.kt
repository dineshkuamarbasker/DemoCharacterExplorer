package com.sample.characterexplorer.domain.usecase

import com.sample.characterexplorer.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

/** Streams whether a given character is currently a favorite. */
class ObserveIsFavoriteUseCase @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
) {
    operator fun invoke(characterId: Int): Flow<Boolean> =
        favoritesRepository.observeIsFavorite(characterId).distinctUntilChanged()
}
