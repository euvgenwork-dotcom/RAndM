
package my.interviews.rickandmorty.data.datasource

import androidx.paging.PagingSource

import androidx.room.withTransaction
import my.interviews.rickandmorty.data.local.AppDatabase
import my.interviews.rickandmorty.data.local.entity.CharacterEntity
import my.interviews.rickandmorty.data.local.entity.CharacterRemoteKeys
import my.interviews.rickandmorty.data.local.entity.EpisodeCharacterCrossRef
import my.interviews.rickandmorty.data.local.entity.EpisodeEntity
import my.interviews.rickandmorty.data.local.entity.EpisodeRemoteKeys
import javax.inject.Inject

class LocalDataSource @Inject constructor(
    private val db: AppDatabase,
) {
    // Episode
    suspend fun clearEpisodes() = db.episodeDao().clearEpisodes()
    fun getEpisodePagingSource(): PagingSource<Int, EpisodeEntity> = db.episodeDao().getEpisodesPagingSource()
    suspend fun insertRemoteKeys(keys: List<EpisodeRemoteKeys>) = db.episodeRemoteKeysDao().insertAll(keys)
    suspend fun clearRemoteKeys() = db.episodeRemoteKeysDao().clearRemoteKeys()
    suspend fun getRemoteKeys(id: Int) = db.episodeRemoteKeysDao().remoteKeysEpisodeId(id)
    suspend fun getEpisode(id: Int): EpisodeEntity? = db.episodeDao().getEpisode(id)
    suspend fun insertEpisodes(episodes: List<EpisodeEntity>) =
        db.episodeDao().insertEpisodes(episodes)
    suspend fun withTransaction(block: suspend () -> Unit) =
        db.withTransaction { block() }

    // Characters
    suspend fun getCharacter(id: Int): CharacterEntity? = db.characterDao().getCharacter(id)
    suspend fun getCharacters(limit: Int, offset: Int): List<CharacterEntity> =
        db.characterDao().getCharacters(limit, offset)
    suspend fun getCharactersByIds(ids: List<Int>): List<CharacterEntity> =
        db.characterDao().getCharactersByIds(ids)
    suspend fun insertCharacters(characters: List<CharacterEntity>) =
        db.characterDao().insertCharacters(characters)
    suspend fun clearCharacters() = db.characterDao().clearAll()
    fun getCharacterPagingSource(query: String) =
        db.characterDao().pagingSource(query)
    suspend fun insertCharacterRemoteKeys(keys: List<CharacterRemoteKeys>) =
        db.characterRemoteKeysDao().insertAll(keys)
    suspend fun getCharacterRemoteKeys(id: Int) =
        db.characterRemoteKeysDao().remoteKeysCharacterId(id)
    suspend fun clearCharacterRemoteKeys() =
        db.characterRemoteKeysDao().clearRemoteKeys()

    // Relations
    suspend fun insertEpisodeCharacterRelations(relations: List<EpisodeCharacterCrossRef>) =
        db.episodeCharacterDao().insertRelations(relations)
    suspend fun getCharacterIdsForEpisode(episodeId: Int): List<Int> =
        db.episodeCharacterDao().getCharacterIdsForEpisode(episodeId)
}