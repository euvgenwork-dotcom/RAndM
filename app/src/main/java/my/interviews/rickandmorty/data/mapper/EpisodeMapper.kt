package my.interviews.rickandmorty.data.mapper

import my.interviews.rickandmorty.data.local.entity.EpisodeEntity
import my.interviews.rickandmorty.data.remote.model.EpisodeDto
import my.interviews.rickandmorty.domain.model.Episode
import java.text.SimpleDateFormat
import java.util.Locale


fun EpisodeDto.toEntity(): EpisodeEntity {
    return EpisodeEntity(
        id = id,
        name = name,
        airDate = airDate
    )
}

fun EpisodeEntity.toDomain(): Episode {
    val formattedDate = try {
        val inputFormat = SimpleDateFormat("MMMM d, yyyy", Locale.US)
        val outputFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val date = inputFormat.parse(airDate)
        outputFormat.format(date)
    } catch (e: Exception) {
        airDate
    }
    return Episode(
        id = id,
        name = name,
        airDate = formattedDate
    )
}

fun EpisodeDto.toDomain(): Episode {
    val formattedDate = try {
        val inputFormat = SimpleDateFormat("MMMM d, yyyy", Locale.US)
        val outputFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val date = inputFormat.parse(airDate)
        outputFormat.format(date)
    } catch (e: Exception) {
        airDate
    }
    return Episode(
        id = id,
        name = name,
        airDate = formattedDate
    )
}
