package com.pokedex.app.ui

import com.pokedex.app.data.PokemonRepository
import com.pokedex.app.readPokemonJson
import com.pokedex.app.ui.detail.PokemonDetailUiState
import com.pokedex.app.ui.detail.PokemonDetailViewModel
import com.pokedex.app.ui.detail.TrainingMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PokemonDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository by lazy {
        PokemonRepository(mainDispatcherRule.dispatcher) { readPokemonJson() }
    }

    @Test
    fun load_withUnknownId_isNotFound() = runTest {
        val viewModel = PokemonDetailViewModel(repository, "missingno")
        advanceUntilIdle()
        assertEquals(PokemonDetailUiState.NotFound, viewModel.uiState.value)
    }

    @Test
    fun useRareCandy_levelsUpAndShowsMessage() = runTest {
        val viewModel = PokemonDetailViewModel(repository, "pikachu")
        advanceUntilIdle()
        viewModel.useRareCandy()
        advanceUntilIdle()

        val uiState = viewModel.uiState.value as PokemonDetailUiState.Success
        assertEquals(13, uiState.pokemon.level)
        assertEquals(TrainingMessage.LeveledUp("Pikachu", 13), viewModel.message.value)
    }

    @Test
    fun evolve_showsEvolutionWithSameLevelAndRegistered() = runTest {
        repository.load()
        repository.save(repository.pokemonList.value.first { it.id == "dratini" }.copy(level = 30))
        val viewModel = PokemonDetailViewModel(repository, "dratini")
        advanceUntilIdle()
        viewModel.evolve()
        advanceUntilIdle()

        val uiState = viewModel.uiState.value as PokemonDetailUiState.Success
        assertEquals("dragonair", uiState.pokemon.id)
        assertEquals(30, uiState.pokemon.level)
        assertTrue(uiState.pokemon.isRegistered)
    }
}
