package com.pokedex.app.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Rotas do app. São serializáveis para que a pilha de telas sobreviva à recriação da Activity */
@Serializable
data object HomeRoute : NavKey

@Serializable
data object RegisteredRoute : NavKey

/** Leva somente o id: a tela de detalhes busca o Pokémon no repositório */
@Serializable
data class PokemonDetailRoute(val pokemonId: String) : NavKey
