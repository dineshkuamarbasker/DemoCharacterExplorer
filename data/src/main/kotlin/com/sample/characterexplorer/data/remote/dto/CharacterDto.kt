package com.sample.characterexplorer.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CharacterDto(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String = "",
    val gender: String,
    val origin: LocationReferenceDto,
    val location: LocationReferenceDto,
    @SerialName("image") val imageUrl: String,
    @SerialName("episode") val episodeUrls: List<String> = emptyList(),
)

@Serializable
internal data class LocationReferenceDto(
    val name: String,
    val url: String = "",
)
