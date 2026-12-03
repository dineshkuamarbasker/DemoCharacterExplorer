package com.sample.characterexplorer.domain.repository

import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.domain.model.CharacterFilter
import com.sample.characterexplorer.domain.model.CharacterPage
import com.sample.characterexplorer.domain.result.AppResult

/**
 * Access to the catalogue of characters.
 *
 * Implementations live in the data layer (dependency inversion) and must be main-safe.
 */
interface CharacterRepository {

    suspend fun getCharacters(page: Int, filter: CharacterFilter): AppResult<CharacterPage>

    suspend fun getCharacter(id: Int): AppResult<Character>
}
