package my.interviews.rickandmorty.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import my.interviews.rickandmorty.data.local.entity.EpisodeCharacterCrossRef

@Dao
interface EpisodeCharacterDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelations(relations: List<EpisodeCharacterCrossRef>)

    @Query("SELECT characterId FROM episode_character_cross WHERE episodeId = :episodeId")
    suspend fun getCharacterIdsForEpisode(episodeId: Int): List<Int>
}