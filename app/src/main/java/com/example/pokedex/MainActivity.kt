package com.example.pokedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pokedex.presentation.navigation.PokedexNavGraph
import com.example.pokedex.presentation.theme.PokedexTheme
import dagger.hilt.android.AndroidEntryPoint

/** Single Activity; screens are composables switched by Navigation Compose. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PokedexTheme {
                PokedexNavGraph()
            }
        }
    }
}
