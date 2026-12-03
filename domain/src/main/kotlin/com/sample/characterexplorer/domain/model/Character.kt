package com.sample.characterexplorer.domain.model

/**
 * A character as understood by the business layer. It is independent of
 * how the data is transported (JSON) or stored (Room).
 */
data class Character(
    val id: Int,
    val name: String,
    val status: CharacterStatus,
    val species: String,
    val type: String,
    val gender: Gender,
    val origin: String,
    val lastKnownLocation: String,
    val imageUrl: String,
    val episodeCount: Int,
)
