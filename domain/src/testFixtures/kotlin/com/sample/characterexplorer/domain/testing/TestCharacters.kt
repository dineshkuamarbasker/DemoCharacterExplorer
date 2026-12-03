package com.sample.characterexplorer.domain.testing

import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.domain.model.CharacterStatus
import com.sample.characterexplorer.domain.model.Gender

/** Builders for domain objects shared by the unit tests of every module. */
object TestCharacters {

    fun character(
        id: Int = 1,
        name: String = "Character $id",
        status: CharacterStatus = CharacterStatus.ALIVE,
    ) = Character(
        id = id,
        name = name,
        status = status,
        species = "Human",
        type = "",
        gender = Gender.UNKNOWN,
        origin = "Earth",
        lastKnownLocation = "Citadel",
        imageUrl = "https://example.com/$id.jpeg",
        episodeCount = 3,
    )

    fun characters(ids: IntRange): List<Character> = ids.map { character(id = it) }
}
