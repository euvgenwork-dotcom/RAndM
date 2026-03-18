package my.interviews.rickandmorty.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import my.interviews.rickandmorty.data.datasource.LocalDataSource
import my.interviews.rickandmorty.data.datasource.RemoteDataSource
import my.interviews.rickandmorty.data.mapper.toDomain
import my.interviews.rickandmorty.data.mapper.toEntity
import my.interviews.rickandmorty.domain.model.Character

class CharacterRepository(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource
) {
    private val _charactersState = MutableStateFlow<List<Character>>(emptyList())
    val charactersState: StateFlow<List<Character>> = _charactersState.asStateFlow()

    private var currentOffset = 0
    private val pageSize = 20

    private var canLoadMoreNetwork = true
    private var isNetworkLoading = false
    private var isLoadingDb = false
    private var isFirstLoad = true

//    suspend fun initialize(ifEraseCharacters: Boolean = false) {
//        if (ifEraseCharacters) {
//            local.clearCharacters()
//        }
//        currentOffset = 0
//        canLoadMoreNetwork = true
//        _charactersState.value = emptyList()
//        loadNextPageFromDb()
//    }

    suspend fun initialize(ifEraseCharacters: Boolean = false) {
        if (ifEraseCharacters) {
            local.clearCharacters()
        }
        currentOffset = 0
        canLoadMoreNetwork = true
        _charactersState.value = emptyList()

        loadNextPageFromDb()
        if (isFirstLoad) {
            isFirstLoad = false
            refresh()
        }
    }

    suspend fun loadNextPage() {
        if (isLoadingDb || isNetworkLoading) return
        loadNextPageFromDb()
    }

    private suspend fun loadNextPageFromDb() {
        isLoadingDb = true
        try {
            val dbPage = local
                .getCharacters(pageSize, currentOffset)
                .map { it.toDomain() }
            if (dbPage.isNotEmpty()) {
                addCharactersToList(dbPage)
                if (dbPage.size < pageSize && canLoadMoreNetwork) {
                    loadNextPageFromNetwork()
                }
            } else {
                if (canLoadMoreNetwork) {
                    loadNextPageFromNetwork()
                }
            }
        } finally {
            isLoadingDb = false
        }
    }

    private suspend fun loadNextPageFromNetwork() {
        if (isNetworkLoading || !canLoadMoreNetwork) return

        isNetworkLoading = true
        try {
            val page = (currentOffset / pageSize) + 1
            val response = remote.fetchAllCharacters(page)
            val newCharacters = response.results.map { it.toDomain() }
            local.insertCharacters(newCharacters.map { it.toEntity() })
            canLoadMoreNetwork = response.info.next != null
            addCharactersToList(newCharacters)
        } finally {
            isNetworkLoading = false
        }
    }

    private fun addCharactersToList(newCharacters: List<Character>) {
        val currentList = _charactersState.value.toMutableList()
        val existingIds = currentList.map { it.id }.toSet()
        val uniqueNew = newCharacters.filter { it.id !in existingIds }
        if (uniqueNew.isNotEmpty()) {
            val updated = (currentList + uniqueNew).sortedBy { it.id }
            _charactersState.value = updated
            currentOffset = updated.size
        }
    }

    suspend fun refresh() {
        if (isNetworkLoading) return
        isNetworkLoading = true
        try {
            val response = remote.fetchAllCharacters(1)
            val newCharacters = response.results.map { it.toDomain() }
            local.clearCharacters()
            local.insertCharacters(newCharacters.map { it.toEntity() })
            currentOffset = 0
            canLoadMoreNetwork = response.info.next != null
            loadNextPageFromDb()
        } finally {
            isNetworkLoading = false
        }
    }

    suspend fun getCharacterLocal(characterId: Int): Character? {
        val entity = local.getCharacter(characterId) ?: return null
        return entity.toDomain()
    }

    suspend fun refreshCharacter(characterId: Int): Character {
        val dto = remote.fetchCharacter(characterId)
        val character = dto.toDomain()
        local.insertCharacters(listOf(character.toEntity()))
        return character
    }

    // Получение списка героев с Paging
    @OptIn(ExperimentalPagingApi::class)
    fun getCharactersPaging(
        query: String
    ): Flow<PagingData<Character>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 20,
                enablePlaceholders = false
            ),
            remoteMediator = CharacterRemoteMediator(
                query = query,
                local = local,
                remote = remote
            ),
            pagingSourceFactory = {
                local.getCharacterPagingSource(
                    query
                )
            }
        ).flow.map { paging ->
            paging.map { entity ->
                entity.toDomain()
            }
        }
    }
}