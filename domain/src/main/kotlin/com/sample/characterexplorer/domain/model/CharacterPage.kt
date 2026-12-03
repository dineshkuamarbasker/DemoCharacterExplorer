package com.sample.characterexplorer.domain.model

/**
 * One page of characters.
 *
 * @property nextPage the page to request next, or `null` when the end of the list was reached.
 */
data class CharacterPage(
    val characters: List<Character>,
    val nextPage: Int?,
) {
    val hasNextPage: Boolean get() = nextPage != null

    companion object {
        const val FIRST_PAGE = 1

        val Empty = CharacterPage(characters = emptyList(), nextPage = null)
    }
}
