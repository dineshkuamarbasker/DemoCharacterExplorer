package com.sample.characterexplorer.data.repository

import com.sample.characterexplorer.data.remote.FakeCharacterApi
import com.sample.characterexplorer.data.remote.FakeCharacterApi.PageRequest
import com.sample.characterexplorer.data.remote.characterDto
import com.sample.characterexplorer.data.remote.charactersResponseDto
import com.sample.characterexplorer.domain.model.CharacterFilter
import com.sample.characterexplorer.domain.model.CharacterPage
import com.sample.characterexplorer.domain.model.CharacterStatus
import com.sample.characterexplorer.domain.model.Gender
import com.sample.characterexplorer.domain.result.AppResult
import com.sample.characterexplorer.domain.result.DataError
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class CharacterRepositoryImplTest {

    private val api = FakeCharacterApi()
    private val testDispatcher = StandardTestDispatcher()
    private val repository = CharacterRepositoryImpl(api, testDispatcher)

    @Test
    fun `maps the filter to API query parameters`() = runTest(testDispatcher) {
        api.pageResponse = { charactersResponseDto(1..1, next = null) }

        repository.getCharacters(page = 3, filter = CharacterFilter(name = "morty", status = CharacterStatus.DEAD))
        repository.getCharacters(page = 1, filter = CharacterFilter())

        assertEquals(
            listOf(PageRequest(3, "morty", "dead"), PageRequest(1, null, null)),
            api.pageRequests,
        )
    }

    @Test
    fun `maps a page and computes the next page`() = runTest(testDispatcher) {
        api.pageResponse = { charactersResponseDto(1..20, next = "https://rickandmortyapi.com/api/character?page=3") }

        val result = repository.getCharacters(page = 2, filter = CharacterFilter())

        val page = (result as AppResult.Success).data
        assertEquals(20, page.characters.size)
        assertEquals(3, page.nextPage)
    }

    @Test
    fun `the last page has no next page`() = runTest(testDispatcher) {
        api.pageResponse = { charactersResponseDto(1..5, next = null) }

        val page = (repository.getCharacters(1, CharacterFilter()) as AppResult.Success).data

        assertEquals(null, page.nextPage)
    }

    @Test
    fun `a 404 on the list means no character matches the filter`() = runTest(testDispatcher) {
        api.pageResponse = { throw httpException(404) }

        val result = repository.getCharacters(1, CharacterFilter(name = "nobody"))

        assertEquals(AppResult.Success(CharacterPage.Empty), result)
    }

    @Test
    fun `maps network and server failures to domain errors`() = runTest(testDispatcher) {
        val cases = mapOf<Throwable, DataError>(
            IOException() to DataError.NO_INTERNET,
            SocketTimeoutException() to DataError.TIMEOUT,
            httpException(500) to DataError.SERVER,
            httpException(429) to DataError.UNKNOWN,
        )
        cases.forEach { (exception, expected) ->
            api.pageResponse = { throw exception }

            assertEquals(AppResult.Failure(expected), repository.getCharacters(1, CharacterFilter()))
        }
    }

    @Test
    fun `maps a single character to the domain model`() = runTest(testDispatcher) {
        api.characterResponse = { id -> characterDto(id = id, status = "unknown") }

        val character = (repository.getCharacter(42) as AppResult.Success).data

        assertEquals(42, character.id)
        assertEquals(CharacterStatus.UNKNOWN, character.status)
        assertEquals(Gender.MALE, character.gender)
        assertEquals("Citadel of Ricks", character.lastKnownLocation)
        assertEquals(2, character.episodeCount)
    }

    @Test
    fun `a 404 on a single character is reported as not found`() = runTest(testDispatcher) {
        api.characterResponse = { throw httpException(404) }

        val result = repository.getCharacter(9999)

        assertTrue(result is AppResult.Failure && result.error == DataError.NOT_FOUND)
    }

    private fun httpException(code: Int) =
        HttpException(Response.error<Any>(code, "".toResponseBody()))
}
