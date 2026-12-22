package com.example.pokedex.domain.repository

import com.example.pokedex.domain.model.User

interface AuthRepository {

    /** Null when the credentials are invalid. */
    suspend fun login(username: String, password: String): User?
}
