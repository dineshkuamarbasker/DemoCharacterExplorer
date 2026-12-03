package com.sample.characterexplorer.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_characters")
internal data class FavoriteCharacterEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val origin: String,
    @ColumnInfo(name = "last_known_location") val lastKnownLocation: String,
    @ColumnInfo(name = "image_url") val imageUrl: String,
    @ColumnInfo(name = "episode_count") val episodeCount: Int,
)
