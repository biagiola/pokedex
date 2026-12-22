package com.example.pokedex.domain.usecase

import com.example.pokedex.domain.model.Pokemon
import com.example.pokedex.domain.repository.PokemonRepository
import javax.inject.Inject

/** Gets one page of the Pokémon list. */
class GetPokemonsUseCase @Inject constructor(
    private val pokemonRepository: PokemonRepository,
) {

    suspend operator fun invoke(offset: Int, limit: Int = PAGE_SIZE): Result<List<Pokemon>> =
        pokemonRepository.getPokemons(offset = offset, limit = limit)

    companion object {
        const val PAGE_SIZE = 20
    }
}
