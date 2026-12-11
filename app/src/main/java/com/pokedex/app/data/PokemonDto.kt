package com.pokedex.app.data

import com.pokedex.app.domain.Pokemon
import com.pokedex.app.domain.Stats
import kotlinx.serialization.Serializable

/**
 * Formato de um Pokémon no arquivo `pokemon_list.json`.
 *
 * Os campos com valor padrão podem faltar no JSON. A classe fica na camada de dados para que
 * o modelo de domínio não dependa da serialização: [toDomain] faz a conversão.
 */
@Serializable
data class PokemonDto(
    val id: String,
    val number: Int,
    val name: String,
    val category: String,
    val types: List<String>,
    val description: String,
    val heightInMeters: Double,
    val weightInKilograms: Double,
    val ability: String,
    val hiddenAbility: String? = null,
    val evolvesTo: String? = null,
    val weaknesses: List<String>,
    val baseStats: StatsDto,
    val evolutionLevel: Int? = null,
    val level: Int? = null,
)

@Serializable
data class StatsDto(
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val speed: Int,
)

fun PokemonDto.toDomain(): Pokemon = Pokemon(
    id = id,
    number = number,
    name = name,
    category = category,
    types = types,
    description = description,
    heightInMeters = heightInMeters,
    weightInKilograms = weightInKilograms,
    ability = ability,
    hiddenAbility = hiddenAbility,
    evolvesTo = evolvesTo,
    weaknesses = weaknesses,
    baseStats = baseStats.toDomain(),
    evolutionLevel = evolutionLevel,
    level = level ?: Pokemon.INITIAL_LEVEL,
)

private fun StatsDto.toDomain(): Stats = Stats(
    hp = hp,
    attack = attack,
    defense = defense,
    speed = speed,
)
