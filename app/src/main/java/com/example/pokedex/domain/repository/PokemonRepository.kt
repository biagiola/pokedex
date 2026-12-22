package com.example.pokedex.domain.repository

import com.example.pokedex.domain.model.Pokemon

interface PokemonRepository {

    /** Returns [Result.failure] instead of throwing. */
    suspend fun getPokemons(offset: Int, limit: Int): Result<List<Pokemon>>
}
