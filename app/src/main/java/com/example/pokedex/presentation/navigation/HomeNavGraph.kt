package com.example.pokedex.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.pokedex.presentation.favorites.FavoritesScreen
import com.example.pokedex.presentation.pokemon.PokemonListScreen
import com.example.pokedex.presentation.pokemon.PokemonViewModel

@Composable
fun HomeNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = PokemonRoutes.PokemonList.route,
        modifier = modifier,
    ) {
        composable(route = PokemonRoutes.PokemonList.route) {
            // Scoped to this tab's entry, so loaded pages survive tab switches.
            val viewModel: PokemonViewModel = hiltViewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()

            PokemonListScreen(
                state = state,
                onIntent = viewModel::onIntent,
            )
        }

        composable(route = PokemonRoutes.Favorites.route) {
            FavoritesScreen()
        }
    }
}
