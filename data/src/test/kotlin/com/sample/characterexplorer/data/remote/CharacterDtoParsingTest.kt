package com.sample.characterexplorer.data.remote

import com.sample.characterexplorer.data.remote.dto.CharactersResponseDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CharacterDtoParsingTest {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Test
    fun `parses a page returned by the API`() {
        val response = json.decodeFromString<CharactersResponseDto>(SAMPLE_PAGE)

        assertEquals(826, response.info.count)
        assertNull(response.info.prev)
        val rick = response.results.single()
        assertEquals("Rick Sanchez", rick.name)
        assertEquals("Earth (C-137)", rick.origin.name)
        assertEquals(2, rick.episodeUrls.size)
    }

    private companion object {
        val SAMPLE_PAGE = """
            {
              "info": { "count": 826, "pages": 42, "next": "https://rickandmortyapi.com/api/character?page=2", "prev": null },
              "results": [
                {
                  "id": 1,
                  "name": "Rick Sanchez",
                  "status": "Alive",
                  "species": "Human",
                  "type": "",
                  "gender": "Male",
                  "origin": { "name": "Earth (C-137)", "url": "https://rickandmortyapi.com/api/location/1" },
                  "location": { "name": "Citadel of Ricks", "url": "https://rickandmortyapi.com/api/location/3" },
                  "image": "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                  "episode": ["https://rickandmortyapi.com/api/episode/1", "https://rickandmortyapi.com/api/episode/2"],
                  "url": "https://rickandmortyapi.com/api/character/1",
                  "created": "2017-11-04T18:48:46.250Z"
                }
              ]
            }
        """.trimIndent()
    }
}
