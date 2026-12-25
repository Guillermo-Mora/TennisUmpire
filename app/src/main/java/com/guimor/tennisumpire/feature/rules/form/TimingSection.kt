package com.guimor.tennisumpire.feature.rules.form

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
        AnimatedVisibility(
            visible = uiState.sideChangesEnabled,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column {
                TimerRow(
                    label = stringResource(R.string.rule_changeover_break),
                    timer = uiState.timingRules.changeover,
                    timerKind = RuleTimerKind.CHANGEOVER,
                    onEvent = onEvent,
                )
                DefaultSpacer()
            }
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
    AnimatedVisibility(
        visible = timer.enabled,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                label = label,
            )
        }
    }
}

@Composable
private fun TimingSectionPreviewContent(uiState: EditOrNewRuleUiState) {
    MaterialTheme {
        Scaffold { paddingValues ->
            TimingSection(
                uiState = uiState,
                onEvent = {},
            )
        }
    }
}

@Preview(name = "Timing section - all enabled")
@Composable
private fun TimingSectionPreview() {
    TimingSectionPreviewContent(uiState = EditOrNewRuleUiState())
}

@Preview(name = "Timing section - mixed timers")
@Composable
private fun TimingSectionMixedTimersPreview() {
    TimingSectionPreviewContent(
        uiState = EditOrNewRuleUiState(
            timingRules = TimingRulesFormState(
                pointInterval = RuleTimerFormState(enabled = false, seconds = 25),
                changeover = RuleTimerFormState(enabled = true, seconds = 90),
                setBreak = RuleTimerFormState(enabled = false, seconds = 120),
            ),
        ),
    )
}

@Preview(name = "Timing section - hidden changeover")
@Composable
private fun TimingSectionHiddenChangeoverPreview() {
    TimingSectionPreviewContent(
        uiState = EditOrNewRuleUiState(
            sideChangesEnabled = false,
            timingRules = TimingRulesFormState(
                changeover = RuleTimerFormState(enabled = true, seconds = 90),
            ),
        ),
    )
}
