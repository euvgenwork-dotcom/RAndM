package my.interviews.rickandmorty.domain.model

data class Character(
    val id: Int,
    val name: String,
    val image: String,
    val gender: String,
    val locationName: String
)