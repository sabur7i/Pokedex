package com.pokedex.app.data

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PokemonRepositoryTest {
    // O repositório é único no processo: restaura os mocks para um teste não afetar o outro
    @After
    fun restoreMocks() {
        pokemonMocks.forEach(PokemonRepository::save)
    }

    @Test
    fun getAll_startsWithMocksInOrder() {
        assertEquals(pokemonMocks, PokemonRepository.getAll())
    }

    @Test
    fun save_updatesPokemonAndKeepsListOrder() {
        val trained = PokemonRepository.findById("pikachu")!!.copy(level = 50)
        PokemonRepository.save(trained)

        assertEquals(trained, PokemonRepository.findById("pikachu"))
        assertEquals(pokemonMocks.map { it.id }, PokemonRepository.getAll().map { it.id })
    }

    @Test
    fun find_withNullOrUnknownValue_returnsNull() {
        assertNull(PokemonRepository.findById(null))
        assertNull(PokemonRepository.findById("missingno"))
        assertNull(PokemonRepository.findByName(null))
        assertNull(PokemonRepository.findByName("Raichu"))
    }
}
