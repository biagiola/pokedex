package com.example.pokedex.data.remote.dto

import kotlinx.serialization.Serializable

/** GET /pokemon?offset=&limit= */
@Serializable
data class PokemonListResponseDto(
    val count: Int,
    val next: String?,      // null on the last page
    val previous: String?,  // null on the first page
    val results: List<PokemonResultDto>,
)

@Serializable
data class PokemonResultDto(
    val name: String,
    val url: String,
)
