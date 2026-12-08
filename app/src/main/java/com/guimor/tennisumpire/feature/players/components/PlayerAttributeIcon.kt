package com.guimor.tennisumpire.feature.players.components

import androidx.compose.ui.graphics.vector.ImageVector
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.ui.designsystem.FilterChipIcon
import com.guimor.tennisumpire.ui.icons.femaleIcon
import com.guimor.tennisumpire.ui.icons.maleIcon
import com.guimor.tennisumpire.ui.icons.pan_toolIcon
import com.guimor.tennisumpire.ui.icons.sign_languageIcon

/**
 * Icon used to present a player attribute value. The left dominant hand uses the same hand icon
 * as the right one, flipped horizontally. Keeping the mapping here stops the player form and the
 * filter chips from drifting apart.
 */
data class PlayerAttributeIcon(
    val imageVector: ImageVector,
    val mirrorHorizontally: Boolean = false,
)

val PlayerGender.attributeIcon: PlayerAttributeIcon
    get() = when (this) {
        PlayerGender.MALE -> PlayerAttributeIcon(imageVector = maleIcon)
        PlayerGender.FEMALE -> PlayerAttributeIcon(imageVector = femaleIcon)
    }

val PlayerDominantHand.attributeIcon: PlayerAttributeIcon
    get() = when (this) {
        PlayerDominantHand.LEFT -> PlayerAttributeIcon(
            imageVector = pan_toolIcon,
            mirrorHorizontally = true,
        )

        PlayerDominantHand.RIGHT -> PlayerAttributeIcon(imageVector = pan_toolIcon)
    }

val PlayerBackhand.attributeIcon: PlayerAttributeIcon
    get() = when (this) {
        PlayerBackhand.ONE_HANDED -> PlayerAttributeIcon(imageVector = pan_toolIcon)
        PlayerBackhand.TWO_HANDED -> PlayerAttributeIcon(imageVector = sign_languageIcon)
    }

/**
 * Adapts the player-specific icon to the shared filter chip group.
 */
fun PlayerAttributeIcon.toFilterChipIcon(): FilterChipIcon =
    FilterChipIcon(
        imageVector = imageVector,
        mirrorHorizontally = mirrorHorizontally,
    )
