package com.example.pokedex.data.repository

import com.example.pokedex.data.mapper.toDomain
import com.example.pokedex.data.remote.api.PokemonApi
import com.example.pokedex.domain.model.Pokemon
import com.example.pokedex.domain.repository.PokemonRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class PokemonRepositoryImpl @Inject constructor(
    private val api: PokemonApi,
) : PokemonRepository {

    override suspend fun getPokemons(offset: Int, limit: Int): Result<List<Pokemon>> =
        try {
            val response = api.getPokemons(offset = offset, limit = limit)
            Result.success(response.results.map { it.toDomain() })
        } catch (e: CancellationException) {
            // Cancellation isn't an error: let it propagate.
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}
