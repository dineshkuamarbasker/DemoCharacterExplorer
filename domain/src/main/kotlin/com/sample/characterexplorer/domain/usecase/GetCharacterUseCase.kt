package com.sample.characterexplorer.domain.usecase

import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.domain.repository.CharacterRepository
import com.sample.characterexplorer.domain.result.AppResult
import javax.inject.Inject

/** Returns the details of a single character. */
class GetCharacterUseCase @Inject constructor(
    private val characterRepository: CharacterRepository,
) {
    suspend operator fun invoke(characterId: Int): AppResult<Character> =
        characterRepository.getCharacter(characterId)
}
