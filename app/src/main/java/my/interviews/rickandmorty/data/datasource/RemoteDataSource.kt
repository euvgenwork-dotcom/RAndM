package my.interviews.rickandmorty.data.datasource

import my.interviews.rickandmorty.data.remote.api.RickAndMortyApi
import my.interviews.rickandmorty.data.remote.model.ApiResponse
import my.interviews.rickandmorty.data.remote.model.CharacterDto
import my.interviews.rickandmorty.data.remote.model.EpisodeDto
import javax.inject.Inject

class RemoteDataSource @Inject constructor(
    private val api: RickAndMortyApi
) {
    suspend fun fetchEpisodesFull(page: Int): ApiResponse<List<EpisodeDto>> = api.getEpisodes(page)
    suspend fun fetchEpisode(id: Int): EpisodeDto = api.getEpisode(id)
    suspend fun fetchCharacter(id: Int): CharacterDto = api.getCharacter(id)
    suspend fun fetchCharactersByIds(ids: String): List<CharacterDto> = api.getCharactersByIds(ids)
    suspend fun fetchCharacters(page: Int, query: String?): ApiResponse<List<CharacterDto>> =
        api.getCharacters(page, query)
    suspend fun fetchAllCharacters(page: Int): ApiResponse<List<CharacterDto>> =
        api.getAllCharacters(page)
}