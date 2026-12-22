package com.example.pokedex.presentation.pokemon

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.pokedex.domain.model.Pokemon
import com.example.pokedex.presentation.theme.PokedexTheme
import java.util.Locale

@Composable
fun PokemonListItem(
    pokemon: Pokemon,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = pokemon.imageUrl,
                contentDescription = pokemon.displayName(),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(72.dp),
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = pokemon.displayName(),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = pokemon.displayNumber(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** "mr-mime" → "Mr Mime" */
fun Pokemon.displayName(): String =
    name.split('-').joinToString(" ") { part ->
        part.replaceFirstChar { it.titlecase(Locale.ROOT) }
    }

/** 1 → "#001", 1025 → "#1025". */
fun Pokemon.displayNumber(): String = String.format(Locale.ROOT, "#%03d", id)

@Preview(showBackground = true)
@Composable
private fun PokemonListItemPreview() {
    PokedexTheme {
        PokemonListItem(
            pokemon = Pokemon(id = 122, name = "mr-mime", imageUrl = ""),
            modifier = Modifier.padding(16.dp),
        )
    }
}
