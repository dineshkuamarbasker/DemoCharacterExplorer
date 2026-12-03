package com.sample.characterexplorer.data.mapper

import com.sample.characterexplorer.data.local.FavoriteCharacterEntity
import com.sample.characterexplorer.data.remote.dto.CharacterDto
import com.sample.characterexplorer.data.remote.dto.CharactersResponseDto
import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.domain.model.CharacterPage
import com.sample.characterexplorer.domain.model.CharacterStatus
import com.sample.characterexplorer.domain.model.Gender

internal fun CharactersResponseDto.toDomain(currentPage: Int) = CharacterPage(
    characters = results.map { it.toDomain() },
    nextPage = if (info.next != null) currentPage + 1 else null,
)

internal fun CharacterDto.toDomain() = Character(
    id = id,
    name = name,
    status = characterStatusOf(status),
    species = species,
    type = type,
    gender = genderOf(gender),
    origin = origin.name,
    lastKnownLocation = location.name,
    imageUrl = imageUrl,
    episodeCount = episodeUrls.size,
)

internal fun FavoriteCharacterEntity.toDomain() = Character(
    id = id,
    name = name,
    status = characterStatusOf(status),
    species = species,
    type = type,
    gender = genderOf(gender),
    origin = origin,
    lastKnownLocation = lastKnownLocation,
    imageUrl = imageUrl,
    episodeCount = episodeCount,
)

internal fun Character.toEntity() = FavoriteCharacterEntity(
    id = id,
    name = name,
    status = status.name,
    species = species,
    type = type,
    gender = gender.name,
    origin = origin,
    lastKnownLocation = lastKnownLocation,
    imageUrl = imageUrl,
    episodeCount = episodeCount,
)

/** Value expected by the API's `status` query parameter. */
internal fun CharacterStatus.toApiValue(): String = name.lowercase()

private fun characterStatusOf(value: String): CharacterStatus =
    CharacterStatus.entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
        ?: CharacterStatus.UNKNOWN

private fun genderOf(value: String): Gender =
    Gender.entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: Gender.UNKNOWN
