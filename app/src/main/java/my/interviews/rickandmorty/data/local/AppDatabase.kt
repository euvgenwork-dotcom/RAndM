package my.interviews.rickandmorty.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import my.interviews.rickandmorty.data.local.dao.CharacterDao
import my.interviews.rickandmorty.data.local.dao.CharacterRemoteKeysDao
import my.interviews.rickandmorty.data.local.dao.EpisodeCharacterDao
import my.interviews.rickandmorty.data.local.dao.EpisodeDao
import my.interviews.rickandmorty.data.local.dao.EpisodeRemoteKeysDao
import my.interviews.rickandmorty.data.local.entity.CharacterEntity
import my.interviews.rickandmorty.data.local.entity.CharacterRemoteKeys
import my.interviews.rickandmorty.data.local.entity.EpisodeCharacterCrossRef
import my.interviews.rickandmorty.data.local.entity.EpisodeEntity
import my.interviews.rickandmorty.data.local.entity.EpisodeRemoteKeys

@Database(
    entities = [
        EpisodeEntity::class,
        CharacterEntity::class,
        EpisodeCharacterCrossRef::class,
        EpisodeRemoteKeys::class,
        CharacterRemoteKeys::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun episodeDao(): EpisodeDao
    abstract fun characterDao(): CharacterDao
    abstract fun episodeCharacterDao(): EpisodeCharacterDao
    abstract fun episodeRemoteKeysDao(): EpisodeRemoteKeysDao
    abstract fun characterRemoteKeysDao(): CharacterRemoteKeysDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS character_remote_keys (
                characterId INTEGER NOT NULL,
                prevKey INTEGER,
                nextKey INTEGER,
                PRIMARY KEY(characterId)
            )
            """.trimIndent()
                )
            }
        }

        fun getInstance(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rickandmorty.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

