package my.interviews.rickandmorty.di

import dagger.Module
import dagger.Provides
import my.interviews.rickandmorty.data.datasource.LocalDataSource
import my.interviews.rickandmorty.data.datasource.RemoteDataSource
import my.interviews.rickandmorty.data.repository.CharacterRepository
import my.interviews.rickandmorty.data.repository.EpisodeRepository
import javax.inject.Singleton

@Module
class RepositoryModule {

    @Provides
    @Singleton
    fun provideEpisodeRepository(
        local: LocalDataSource,
        remote: RemoteDataSource
    ): EpisodeRepository = EpisodeRepository(
        local,
        remote
    )

    @Provides
    @Singleton
    fun provideCharacterRepository(
        local: LocalDataSource,
        remote: RemoteDataSource
    ): CharacterRepository = CharacterRepository(
        local,
        remote
    )
}