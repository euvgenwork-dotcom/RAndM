package my.interviews.rickandmorty.di

import androidx.lifecycle.ViewModel
import dagger.Binds
import dagger.MapKey
import dagger.Module
import dagger.multibindings.IntoMap
import my.interviews.rickandmorty.presentation.character.character_details.CharacterDetailsViewModel
import my.interviews.rickandmorty.presentation.character.characters_list.CharactersListViewModel
import my.interviews.rickandmorty.presentation.episode.episodes_details.EpisodeDetailsViewModel
import my.interviews.rickandmorty.presentation.episode.episodes_list.EpisodesListViewModel
import kotlin.reflect.KClass

@MustBeDocumented
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@MapKey
annotation class ViewModelKey(val value: KClass<out ViewModel>)

@Module
abstract class ViewModelModule {
    @Binds
    @IntoMap
    @ViewModelKey(EpisodesListViewModel::class)
    abstract fun bindEpisodesListViewModel(viewModel: EpisodesListViewModel): ViewModel

    @Binds
    @IntoMap
    @ViewModelKey(EpisodeDetailsViewModel::class)
    abstract fun bindEpisodeDetailsViewModel(viewModel: EpisodeDetailsViewModel): ViewModel

    @Binds
    @IntoMap
    @ViewModelKey(CharacterDetailsViewModel::class)
    abstract fun bindCharacterDetailsViewModel(viewModel: CharacterDetailsViewModel): ViewModel

    @Binds
    @IntoMap
    @ViewModelKey(CharactersListViewModel::class)
    abstract fun bindCharactersListViewModel(viewModel: CharactersListViewModel): ViewModel
}