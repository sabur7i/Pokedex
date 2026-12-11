package com.pokedex.app.data

import com.pokedex.app.readPokemonJson
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PokemonRepositoryTest {
    private val repository = PokemonRepository { readPokemonJson() }

    @Test
    fun load_deserializesAllPokemon() = runTest {
        repository.load()

        val pokemonList = repository.pokemonList.value
        assertEquals(12, pokemonList.size)
        assertEquals("Bulbasaur", pokemonList.first().name)
    }

    @Test
    fun load_withMissingOptionalFields_usesNullAndInitialLevel() = runTest {
        repository.load()

        val gengar = repository.pokemonList.value.first { it.id == "gengar" }
        assertNull(gengar.hiddenAbility)
        assertNull(gengar.evolvesTo)
        assertNull(gengar.evolutionLevel)
        assertEquals(5, gengar.level)
    }

    @Test
    fun loadAgain_keepsSavedProgress() = runTest {
        repository.load()
        val trained = repository.pokemonList.value.first { it.id == "pikachu" }.copy(level = 50)
        repository.save(trained)
        repository.load()

        assertTrue(trained in repository.pokemonList.value)
        assertEquals(12, repository.pokemonList.value.size)
    }

    @Test
    fun load_withInvalidJson_throws() {
        val invalidRepository = PokemonRepository { "[{}]" }
        assertThrows(SerializationException::class.java) {
            runTest { invalidRepository.load() }
        }
    }
}
