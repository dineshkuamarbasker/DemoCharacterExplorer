package com.sample.characterexplorer.feature.characters

import androidx.lifecycle.SavedStateHandle
import com.sample.characterexplorer.R
import com.sample.characterexplorer.domain.model.CharacterFilter
import com.sample.characterexplorer.domain.model.CharacterPage
import com.sample.characterexplorer.domain.model.CharacterStatus
import com.sample.characterexplorer.domain.result.AppResult
import com.sample.characterexplorer.domain.result.DataError
import com.sample.characterexplorer.domain.testing.FakeCharacterRepository
import com.sample.characterexplorer.domain.testing.TestCharacters
import com.sample.characterexplorer.domain.usecase.GetCharactersUseCase
import com.sample.characterexplorer.testing.MainDispatcherRule
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CharactersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeCharacterRepository().apply {
        // Two pages of 20 characters.
        pageResult = { page, _ ->
            val ids = (page - 1) * 20 + 1..page * 20
            AppResult.Success(CharacterPage(TestCharacters.characters(ids), nextPage = if (page < 2) page + 1 else null))
        }
    }

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) =
        CharactersViewModel(GetCharactersUseCase(repository), savedStateHandle)

    @Test
    fun `loads the first page when created`() = runTest {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.characters.isEmpty())

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(20, state.characters.size)
        assertEquals(listOf(1 to CharacterFilter()), repository.pageRequests)
    }

    @Test
    fun `load more appends the next page and stops at the end`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onLoadMore()
        advanceUntilIdle()
        viewModel.onLoadMore() // No page 3: must not hit the repository.
        advanceUntilIdle()

        assertEquals((1..40).toList(), viewModel.uiState.value.characters.map { it.id })
        assertEquals(listOf(1, 2), repository.pageRequests.map { it.first })
    }

    @Test
    fun `search is debounced and trimmed`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onSearchQueryChange("ri")
        advanceTimeBy(100)
        viewModel.onSearchQueryChange("rick ")
        advanceTimeBy(CharactersViewModel.SEARCH_DEBOUNCE_MILLIS + 1)
        advanceUntilIdle()

        assertEquals("rick ", viewModel.searchQuery)
        assertEquals(
            listOf(CharacterFilter(), CharacterFilter(name = "rick")),
            repository.pageRequests.map { it.second },
        )
    }

    @Test
    fun `selecting a status filter reloads from the first page`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onStatusFilterSelected(StatusFilter.DEAD)
        advanceUntilIdle()

        assertEquals(StatusFilter.DEAD, viewModel.uiState.value.statusFilter)
        assertEquals(1 to CharacterFilter(status = CharacterStatus.DEAD), repository.pageRequests.last())
    }

    @Test
    fun `restores the search and filter from the saved state`() = runTest {
        val savedState = SavedStateHandle(mapOf("search_query" to "morty", "status_filter" to StatusFilter.ALIVE))

        val viewModel = createViewModel(savedState)
        advanceUntilIdle()

        assertEquals("morty", viewModel.searchQuery)
        assertEquals(
            listOf(1 to CharacterFilter(name = "morty", status = CharacterStatus.ALIVE)),
            repository.pageRequests,
        )
    }

    @Test
    fun `a first page failure shows an error that can be retried`() = runTest {
        val successfulResult = repository.pageResult
        repository.pageResult = { _, _ -> AppResult.Failure(DataError.NO_INTERNET) }
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(R.string.error_no_internet, viewModel.uiState.value.errorMessage)

        repository.pageResult = successfulResult
        viewModel.onRetry()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(20, viewModel.uiState.value.characters.size)
    }

    @Test
    fun `a load more failure keeps the items and can be retried`() = runTest {
        val successfulResult = repository.pageResult
        val viewModel = createViewModel()
        advanceUntilIdle()

        repository.pageResult = { _, _ -> AppResult.Failure(DataError.SERVER) }
        viewModel.onLoadMore()
        advanceUntilIdle()

        assertEquals(20, viewModel.uiState.value.characters.size)
        assertEquals(R.string.error_server, viewModel.uiState.value.loadMoreErrorMessage)

        repository.pageResult = successfulResult
        viewModel.onRetry()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.loadMoreErrorMessage)
        assertEquals(40, viewModel.uiState.value.characters.size)
    }

    @Test
    fun `a failed refresh keeps the content and shows a transient message`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        repository.pageResult = { _, _ -> AppResult.Failure(DataError.TIMEOUT) }
        viewModel.onRefresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isRefreshing)
        assertEquals(20, state.characters.size)
        assertEquals(R.string.error_timeout, state.userMessage)

        viewModel.onUserMessageShown()
        assertNull(viewModel.uiState.value.userMessage)
    }

    @Test
    fun `an empty result is reported as empty`() = runTest {
        repository.pageResult = { _, _ -> AppResult.Success(CharacterPage.Empty) }
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isEmpty)
    }
}
