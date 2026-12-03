package com.sample.characterexplorer.ui.components

import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.domain.model.CharacterStatus
import com.sample.characterexplorer.domain.model.Gender

/** Sample data used by `@Preview` functions only. */
internal object PreviewData {

    val characters = listOf(
        Character(
            id = 1,
            name = "Rick Sanchez",
            status = CharacterStatus.ALIVE,
            species = "Human",
            type = "",
            gender = Gender.MALE,
            origin = "Earth (C-137)",
            lastKnownLocation = "Citadel of Ricks",
            imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
            episodeCount = 51,
        ),
        Character(
            id = 2,
            name = "Morty Smith",
            status = CharacterStatus.ALIVE,
            species = "Human",
            type = "",
            gender = Gender.MALE,
            origin = "unknown",
            lastKnownLocation = "Citadel of Ricks",
            imageUrl = "https://rickandmortyapi.com/api/character/avatar/2.jpeg",
            episodeCount = 51,
        ),
        Character(
            id = 8,
            name = "Adjudicator Rick",
            status = CharacterStatus.DEAD,
            species = "Human",
            type = "",
            gender = Gender.MALE,
            origin = "unknown",
            lastKnownLocation = "Citadel of Ricks",
            imageUrl = "https://rickandmortyapi.com/api/character/avatar/8.jpeg",
            episodeCount = 1,
        ),
    )
}
