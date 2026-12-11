package com.pokedex.app.ui

import android.content.res.ColorStateList
import android.view.View
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.pokedex.app.R
import com.pokedex.app.domain.Pokemon

/**
 * Imagem de cada Pokémon. Fica na camada de UI para que o modelo não dependa de recursos do Android.
 */
@get:DrawableRes
val Pokemon.imageRes: Int
    get() = when (id) {
        "bulbasaur" -> R.drawable.pokemon_bulbasaur
        "charmander" -> R.drawable.pokemon_charmander
        "charizard" -> R.drawable.pokemon_charizard
        "squirtle" -> R.drawable.pokemon_squirtle
        "pikachu" -> R.drawable.pokemon_pikachu
        "gengar" -> R.drawable.pokemon_gengar
        "dratini" -> R.drawable.pokemon_dratini
        "dragonair" -> R.drawable.pokemon_dragonair
        "dragonite" -> R.drawable.pokemon_dragonite
        "snorlax" -> R.drawable.pokemon_snorlax
        "mewtwo" -> R.drawable.pokemon_mewtwo
        "eevee" -> R.drawable.pokemon_eevee
        else -> R.drawable.ic_launcher_foreground
    }

/**
 * Cor do badge de um tipo (usada tanto para os tipos quanto para as fraquezas).
 */
@ColorRes
fun typeColorRes(type: String): Int = when (type) {
    "Fogo" -> R.color.type_fire
    "Água" -> R.color.type_water
    "Grama" -> R.color.type_grass
    "Elétrico" -> R.color.type_electric
    "Venenoso" -> R.color.type_poison
    "Dragão" -> R.color.type_dragon
    "Psíquico" -> R.color.type_psychic
    "Fantasma" -> R.color.type_ghost
    "Voador" -> R.color.type_flying
    "Gelo" -> R.color.type_ice
    "Pedra" -> R.color.type_rock
    "Terrestre" -> R.color.type_ground
    "Fada" -> R.color.type_fairy
    "Lutador" -> R.color.type_fighting
    "Inseto" -> R.color.type_bug
    "Sombrio" -> R.color.type_dark
    else -> R.color.type_normal
}

/**
 * Pinta o fundo da view (ex.: um badge) com a cor do tipo informado.
 */
fun View.tintByType(type: String) {
    backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, typeColorRes(type)))
}
