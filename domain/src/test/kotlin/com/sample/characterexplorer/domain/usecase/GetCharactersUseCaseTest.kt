package com.sample.characterexplorer.domain.usecase

import com.sample.characterexplorer.domain.model.CharacterFilter
import com.sample.characterexplorer.domain.model.CharacterPage
import com.sample.characterexplorer.domain.model.CharacterStatus
import com.sample.characterexplorer.domain.result.AppResult
import com.sample.characterexplorer.domain.result.DataError
import com.sample.characterexplorer.domain.testing.FakeCharacterRepository
import com.sample.characterexplorer.domain.testing.TestCharacters
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetCharactersUseCaseTest {

    private val repository = FakeCharacterRepository()
    private val getCharacters = GetCharactersUseCase(repository)

    @Test
    fun `trims the name before querying the repository`() = runTest {
        getCharacters(page = 2, filter = CharacterFilter(name = "  rick ", status = CharacterStatus.DEAD))

        assertEquals(
            listOf(2 to CharacterFilter(name = "rick", status = CharacterStatus.DEAD)),
            repository.pageRequests,
        )
    }

    @Test
    fun `returns the repository result`() = runTest {
        val page = CharacterPage(TestCharacters.characters(1..3), nextPage = 2)
        repository.pageResult = { _, _ -> AppResult.Success(page) }

        assertEquals(AppResult.Success(page), getCharacters())
    }

    @Test
    fun `propagates failures`() = runTest {
        repository.pageResult = { _, _ -> AppResult.Failure(DataError.NO_INTERNET) }

        assertEquals(AppResult.Failure(DataError.NO_INTERNET), getCharacters())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects pages before the first one`() = runTest {
        getCharacters(page = 0)
    }
}
