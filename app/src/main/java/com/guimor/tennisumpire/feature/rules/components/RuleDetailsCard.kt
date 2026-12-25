package com.guimor.tennisumpire.feature.rules.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleServerChangesOn
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.data.local.rule.RuleTimingRules
import com.guimor.tennisumpire.data.local.rule.SetRules
import com.guimor.tennisumpire.ui.designsystem.DetailsCard
import com.guimor.tennisumpire.ui.designsystem.DetailsCardEntry
import com.guimor.tennisumpire.ui.designsystem.TextOneLine
import com.guimor.tennisumpire.ui.designsystem.formatDurationMmSs

@Composable
fun RuleDetailsCard(
    rule: Rule?
) {
    DetailsCard {
        DetailsCardEntry(
            definition = stringResource(R.string.rule_name)
        ) {
            TextOneLine(rule?.name ?: "")
        }
        DetailsCardEntry(
            definition = stringResource(R.string.rule_sets_quantity)
        ) {
            val setsQuantity = rule?.setsQuantity ?: 0
            TextOneLine(
                when (rule?.setsQuantityType) {
                    RuleSetsQuantityType.BEST_OF -> pluralStringResource(
                        R.plurals.rule_sets_quantity_best_of,
                        setsQuantity,
                        setsQuantity
                    )

                    RuleSetsQuantityType.FIXED_QUANTITY -> pluralStringResource(
                        R.plurals.rule_sets_quantity_fixed,
                        setsQuantity,
                        setsQuantity
                    )

                    else -> ""
                }
            )
        }
    }
    DetailsCard {
        SetDetails(
            title = stringResource(R.string.rule_sets),
            setRules = rule?.setRules
        )
    }
    rule?.decidingSetRules?.let { decidingSetRules ->
        DetailsCard {
            SetDetails(
                title = stringResource(R.string.rule_deciding_set),
                setRules = decidingSetRules
            )
        }
    }
    rule?.let { rule ->
        DetailsCard {
            TimingDetails(rule = rule)
        }
    }
}

@Composable
private fun TimingDetails(rule: Rule) {
    val timing = rule.timingRules
    DetailsCardEntry(
        definition = stringResource(R.string.rule_timing_title),
        definitionFontWeight = FontWeight.SemiBold,
        definitionColor = MaterialTheme.colorScheme.primary
    )
    DetailsCardEntry(
        definition = stringResource(R.string.rule_change_of_ends)
    ) {
        TextOneLine(
            stringResource(
                if (rule.sideChangesEnabled) R.string.rule_side_changes_on
                else R.string.rule_side_changes_off
            )
        )
    }
    TimerDetailsEntry(
        definition = stringResource(R.string.rule_between_points),
        enabled = timing.pointIntervalEnabled,
        seconds = timing.pointIntervalSeconds,
    )
    if (rule.sideChangesEnabled) {
        TimerDetailsEntry(
            definition = stringResource(R.string.rule_changeover_break),
            enabled = timing.changeoverEnabled,
            seconds = timing.changeoverSeconds,
        )
    }
    TimerDetailsEntry(
        definition = stringResource(R.string.rule_set_break),
        enabled = timing.setBreakEnabled,
        seconds = timing.setBreakSeconds,
    )
}

@Composable
private fun TimerDetailsEntry(
    definition: String,
    enabled: Boolean,
    seconds: Int,
) {
    DetailsCardEntry(definition = definition) {
        TextOneLine(
            if (enabled) formatDurationMmSs(seconds)
            else stringResource(R.string.rule_timer_off)
        )
    }
}

