package my.interviews.rickandmorty.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import my.interviews.rickandmorty.data.local.entity.CharacterRemoteKeys

@Dao
interface CharacterRemoteKeysDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(keys: List<CharacterRemoteKeys>)

    @Query("SELECT * FROM character_remote_keys WHERE characterId = :id")
    suspend fun remoteKeysCharacterId(id: Int): CharacterRemoteKeys?

    @Query("DELETE FROM character_remote_keys")
    suspend fun clearRemoteKeys()
}

