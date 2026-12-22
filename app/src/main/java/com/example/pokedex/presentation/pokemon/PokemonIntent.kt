package com.example.pokedex.presentation.pokemon

sealed interface PokemonIntent {

    data object LoadNextPage : PokemonIntent

    data object Retry : PokemonIntent

}
