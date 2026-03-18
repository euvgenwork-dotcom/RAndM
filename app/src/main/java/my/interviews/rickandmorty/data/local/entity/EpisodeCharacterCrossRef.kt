package my.interviews.rickandmorty.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "episode_character_cross",
    primaryKeys = ["episodeId", "characterId"]
)
data class EpisodeCharacterCrossRef(
    val episodeId: Int,
    val characterId: Int
)