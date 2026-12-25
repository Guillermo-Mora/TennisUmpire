package com.guimor.tennisumpire.feature.rules.form

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.designsystem.DefaultSpacer
import com.guimor.tennisumpire.ui.designsystem.FormDurationPicker
import com.guimor.tennisumpire.ui.designsystem.FormSwitch

@Composable
fun TimingSection(
    uiState: EditOrNewRuleUiState,
    onEvent: (RuleFormEvent) -> Unit,
) {
    RuleSection {
        DefaultSpacer()
        SectionHeaderText(stringResource(R.string.rule_timing_title))
        DefaultSpacer()
        TimerRow(
            label = stringResource(R.string.rule_between_points),
            timer = uiState.timingRules.pointInterval,
            timerKind = RuleTimerKind.POINT_INTERVAL,
            onEvent = onEvent,
        )
        DefaultSpacer()
        FormSwitch(
            label = stringResource(R.string.rule_change_of_ends),
            checked = uiState.sideChangesEnabled,
            enabled = true,
            onCheckedChange = { value ->
                onEvent(
                    RuleFormEvent.OnTimingChange(
                        TimingEvent.OnSideChangesEnabledChange(value)
                    )
                )
            }
        )
        DefaultSpacer()
        if (uiState.sideChangesEnabled) {
            TimerRow(
                label = stringResource(R.string.rule_changeover_break),
                timer = uiState.timingRules.changeover,
                timerKind = RuleTimerKind.CHANGEOVER,
                onEvent = onEvent,
            )
            DefaultSpacer()
        }
        TimerRow(
            label = stringResource(R.string.rule_set_break),
            timer = uiState.timingRules.setBreak,
            timerKind = RuleTimerKind.SET_BREAK,
            onEvent = onEvent,
        )
        DefaultSpacer()
    }
}

@Composable
private fun TimerRow(
    label: String,
    timer: RuleTimerFormState,
    timerKind: RuleTimerKind,
    onEvent: (RuleFormEvent) -> Unit,
) {
    FormSwitch(
        label = label,
        checked = timer.enabled,
        enabled = true,
        onCheckedChange = { value ->
            onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerEnabledChange(timerKind, value)
                )
            )
        }
    )
    DefaultSpacer()
    FormDurationPicker(
        seconds = timer.seconds,
        onSecondsChange = { seconds ->
            onEvent(
                RuleFormEvent.OnTimingChange(
                    TimingEvent.OnTimerSecondsChange(timerKind, seconds)
                )
            )
        },
        minSeconds = RuleFormLimits.MIN_TIMER_SECONDS,
        maxSeconds = RuleFormLimits.MAX_TIMER_SECONDS,
        enabled = timer.enabled,
    )
}

@Preview
@Composable
private fun TimingSectionPreview() {
    MaterialTheme {
        Scaffold { paddingValues ->
            TimingSection(
                uiState = EditOrNewRuleUiState(),
                onEvent = {},
            )
        }
    }
}
