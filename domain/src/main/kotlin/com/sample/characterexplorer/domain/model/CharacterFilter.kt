package com.sample.characterexplorer.domain.model

/**
 * Criteria used to narrow down the list of characters.
 *
 * @property name a (partial) character name, blank means "any name".
 * @property status the life status to match, `null` means "any status".
 */
data class CharacterFilter(
    val name: String = "",
    val status: CharacterStatus? = null,
)
