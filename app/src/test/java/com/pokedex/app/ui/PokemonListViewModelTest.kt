package com.pokedex.app.ui

import com.pokedex.app.data.PokemonRepository
import com.pokedex.app.readPokemonJson
import com.pokedex.app.ui.list.PokemonListUiState
import com.pokedex.app.ui.list.PokemonListViewModel
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PokemonListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun load_goesFromLoadingToSuccess() = runTest {
        val repository = PokemonRepository(mainDispatcherRule.dispatcher) { readPokemonJson() }
        val viewModel = PokemonListViewModel(repository, onlyRegistered = false)
        assertEquals(PokemonListUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()
        assertEquals(
            PokemonListUiState.Success(repository.pokemonList.value),
            viewModel.uiState.value,
        )
    }

    @Test
    fun load_afterError_canRetry() = runTest {
        var shouldFail = true
        val repository = PokemonRepository(mainDispatcherRule.dispatcher) {
            if (shouldFail) throw IOException()
            readPokemonJson()
        }
        val viewModel = PokemonListViewModel(repository, onlyRegistered = false)
        advanceUntilIdle()
        assertEquals(PokemonListUiState.Error, viewModel.uiState.value)

        shouldFail = false
        viewModel.load()
        advanceUntilIdle()
        assertEquals(
            PokemonListUiState.Success(repository.pokemonList.value),
            viewModel.uiState.value,
        )
    }

    @Test
    fun onlyRegistered_isEmptyUntilPokemonIsRegistered() = runTest {
        val repository = PokemonRepository(mainDispatcherRule.dispatcher) { readPokemonJson() }
        val viewModel = PokemonListViewModel(repository, onlyRegistered = true)
        advanceUntilIdle()
        assertEquals(PokemonListUiState.Empty, viewModel.uiState.value)

        val registered = repository.pokemonList.value.first().toggleRegistered()
        repository.save(registered)
        advanceUntilIdle()
        assertEquals(PokemonListUiState.Success(listOf(registered)), viewModel.uiState.value)
    }
}
