package my.interviews.rickandmorty.presentation.character.characters_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import my.interviews.rickandmorty.R
import my.interviews.rickandmorty.data.repository.CharacterRepository
import my.interviews.rickandmorty.domain.ResourceProvider
import my.interviews.rickandmorty.domain.model.Character
import javax.inject.Inject

class CharactersListViewModel @Inject constructor(
    private val repository: CharacterRepository,
    private val resourceProvider: ResourceProvider,
) : ViewModel() {

    val characters: StateFlow<List<Character>> = repository.charactersState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initialize(false)
        }
    }

    val visibleCharacters: StateFlow<List<Character>> =
        combine(
            repository.charactersState,
            _searchQuery
        ) { list, query ->
            if (query.isBlank()) {
                list
            } else {
                list.filter {
                    it.name.contains(query, ignoreCase = true)
                }
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    fun loadNextPage() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.loadNextPage()
            } catch (e: Exception) {
                _errorMessage.value = "${resourceProvider.getString(R.string.load_error)}: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.refresh()
            } catch (e: Exception) {
                _errorMessage.value = "${resourceProvider.getString(R.string.refresh_error)}: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}