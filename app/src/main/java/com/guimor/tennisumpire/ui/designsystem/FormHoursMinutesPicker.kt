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

private const val MINUTES_PER_HOUR = 60
const val HOURS_WHEEL_ITEM_COUNT = 24
const val MINUTES_WHEEL_ITEM_COUNT = 60
const val MAX_MATCH_DURATION_MINUTES = 23 * MINUTES_PER_HOUR + 59

data class HoursMinutesValues(
    val hours: Int,
    val minutes: Int,
)

fun formatHoursMinutes(totalMinutes: Int): String {
    val clamped = totalMinutes.coerceIn(0, MAX_MATCH_DURATION_MINUTES)
    val hours = clamped / MINUTES_PER_HOUR
    val minutes = clamped % MINUTES_PER_HOUR
    return "%02d:%02d".format(Locale.ROOT, hours, minutes)
}

fun splitDurationMinutes(totalMinutes: Int): HoursMinutesValues {
    val clamped = totalMinutes.coerceIn(0, MAX_MATCH_DURATION_MINUTES)
    return HoursMinutesValues(
        hours = clamped / MINUTES_PER_HOUR,
        minutes = clamped % MINUTES_PER_HOUR,
    )
}

fun combineDurationMinutes(hours: Int, minutes: Int): Int =
    (hours * MINUTES_PER_HOUR + minutes).coerceIn(0, MAX_MATCH_DURATION_MINUTES)

fun isHoursMinutesConfirmable(totalMinutes: Int): Boolean =
    totalMinutes in 0..MAX_MATCH_DURATION_MINUTES

private fun formatWheelValue(index: Int): String = "%02d".format(Locale.ROOT, index)

@Composable
fun FormHoursMinutesPicker(
    totalMinutes: Int?,
    onMinutesChange: (Int?) -> Unit,
    label: String? = null,
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    val formattedDuration = totalMinutes?.let(::formatHoursMinutes)
        ?: stringResource(R.string.form_hours_minutes_picker_unset)
    val editDescription = stringResource(
        R.string.content_description_edit_match_duration,
        formattedDuration,
    )

    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        label?.let { label ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = label)
            }
            DefaultSpacer()
        }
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
    }

    if (showDialog) {
        HoursMinutesPickerDialog(
            initialMinutes = totalMinutes,
            heading = label ?: stringResource(R.string.form_hours_minutes_picker_title),
            onDismiss = { showDialog = false },
            onClear = {
                showDialog = false
                onMinutesChange(null)
            },
            onConfirm = { newMinutes ->
                showDialog = false
                onMinutesChange(newMinutes)
            },
        )
    }
}

@Composable
private fun HoursMinutesPickerDialog(
    initialMinutes: Int?,
    heading: String,
    onDismiss: () -> Unit,
    onClear: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val initialWheelValues = remember(initialMinutes) {
        splitDurationMinutes(initialMinutes ?: 0)
    }
    val hoursState = rememberScrollFieldState(
        itemCount = HOURS_WHEEL_ITEM_COUNT,
        index = initialWheelValues.hours,
    )
    val minutesState = rememberScrollFieldState(
        itemCount = MINUTES_WHEEL_ITEM_COUNT,
        index = initialWheelValues.minutes,
    )
    val pendingMinutes = combineDurationMinutes(
        hours = hoursState.targetOption,
        minutes = minutesState.targetOption,
    )
    val hoursDescription = stringResource(R.string.content_description_duration_hours)
    val minutesDescription = stringResource(R.string.content_description_duration_minutes)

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
                            state = hoursState,
                            contentDescription = hoursDescription,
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
                            state = minutesState,
                            contentDescription = minutesDescription,
                            modifier = Modifier
                                .width(100.dp)
                                .height(ScrollFieldDefaults.ScrollFieldHeight),
                            fieldAccessibilityDescription = ::formatWheelValue,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.Center) {
                        Text(
                            text = stringResource(R.string.form_hours_minutes_picker_hours),
                            modifier = Modifier.width(100.dp),
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = stringResource(R.string.form_hours_minutes_picker_minutes),
                            modifier = Modifier.width(100.dp),
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(text = stringResource(R.string.cancel))
                        }
                        TextButton(
                            onClick = onClear,
                            enabled = initialMinutes != null,
                        ) {
                            Text(text = stringResource(R.string.form_hours_minutes_picker_clear))
                        }
                        TextButton(
                            onClick = {
                                val selectedMinutes = combineDurationMinutes(
                                    hours = hoursState.targetOption,
                                    minutes = minutesState.targetOption,
                                )
                                if (isHoursMinutesConfirmable(selectedMinutes)) {
                                    onConfirm(selectedMinutes)
                                }
                            },
                            enabled = isHoursMinutesConfirmable(pendingMinutes),
                        ) {
                            Text(text = stringResource(R.string.ok))
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Hours and minutes pill")
@Composable
fun FormHoursMinutesPickerPreview() {
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
        ) {
            FormHoursMinutesPicker(
                totalMinutes = 135,
                onMinutesChange = {},
                label = stringResource(R.string.form_hours_minutes_picker_preview_label),
            )
        }
    }
}

@Preview(name = "Hours and minutes dialog")
@Composable
private fun FormHoursMinutesPickerDialogPreview() {
    MaterialTheme {
        HoursMinutesPickerDialog(
            initialMinutes = 135,
            heading = stringResource(R.string.form_hours_minutes_picker_preview_label),
            onDismiss = {},
            onClear = {},
            onConfirm = {},
        )
    }
}
