package com.pokedex.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pokedex.app.ui.navigation.PokedexNavigation
import com.pokedex.app.ui.theme.PokedexTheme

/** Única Activity do app: as telas são composables trocados pelo Navigation 3 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val pokemonRepository = (application as PokedexApplication).pokemonRepository
        setContent {
            PokedexTheme {
                PokedexNavigation(pokemonRepository)
            }
        }
    }
}
