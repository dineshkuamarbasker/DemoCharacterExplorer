package com.sample.characterexplorer.data.remote

import com.sample.characterexplorer.data.remote.dto.CharacterDto
import com.sample.characterexplorer.data.remote.dto.CharactersResponseDto
import com.sample.characterexplorer.data.remote.dto.LocationReferenceDto
import com.sample.characterexplorer.data.remote.dto.PageInfoDto

internal fun characterDto(id: Int = 1, status: String = "Alive") = CharacterDto(
    id = id,
    name = "Character $id",
    status = status,
    species = "Human",
    type = "",
    gender = "Male",
    origin = LocationReferenceDto(name = "Earth (C-137)"),
    location = LocationReferenceDto(name = "Citadel of Ricks"),
    imageUrl = "https://rickandmortyapi.com/api/character/avatar/$id.jpeg",
    episodeUrls = listOf("https://rickandmortyapi.com/api/episode/1", "https://rickandmortyapi.com/api/episode/2"),
)

internal fun charactersResponseDto(ids: IntRange, next: String?) = CharactersResponseDto(
    info = PageInfoDto(count = ids.count(), pages = 1, next = next),
    results = ids.map { characterDto(id = it) },
)
