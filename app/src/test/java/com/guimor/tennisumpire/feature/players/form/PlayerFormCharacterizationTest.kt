package com.guimor.tennisumpire.feature.players.form

import android.net.Uri
import androidx.paging.PagingSource
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.data.local.player.PlayerDao
import com.guimor.tennisumpire.data.local.player.PlayerRepositoryImpl
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.domain.validation.ValidationError
import com.guimor.tennisumpire.ui.form.FormFieldData
import com.guimor.tennisumpire.ui.form.FormFieldDataType
import com.guimor.tennisumpire.ui.message.UiMessageManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PlayerFormCharacterizationTest {
    private val emptyDao = object : PlayerDao {
        override fun getAllPlayers(): PagingSource<Int, Player> =
            throw UnsupportedOperationException("Not used in this test")

        override suspend fun insertPlayer(player: Player) =
            throw UnsupportedOperationException("Not used in this test")

        override suspend fun getPlayer(playerUid: Int): Player =
            throw UnsupportedOperationException("Not used in this test")

        override fun getPlayerFlow(playerUid: Int): Flow<Player?> =
            throw UnsupportedOperationException("Not used in this test")

        override suspend fun deletePlayer(playerUid: Int): Int =
            throw UnsupportedOperationException("Not used in this test")

        override suspend fun editPlayer(player: Player) =
            throw UnsupportedOperationException("Not used in this test")

        override suspend fun toggleAddPlayerToFavourites(playerUid: Int) =
            throw UnsupportedOperationException("Not used in this test")
    }

    private fun viewModel() = EditOrNewPlayerViewModel(
        playerRepository = PlayerRepositoryImpl(playerDao = emptyDao),
        uiMessageManager = UiMessageManager()
    )

    @Test
    fun `first and last name are required and keep their existing error`() {
        val viewModel = viewModel()

        assertTrue(viewModel.validatePlayerFirstName())
        assertTrue(viewModel.validatePlayerLastName())
        assertEquals(ValidationError.IS_REQUIRED, viewModel.uiState.value.playerFirstName.error)
        assertEquals(ValidationError.IS_REQUIRED, viewModel.uiState.value.playerLastName.error)
    }

    @Test
    fun `height and weight are optional and accept the empty value`() {
        val viewModel = viewModel()

        assertFalse(viewModel.validatePlayerHeight())
        assertFalse(viewModel.validatePlayerWeight())
        assertNull(viewModel.uiState.value.playerHeight.error)
        assertNull(viewModel.uiState.value.playerWeight.error)
    }

    @Test
    fun `player mapper keeps every field and normalizes numeric separators`() {
        val viewModel = viewModel()
        val stateField = EditOrNewPlayerViewModel::class.java
            .getDeclaredField("_uiState")
            .apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val state = stateField.get(viewModel) as MutableStateFlow<EditOrNewPlayerUiState>
        val birthdate = LocalDate.of(1990, 1, 2)
        state.value = EditOrNewPlayerUiState(
            playerFirstName = FormFieldData(value = "Ana"),
            playerLastName = FormFieldData(value = "García"),
            playerBirthdate = FormFieldDataType(value = birthdate),
            playerHeight = FormFieldData(value = "1,83"),
            playerWeight = FormFieldData(value = "72.5"),
            playerGender = PlayerGender.FEMALE,
            playerDominantHand = PlayerDominantHand.RIGHT,
            playerBackhand = PlayerBackhand.TWO_HANDED,
            favourite = true
        )

        val mapper = EditOrNewPlayerViewModel::class.java
            .getDeclaredMethod("createPlayer", Uri::class.java)
            .apply { isAccessible = true }
        val player = mapper.invoke(viewModel, null) as Player

        assertEquals("Ana", player.firstName)
        assertEquals("García", player.lastName)
        assertEquals(birthdate, player.birthdate)
        assertEquals(1.83f, player.height)
        assertEquals(72.5f, player.weight)
        assertEquals(PlayerGender.FEMALE, player.gender)
        assertEquals(PlayerDominantHand.RIGHT, player.dominantHand)
        assertEquals(PlayerBackhand.TWO_HANDED, player.backhand)
        assertNull(player.photo)
        assertTrue(player.favourite)
    }
}
