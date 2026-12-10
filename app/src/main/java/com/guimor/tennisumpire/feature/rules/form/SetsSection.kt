package com.guimor.tennisumpire.feature.rules.form

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import com.guimor.tennisumpire.ui.designsystem.DefaultSpacer
import com.guimor.tennisumpire.ui.designsystem.FormInformativeText
import com.guimor.tennisumpire.ui.designsystem.FormNumberPicker
import com.guimor.tennisumpire.ui.designsystem.FormSingleChoiceSegmentedButtonRow
import com.guimor.tennisumpire.ui.form.SegmentedButtonOption

private data class SetRulesOptions(
    val setTypes: List<SegmentedButtonOption<RuleSetType>>,
    val setDeciders: List<SegmentedButtonOption<RuleSetDecider>>,
    val onGameDeuces: List<SegmentedButtonOption<RuleOnGameDeuce>>,
    val tiebreakDeciders: List<SegmentedButtonOption<RuleTiebreakDecider>>,
    val servingOrders: List<SegmentedButtonOption<ServerChangesOrder>>,
)

@Composable
private fun setRulesOptions(): SetRulesOptions = SetRulesOptions(
    setTypes = listOf(
        SegmentedButtonOption(
            label = stringResource(RuleSetType.GAMES.displayName),
            value = RuleSetType.GAMES
        ),
        SegmentedButtonOption(
            label = stringResource(RuleSetType.TIEBREAK.displayName),
            value = RuleSetType.TIEBREAK
        ),
    ),
    setDeciders = listOf(
        SegmentedButtonOption(
            label = stringResource(RuleSetDecider.TIEBREAK.displayName),
            value = RuleSetDecider.TIEBREAK
        ),
        SegmentedButtonOption(
            label = stringResource(RuleSetDecider.TWO_GAMES_DIFFERENCE.displayName),
            value = RuleSetDecider.TWO_GAMES_DIFFERENCE
        ),
    ),
    onGameDeuces = listOf(
        SegmentedButtonOption(
            label = stringResource(RuleOnGameDeuce.ADVANTAGE.displayName),
            value = RuleOnGameDeuce.ADVANTAGE
        ),
        SegmentedButtonOption(
            label = stringResource(RuleOnGameDeuce.GOLDEN_POINT.displayName),
            value = RuleOnGameDeuce.GOLDEN_POINT
        ),
        SegmentedButtonOption(
            label = stringResource(RuleOnGameDeuce.STAR_POINT.displayName),
            value = RuleOnGameDeuce.STAR_POINT
        ),
    ),
    tiebreakDeciders = listOf(
        SegmentedButtonOption(
            label = stringResource(RuleTiebreakDecider.TWO_POINTS_DIFFERENCE.displayName),
            value = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE
        ),
        SegmentedButtonOption(
            label = stringResource(RuleTiebreakDecider.GOLDEN_POINT.displayName),
            value = RuleTiebreakDecider.GOLDEN_POINT
        ),
    ),
    servingOrders = listOf(
        SegmentedButtonOption(
            label = stringResource(R.string.rule_serving_order_every_n),
            value = ServerChangesOrder.EVERY_QUANTITY
        ),
        SegmentedButtonOption(
            label = stringResource(R.string.rule_serving_order_one_then_every_n),
            value = ServerChangesOrder.ONE_THEN_EVERY_QUANTITY
        ),
    ),
)

