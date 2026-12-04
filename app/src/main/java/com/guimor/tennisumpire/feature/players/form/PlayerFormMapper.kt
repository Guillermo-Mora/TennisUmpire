package com.guimor.tennisumpire.feature.players.form

import android.net.Uri
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.ui.form.getValueOrNull

object PlayerFormMapper {
    fun toPlayer(
        uiState: EditOrNewPlayerUiState,
        playerUid: Int?,
        playerPhotoPersistedUri: Uri?,
    ): Player = Player(
        uid = playerUid ?: 0,
        firstName = uiState.playerFirstName.value,
        lastName = uiState.playerLastName.value,
        birthdate = uiState.playerBirthdate.value,
        height = uiState.playerHeight.value.getValueOrNull()
            ?.replace(',', '.')?.toFloat(),
        weight = uiState.playerWeight.value.getValueOrNull()
            ?.replace(',', '.')?.toFloat(),
        country = uiState.playerCountry,
        gender = uiState.playerGender,
        dominantHand = uiState.playerDominantHand,
        backhand = uiState.playerBackhand,
        photo = playerPhotoPersistedUri,
        favourite = uiState.favourite
    )
}
