package com.pokedex.app

import android.app.Application
import com.pokedex.app.data.PokemonRepository

/** Mantém uma única instância do repositório, compartilhada por todas as telas */
class PokedexApplication : Application() {
    val pokemonRepository: PokemonRepository by lazy {
        PokemonRepository {
            assets.open("pokemon_list.json").bufferedReader().use { it.readText() }
        }
    }
}
