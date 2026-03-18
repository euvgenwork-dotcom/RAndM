package my.interviews.rickandmorty.presentation.episode.episodes_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import my.interviews.rickandmorty.data.repository.EpisodeRepository
import my.interviews.rickandmorty.domain.model.Episode
import javax.inject.Inject

class EpisodesListViewModel @Inject constructor(
    private val repository: EpisodeRepository
) : ViewModel() {
    val pagingDataFlow: Flow<PagingData<Episode>> = repository.getPagingEpisodes()
        .cachedIn(viewModelScope)
}