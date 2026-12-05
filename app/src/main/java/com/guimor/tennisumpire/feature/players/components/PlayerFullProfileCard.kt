package com.guimor.tennisumpire.feature.players.components

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.measurement.MeasurementFormatter
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Weight
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.ui.designsystem.DetailsCard
import com.guimor.tennisumpire.ui.designsystem.DetailsCardEntry
import com.guimor.tennisumpire.ui.designsystem.TextOneLine
import com.guimor.tennisumpire.ui.icons.femaleIcon
import com.guimor.tennisumpire.ui.icons.maleIcon
import com.guimor.tennisumpire.ui.icons.pan_toolIcon
import com.guimor.tennisumpire.ui.icons.sign_languageIcon
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter

@Composable
fun PlayerFullProfileCard(
    player: Player?,
    heightFormat: Height,
    weightFormat: Weight,
) {
    val locale = LocalConfiguration.current.locales[0]
    DetailsCard {
        DetailsCardEntry(
            definition = stringResource(R.string.player_full_name)
        ) {
            PlayerName(
                firstName = player?.firstName,
                lastName = player?.lastName,
                short = false
            )
        }
        player?.gender?.let { gender ->
            DetailsCardEntry(
                definition = stringResource(R.string.player_gender)
            ) {
                Icon(
                    imageVector = if (gender == PlayerGender.MALE) maleIcon else femaleIcon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                TextOneLine(stringResource(gender.displayName))
            }
        }
        player?.country?.let { country ->
            DetailsCardEntry(
                definition = stringResource(R.string.player_country)
            ) {
                Box(
                    modifier = Modifier
                        .size(15.dp)
                ) {
                    Image(
                        painter = painterResource(country.flag),
                        contentDescription = stringResource(R.string.content_description_country),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
                TextOneLine(stringResource(country.displayName))
            }
        }
        player?.birthdate?.let { birthdate ->
            DetailsCardEntry(
                definition = stringResource(R.string.player_age)
            ) {
                PlayerAge(
                    birthdate = birthdate,
                    showBirthdate = true,
                    showIcon = false
                )
            }
        }
        player?.height?.let { height ->
            DetailsCardEntry(
                definition = stringResource(R.string.player_height)
            ) {
                TextOneLine(
                    stringResource(
                        R.string.measurement_value_with_unit,
                        MeasurementFormatter.format(
                            heightFormat.fromCanonical(height.toDouble()),
                            locale
                        ),
                        stringResource(heightFormat.symbol)
                    )
                )
            }
        }
        player?.weight?.let { weight ->
            DetailsCardEntry(
                definition = stringResource(R.string.player_weight)
            ) {
                TextOneLine(
                    stringResource(
                        R.string.measurement_value_with_unit,
                        MeasurementFormatter.format(
                            weightFormat.fromCanonical(weight.toDouble()),
                            locale
                        ),
                        stringResource(weightFormat.symbol)
                    )
                )
            }
        }
        player?.dominantHand?.let { dominantHand ->
            DetailsCardEntry(
                definition = stringResource(R.string.player_dominant_hand)
            ) {
                Icon(
                    imageVector = pan_toolIcon,
                    modifier = if (dominantHand == PlayerDominantHand.LEFT)
                        Modifier.scale(scaleX = -1f, scaleY = 1f).size(18.dp)
                    else Modifier.size(18.dp),
                    contentDescription = null,
                )
                TextOneLine(stringResource(dominantHand.displayName))
            }
        }
        player?.backhand?.let { backhand ->
            DetailsCardEntry(
                definition = stringResource(R.string.player_backhand)
            ) {
                Icon(
                    imageVector = if (backhand == PlayerBackhand.TWO_HANDED) sign_languageIcon
                    else pan_toolIcon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(18.dp)
                )
                TextOneLine(stringResource(backhand.displayName))
            }
        }
    }
}

@Composable
@Preview(
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
private fun PlayerFullProfileCardPreview() {
    MaterialTheme {
        Scaffold { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(paddingValues)
            ) {
                PlayerFullProfileCard(
                    heightFormat = Height.METERS,
                    weightFormat = Weight.KILOGRAMS,
                    player = Player(
                        uid = 200,
                        firstName = "SDKLFSJFKLDSJ LSDKJFKLSDJFDSLKFJDLKSJDFSLKFJSDLK FSDLKFDJSKLFJDSLKFSJLFSKJFSLKJLKJLKJLKJ",
                        lastName = "SEKLRFJD FLKDSJFLKDSF DSKLFJSLKDJFDSLKSDJFLKSDJFSDLKSFJDLKSFJFDSKLJSFDKLJ",
                        birthdate = LocalDate.of(2005, 10, 27),
                        height = 1.83f,
                        weight = 68.4f,
                        country = null,
                        gender = PlayerGender.MALE,
                        dominantHand = PlayerDominantHand.LEFT,
                        backhand = PlayerBackhand.ONE_HANDED,
                        photo = null,
                        favourite = false
                    ),
                )
            }
        }
    }
}

@Composable
@Preview(name = "PlayerFullProfileCard imperial")
private fun PlayerFullProfileCardImperialPreview() {
    MaterialTheme {
        Scaffold { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(paddingValues)
            ) {
                PlayerFullProfileCard(
                    heightFormat = Height.FEET,
                    weightFormat = Weight.POUNDS,
                    player = Player(
                        uid = 201,
                        firstName = "Nina",
                        lastName = "Larsson",
                        birthdate = LocalDate.of(2005, 10, 27),
                        height = 1.83f,
                        weight = 68.4f,
                        country = null,
                        gender = PlayerGender.FEMALE,
                        dominantHand = PlayerDominantHand.RIGHT,
                        backhand = PlayerBackhand.TWO_HANDED,
                        photo = null,
                        favourite = true
                    ),
                )
            }
        }
    }
}