package com.pokedex.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pokedex.app.data.PokemonRepository
import com.pokedex.app.domain.Pokemon
import java.io.IOException
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/** Estados possíveis da tela de detalhes */
sealed interface PokemonDetailUiState {
    data object Loading : PokemonDetailUiState
    data object Error : PokemonDetailUiState

    /** Os dados foram carregados, mas não existe Pokémon com o id recebido */
    data object NotFound : PokemonDetailUiState

    /** [evolution] é `null` quando não há evolução ou quando ela não faz parte da Pokédex */
    data class Success(val pokemon: Pokemon, val evolution: Pokemon?) : PokemonDetailUiState
}

/** Aviso mostrado depois de uma ação do usuário; o texto é montado pela tela */
sealed interface TrainingMessage {
    data class ExperienceGained(val experience: Int) : TrainingMessage
    data class LeveledUp(val name: String, val level: Int) : TrainingMessage
    data class MaxLevelReached(val name: String) : TrainingMessage
    data class Evolved(val previousName: String, val newName: String) : TrainingMessage
}

class PokemonDetailViewModel(
    private val pokemonRepository: PokemonRepository,
    pokemonId: String,
) : ViewModel() {
    // Muda quando o Pokémon evolui, e a tela passa a mostrar a evolução
    private val currentId = MutableStateFlow(pokemonId)

    private val _uiState = MutableStateFlow<PokemonDetailUiState>(PokemonDetailUiState.Loading)
    val uiState: StateFlow<PokemonDetailUiState> = _uiState.asStateFlow()

    private val _message = MutableStateFlow<TrainingMessage?>(null)
    val message: StateFlow<TrainingMessage?> = _message.asStateFlow()

    init {
        load()
    }

    /** Carrega os dados e acompanha as mudanças; também é chamado ao tentar de novo após um erro */
    fun load() {
        _uiState.value = PokemonDetailUiState.Loading
        viewModelScope.launch {
            try {
                pokemonRepository.load()
            } catch (_: IOException) {
                _uiState.value = PokemonDetailUiState.Error
                return@launch
            } catch (_: IllegalArgumentException) {
                // JSON inválido (SerializationException) ou Pokémon com valores inválidos
                _uiState.value = PokemonDetailUiState.Error
                return@launch
            }
            combine(currentId, pokemonRepository.pokemonList) { id, pokemonList ->
                val pokemon = pokemonList.firstOrNull { it.id == id }
                if (pokemon == null) {
                    PokemonDetailUiState.NotFound
                } else {
                    PokemonDetailUiState.Success(pokemon, findEvolution(pokemon))
                }
            }.collect { _uiState.value = it }
        }
    }

    fun train() {
        val pokemon = currentPokemon() ?: return
        if (pokemon.isMaxLevel) {
            _message.value = TrainingMessage.MaxLevelReached(pokemon.name)
            return
        }
        val gainedExperience = Random.nextInt(MIN_TRAINING_EXPERIENCE, MAX_TRAINING_EXPERIENCE + 1)
        val trained = pokemon.train(gainedExperience)
        pokemonRepository.save(trained)
        _message.value = if (trained.level > pokemon.level) {
            TrainingMessage.LeveledUp(trained.name, trained.level)
        } else {
            TrainingMessage.ExperienceGained(gainedExperience)
        }
    }

    /** Sobe um nível de uma vez */
    fun useRareCandy() {
        val pokemon = currentPokemon() ?: return
        val nextLevel = pokemon.getNextLevel()
        if (nextLevel == null) {
            _message.value = TrainingMessage.MaxLevelReached(pokemon.name)
            return
        }
        pokemonRepository.save(nextLevel)
        _message.value = TrainingMessage.LeveledUp(nextLevel.name, nextLevel.level)
    }

    /** Troca o Pokémon pela sua evolução, que herda o nível e o XP e já fica registrada */
    fun evolve() {
        val pokemon = currentPokemon() ?: return
        val evolution = findEvolution(pokemon) ?: return
        if (!pokemon.canEvolve) return

        pokemonRepository.save(
            evolution.copy(
                level = pokemon.level,
                experience = pokemon.experience,
                isRegistered = true,
            )
        )
        currentId.value = evolution.id
        _message.value = TrainingMessage.Evolved(pokemon.name, evolution.name)
    }

    fun toggleRegistered() {
        val pokemon = currentPokemon() ?: return
        pokemonRepository.save(pokemon.toggleRegistered())
    }

    fun onMessageShown() {
        _message.value = null
    }

    private fun currentPokemon(): Pokemon? =
        pokemonRepository.pokemonList.value.firstOrNull { it.id == currentId.value }

    private fun findEvolution(pokemon: Pokemon): Pokemon? =
        pokemonRepository.pokemonList.value.firstOrNull { it.name == pokemon.evolvesTo }

    private companion object {
        /** Faixa de XP ganha a cada treino */
        const val MIN_TRAINING_EXPERIENCE = 10
        const val MAX_TRAINING_EXPERIENCE = 30
    }
}
