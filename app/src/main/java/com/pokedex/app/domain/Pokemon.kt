package com.pokedex.app.domain

/**
 * Modelo imutável que representa um Pokémon da Pokédex.
 *
 * Os campos [hiddenAbility] e [evolvesTo] são opcionais (nullable) porque nem todo
 * Pokémon possui habilidade oculta ou uma próxima evolução.
 */
data class Pokemon(
    val id: String,
    val number: Int,
    val name: String,
    val category: String,
    val types: List<String>,
    val description: String,
    val heightInMeters: Double,
    val weightInKilograms: Double,
    val ability: String,
    val hiddenAbility: String?,
    val evolvesTo: String?,
    val weaknesses: List<String>,
    val baseStats: Stats,
    /** Nível em que evolui para [evolvesTo]; `null` quando evolui de outro jeito (pedra, troca...) */
    val evolutionLevel: Int? = null,
    val level: Int = INITIAL_LEVEL,
    val maxLevel: Int = 100,
    /** XP acumulado dentro do nível atual (volta a zero a cada nível) */
    val experience: Int = 0,
    val isRegistered: Boolean = false,
) {
    init {
        require(number > 0) { "number must be greater than 0" }
        require(types.isNotEmpty()) { "types must not be empty" }
        require(maxLevel > 0) { "maxLevel must be greater than 0" }
        require(level in 1..maxLevel) { "level must be between 1 and maxLevel" }
        require(experience >= 0) { "experience must not be negative" }
    }

    val mainType: String
        get() = types.first()

    val isMaxLevel: Boolean
        get() = level == maxLevel

    /** XP necessário para sair do nível atual: cada nível pede um pouco mais que o anterior */
    val experienceToNextLevel: Int
        get() = experienceNeeded(level)

    val experiencePercentage: Int
        get() = if (isMaxLevel) 100 else experience * 100 / experienceToNextLevel

    /** Status calculados a partir dos status base e do nível atual */
    val stats: Stats
        get() = baseStats.atLevel(level)

    val canEvolve: Boolean
        get() = evolvesTo != null && evolutionLevel != null && level >= evolutionLevel

    fun getNextLevel(): Pokemon? {
        return try {
            copy(level = level + 1, experience = 0)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    /**
     * Soma [gainedExperience] ao XP atual, subindo quantos níveis forem possíveis.
     * No nível máximo o XP fica zerado.
     */
    fun train(gainedExperience: Int): Pokemon {
        var newLevel = level
        var newExperience = experience + gainedExperience
        while (newLevel < maxLevel && newExperience >= experienceNeeded(newLevel)) {
            newExperience -= experienceNeeded(newLevel)
            newLevel++
        }
        if (newLevel == maxLevel) newExperience = 0
        return copy(level = newLevel, experience = newExperience)
    }

    fun toggleRegistered(): Pokemon = copy(isRegistered = !isRegistered)

    private fun experienceNeeded(atLevel: Int): Int = 20 + atLevel * 5

    companion object {
        const val INITIAL_LEVEL = 5
    }
}

/**
 * Status de batalha. Em [Pokemon.baseStats] guarda os status base da espécie (valores dos jogos);
 * [atLevel] calcula os status reais para um nível.
 */
data class Stats(
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val speed: Int,
) {
    /** Fórmula dos jogos simplificada (sem IVs, EVs e natureza) */
    fun atLevel(level: Int): Stats = Stats(
        hp = 2 * hp * level / 100 + level + 10,
        attack = 2 * attack * level / 100 + 5,
        defense = 2 * defense * level / 100 + 5,
        speed = 2 * speed * level / 100 + 5,
    )
}
