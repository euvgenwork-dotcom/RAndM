
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import my.interviews.rickandmorty.data.datasource.LocalDataSource
import my.interviews.rickandmorty.data.datasource.RemoteDataSource
import my.interviews.rickandmorty.data.local.entity.EpisodeEntity
import my.interviews.rickandmorty.data.local.entity.EpisodeRemoteKeys
import my.interviews.rickandmorty.data.mapper.toEntity
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class EpisodeRemoteMediator(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource
) : RemoteMediator<Int, EpisodeEntity>() {

    override suspend fun initialize(): InitializeAction {
        return InitializeAction.LAUNCH_INITIAL_REFRESH
    }
    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, EpisodeEntity>
    ): MediatorResult {
        try {
            val page = when (loadType) {
                LoadType.REFRESH -> 1

                LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)

                LoadType.APPEND -> {
                    val lastItem = state.lastItemOrNull()
                        ?: return MediatorResult.Success(endOfPaginationReached = true)

                    val remoteKeys = local.getRemoteKeys(lastItem.id)
                        ?: return MediatorResult.Success(endOfPaginationReached = true)

                    remoteKeys.nextKey ?: return MediatorResult.Success(endOfPaginationReached = true)
                }
            }

            val response = remote.fetchEpisodesFull(page)
            val endOfPaginationReached = response.info.next == null
            val entities = response.results.map { it.toEntity() }

            local.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    local.clearRemoteKeys()
                    local.clearEpisodes()
                }

                val keys = entities.map { episode ->
                    EpisodeRemoteKeys(
                        episodeId = episode.id,
                        prevKey = if (page == 1) null else page - 1,
                        nextKey = if (endOfPaginationReached) null else page + 1
                    )
                }
                local.insertEpisodes(entities)
                local.insertRemoteKeys(keys)
            }

            return MediatorResult.Success(endOfPaginationReached)

        } catch (e: IOException) {
            return MediatorResult.Error(e)
        } catch (e: HttpException) {
            return MediatorResult.Error(e)
        }
    }
}