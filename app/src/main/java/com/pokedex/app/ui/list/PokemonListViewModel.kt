package com.pokedex.app.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pokedex.app.data.PokemonRepository
import com.pokedex.app.domain.Pokemon
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Estados possíveis do carregamento de uma lista de Pokémon */
sealed interface PokemonListUiState {
    data object Loading : PokemonListUiState
    data object Error : PokemonListUiState
    data object Empty : PokemonListUiState
    data class Success(val pokemonList: List<Pokemon>) : PokemonListUiState
}

/**
 * Usado pela tela inicial e pela tela de registrados; com [onlyRegistered],
 * a lista traz somente os Pokémon registrados na Pokédex.
 */
class PokemonListViewModel(
    private val pokemonRepository: PokemonRepository,
    private val onlyRegistered: Boolean,
) : ViewModel() {
    private val _uiState = MutableStateFlow<PokemonListUiState>(PokemonListUiState.Loading)
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    /** Carrega os dados e acompanha as mudanças; também é chamado ao tentar de novo após um erro */
    fun load() {
        _uiState.value = PokemonListUiState.Loading
        viewModelScope.launch {
            try {
                pokemonRepository.load()
            } catch (_: IOException) {
                _uiState.value = PokemonListUiState.Error
                return@launch
            } catch (_: IllegalArgumentException) {
                // JSON inválido (SerializationException) ou Pokémon com valores inválidos
                _uiState.value = PokemonListUiState.Error
                return@launch
            }
            pokemonRepository.pokemonList.collect { pokemonList ->
                val visibleList = pokemonList.filter { !onlyRegistered || it.isRegistered }
                _uiState.value = if (visibleList.isEmpty()) {
                    PokemonListUiState.Empty
                } else {
                    PokemonListUiState.Success(visibleList)
                }
            }
        }
    }
}
