package com.example.pokedex.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.R
import com.example.pokedex.domain.model.LoginResult
import com.example.pokedex.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.UsernameChanged -> _state.update {
                it.copy(username = intent.username, usernameError = null, generalError = null)
            }

            is LoginIntent.PasswordChanged -> _state.update {
                it.copy(password = intent.password, passwordError = null, generalError = null)
            }

            LoginIntent.LoginClicked -> login()

            LoginIntent.NavigationHandled -> _state.update { it.copy(loggedInUser = null) }
        }
    }

    private fun login() {
        val current = _state.value
        if (current.isLoading) return

        _state.update {
            it.copy(isLoading = true, usernameError = null, passwordError = null, generalError = null)
        }

        viewModelScope.launch {
            val result = loginUseCase(current.username, current.password)
            _state.update { state ->
                when (result) {
                    is LoginResult.Success -> state.copy(
                        isLoading = false,
                        loggedInUser = result.user,
                    )

                    is LoginResult.EmptyFields -> state.copy(
                        isLoading = false,
                        usernameError = if (result.isUsernameEmpty) R.string.login_error_empty_username else null,
                        passwordError = if (result.isPasswordEmpty) R.string.login_error_empty_password else null,
                    )

                    LoginResult.InvalidCredentials -> state.copy(
                        isLoading = false,
                        generalError = R.string.login_error_invalid_credentials,
                    )
                }
            }
        }
    }
}
