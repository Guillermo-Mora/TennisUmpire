package com.guimor.tennisumpire.feature.players.form

import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Weight
import com.guimor.tennisumpire.ui.form.FormFieldData
import com.guimor.tennisumpire.ui.form.FormFieldDataType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class PlayerFormMapperTest {
    private val birthdate = LocalDate.of(1990, 1, 2)

    @Test
    fun `mapper keeps every field and normalizes numeric separators`() {
        val state = EditOrNewPlayerUiState(
            playerFirstName = FormFieldData(value = "Ana"),
            playerLastName = FormFieldData(value = "García"),
            playerBirthdate = FormFieldDataType(value = birthdate),
            playerHeight = FormFieldData(value = "1,83"),
            playerWeight = FormFieldData(value = "72.5"),
            playerCountry = Country.SPAIN,
            playerGender = PlayerGender.FEMALE,
            playerDominantHand = PlayerDominantHand.RIGHT,
            playerBackhand = PlayerBackhand.TWO_HANDED,
            favourite = true,
        )

        val player = PlayerFormMapper.toPlayer(
            uiState = state,
            playerUid = 7,
            playerPhotoPersistedUri = null,
        )

        assertEquals(7, player.uid)
        assertEquals("Ana", player.firstName)
        assertEquals("García", player.lastName)
        assertEquals(birthdate, player.birthdate)
        assertEquals(1.83f, player.height)
        assertEquals(72.5f, player.weight)
        assertEquals(Country.SPAIN, player.country)
        assertEquals(PlayerGender.FEMALE, player.gender)
        assertEquals(PlayerDominantHand.RIGHT, player.dominantHand)
        assertEquals(PlayerBackhand.TWO_HANDED, player.backhand)
        assertNull(player.photo)
        assertEquals(true, player.favourite)
    }

    @Test
    fun `imperial height and weight are converted to canonical units`() {
        val player = PlayerFormMapper.toPlayer(
            uiState = EditOrNewPlayerUiState(
                playerFirstName = FormFieldData(value = "Ana"),
                playerLastName = FormFieldData(value = "García"),
                playerHeight = FormFieldData(value = "6,01"),
                playerWeight = FormFieldData(value = "125.23"),
                heightFormat = Height.FEET,
                weightFormat = Weight.POUNDS,
            ),
            playerUid = null,
            playerPhotoPersistedUri = null,
        )

        assertEquals(6.01 * 0.3048, player.height!!.toDouble(), 0.0001)
        assertEquals(125.23 * 0.45359237, player.weight!!.toDouble(), 0.0001)
    }

    @Test
    fun `metric height with a dot keeps the stored value`() {
        val player = PlayerFormMapper.toPlayer(
            uiState = EditOrNewPlayerUiState(
                playerFirstName = FormFieldData(value = "Ana"),
                playerLastName = FormFieldData(value = "García"),
                playerHeight = FormFieldData(value = "1.85"),
                heightFormat = Height.METERS,
            ),
            playerUid = null,
            playerPhotoPersistedUri = null,
        )

        assertEquals(1.85f, player.height!!, 0.0001f)
    }

    @Test
    fun `new player uses uid zero`() {
        val player = PlayerFormMapper.toPlayer(
            uiState = EditOrNewPlayerUiState(
                playerFirstName = FormFieldData(value = "Ana"),
                playerLastName = FormFieldData(value = "García"),
            ),
            playerUid = null,
            playerPhotoPersistedUri = null,
        )

        assertEquals(0, player.uid)
    }

    @Test
    fun `empty numeric and optional values map to null`() {
        val player = PlayerFormMapper.toPlayer(
            uiState = EditOrNewPlayerUiState(
                playerFirstName = FormFieldData(value = "Ana"),
                playerLastName = FormFieldData(value = "García"),
                playerHeight = FormFieldData(value = ""),
                playerWeight = FormFieldData(value = ""),
                playerBirthdate = FormFieldDataType(value = null),
                playerCountry = null,
                playerGender = null,
                playerDominantHand = null,
                playerBackhand = null,
            ),
            playerUid = null,
            playerPhotoPersistedUri = null,
        )

        assertNull(player.birthdate)
        assertNull(player.height)
        assertNull(player.weight)
        assertNull(player.country)
        assertNull(player.gender)
        assertNull(player.dominantHand)
        assertNull(player.backhand)
        assertNull(player.photo)
        assertEquals(false, player.favourite)
    }
}
