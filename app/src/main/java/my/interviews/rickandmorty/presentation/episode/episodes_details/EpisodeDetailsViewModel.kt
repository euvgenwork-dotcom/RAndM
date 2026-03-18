package my.interviews.rickandmorty.presentation.episode.episodes_details

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import my.interviews.rickandmorty.R
import my.interviews.rickandmorty.data.repository.EpisodeRepository
import my.interviews.rickandmorty.domain.ResourceProvider
import my.interviews.rickandmorty.domain.model.Character
import my.interviews.rickandmorty.domain.model.Episode
import javax.inject.Inject

class EpisodeDetailsViewModel @Inject constructor(
    private val repository: EpisodeRepository,
    private val resourceProvider: ResourceProvider,
) : ViewModel() {

    private val _episode = MutableLiveData<Episode?>()
    val episode: LiveData<Episode?> = _episode

    private val _characters = MutableLiveData<List<Character>>()
    val characters: LiveData<List<Character>> = _characters

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var isFirstLoad = true

    fun loadEpisode(episodeId: Int) {
        viewModelScope.launch {
            val localData = repository.getEpisodeWithCharactersLocal(episodeId)
            if (localData != null) {
                _episode.value = localData.first
                _characters.value = localData.second
            }
            if (isFirstLoad) {
                isFirstLoad = false
                try {
                    val (episode, characters) = repository.refreshEpisodeWithCharacters(episodeId)
                    _episode.value = episode
                    _characters.value = characters

                } catch (_: Exception) {
                    if (localData == null) {
                        _error.value =
                            resourceProvider.getString(R.string.load_error)
                    }
                }
            }
        }
    }

    fun refreshEpisode(episodeId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val (episode, characters) = repository.refreshEpisodeWithCharacters(episodeId)
                _episode.value = episode
                _characters.value = characters
            } catch (e: Exception) {
                _error.value = "${resourceProvider.getString(R.string.load_error)}: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}