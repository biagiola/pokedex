package com.example.pokedex.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pokedex.presentation.home.HomeScreen
import com.example.pokedex.presentation.login.LoginIntent
import com.example.pokedex.presentation.login.LoginScreen
import com.example.pokedex.presentation.login.LoginViewModel

@Composable
fun PokedexNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = PokemonRoutes.Login.route,
    ) {
        composable(route = PokemonRoutes.Login.route) {
            val viewModel: LoginViewModel = hiltViewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()

            // Remove Login from the back stack so Back exits instead of returning here.
            LaunchedEffect(state.loggedInUser) {
                if (state.loggedInUser == null) return@LaunchedEffect
                navController.navigate(PokemonRoutes.Home.route) {
                    popUpTo(PokemonRoutes.Login.route) { inclusive = true }
                }
                viewModel.onIntent(LoginIntent.NavigationHandled)
            }

            LoginScreen(
                state = state,
                onIntent = viewModel::onIntent,
            )
        }

        composable(route = PokemonRoutes.Home.route) {
            HomeScreen()
        }
    }
}
