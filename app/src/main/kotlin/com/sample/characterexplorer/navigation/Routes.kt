package com.sample.characterexplorer.navigation

import kotlinx.serialization.Serializable

// Type-safe Navigation Compose destinations.

@Serializable
data object CharactersRoute

@Serializable
data object FavoritesRoute

@Serializable
data class CharacterDetailRoute(val characterId: Int)
