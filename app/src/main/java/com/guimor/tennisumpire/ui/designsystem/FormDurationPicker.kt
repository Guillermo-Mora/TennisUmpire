package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.addIcon
import com.guimor.tennisumpire.ui.icons.removeIcon
import java.util.Locale

private const val SECONDS_PER_MINUTE = 60

fun formatDurationMmSs(seconds: Int): String {
    val totalSeconds = seconds.coerceAtLeast(0)
    val minutes = totalSeconds / SECONDS_PER_MINUTE
    val remainingSeconds = totalSeconds % SECONDS_PER_MINUTE
    return "%02d:%02d".format(Locale.ROOT, minutes, remainingSeconds)
}

fun stepDurationSeconds(
    seconds: Int,
    deltaSeconds: Int,
    minSeconds: Int,
    maxSeconds: Int,
): Int = (seconds + deltaSeconds).coerceIn(minSeconds, maxSeconds)

@Composable
fun FormDurationPicker(
    seconds: Int,
    onSecondsChange: (Int) -> Unit,
    minSeconds: Int,
    maxSeconds: Int,
    label: String? = null,
    enabled: Boolean = true,
) {
    val canDecrease = enabled && seconds > minSeconds
    val canIncrease = enabled && seconds < maxSeconds
    fun step(deltaSeconds: Int) {
        onSecondsChange(
            stepDurationSeconds(
                seconds = seconds,
                deltaSeconds = deltaSeconds,
                minSeconds = minSeconds,
                maxSeconds = maxSeconds,
            )
        )
    }

    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        label?.let { label ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(text = label)
            }
            DefaultSpacer()
        }
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DurationPickerButton(
                        onValueChange = { step(-SECONDS_PER_MINUTE) },
                        icon = removeIcon,
                        contentDescription = stringResource(
                            R.string.content_description_decrease_minutes
                        ),
                        enabled = canDecrease,
                    )
                    Text(
                        text = formatDurationMmSs(seconds),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    DurationPickerButton(
                        onValueChange = { step(SECONDS_PER_MINUTE) },
                        icon = addIcon,
                        contentDescription = stringResource(
                            R.string.content_description_increase_minutes
                        ),
                        enabled = canIncrease,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DurationPickerButton(
                        onValueChange = { step(-1) },
                        icon = removeIcon,
                        contentDescription = stringResource(
                            R.string.content_description_decrease_seconds
                        ),
                        enabled = canDecrease,
                    )
                    DurationPickerButton(
                        onValueChange = { step(1) },
                        icon = addIcon,
                        contentDescription = stringResource(
                            R.string.content_description_increase_seconds
                        ),
                        enabled = canIncrease,
                    )
                }
            }
        }
    }
}

@Composable
private fun DurationPickerButton(
    onValueChange: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
) {
    IconButton(
        onClick = onValueChange,
        enabled = enabled,
        colors = IconButtonColors(
            containerColor = IconButtonDefaults.iconButtonColors().containerColor,
            contentColor = IconButtonDefaults.iconButtonColors().contentColor,
            disabledContainerColor = IconButtonDefaults.iconButtonColors().disabledContainerColor,
            disabledContentColor = IconButtonDefaults.iconButtonColors().disabledContentColor
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription
        )
    }
}

@Preview
@Composable
fun FormDurationPickerPreview() {
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
        ) {
            FormDurationPicker(
                seconds = 90,
                onSecondsChange = {},
                minSeconds = 1,
                maxSeconds = 3599,
                label = stringResource(R.string.form_duration_picker_preview_label),
            )
        }
    }
}
