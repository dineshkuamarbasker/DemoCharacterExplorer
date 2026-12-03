package com.sample.characterexplorer.data.remote

import com.sample.characterexplorer.data.remote.dto.CharacterDto
import com.sample.characterexplorer.data.remote.dto.CharactersResponseDto

internal class FakeCharacterApi : CharacterApi {

    data class PageRequest(val page: Int, val name: String?, val status: String?)

    val pageRequests = mutableListOf<PageRequest>()

    var pageResponse: () -> CharactersResponseDto = { error("pageResponse not configured") }
    var characterResponse: (Int) -> CharacterDto = { error("characterResponse not configured") }

    override suspend fun getCharacters(page: Int, name: String?, status: String?): CharactersResponseDto {
        pageRequests += PageRequest(page, name, status)
        return pageResponse()
    }

    override suspend fun getCharacter(id: Int): CharacterDto = characterResponse(id)
}
