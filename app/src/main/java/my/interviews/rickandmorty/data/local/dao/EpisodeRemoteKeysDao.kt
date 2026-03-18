package my.interviews.rickandmorty.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import my.interviews.rickandmorty.data.local.entity.EpisodeRemoteKeys

@Dao
interface EpisodeRemoteKeysDao {

    @Query("SELECT * FROM episode_remote_keys WHERE episodeId = :id")
    suspend fun remoteKeysEpisodeId(id: Int): EpisodeRemoteKeys?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(keys: List<EpisodeRemoteKeys>)

    @Query("DELETE FROM episode_remote_keys")
    suspend fun clearRemoteKeys()
}