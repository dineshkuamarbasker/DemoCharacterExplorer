package com.sample.characterexplorer.domain.usecase

import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Streams the user's favorite characters. */
class ObserveFavoritesUseCase @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
) {
    operator fun invoke(): Flow<List<Character>> = favoritesRepository.observeFavorites()
}
