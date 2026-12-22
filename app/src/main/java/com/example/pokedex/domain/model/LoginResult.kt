package com.example.pokedex.domain.model

sealed class LoginResult {
    data class Success(val user: User) : LoginResult()

    data class EmptyFields(
        val isUsernameEmpty: Boolean,
        val isPasswordEmpty: Boolean,
    ) : LoginResult()

    data object InvalidCredentials : LoginResult()
}
