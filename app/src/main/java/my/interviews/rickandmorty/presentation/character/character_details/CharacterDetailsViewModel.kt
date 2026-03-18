package my.interviews.rickandmorty.presentation.character.character_details

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import my.interviews.rickandmorty.R
import my.interviews.rickandmorty.data.repository.CharacterRepository
import my.interviews.rickandmorty.domain.ResourceProvider
import my.interviews.rickandmorty.domain.model.Character
import javax.inject.Inject

class CharacterDetailsViewModel @Inject constructor(
    private val repository: CharacterRepository,
    private val resourceProvider: ResourceProvider,
) : ViewModel() {

    private val _character = MutableLiveData<Character?>()
    val character: LiveData<Character?> = _character

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var isFirstLoad = true

    fun loadCharacter(characterId: Int) {
        viewModelScope.launch {
            val localCharacter = repository.getCharacterLocal(characterId)

            if (localCharacter != null) {
                _character.value = localCharacter
            }

            if (isFirstLoad) {
                isFirstLoad = false
                try {
                    val fresh = repository.refreshCharacter(characterId)
                    _character.value = fresh
                } catch (_: Exception) {}
            }
        }
    }

    fun refreshCharacter(characterId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val freshCharacter = repository.refreshCharacter(characterId)
                _character.value = freshCharacter
            } catch (e: Exception) {
                _error.value = "${resourceProvider.getString(R.string.refresh_error)}: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}