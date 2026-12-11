package com.pokedex.app.data

import com.pokedex.app.domain.Pokemon
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Guarda os Pokémon em memória, começando pelos dados simulados do JSON devolvido por [readJson].
 *
 * O progresso de treino vale enquanto o app estiver aberto: nada é gravado no aparelho,
 * então os valores voltam aos do JSON quando o processo do app é encerrado.
 */
class PokemonRepository(
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val readJson: () -> String,
) {
    private val loadMutex = Mutex()
    private val _pokemonList = MutableStateFlow<List<Pokemon>>(emptyList())
    val pokemonList: StateFlow<List<Pokemon>> = _pokemonList.asStateFlow()

    /**
     * Lê e desserializa o JSON fora da thread principal. Se os dados já foram carregados, não faz
     * nada, para não perder o progresso; o [loadMutex] evita duas leituras ao mesmo tempo.
     *
     * Lança [java.io.IOException] se a leitura falhar e [IllegalArgumentException] se o JSON for inválido.
     */
    suspend fun load() {
        loadMutex.withLock {
            if (_pokemonList.value.isNotEmpty()) return
            _pokemonList.value = withContext(ioDispatcher) {
                Json.decodeFromString<List<PokemonDto>>(readJson()).map { it.toDomain() }
            }
        }
    }

    /** Substitui a versão guardada do Pokémon pela versão com o progresso atualizado */
    fun save(pokemon: Pokemon) {
        _pokemonList.update { list ->
            list.map { if (it.id == pokemon.id) pokemon else it }
        }
    }
}
