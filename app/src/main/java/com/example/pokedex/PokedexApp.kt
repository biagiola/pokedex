package com.example.pokedex

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Hilt's app-wide container lives here (like Spring's ApplicationContext). */
@HiltAndroidApp
class PokedexApp : Application()
