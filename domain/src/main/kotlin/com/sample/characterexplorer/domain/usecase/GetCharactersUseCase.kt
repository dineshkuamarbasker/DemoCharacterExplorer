package com.sample.characterexplorer.domain.usecase

import com.sample.characterexplorer.domain.model.CharacterFilter
import com.sample.characterexplorer.domain.model.CharacterPage
import com.sample.characterexplorer.domain.repository.CharacterRepository
import com.sample.characterexplorer.domain.result.AppResult
import javax.inject.Inject

/** Returns one page of characters matching [CharacterFilter]. */
class GetCharactersUseCase @Inject constructor(
    private val characterRepository: CharacterRepository,
) {
    suspend operator fun invoke(
        page: Int = CharacterPage.FIRST_PAGE,
        filter: CharacterFilter = CharacterFilter(),
    ): AppResult<CharacterPage> {
        require(page >= CharacterPage.FIRST_PAGE) { "page must be >= ${CharacterPage.FIRST_PAGE}, was $page" }
        val normalizedFilter = filter.copy(name = filter.name.trim())
        return characterRepository.getCharacters(page, normalizedFilter)
    }
}
