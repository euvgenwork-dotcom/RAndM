package my.interviews.rickandmorty.di

import android.app.Application
import dagger.Module
import dagger.Provides
import my.interviews.rickandmorty.data.datasource.LocalDataSource
import my.interviews.rickandmorty.data.local.AppDatabase
import my.interviews.rickandmorty.data.local.dao.CharacterDao
import my.interviews.rickandmorty.data.local.dao.CharacterRemoteKeysDao
import my.interviews.rickandmorty.data.local.dao.EpisodeCharacterDao
import my.interviews.rickandmorty.data.local.dao.EpisodeDao
import my.interviews.rickandmorty.data.local.dao.EpisodeRemoteKeysDao
import javax.inject.Singleton

@Module
class DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(application: Application): AppDatabase {
        return AppDatabase.getInstance(application.applicationContext)
    }

    @Provides
    fun provideEpisodeDao(appDatabase: AppDatabase): EpisodeDao {
        return appDatabase.episodeDao()
    }

    @Provides
    fun provideCharacterDao(appDatabase: AppDatabase): CharacterDao {
        return appDatabase.characterDao()
    }

    @Provides
    fun provideEpisodeCharacterDao(appDatabase: AppDatabase): EpisodeCharacterDao {
        return appDatabase.episodeCharacterDao()
    }

    @Provides
    fun provideEpisodeRemoteKeysDao(appDatabase: AppDatabase): EpisodeRemoteKeysDao =
        appDatabase.episodeRemoteKeysDao()

    @Provides
    fun provideCharacterRemoteKeysDao(appDatabase: AppDatabase): CharacterRemoteKeysDao =
        appDatabase.characterRemoteKeysDao()

    @Provides
    @Singleton
    fun provideLocalDataSource(
        db: AppDatabase,
    ): LocalDataSource = LocalDataSource(
        db,
    )
}