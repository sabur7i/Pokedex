package com.pokedex.app

import java.io.File

/** O mesmo arquivo de dados usado pelo app (os testes rodam a partir da pasta do módulo) */
fun readPokemonJson(): String = File("src/main/assets/pokemon_list.json").readText()
