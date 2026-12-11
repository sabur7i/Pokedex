package com.pokedex.app.ui

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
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

/** Cor do badge de um tipo (usada tanto para os tipos quanto para as fraquezas) */
fun typeColor(type: String): Color = when (type) {
    "Fogo" -> Color(0xFFFF8A50)
    "Água" -> Color(0xFF5AA9E6)
    "Grama" -> Color(0xFF6FCF97)
    "Elétrico" -> Color(0xFFF2C94C)
    "Venenoso" -> Color(0xFFB473D8)
    "Dragão" -> Color(0xFF7B8CFF)
    "Psíquico" -> Color(0xFFF178A8)
    "Fantasma" -> Color(0xFF9A7BC8)
    "Voador" -> Color(0xFF9DB7F5)
    "Gelo" -> Color(0xFF98D8D8)
    "Pedra" -> Color(0xFFC8B560)
    "Terrestre" -> Color(0xFFE0C068)
    "Fada" -> Color(0xFFF4A8C8)
    "Lutador" -> Color(0xFFE07A5F)
    "Inseto" -> Color(0xFFA8B820)
    "Sombrio" -> Color(0xFFA29288)
    else -> Color(0xFFBDBDBD)
}
