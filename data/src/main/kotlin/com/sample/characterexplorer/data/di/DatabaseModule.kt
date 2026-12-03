package com.sample.characterexplorer.data.di

import android.content.Context
import androidx.room.Room
import com.sample.characterexplorer.data.local.CharacterExplorerDatabase
import com.sample.characterexplorer.data.local.FavoriteCharacterDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CharacterExplorerDatabase =
        Room.databaseBuilder(context, CharacterExplorerDatabase::class.java, CharacterExplorerDatabase.NAME)
            .build()

    @Provides
    fun provideFavoriteCharacterDao(database: CharacterExplorerDatabase): FavoriteCharacterDao =
        database.favoriteCharacterDao()
}
