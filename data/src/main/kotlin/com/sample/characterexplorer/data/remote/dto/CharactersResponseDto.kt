package com.sample.characterexplorer.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class CharactersResponseDto(
    val info: PageInfoDto,
    val results: List<CharacterDto>,
)

@Serializable
internal data class PageInfoDto(
    val count: Int,
    val pages: Int,
    val next: String? = null,
    val prev: String? = null,
)
