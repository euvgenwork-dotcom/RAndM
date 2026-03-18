package my.interviews.rickandmorty.data.mapper

import my.interviews.rickandmorty.data.local.entity.CharacterEntity
import my.interviews.rickandmorty.data.remote.model.CharacterDto
import my.interviews.rickandmorty.domain.model.Character

fun CharacterDto.toDomain(): Character {
    return Character(
        id = id,
        name = name,
        image = image,
        gender = gender,
        locationName = location.name
    )
}

fun CharacterEntity.toDomain(): Character {
    return Character(
        id = id,
        name = name,
        image = image,
        gender = gender,
        locationName = locationName
    )
}

fun Character.toEntity(): CharacterEntity = CharacterEntity(
    id = id,
    name = name,
    image = image,
    gender = gender,
    locationName = locationName
)