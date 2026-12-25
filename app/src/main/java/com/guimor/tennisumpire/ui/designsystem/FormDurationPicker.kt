package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollField
import androidx.compose.material3.ScrollFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberScrollFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.guimor.tennisumpire.R
import java.util.Locale

private const val SECONDS_PER_MINUTE = 60
const val DURATION_WHEEL_ITEM_COUNT = 60
const val MAX_DURATION_SECONDS = 59 * SECONDS_PER_MINUTE + 59

data class DurationWheelValues(
    val minutes: Int,
    val seconds: Int,
)

fun formatDurationMmSs(seconds: Int): String {
    val totalSeconds = seconds.coerceAtLeast(0)
    val minutes = totalSeconds / SECONDS_PER_MINUTE
    val remainingSeconds = totalSeconds % SECONDS_PER_MINUTE
    return "%02d:%02d".format(Locale.ROOT, minutes, remainingSeconds)
}

fun splitDurationSeconds(seconds: Int): DurationWheelValues {
    val totalSeconds = seconds.coerceIn(0, MAX_DURATION_SECONDS)
    return DurationWheelValues(
        minutes = totalSeconds / SECONDS_PER_MINUTE,
        seconds = totalSeconds % SECONDS_PER_MINUTE,
    )
}

fun combineDurationWheelValues(minutes: Int, seconds: Int): Int =
    (minutes * SECONDS_PER_MINUTE + seconds).coerceIn(0, MAX_DURATION_SECONDS)

fun isDurationConfirmable(
    seconds: Int,
    minSeconds: Int,
    maxSeconds: Int,
): Boolean = seconds in minSeconds..maxSeconds

private fun formatWheelValue(index: Int): String = "%02d".format(Locale.ROOT, index)

@Composable
fun FormDurationPicker(
    seconds: Int,
    onSecondsChange: (Int) -> Unit,
    minSeconds: Int,
    maxSeconds: Int,
    label: String? = null,
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    val formattedDuration = formatDurationMmSs(seconds)
    val editDescription = stringResource(
        R.string.content_description_edit_duration,
        formattedDuration,
    )

    Surface(
        onClick = { showDialog = true },
        modifier = Modifier
            .widthIn(min = 48.dp)
            .heightIn(min = 48.dp)
            .semantics {
                role = Role.Button
                contentDescription = editDescription
            },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = formattedDuration,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }

    if (showDialog) {
        DurationPickerDialog(
            initialSeconds = seconds,
            minSeconds = minSeconds,
            maxSeconds = maxSeconds,
            heading = label ?: stringResource(R.string.form_duration_picker_title),
            onDismiss = { showDialog = false },
            onConfirm = { newSeconds ->
                showDialog = false
                onSecondsChange(newSeconds)
            },
        )
    }
}

@Composable
private fun DurationPickerDialog(
    initialSeconds: Int,
    minSeconds: Int,
    maxSeconds: Int,
    heading: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val initialWheelValues = remember(initialSeconds) { splitDurationSeconds(initialSeconds) }
    val minutesState = rememberScrollFieldState(
        itemCount = DURATION_WHEEL_ITEM_COUNT,
        index = initialWheelValues.minutes,
    )
    val secondsState = rememberScrollFieldState(
        itemCount = DURATION_WHEEL_ITEM_COUNT,
        index = initialWheelValues.seconds,
    )
    val pendingSeconds = combineDurationWheelValues(
        minutes = minutesState.targetOption,
        seconds = secondsState.targetOption,
    )
    val minutesDescription = stringResource(R.string.content_description_duration_minutes)
    val secondsDescription = stringResource(R.string.content_description_duration_seconds)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .wrapContentWidth()
                    .wrapContentHeight(),
                shape = MaterialTheme.shapes.large,
                tonalElevation = AlertDialogDefaults.TonalElevation,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        ScrollField(
                            state = minutesState,
                            contentDescription = minutesDescription,
                            modifier = Modifier
                                .width(100.dp)
                                .height(ScrollFieldDefaults.ScrollFieldHeight),
                            fieldAccessibilityDescription = ::formatWheelValue,
                        )
                        Text(
                            text = stringResource(R.string.form_duration_picker_separator),
                            modifier = Modifier.width(16.dp),
                            style = MaterialTheme.typography.displaySmall,
                            textAlign = TextAlign.Center,
                        )
                        ScrollField(
                            state = secondsState,
                            contentDescription = secondsDescription,
                            modifier = Modifier
                                .width(100.dp)
                                .height(ScrollFieldDefaults.ScrollFieldHeight),
                            fieldAccessibilityDescription = ::formatWheelValue,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.Center) {
                        Text(
                            text = stringResource(R.string.form_duration_picker_minutes),
                            modifier = Modifier.width(100.dp),
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = stringResource(R.string.form_duration_picker_seconds),
                            modifier = Modifier.width(100.dp),
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(text = stringResource(R.string.cancel))
                        }
                        TextButton(
                            onClick = {
                                val selectedSeconds = combineDurationWheelValues(
                                    minutes = minutesState.targetOption,
                                    seconds = secondsState.targetOption,
                                )
                                if (isDurationConfirmable(selectedSeconds, minSeconds, maxSeconds)) {
                                    onConfirm(selectedSeconds)
                                }
                            },
                            enabled = isDurationConfirmable(pendingSeconds, minSeconds, maxSeconds),
                        ) {
                            Text(text = stringResource(R.string.ok))
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Duration pill")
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

@Preview(name = "Duration dialog")
@Composable
private fun FormDurationPickerDialogPreview() {
    MaterialTheme {
        DurationPickerDialog(
            initialSeconds = 90,
            minSeconds = 1,
            maxSeconds = 3599,
            heading = stringResource(R.string.form_duration_picker_preview_label),
            onDismiss = {},
            onConfirm = {},
        )
    }
}
