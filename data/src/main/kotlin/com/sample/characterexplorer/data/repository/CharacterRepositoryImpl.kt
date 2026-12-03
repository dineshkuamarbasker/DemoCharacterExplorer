package com.sample.characterexplorer.data.repository

import com.sample.characterexplorer.data.di.IoDispatcher
import com.sample.characterexplorer.data.mapper.toApiValue
import com.sample.characterexplorer.data.mapper.toDomain
import com.sample.characterexplorer.data.remote.CharacterApi
import com.sample.characterexplorer.data.remote.safeApiCall
import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.domain.model.CharacterFilter
import com.sample.characterexplorer.domain.model.CharacterPage
import com.sample.characterexplorer.domain.repository.CharacterRepository
import com.sample.characterexplorer.domain.result.AppResult
import com.sample.characterexplorer.domain.result.DataError
import com.sample.characterexplorer.domain.result.map
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class CharacterRepositoryImpl @Inject constructor(
    private val api: CharacterApi,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CharacterRepository {

    override suspend fun getCharacters(page: Int, filter: CharacterFilter): AppResult<CharacterPage> =
        withContext(ioDispatcher) {
            val result = safeApiCall {
                api.getCharacters(
                    page = page,
                    name = filter.name.ifBlank { null },
                    status = filter.status?.toApiValue(),
                )
            }
            when (result) {
                is AppResult.Success -> AppResult.Success(result.data.toDomain(currentPage = page))
                // The API answers 404 when nothing matches the filter: an empty result, not an error.
                is AppResult.Failure ->
                    if (result.error == DataError.NOT_FOUND) AppResult.Success(CharacterPage.Empty) else result
            }
        }

    override suspend fun getCharacter(id: Int): AppResult<Character> =
        withContext(ioDispatcher) {
            safeApiCall { api.getCharacter(id) }.map { it.toDomain() }
        }
}
