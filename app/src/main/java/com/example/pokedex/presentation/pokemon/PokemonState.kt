package com.example.pokedex.presentation.pokemon

import androidx.annotation.StringRes
import com.example.pokedex.domain.model.Pokemon

/** [isLoading] = first page (full screen), [isLoadingMore] = later pages (list footer). */
data class PokemonState(
    val pokemons: List<Pokemon> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    @StringRes val error: Int? = null,
    val endReached: Boolean = false,
)
