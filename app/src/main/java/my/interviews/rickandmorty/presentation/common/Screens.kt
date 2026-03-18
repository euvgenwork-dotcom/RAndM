package my.interviews.rickandmorty.presentation.common

import com.github.terrakok.cicerone.androidx.FragmentScreen
import my.interviews.rickandmorty.presentation.character.character_details.CharacterDetailsFragment
import my.interviews.rickandmorty.presentation.character.characters_list.CharactersListFragment
import my.interviews.rickandmorty.presentation.episode.episodes_details.EpisodeDetailsFragment
import my.interviews.rickandmorty.presentation.episode.episodes_list.EpisodesListFragment

object Screens {
    fun episodesList() = FragmentScreen { EpisodesListFragment() }
    fun episodeDetails(episodeId: Int) = FragmentScreen("episode_details_$episodeId") {
        EpisodeDetailsFragment.newInstance(episodeId)
    }
    fun characterDetails(characterId: Int) = FragmentScreen("character_details_$characterId") {
        CharacterDetailsFragment.newInstance(characterId)
    }
    fun charactersList() = FragmentScreen { CharactersListFragment.newInstance() }
}