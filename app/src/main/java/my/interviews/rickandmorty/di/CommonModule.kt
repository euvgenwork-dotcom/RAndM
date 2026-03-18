package my.interviews.rickandmorty.di

import android.app.Application
import dagger.Module
import dagger.Provides
import my.interviews.rickandmorty.domain.ResourceProvider
import my.interviews.rickandmorty.domain.ResourceProviderImpl
import javax.inject.Singleton

@Module
class CommonModule {
    @Provides
    @Singleton
    fun provideResourceProvider(
        application: Application
    ): ResourceProvider = ResourceProviderImpl(
        application.applicationContext
    )
}