package com.example.pokedex.data.repository

import com.example.pokedex.domain.model.User
import com.example.pokedex.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

class FakeAuthRepository @Inject constructor() : AuthRepository {

    override suspend fun login(username: String, password: String): User? {
        // Fake latency so the loading state is visible.
        delay(FAKE_NETWORK_DELAY_MS)
        return if (username == VALID_USERNAME && password == VALID_PASSWORD) User(username) else null
    }

    private companion object {
        const val VALID_USERNAME = "admin"
        const val VALID_PASSWORD = "123456"
        const val FAKE_NETWORK_DELAY_MS = 800L
    }
}
