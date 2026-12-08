package com.guimor.tennisumpire.feature.players.list

import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerFilters
import com.guimor.tennisumpire.domain.model.player.PlayerGender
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

    @Test
    fun `empty filters match every player`() {
        assertTrue(player("Nina", "Larsson").matchesFilters(PlayerFilters()))
    }

    @Test
    fun `no selection includes players with missing values`() {
        val player = PlayerBuilder()
            .withCountry(null)
            .withGender(null)
            .withDominantHand(null)
            .withBackhand(null)
            .build()

        assertTrue(player.matchesFilters(PlayerFilters()))
    }

    @Test
    fun `selecting every known option excludes players with a missing value`() {
        val player = PlayerBuilder()
            .withCountry(null)
            .withGender(null)
            .withDominantHand(null)
            .withBackhand(null)
            .build()

        assertFalse(player.matchesFilters(PlayerFilters(countries = Country.entries.toSet())))
        assertFalse(player.matchesFilters(PlayerFilters(genders = PlayerGender.entries.toSet())))
        assertFalse(
            player.matchesFilters(
                PlayerFilters(dominantHands = PlayerDominantHand.entries.toSet())
            )
        )
        assertFalse(player.matchesFilters(PlayerFilters(backhands = PlayerBackhand.entries.toSet())))
    }

    @Test
    fun `each attribute matches a selected value`() {
        val player = PlayerBuilder()
            .withCountry(Country.COLOMBIA)
            .withGender(PlayerGender.FEMALE)
            .withDominantHand(PlayerDominantHand.LEFT)
            .withBackhand(PlayerBackhand.ONE_HANDED)
            .build()

        assertTrue(
            player.matchesFilters(
                PlayerFilters(
                    countries = setOf(Country.COLOMBIA),
                    genders = setOf(PlayerGender.FEMALE),
                    dominantHands = setOf(PlayerDominantHand.LEFT),
                    backhands = setOf(PlayerBackhand.ONE_HANDED),
                )
            )
        )
        assertFalse(player.matchesFilters(PlayerFilters(countries = setOf(Country.SPAIN))))
        assertFalse(player.matchesFilters(PlayerFilters(genders = setOf(PlayerGender.MALE))))
        assertFalse(
            player.matchesFilters(PlayerFilters(dominantHands = setOf(PlayerDominantHand.RIGHT)))
        )
        assertFalse(player.matchesFilters(PlayerFilters(backhands = setOf(PlayerBackhand.TWO_HANDED))))
    }

    @Test
    fun `values within one attribute combine with OR`() {
        val filters = PlayerFilters(countries = setOf(Country.COLOMBIA, Country.SPAIN))

        assertTrue(
            PlayerBuilder().withCountry(Country.COLOMBIA).build().matchesFilters(filters)
        )
        assertTrue(
            PlayerBuilder().withCountry(Country.SPAIN).build().matchesFilters(filters)
        )
        assertFalse(
            PlayerBuilder().withCountry(Country.FRANCE).build().matchesFilters(filters)
        )
    }

    @Test
    fun `attributes combine with AND`() {
        val filters = PlayerFilters(
            countries = setOf(Country.COLOMBIA, Country.SPAIN),
            dominantHands = setOf(PlayerDominantHand.LEFT),
        )

        assertTrue(
            PlayerBuilder()
                .withCountry(Country.SPAIN)
                .withDominantHand(PlayerDominantHand.LEFT)
                .build()
                .matchesFilters(filters)
        )
        assertFalse(
            PlayerBuilder()
                .withCountry(Country.SPAIN)
                .withDominantHand(PlayerDominantHand.RIGHT)
                .build()
                .matchesFilters(filters)
        )
        assertFalse(
            PlayerBuilder()
                .withCountry(Country.FRANCE)
                .withDominantHand(PlayerDominantHand.LEFT)
                .build()
                .matchesFilters(filters)
        )
    }

    @Test
    fun `favourites only requires a favourite player`() {
        val filters = PlayerFilters(onlyFavourites = true)

        assertTrue(PlayerBuilder().withFavourite(true).build().matchesFilters(filters))
        assertFalse(PlayerBuilder().withFavourite(false).build().matchesFilters(filters))
    }

    @Test
    fun `query and filters combine with AND`() {
        val player = PlayerBuilder()
            .withFirstName("Nina")
            .withCountry(Country.COLOMBIA)
            .build()

        assertTrue(
            player.matchesQueryAndFilters(
                query = "nina",
                filters = PlayerFilters(countries = setOf(Country.COLOMBIA)),
            )
        )
        assertFalse(
            player.matchesQueryAndFilters(
                query = "nina",
                filters = PlayerFilters(countries = setOf(Country.SPAIN)),
            )
        )
        assertFalse(
            player.matchesQueryAndFilters(
                query = "ruiz",
                filters = PlayerFilters(countries = setOf(Country.COLOMBIA)),
            )
        )
    }
}
