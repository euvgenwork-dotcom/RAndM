package my.interviews.rickandmorty.di

import android.app.Application
import dagger.BindsInstance
import dagger.Component
import my.interviews.rickandmorty.data.remote.api.RickAndMortyApi
import my.interviews.rickandmorty.presentation.MainActivity
import my.interviews.rickandmorty.presentation.character.character_details.CharacterDetailsFragment
import my.interviews.rickandmorty.presentation.character.characters_list.CharactersListFragment
import my.interviews.rickandmorty.presentation.episode.episodes_details.EpisodeDetailsFragment
import my.interviews.rickandmorty.presentation.episode.episodes_list.EpisodesListFragment
import javax.inject.Singleton

@Singleton
@Component(
    modules = [
        NetworkModule::class,
        NavigationModule::class,
        ViewModelModule::class,
        DatabaseModule::class,
        RepositoryModule::class,
        CommonModule::class
    ]
)
interface AppComponent {
    fun getRickAndMortyApi(): RickAndMortyApi
    fun inject(activity: MainActivity)
    fun inject(fragment: EpisodesListFragment)
    fun inject(fragment: EpisodeDetailsFragment)
    fun inject(fragment: CharacterDetailsFragment)
    fun inject(fragment: CharactersListFragment)

    @Component.Builder
    interface Builder {
        @BindsInstance
        fun application(application: Application): Builder
        fun build(): AppComponent
    }
}