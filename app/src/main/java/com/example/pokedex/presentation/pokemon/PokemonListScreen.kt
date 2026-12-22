package com.example.pokedex.presentation.pokemon

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pokedex.R
import com.example.pokedex.domain.model.Pokemon
import com.example.pokedex.presentation.theme.PokedexTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

private const val LOAD_MORE_THRESHOLD = 5

@Composable
fun PokemonListScreen(
    state: PokemonState,
    onIntent: (PokemonIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        state.isLoading -> FullScreenLoading(modifier)

        state.error != null && state.pokemons.isEmpty() -> FullScreenError(
            messageRes = state.error,
            onRetry = { onIntent(PokemonIntent.Retry) },
            modifier = modifier,
        )

        else -> PokemonList(state = state, onIntent = onIntent, modifier = modifier)
    }
}

@Composable
private fun PokemonList(
    state: PokemonState,
    onIntent: (PokemonIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val currentOnIntent by rememberUpdatedState(onIntent)

    // Request the next page when the last visible item nears the end.
    LaunchedEffect(listState) {
        snapshotFlow {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= listState.layoutInfo.totalItemsCount - LOAD_MORE_THRESHOLD
        }
            .distinctUntilChanged()
            .filter { isNearEnd -> isNearEnd }
            .collect { currentOnIntent(PokemonIntent.LoadNextPage) }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        items(items = state.pokemons, key = { it.id }) { pokemon ->
            PokemonListItem(pokemon = pokemon)
        }

        when {
            state.isLoadingMore -> item(key = "loading_more") {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            state.error != null -> item(key = "error_more") {
                ErrorContent(
                    messageRes = state.error,
                    onRetry = { onIntent(PokemonIntent.Retry) },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun FullScreenLoading(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun FullScreenError(
    @StringRes messageRes: Int,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        ErrorContent(messageRes = messageRes, onRetry = onRetry)
    }
}

@Composable
private fun ErrorContent(
    @StringRes messageRes: Int,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}

private val previewPokemons = listOf(
    Pokemon(id = 1, name = "bulbasaur", imageUrl = ""),
    Pokemon(id = 4, name = "charmander", imageUrl = ""),
    Pokemon(id = 122, name = "mr-mime", imageUrl = ""),
)

@Preview(showBackground = true, name = "Loaded")
@Composable
private fun PokemonListScreenLoadedPreview() {
    PokedexTheme {
        PokemonListScreen(state = PokemonState(pokemons = previewPokemons, isLoadingMore = true), onIntent = {})
    }
}

@Preview(showBackground = true, name = "Loading")
@Composable
private fun PokemonListScreenLoadingPreview() {
    PokedexTheme {
        PokemonListScreen(state = PokemonState(isLoading = true), onIntent = {})
    }
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun PokemonListScreenErrorPreview() {
    PokedexTheme {
        PokemonListScreen(state = PokemonState(error = R.string.error_no_connection), onIntent = {})
    }
}
