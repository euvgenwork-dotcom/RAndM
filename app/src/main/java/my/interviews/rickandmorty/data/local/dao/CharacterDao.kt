package my.interviews.rickandmorty.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import my.interviews.rickandmorty.data.local.entity.CharacterEntity

@Dao
interface CharacterDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacters(characters: List<CharacterEntity>)

    @Query("SELECT * FROM characters WHERE name LIKE '%' || :query || '%' ORDER BY id")
    fun searchCharacters(query: String): PagingSource<Int, CharacterEntity>

    @Query("SELECT * FROM characters WHERE id IN (:ids)")
    suspend fun getCharactersByIds(ids: List<Int>): List<CharacterEntity>

    @Query("SELECT * FROM characters WHERE id = :id")
    suspend fun getCharacter(id: Int): CharacterEntity?

    @Query("DELETE FROM characters")
    suspend fun clearAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(characters: List<CharacterEntity>)

    @Query("""
    SELECT * FROM characters
    WHERE name LIKE '%' || :query || '%'
    ORDER BY name
""")
    fun pagingSource(query: String): PagingSource<Int, CharacterEntity>

    @Query("SELECT COUNT(*) FROM characters")
    suspend fun getCount(): Int

    @Query("SELECT * FROM characters ORDER BY id LIMIT :limit OFFSET :offset")
    suspend fun getCharacters(limit: Int, offset: Int): List<CharacterEntity>

    @Query("SELECT * FROM characters ORDER BY id")
    fun observeCharacters(): Flow<List<CharacterEntity>>


}