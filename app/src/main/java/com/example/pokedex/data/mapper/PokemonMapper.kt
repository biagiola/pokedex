package com.example.pokedex.data.mapper

import com.example.pokedex.data.remote.dto.PokemonResultDto
import com.example.pokedex.domain.model.Pokemon


private const val OFFICIAL_ARTWORK_URL =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/"

/** Id comes from the url (".../pokemon/25/" → 25); ids jump 1025 → 10001, so never use list position. */
fun PokemonResultDto.toDomain(): Pokemon {
    val id = url.trimEnd('/').substringAfterLast('/').toInt()
    return Pokemon(
        id = id,
        name = name,
        imageUrl = "$OFFICIAL_ARTWORK_URL$id.png",
    )
}
