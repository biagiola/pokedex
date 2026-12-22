package com.example.pokedex.presentation.navigation

sealed class PokemonRoutes(val route: String) {

    // Outer graph (PokedexNavGraph)
    data object Login : PokemonRoutes(route = "login")
    data object Home : PokemonRoutes(route = "home")

    // Inner graph (HomeNavGraph)
    data object PokemonList : PokemonRoutes(route = "pokemon_list")
    data object Favorites : PokemonRoutes(route = "favorites")
}
