package com.example.pokedex.presentation.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pokedex.presentation.navigation.HomeNavGraph
import com.example.pokedex.presentation.theme.PokedexTheme

/** The selected tab is read from the back stack, so the bar always matches the screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val tabsNavController = rememberNavController()
    val backStackEntry by tabsNavController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val selectedItem = BottomNavItem.entries.firstOrNull { item ->
        currentDestination?.hierarchy?.any { it.route == item.route } == true
    } ?: BottomNavItem.Pokemon

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(stringResource(selectedItem.labelRes)) })
        },
        bottomBar = {
            NavigationBar {
                BottomNavItem.entries.forEach { item ->
                    val isSelected = item == selectedItem
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { tabsNavController.navigateToTab(item.route) },
                        icon = {
                            Icon(
                                painter = painterResource(
                                    if (isSelected) item.selectedIconRes else item.unselectedIconRes,
                                ),
                                contentDescription = null,
                            )
                        },
                        label = { Text(stringResource(item.labelRes)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        HomeNavGraph(
            navController = tabsNavController,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

/** Standard tab navigation: Back goes to the first tab, then exits; each tab keeps its state. */
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    PokedexTheme {
        HomeScreen()
    }
}
