package com.example.pokedex.domain.model

/** [name] is the raw API value (e.g. "mr-mime"); the UI formats it. */
data class Pokemon(
    val id: Int,
    val name: String,
    val imageUrl: String,
)
