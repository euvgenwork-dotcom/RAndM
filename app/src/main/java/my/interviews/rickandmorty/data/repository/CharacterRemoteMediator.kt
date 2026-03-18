package my.interviews.rickandmorty.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.Query
import my.interviews.rickandmorty.data.datasource.LocalDataSource
import my.interviews.rickandmorty.data.datasource.RemoteDataSource
import my.interviews.rickandmorty.data.local.entity.CharacterEntity
import my.interviews.rickandmorty.data.local.entity.CharacterRemoteKeys
import my.interviews.rickandmorty.data.local.entity.EpisodeEntity
import my.interviews.rickandmorty.data.local.entity.EpisodeRemoteKeys
import my.interviews.rickandmorty.data.mapper.toDomain
import my.interviews.rickandmorty.data.mapper.toEntity
import okio.IOException
import retrofit2.HttpException

@OptIn(ExperimentalPagingApi::class)
class CharacterRemoteMediator(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource,
    private val query: String
) : RemoteMediator<Int, CharacterEntity>() {


    override suspend fun initialize(): InitializeAction {
        return InitializeAction.LAUNCH_INITIAL_REFRESH
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, CharacterEntity>
    ): MediatorResult {

        val page = when (loadType) {

            LoadType.REFRESH -> 1

            LoadType.PREPEND -> {
                val firstItem = state.firstItemOrNull()
                    ?: return MediatorResult.Success(true)

                val remoteKeys = local.getCharacterRemoteKeys(firstItem.id)
                remoteKeys?.prevKey ?: return MediatorResult.Success(true)
            }

            LoadType.APPEND -> {
                val lastItem = state.lastItemOrNull()
                    ?: return MediatorResult.Success(true)

                val remoteKeys = local.getCharacterRemoteKeys(lastItem.id)
                remoteKeys?.nextKey ?: return MediatorResult.Success(true)
            }
        }

        try {
            val response = remote.fetchCharacters(page
                , query
            )
            val endOfPagination = response.info.next == null

            local.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    local.clearCharacters()
                    local.clearCharacterRemoteKeys()
                }
                val entities = response.results.map { it.toDomain().toEntity() }
                val keys = entities.map {
                    CharacterRemoteKeys(
                        characterId = it.id,
                        prevKey = if (page == 1) null else page - 1,
                        nextKey = if (endOfPagination) null else page + 1
                    )
                }
                local.insertCharacters(entities)
                local.insertCharacterRemoteKeys(keys)
            }

            return MediatorResult.Success(endOfPagination)

        } catch (e: Exception) {
            return MediatorResult.Error(e)
        }
    }
}