package com.pokedex.app.ui.theme

import androidx.annotation.FontRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.pokedex.app.R

private val Syne = FontFamily(
    variableFont(R.font.syne, FontWeight.Normal),
    variableFont(R.font.syne, FontWeight.Medium),
    variableFont(R.font.syne, FontWeight.Bold),
)

/** Fonte usada nos números e nos badges */
val JetBrainsMono = FontFamily(
    variableFont(R.font.jetbrains_mono, FontWeight.Normal),
    variableFont(R.font.jetbrains_mono, FontWeight.Bold),
)

/** As fontes são variáveis: um único arquivo contém todos os pesos */
private fun variableFont(@FontRes fontRes: Int, weight: FontWeight): Font = Font(
    resId = fontRes,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

// O fundo vermelho é o "corpo" da Pokédex
private val PokedexColorScheme = darkColorScheme(
    primary = ButtonRed,
    onPrimary = Color.White,
    background = PokedexRed,
    onBackground = Color.White,
    surface = CardBackground,
    onSurface = CardText,
)

private val PokedexTypography = Typography().run {
    copy(
        bodyLarge = bodyLarge.copy(fontFamily = Syne),
        bodyMedium = bodyMedium.copy(fontFamily = Syne),
        labelLarge = labelLarge.copy(fontFamily = Syne),
    )
}

@Composable
fun PokedexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PokedexColorScheme,
        typography = PokedexTypography,
        content = content,
    )
}
