package com.example.pokedex.presentation.login

import androidx.annotation.StringRes
import com.example.pokedex.domain.model.User

/** Errors are string resource ids, so the text stays in strings.xml. */
data class LoginState(
    val username: String = "",
    val password: String = "",
    @StringRes val usernameError: Int? = null,
    @StringRes val passwordError: Int? = null,
    @StringRes val generalError: Int? = null,
    val isLoading: Boolean = false,
    /** Set on success; the NavGraph navigates, then clears it. */
    val loggedInUser: User? = null,
)
