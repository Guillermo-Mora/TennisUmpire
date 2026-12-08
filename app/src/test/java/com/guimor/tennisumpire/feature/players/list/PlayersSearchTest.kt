package com.guimor.tennisumpire.feature.players.list

import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayersSearchTest {
    private fun player(firstName: String, lastName: String) =
        PlayerBuilder().withFirstName(firstName).withLastName(lastName).build()

    @Test
    fun `full name token spans first and last name`() {
        assertTrue(player("Nina", "Larsson").matchesSearch("nina lar"))
    }

    @Test
    fun `query can match only the last name`() {
        assertTrue(player("Nina", "Larsson").matchesSearch("larsson"))
    }

    @Test
    fun `accented first name matches without accent`() {
        assertTrue(player("José", "Ruiz").matchesSearch("jose"))
    }

    @Test
    fun `non matching query is excluded`() {
        assertFalse(player("Nina", "Larsson").matchesSearch("ruiz"))
    }
}
