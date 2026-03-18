package my.interviews.rickandmorty.data.remote.api


import my.interviews.rickandmorty.data.remote.model.ApiResponse
import my.interviews.rickandmorty.data.remote.model.CharacterDto
import my.interviews.rickandmorty.data.remote.model.EpisodeDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickAndMortyApi {

    @GET("episode")
    suspend fun getEpisodes(
        @Query("page") page: Int
    ): ApiResponse<List<EpisodeDto>>

    @GET("episode/{id}")
    suspend fun getEpisode(
        @Path("id") id: Int
    ): EpisodeDto

    @GET("character/{id}")
    suspend fun getCharacter(
        @Path("id") id: Int
    ): CharacterDto

    @GET("character/{ids}")
    suspend fun getCharactersByIds(
        @Path("ids") ids: String
    ): List<CharacterDto>

    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int,
        @Query("name") name: String? = null
    ): ApiResponse<List<CharacterDto>>

    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int,
    ): ApiResponse<List<CharacterDto>>

    @GET("character")
    suspend fun getAllCharacters(
        @Query("page") page: Int,
    ): ApiResponse<List<CharacterDto>>
}