@Composable
fun SetsSection(
    isDecidingSet: Boolean,
    setRules: SetRulesFormState,
    onEvent: (SetRulesEvent) -> Unit,
) {
    fun stringValue(common: String, deciding: String) = if (isDecidingSet) deciding else common
    val options = setRulesOptions()
    RuleSection {
        DefaultSpacer()
        SectionHeaderText(
            stringValue(
                common = stringResource(R.string.rule_sets_rules),
                deciding = stringResource(R.string.rule_deciding_set_sets_rules)
            )
        )
        DefaultSpacer()
        FormSingleChoiceSegmentedButtonRow(
            label = stringResource(R.string.rule_sets_type),
            selectedOption = setRules.setType,
            options = options.setTypes,
            onClick = { onEvent(SetRulesEvent.OnSetTypeChange(it)) },
        )
        DefaultSpacer()
        if (setRules.setType == RuleSetType.GAMES) {
            FormNumberPicker(
                value = setRules.gamesPerSet,
                onValueChange = { onEvent(SetRulesEvent.OnGamesPerSetChange(it)) },
                label = stringResource(R.string.rule_games_per_set),
                enabledRemove = RuleFormLimits.canDecrementNumber(setRules.gamesPerSet),
                enabledAdd = RuleFormLimits.canIncrementGamesPerSet(setRules.gamesPerSet),
            )
            DefaultSpacer()
            FormSingleChoiceSegmentedButtonRow(
                label = stringResource(R.string.rule_set_decider_on_max_games_draw),
                selectedOption = setRules.setDecider,
                options = options.setDeciders,
                onClick = { onEvent(SetRulesEvent.OnSetDeciderChange(it)) },
            )
            DefaultSpacer()
            if (setRules.showsTiebreakStart) {
                FormSingleChoiceSegmentedButtonRow(
                    label = stringResource(R.string.rule_tiebreak_starts_on),
                    selectedOption = setRules.tiebreakStartsOnOption,
                    options = listOf(
                        SegmentedButtonOption(
                            label = stringResource(
                                R.string.rule_tiebreak_starts_on_games_score,
                                setRules.gamesPerSet,
                                setRules.gamesPerSet
                            ),
                            value = TiebreakStartsOnOption.MAXIMUM_GAMES_DRAW
                        ),
                        SegmentedButtonOption(
                            label =
                                if (setRules.tiebreakStartsOnOption ==
                                    TiebreakStartsOnOption.CUSTOM
                                ) stringResource(
                                    R.string.rule_tiebreak_starts_on_custom_games,
                                    setRules.tiebreakStartsOnGames,
                                    setRules.tiebreakStartsOnGames
                                )
                                else stringResource(R.string.rule_tiebreak_starts_on_custom),
                            value = TiebreakStartsOnOption.CUSTOM
                        ),
                    ),
                    onClick = { onEvent(SetRulesEvent.OnTiebreakStartsOnOptionChange(it)) },
                )
                if (setRules.tiebreakStartsOnOption == TiebreakStartsOnOption.CUSTOM) {
                    DefaultSpacer()
                    FormNumberPicker(
                        value = setRules.tiebreakStartsOnGames,
                        onValueChange = { onEvent(SetRulesEvent.OnTiebreakStartsOnGamesChange(it)) },
                        label = stringResource(R.string.rule_tiebreak_starts_on_games),
                        enabledRemove = RuleFormLimits.canDecrementNumber(setRules.tiebreakStartsOnGames),
                        enabledAdd = RuleFormLimits.canIncrementTiebreakStartsOn(setRules.tiebreakStartsOnGames),
                    )
                }
                DefaultSpacer()
            }
            FormSingleChoiceSegmentedButtonRow(
                label = stringResource(R.string.rule_serve_rotation),
                selectedOption = setRules.setsServerChangesOrder,
                options = options.servingOrders,
                onClick = { onEvent(SetRulesEvent.OnSetsServerChangesOrderChange(it)) },
            )
            DefaultSpacer()
            FormNumberPicker(
                value = setRules.setsServerChangesQuantity,
                onValueChange = { onEvent(SetRulesEvent.OnSetsServerChangesQuantityChange(it)) },
                enabledRemove = RuleFormLimits.canDecrementNumber(setRules.setsServerChangesQuantity),
                enabledAdd = RuleFormLimits.canIncrementServerChangesQuantity(setRules.setsServerChangesQuantity),
            )
            DefaultSpacer()
        }
    }
    if (setRules.setType == RuleSetType.GAMES) {
        HorizontalDivider()
        RuleSection {
            DefaultSpacer()
            SectionHeaderText(
                stringValue(
                    common = stringResource(R.string.rule_games_rules),
                    deciding = stringResource(R.string.rule_deciding_set_games_rules)
                )
            )
            DefaultSpacer()
            FormSingleChoiceSegmentedButtonRow(
                label = stringResource(R.string.rule_on_40_40),
                selectedOption = setRules.onGameDeuce,
                options = options.onGameDeuces,
                onClick = { onEvent(SetRulesEvent.OnGameDeuceChange(it)) },
            )
            DefaultSpacer()
            FormInformativeText(
                title = stringResource(R.string.rule_how_they_work),
                text = stringResource(R.string.rule_how_they_work_body)
            )
            DefaultSpacer()
        }
    }
    if (setRules.setDecider == RuleSetDecider.TIEBREAK
        || setRules.setType == RuleSetType.TIEBREAK
    ) {
        HorizontalDivider()
        RuleSection {
            DefaultSpacer()
            SectionHeaderText(
                stringValue(
                    common = stringResource(R.string.rule_tiebreaks_rules),
                    deciding = stringResource(R.string.rule_deciding_set_tiebreak_rules)
                )
            )
            DefaultSpacer()
            FormNumberPicker(
                value = setRules.pointsPerTiebreak,
                onValueChange = { onEvent(SetRulesEvent.OnPointsPerTiebreakChange(it)) },
                label = stringResource(R.string.rule_points_per_tiebreak),
                enabledRemove = RuleFormLimits.canDecrementNumber(setRules.pointsPerTiebreak),
                enabledAdd = RuleFormLimits.canIncrementPointsPerTiebreak(setRules.pointsPerTiebreak),
            )
            DefaultSpacer()
            FormSingleChoiceSegmentedButtonRow(
                label = stringResource(R.string.rule_tiebreak_decider_on_max_points_draw),
                selectedOption = setRules.tiebreakDecider,
                options = options.tiebreakDeciders,
                onClick = { onEvent(SetRulesEvent.OnTiebreakDeciderChange(it)) },
            )
            DefaultSpacer()
            FormSingleChoiceSegmentedButtonRow(
                label = stringResource(R.string.rule_serve_rotation),
                selectedOption = setRules.tiebreaksServerChangesOrder,
                options = options.servingOrders,
                onClick = { onEvent(SetRulesEvent.OnTiebreaksServerChangesOrderChange(it)) },
            )
            DefaultSpacer()
            FormNumberPicker(
                value = setRules.tiebreaksServerChangesQuantity,
                onValueChange = { onEvent(SetRulesEvent.OnTiebreaksServerChangesQuantityChange(it)) },
                enabledRemove = RuleFormLimits.canDecrementNumber(setRules.tiebreaksServerChangesQuantity),
                enabledAdd = RuleFormLimits.canIncrementServerChangesQuantity(setRules.tiebreaksServerChangesQuantity),
            )
            DefaultSpacer()
        }
    }
}
