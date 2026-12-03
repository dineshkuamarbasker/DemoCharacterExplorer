package com.sample.characterexplorer.data.remote

import com.sample.characterexplorer.data.remote.dto.CharacterDto
import com.sample.characterexplorer.data.remote.dto.CharactersResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Retrofit definition of the Rick and Morty API (https://rickandmortyapi.com/documentation). */
internal interface CharacterApi {

    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int,
        @Query("name") name: String? = null,
        @Query("status") status: String? = null,
    ): CharactersResponseDto

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): CharacterDto
}
