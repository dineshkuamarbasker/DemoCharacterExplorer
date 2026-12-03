package com.sample.characterexplorer.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteCharacterEntity::class],
    version = 1,
    exportSchema = true,
)
internal abstract class CharacterExplorerDatabase : RoomDatabase() {

    abstract fun favoriteCharacterDao(): FavoriteCharacterDao

    companion object {
        const val NAME = "character_explorer.db"
    }
}
