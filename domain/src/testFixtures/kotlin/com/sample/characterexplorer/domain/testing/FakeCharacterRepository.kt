package com.sample.characterexplorer.domain.testing

import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.domain.model.CharacterFilter
import com.sample.characterexplorer.domain.model.CharacterPage
import com.sample.characterexplorer.domain.repository.CharacterRepository
import com.sample.characterexplorer.domain.result.AppResult

/** In-memory [CharacterRepository] whose answers are configured by each test. */
class FakeCharacterRepository : CharacterRepository {

    /** Every `getCharacters` request, in call order. */
    val pageRequests = mutableListOf<Pair<Int, CharacterFilter>>()

    var pageResult: (page: Int, filter: CharacterFilter) -> AppResult<CharacterPage> =
        { _, _ -> AppResult.Success(CharacterPage.Empty) }

    var characterResult: (id: Int) -> AppResult<Character> =
        { id -> AppResult.Success(TestCharacters.character(id = id)) }

    override suspend fun getCharacters(page: Int, filter: CharacterFilter): AppResult<CharacterPage> {
        pageRequests += page to filter
        return pageResult(page, filter)
    }

    override suspend fun getCharacter(id: Int): AppResult<Character> = characterResult(id)
}
