package com.guimor.tennisumpire.feature.players.list

import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerFilters
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerFiltersSaverTest {
    @Test
    fun `round trips empty filters`() {
        assertEquals(PlayerFilters(), decodePlayerFilters(encodePlayerFilters(PlayerFilters())))
    }

    @Test
    fun `round trips a single value for every attribute`() {
        val filters = PlayerFilters(
            countries = setOf(Country.COLOMBIA),
            genders = setOf(PlayerGender.FEMALE),
            dominantHands = setOf(PlayerDominantHand.LEFT),
            backhands = setOf(PlayerBackhand.ONE_HANDED),
            onlyFavourites = true,
        )

        assertEquals(filters, decodePlayerFilters(encodePlayerFilters(filters)))
    }

    @Test
    fun `round trips several values for every attribute`() {
        val filters = PlayerFilters(
            countries = setOf(Country.COLOMBIA, Country.SPAIN, Country.FRANCE),
            genders = setOf(PlayerGender.MALE, PlayerGender.FEMALE),
            dominantHands = setOf(PlayerDominantHand.LEFT, PlayerDominantHand.RIGHT),
            backhands = setOf(PlayerBackhand.ONE_HANDED, PlayerBackhand.TWO_HANDED),
        )

        assertEquals(filters, decodePlayerFilters(encodePlayerFilters(filters)))
    }

    @Test
    fun `legacy single value payload decodes into one element sets`() {
        val legacyPayload = listOf("COLOMBIA", "FEMALE", "LEFT", "ONE_HANDED", "true")

        assertEquals(
            PlayerFilters(
                countries = setOf(Country.COLOMBIA),
                genders = setOf(PlayerGender.FEMALE),
                dominantHands = setOf(PlayerDominantHand.LEFT),
                backhands = setOf(PlayerBackhand.ONE_HANDED),
                onlyFavourites = true,
            ),
            decodePlayerFilters(legacyPayload),
        )
    }

    @Test
    fun `unknown enum names fall back to no restriction`() {
        val unknownValues = listOf("NOT_A_COUNTRY", "NOT_A_GENDER", "NOT_A_HAND", "NOT_A_BACKHAND")

        assertEquals(PlayerFilters(), decodePlayerFilters(unknownValues))
    }

    @Test
    fun `unknown names are dropped while known names are kept`() {
        val mixedValues = listOf(
            "NOT_A_COUNTRY|COLOMBIA|",
            "FEMALE|NOT_A_GENDER",
            "LEFT",
            "",
            "false",
        )

        assertEquals(
            PlayerFilters(
                countries = setOf(Country.COLOMBIA),
                genders = setOf(PlayerGender.FEMALE),
                dominantHands = setOf(PlayerDominantHand.LEFT),
            ),
            decodePlayerFilters(mixedValues),
        )
    }
}
