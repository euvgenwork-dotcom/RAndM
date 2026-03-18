package my.interviews.rickandmorty.data.repository

import EpisodeRemoteMediator
import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import my.interviews.rickandmorty.data.datasource.LocalDataSource
import my.interviews.rickandmorty.data.datasource.RemoteDataSource
import my.interviews.rickandmorty.data.local.entity.EpisodeCharacterCrossRef
import my.interviews.rickandmorty.data.mapper.toDomain
import my.interviews.rickandmorty.data.mapper.toEntity
import my.interviews.rickandmorty.domain.model.Character
import my.interviews.rickandmorty.domain.model.Episode

class EpisodeRepository(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource
) {
    suspend fun clearEpisodes() = local.clearEpisodes()

    @OptIn(ExperimentalPagingApi::class)
    fun getPagingEpisodes(): Flow<PagingData<Episode>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 20,
                enablePlaceholders = false,
                prefetchDistance = 20,
            ),
            remoteMediator = EpisodeRemoteMediator(
                local,
                remote
            ),
            pagingSourceFactory = {
                local.getEpisodePagingSource()
            }
        ).flow.map { pagingData ->
            pagingData.map { entity ->
                entity.toDomain()
            }
        }
    }

    suspend fun getEpisodeWithCharactersLocal(episodeId: Int): Pair<Episode, List<Character>>? {
        val episodeEntity = local.getEpisode(episodeId) ?: return null
        val characterIds = local.getCharacterIdsForEpisode(episodeId)
        val characters = if (characterIds.isNotEmpty()) {
            local.getCharactersByIds(characterIds).map { it.toDomain() }
        } else emptyList()
        return Pair(episodeEntity.toDomain(), characters)
    }

    suspend fun refreshEpisodeWithCharacters(episodeId: Int): Pair<Episode, List<Character>> {
        val episodeDto = remote.fetchEpisode(episodeId)
        val episode = episodeDto.toDomain()

        val characterIds = episodeDto.characters.map { url -> url.substringAfterLast("/").toInt() }
        val characters = if (characterIds.isNotEmpty()) {
            val idsString = characterIds.joinToString(",")
            val characterDtos = remote.fetchCharactersByIds(idsString)
            characterDtos.map { it.toDomain() }
        } else emptyList()

        local.withTransaction {
            local.insertEpisodes(listOf(episodeDto.toEntity()))
            if (characterIds.isNotEmpty()) {
                val characterEntities =
                    characters.map { it.toEntity() }
                local.insertCharacters(characterEntities)
                val relations = characterIds.map { characterId ->
                    EpisodeCharacterCrossRef(episodeId, characterId)
                }
                local.insertEpisodeCharacterRelations(relations)
            }
        }
        return Pair(episode, characters)
    }
}