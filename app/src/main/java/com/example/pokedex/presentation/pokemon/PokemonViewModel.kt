package com.example.pokedex.presentation.pokemon

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.R
import com.example.pokedex.domain.usecase.GetPokemonsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class PokemonViewModel @Inject constructor(
    private val getPokemonsUseCase: GetPokemonsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(PokemonState())
    val state: StateFlow<PokemonState> = _state.asStateFlow()

    init {
        loadNextPage()
    }

    fun onIntent(intent: PokemonIntent) {
        when (intent) {
            PokemonIntent.LoadNextPage -> loadNextPage()
            PokemonIntent.Retry -> {
                _state.update { it.copy(error = null) }
                loadNextPage()
            }
        }
    }

    private fun loadNextPage() {
        val current = _state.value
        // While an error is shown only Retry reloads, so scrolling can't hammer a failing API.
        if (current.isLoading || current.isLoadingMore || current.endReached || current.error != null) return

        val isFirstPage = current.pokemons.isEmpty()
        _state.update { it.copy(isLoading = isFirstPage, isLoadingMore = !isFirstPage) }

        viewModelScope.launch {
            getPokemonsUseCase(offset = current.pokemons.size)
                .onSuccess { page ->
                    _state.update {
                        it.copy(
                            pokemons = it.pokemons + page,
                            isLoading = false,
                            isLoadingMore = false,
                            endReached = page.size < GetPokemonsUseCase.PAGE_SIZE,
                        )
                    }
                }
                .onFailure { throwable ->
                    _state.update {
                        it.copy(isLoading = false, isLoadingMore = false, error = throwable.toMessageRes())
                    }
                }
        }
    }

    /** IOException = no answer (offline, timeout). */
    @StringRes
    private fun Throwable.toMessageRes(): Int =
        if (this is IOException) R.string.error_no_connection else R.string.error_generic
}
