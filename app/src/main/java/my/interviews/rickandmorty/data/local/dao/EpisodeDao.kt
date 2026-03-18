package my.interviews.rickandmorty.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import my.interviews.rickandmorty.data.local.entity.EpisodeEntity

@Dao
interface EpisodeDao {

    @Query("SELECT * FROM episodes ORDER BY id ASC LIMIT :limit")
    suspend fun getFirstPage(limit: Int): List<EpisodeEntity>

    @Query("SELECT id FROM episodes ORDER BY id")
    suspend fun getAllIds(): List<Int>

    @Query("SELECT COUNT(*) FROM episodes")
    suspend fun getCount(): Int

    @Query("SELECT * FROM episodes ORDER BY id")
    suspend fun getAllEpisodes(): List<EpisodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(episodes: List<EpisodeEntity>)

    @Query("SELECT * FROM episodes ORDER BY id ASC")
    fun getPagingSource(): PagingSource<Int, EpisodeEntity>

    @Query("SELECT * FROM episodes WHERE id = :id")
    suspend fun getEpisode(id: Int): EpisodeEntity?

    @Query("DELETE FROM episodes")
    suspend fun clearAll()

    @Query("SELECT * FROM episodes ORDER BY id ASC")
    fun getEpisodesPagingSource(): PagingSource<Int, EpisodeEntity>

    @Query("DELETE FROM episodes")
    suspend fun clearEpisodes()
}


