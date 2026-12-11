package com.pokedex.app.data

import com.pokedex.app.domain.Pokemon

/**
 * Guarda os Pokémon em memória, começando pelos mocks de [pokemonMocks].
 *
 * O progresso de treino vale enquanto o app estiver aberto: nada é gravado no aparelho,
 * então os valores voltam aos dos mocks quando o processo do app é encerrado.
 */
object PokemonRepository {
    private val pokemonById = pokemonMocks.associateBy { it.id }.toMutableMap()

    fun getAll(): List<Pokemon> = pokemonById.values.toList()

    /** Retorna `null` quando o id é nulo ou não existe na Pokédex */
    fun findById(id: String?): Pokemon? = pokemonById[id]

    /** Retorna `null` quando o nome é nulo ou a evolução ainda não faz parte da Pokédex */
    fun findByName(name: String?): Pokemon? = pokemonById.values.firstOrNull { it.name == name }

    /** Substitui a versão guardada do Pokémon pela versão com o progresso atualizado */
    fun save(pokemon: Pokemon) {
        pokemonById[pokemon.id] = pokemon
    }
}
