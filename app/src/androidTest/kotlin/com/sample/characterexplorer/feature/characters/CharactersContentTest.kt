package com.sample.characterexplorer.feature.characters

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sample.characterexplorer.R
import com.sample.characterexplorer.domain.testing.TestCharacters
import com.sample.characterexplorer.ui.theme.CharacterExplorerTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CharactersContentTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun string(id: Int) = composeRule.activity.getString(id)

    @Test
    fun shows_characters_and_reports_clicks() {
        val characters = TestCharacters.characters(1..3)
        var clickedId: Int? = null
        setContent(CharactersUiState(characters = characters), onCharacterClick = { clickedId = it })

        composeRule.onNodeWithText("Character 1").assertIsDisplayed().performClick()

        assertEquals(1, clickedId)
    }

    @Test
    fun shows_the_selected_status_filter() {
        setContent(CharactersUiState(statusFilter = StatusFilter.DEAD))

        composeRule.onNodeWithText(string(R.string.status_dead)).assertIsSelected()
    }

    @Test
    fun error_offers_a_retry() {
        var retried = false
        setContent(CharactersUiState(errorMessage = R.string.error_no_internet), onRetry = { retried = true })

        composeRule.onNodeWithText(string(R.string.error_no_internet)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.retry)).performClick()

        assertTrue(retried)
    }

    private fun setContent(
        uiState: CharactersUiState,
        onCharacterClick: (Int) -> Unit = {},
        onRetry: () -> Unit = {},
    ) {
        composeRule.setContent {
            CharacterExplorerTheme(dynamicColor = false) {
                CharactersContent(
                    uiState = uiState,
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onStatusFilterSelected = {},
                    onCharacterClick = { onCharacterClick(it.id) },
                    onLoadMore = {},
                    onRetry = onRetry,
                    onRefresh = {},
                    onUserMessageShown = {},
                )
            }
        }
    }
}
