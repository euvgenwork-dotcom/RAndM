package my.interviews.rickandmorty.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "episode_remote_keys")
data class EpisodeRemoteKeys(
    @PrimaryKey
    val episodeId: Int,
    val prevKey: Int?,
    val nextKey: Int?
)