@Composable
private fun SetDetails(
    title: String,
    setRules: SetRules?
) {
    val pointsPerTiebreak = setRules?.pointsPerTiebreak ?: 0
    val gamesPerSet = setRules?.gamesPerSet ?: 0
    DetailsCardEntry(
        definition = title,
        definitionFontWeight = FontWeight.SemiBold,
        definitionColor = MaterialTheme.colorScheme.primary
    )
    DetailsCardEntry(
        definition = stringResource(R.string.rule_set_type)
    ) {
        TextOneLine(
            when (setRules?.setType) {
                RuleSetType.TIEBREAK -> pluralStringResource(
                    R.plurals.rule_tiebreak_to_points,
                    pointsPerTiebreak,
                    pointsPerTiebreak
                )

                RuleSetType.GAMES -> pluralStringResource(
                    R.plurals.rule_set_to_games,
                    gamesPerSet,
                    gamesPerSet
                )

                else -> ""
            }
        )
    }
    setRules?.onGameDeuce?.let { onGameDeuce ->
        DetailsCardEntry(
            definition = stringResource(R.string.rule_on_game_deuce)
        ) {
            TextOneLine(stringResource(onGameDeuce.displayName))
        }
    }
    setRules?.setDecider?.let { setDecider ->
        DetailsCardEntry(
            definition = stringResource(R.string.rule_set_decider)
        ) {
            TextOneLine(
                when (setDecider) {
                    RuleSetDecider.TIEBREAK -> pluralStringResource(
                        R.plurals.rule_tiebreak_to_points,
                        pointsPerTiebreak,
                        pointsPerTiebreak
                    )

                    RuleSetDecider.TWO_GAMES_DIFFERENCE -> stringResource(setDecider.displayName)
                }
            )
        }
    }
    setRules?.tiebreakStartsOn?.let { tiebreakStartsOn ->
        DetailsCardEntry(
            definition = stringResource(R.string.rule_tiebreak_starts_on_details)
        ) {
            TextOneLine(
                if (tiebreakStartsOn == gamesPerSet)
                    stringResource(
                        R.string.rule_tiebreak_starts_on_games_score,
                        tiebreakStartsOn,
                        tiebreakStartsOn
                    )
                else
                    stringResource(
                        R.string.rule_tiebreak_starts_on_custom_games,
                        tiebreakStartsOn,
                        tiebreakStartsOn
                    )
            )
        }
    }
    setRules?.setsServerChangesOn?.let { setsServerChangesOn ->
        DetailsCardEntry(
            definition = stringResource(R.string.rule_sets_serving_order)
        ) {
            val quantity = setsServerChangesOn.quantity
            TextOneLine(
                when (setsServerChangesOn) {
                    is RuleServerChangesOn.EveryQuantity -> stringResource(
                        R.string.rule_serving_order_every_quantity,
                        quantity
                    )

                    is RuleServerChangesOn.OneThenEveryQuantity -> stringResource(
                        R.string.rule_serving_order_one_then_every_quantity,
                        quantity
                    )
                }
            )
        }
    }
    setRules?.tiebreakDecider?.let { tiebreakDecider ->
        DetailsCardEntry(
            definition = stringResource(R.string.rule_tiebreak_decider)
        ) {
            TextOneLine(stringResource(tiebreakDecider.displayName))
        }
    }
    setRules?.tiebreaksServerChangesOn?.let { tiebreaksServerChangesOn ->
        DetailsCardEntry(
            definition = stringResource(R.string.rule_tiebreak_serving_order)
        ) {
            val quantity = tiebreaksServerChangesOn.quantity
            TextOneLine(
                when (tiebreaksServerChangesOn) {
                    is RuleServerChangesOn.EveryQuantity -> stringResource(
                        R.string.rule_serving_order_every_quantity,
                        quantity
                    )

                    is RuleServerChangesOn.OneThenEveryQuantity -> stringResource(
                        R.string.rule_serving_order_one_then_every_quantity,
                        quantity
                    )
                }
            )
        }
    }
}

@Composable
@Preview(
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
private fun RuleDetailsCardPreview() {
    MaterialTheme {
        Scaffold { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(paddingValues)
            ) {
                RuleDetailsCard(
                    rule = Rule(
                        uid = 1,
                        name = "Demo rule",
                        setsQuantityType = RuleSetsQuantityType.FIXED_QUANTITY,
                        setsQuantity = 3,
                        setRules = SetRules(
                            setType = RuleSetType.GAMES,
                            gamesPerSet = 6,
                            onGameDeuce = RuleOnGameDeuce.GOLDEN_POINT,
                            setDecider = RuleSetDecider.TIEBREAK,
                            tiebreakStartsOn = 4,
                            pointsPerTiebreak = 7,
                            tiebreakDecider = RuleTiebreakDecider.GOLDEN_POINT,
                        ),
                        decidingSetRules = SetRules(
                            setType = RuleSetType.TIEBREAK,
                            setsServerChangesOn = null,
                            onGameDeuce = null,
                            setDecider = null,
                            pointsPerTiebreak = 7,
                            tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE
                        ),
                        sideChangesEnabled = true,
                        timingRules = RuleTimingRules(
                            pointIntervalEnabled = true,
                            pointIntervalSeconds = 25,
                            changeoverEnabled = true,
                            changeoverSeconds = 90,
                            setBreakEnabled = true,
                            setBreakSeconds = 120,
                        )
                    )
                )
            }
        }
    }
}
