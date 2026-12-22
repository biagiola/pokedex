package com.example.pokedex.domain.usecase

import com.example.pokedex.domain.model.LoginResult
import com.example.pokedex.domain.repository.AuthRepository
import javax.inject.Inject

/** Trims input, rejects empty fields, then checks credentials. Called as `loginUseCase(user, pass)`. */
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {

    suspend operator fun invoke(username: String, password: String): LoginResult {
        val trimmedUsername = username.trim()
        val trimmedPassword = password.trim()

        if (trimmedUsername.isEmpty() || trimmedPassword.isEmpty()) {
            return LoginResult.EmptyFields(
                isUsernameEmpty = trimmedUsername.isEmpty(),
                isPasswordEmpty = trimmedPassword.isEmpty(),
            )
        }

        val user = authRepository.login(trimmedUsername, trimmedPassword)
        return if (user != null) LoginResult.Success(user) else LoginResult.InvalidCredentials
    }
}
