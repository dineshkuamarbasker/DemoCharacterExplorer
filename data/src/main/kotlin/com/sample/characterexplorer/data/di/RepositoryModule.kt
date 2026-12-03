package com.sample.characterexplorer.data.di

import com.sample.characterexplorer.data.repository.CharacterRepositoryImpl
import com.sample.characterexplorer.data.repository.FavoritesRepositoryImpl
import com.sample.characterexplorer.domain.repository.CharacterRepository
import com.sample.characterexplorer.domain.repository.FavoritesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Binds the domain interfaces to their data-layer implementations. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class RepositoryModule {

    @Binds
    abstract fun bindCharacterRepository(impl: CharacterRepositoryImpl): CharacterRepository

    @Binds
    abstract fun bindFavoritesRepository(impl: FavoritesRepositoryImpl): FavoritesRepository
}
