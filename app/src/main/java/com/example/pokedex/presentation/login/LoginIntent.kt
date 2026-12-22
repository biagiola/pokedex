package com.example.pokedex.presentation.login

sealed interface LoginIntent {
    data class UsernameChanged(val username: String) : LoginIntent
    data class PasswordChanged(val password: String) : LoginIntent
    data object LoginClicked : LoginIntent

    /** Sent after navigating to Home, so navigation happens once. */
    data object NavigationHandled : LoginIntent
}
