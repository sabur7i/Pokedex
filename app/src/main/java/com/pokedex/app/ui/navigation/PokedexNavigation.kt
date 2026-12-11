package com.pokedex.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.pokedex.app.data.PokemonRepository
import com.pokedex.app.ui.detail.PokemonDetailScreen
import com.pokedex.app.ui.detail.PokemonDetailViewModel
import com.pokedex.app.ui.list.HomeScreen
import com.pokedex.app.ui.list.PokemonListViewModel
import com.pokedex.app.ui.list.RegisteredScreen

@Composable
fun PokedexNavigation(pokemonRepository: PokemonRepository) {
    val backStack = rememberNavBackStack(HomeRoute)

    // Ignora toques repetidos, que abririam a mesma tela duas vezes
    fun navigateTo(route: NavKey) {
        if (backStack.lastOrNull() != route) backStack.add(route)
    }

    // A tela inicial nunca sai da pilha: o NavDisplay precisa de pelo menos uma tela
    fun navigateBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    NavDisplay(
        backStack = backStack,
        onBack = ::navigateBack,
        // Cada tela da pilha guarda o próprio estado e tem os próprios ViewModels
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<HomeRoute> {
                HomeScreen(
                    viewModel = viewModel {
                        PokemonListViewModel(pokemonRepository, onlyRegistered = false)
                    },
                    onPokemonClick = { pokemonId -> navigateTo(PokemonDetailRoute(pokemonId)) },
                    onRegisteredClick = { navigateTo(RegisteredRoute) },
                )
            }
            entry<RegisteredRoute> {
                RegisteredScreen(
                    viewModel = viewModel {
                        PokemonListViewModel(pokemonRepository, onlyRegistered = true)
                    },
                    onPokemonClick = { pokemonId -> navigateTo(PokemonDetailRoute(pokemonId)) },
                    onBackClick = ::navigateBack,
                )
            }
            entry<PokemonDetailRoute> { route ->
                PokemonDetailScreen(
                    viewModel = viewModel {
                        PokemonDetailViewModel(pokemonRepository, route.pokemonId)
                    },
                    onBackClick = ::navigateBack,
                )
            }
        },
    )
}
