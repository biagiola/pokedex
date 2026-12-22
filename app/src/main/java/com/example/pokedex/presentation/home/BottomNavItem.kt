package com.example.pokedex.presentation.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.pokedex.R
import com.example.pokedex.presentation.navigation.PokemonRoutes

/** Bottom tabs. A new tab = one entry here + its destination in HomeNavGraph. */
enum class BottomNavItem(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val selectedIconRes: Int,
    @DrawableRes val unselectedIconRes: Int,
) {
    Pokemon(
        route = PokemonRoutes.PokemonList.route,
        labelRes = R.string.tab_pokemon,
        selectedIconRes = R.drawable.ic_catalog,
        unselectedIconRes = R.drawable.ic_catalog,
    ),
    Favorites(
        route = PokemonRoutes.Favorites.route,
        labelRes = R.string.tab_favorites,
        selectedIconRes = R.drawable.ic_favorite,
        unselectedIconRes = R.drawable.ic_favorite_border,
    ),
}
