package com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_rule

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType.BEST_OF
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType.FIXED_QUANTITY
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import com.guimor.tennisumpire.room_database.rule.FakeRuleRepository
import com.guimor.tennisumpire.ui.components.form.FormInformativeText
import com.guimor.tennisumpire.ui.components.form.FormNumberPicker
import com.guimor.tennisumpire.ui.components.form.FormSingleChoiceSegmentedButtonRow
import com.guimor.tennisumpire.ui.components.form.FormSwitch
import com.guimor.tennisumpire.ui.components.form.FormTextField
import com.guimor.tennisumpire.ui.components.snackbar_host.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.components.snackbar_host.OperationSnackBarHost
import com.guimor.tennisumpire.ui.components.spacer.BigSpacer
import com.guimor.tennisumpire.ui.components.spacer.DefaultSpacer
import com.guimor.tennisumpire.ui.components.top_bar.MainTopAppBar
import com.guimor.tennisumpire.ui.components.top_bar.NavigateBackIconButton
import com.guimor.tennisumpire.ui.effects.UiEffect
import com.guimor.tennisumpire.ui.icons.assignmentIcon
import com.guimor.tennisumpire.ui.messages.UiMessageManager
import com.guimor.tennisumpire.ui.model.SegmentedButtonOption
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditOrNewRuleScreen(
    onNavigateBack: () -> Unit,
    editOrNewRuleViewModel: EditOrNewRuleViewModel,
    title: String,
    buttonText: String,
) {
    BackHandler {
        onNavigateBack()
    }
    val uiState by editOrNewRuleViewModel.uiState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val scope = rememberCoroutineScope()
    LaunchedEffect(editOrNewRuleViewModel) {
        editOrNewRuleViewModel.effects.collect { effect ->
            when (effect) {
                UiEffect.NavigateBack -> onNavigateBack()
            }
        }
    }
    val ruleSetsQuantityTypeOptions = listOf(
        SegmentedButtonOption(
            label = stringResource(R.string.best_of),
            value = BEST_OF
        ),
        SegmentedButtonOption(
            label = stringResource(R.string.fixed_quantity),
            value = FIXED_QUANTITY
        ),
    )
    val ruleNameRequester = remember { BringIntoViewRequester() }
    Scaffold(
        snackbarHost = {
            OperationSnackBarHost(snackBarHostState = LocalSnackbarHostState.current)
        },
        topBar = {
            MainTopAppBar(
                title = title,
                navigationIcon = {
                    NavigateBackIconButton(onNavigateBack = {
                        onNavigateBack()
                    })
                },
                scrollBehavior = scrollBehavior
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
                .verticalScroll(
                    state = rememberScrollState(),
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DefaultSpacer()
                RuleSection {
                    FormTextField(
                        formFieldData = uiState.ruleName,
                        icon = assignmentIcon,
                        onValueChange = editOrNewRuleViewModel::setRuleName,
                        label = stringResource(R.string.rule_name),
                        placeholder = stringResource(R.string.rule_name_placeholder),
                        required = true,
                        modifier = Modifier
                            .bringIntoViewRequester(ruleNameRequester)
                    )
                    DefaultSpacer()
                    FormSingleChoiceSegmentedButtonRow(
                        label = stringResource(R.string.rule_sets_quantity),
                        selectedOption = uiState.ruleSetsQuantityType,
                        options = ruleSetsQuantityTypeOptions,
                        onClick = editOrNewRuleViewModel::setSetsQuantityType,
                    )
                    DefaultSpacer()
                    FormNumberPicker(
                        value = uiState.ruleSetsQuantity,
                        onValueChange = editOrNewRuleViewModel::setSetsQuantity,
                        enabledRemove = RuleFormLimits.canDecrementSets(
                            value = uiState.ruleSetsQuantity,
                            type = uiState.ruleSetsQuantityType
                        ),
                        enabledAdd = RuleFormLimits.canIncrementSets(
                            value = uiState.ruleSetsQuantity,
                            type = uiState.ruleSetsQuantityType
                        ),
                        incrementQuantity = RuleFormLimits.setsStep(uiState.ruleSetsQuantityType),
                        decrementQuantity = RuleFormLimits.setsStep(uiState.ruleSetsQuantityType)
                    )
                    DefaultSpacer()
                }
                //Normal set rules
                HorizontalDivider()
                SetsSection(
                    isDecidingSet = false,
                    setRules = uiState.globalSetRules,
                    callbacks = editOrNewRuleViewModel.globalSetRulesCallbacks,
                )
                HorizontalDivider()
                RuleSection {
                    DefaultSpacer()
                    SectionHeaderText(stringResource(R.string.rule_deciding_set_rules))
                    DefaultSpacer()
                    FormSwitch(
                        label = stringResource(R.string.rule_deciding_set_rules_are_different),
                        checked = uiState.areDecidingSetRulesDifferent,
                        enabled = uiState.ruleSetsQuantityType == BEST_OF &&
                                uiState.ruleSetsQuantity > 1,
                        onCheckedChange = editOrNewRuleViewModel::setDecidingSet
                    )
                    DefaultSpacer()
                }
                //Deciding set rules
                HorizontalDivider()
                if (uiState.areDecidingSetRulesDifferent) {
                    SetsSection(
                        isDecidingSet = true,
                        setRules = uiState.decidingSetRules,
                        callbacks = editOrNewRuleViewModel.decidingSetRulesCallbacks,
                    )
                    HorizontalDivider()
                }
                BigSpacer()
                Button(
                    onClick = {
                        val firstError = editOrNewRuleViewModel.validateForm()
                        when (firstError) {
                            EditOrNewRuleRequestableFieldIDs.RULE_NAME -> {
                                scope.launch { ruleNameRequester.bringIntoView() }
                            }

                            else -> {}
                        }
                    }
                ) {
                    Text(buttonText)
                }
                DefaultSpacer()
            }
        }
    }
}

@Composable
private fun SectionHeaderText(
    text: String
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun RuleSection(
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .animateContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        content()
    }
}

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
private fun SetsSection(
    isDecidingSet: Boolean,
    setRules: SetRulesFormState,
    callbacks: SetRulesFormCallbacks,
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
            onClick = callbacks.onSetTypeChange,
        )
        DefaultSpacer()
        if (setRules.setType == RuleSetType.GAMES) {
            FormNumberPicker(
                value = setRules.gamesPerSet,
                onValueChange = callbacks.onGamesPerSetChange,
                label = stringResource(R.string.rule_games_per_set),
                enabledRemove = RuleFormLimits.canDecrementNumber(setRules.gamesPerSet),
                enabledAdd = RuleFormLimits.canIncrementNumber(setRules.gamesPerSet),
            )
            DefaultSpacer()
            FormSingleChoiceSegmentedButtonRow(
                label = stringResource(R.string.rule_set_decider_on_max_games_draw),
                selectedOption = setRules.setDecider,
                options = options.setDeciders,
                onClick = callbacks.onSetDeciderChange,
            )
            DefaultSpacer()
            FormSingleChoiceSegmentedButtonRow(
                label = stringResource(R.string.rule_serve_rotation),
                selectedOption = setRules.setsServerChangesOrder,
                options = options.servingOrders,
                onClick = callbacks.onSetsServerChangesOrderChange,
            )
            DefaultSpacer()
            FormNumberPicker(
                value = setRules.setsServerChangesQuantity,
                onValueChange = callbacks.onSetsServerChangesQuantityChange,
                enabledRemove = RuleFormLimits.canDecrementNumber(setRules.setsServerChangesQuantity),
                enabledAdd = RuleFormLimits.canIncrementNumber(setRules.setsServerChangesQuantity),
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
                onClick = callbacks.onGameDeuceChange,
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
                onValueChange = callbacks.onPointsPerTiebreakChange,
                label = stringResource(R.string.rule_points_per_tiebreak),
                enabledRemove = RuleFormLimits.canDecrementNumber(setRules.pointsPerTiebreak),
                enabledAdd = RuleFormLimits.canIncrementNumber(setRules.pointsPerTiebreak),
            )
            DefaultSpacer()
            FormSingleChoiceSegmentedButtonRow(
                label = stringResource(R.string.rule_tiebreak_decider_on_max_points_draw),
                selectedOption = setRules.tiebreakDecider,
                options = options.tiebreakDeciders,
                onClick = callbacks.onTiebreakDeciderChange,
            )
            DefaultSpacer()
            FormSingleChoiceSegmentedButtonRow(
                label = stringResource(R.string.rule_serve_rotation),
                selectedOption = setRules.tiebreaksServerChangesOrder,
                options = options.servingOrders,
                onClick = callbacks.onTiebreaksServerChangesOrderChange,
            )
            DefaultSpacer()
            FormNumberPicker(
                value = setRules.tiebreaksServerChangesQuantity,
                onValueChange = callbacks.onTiebreaksServerChangesQuantityChange,
                enabledRemove = RuleFormLimits.canDecrementNumber(setRules.tiebreaksServerChangesQuantity),
                enabledAdd = RuleFormLimits.canIncrementNumber(setRules.tiebreaksServerChangesQuantity),
            )
            DefaultSpacer()
        }
    }
}

@Composable
@Preview(
    heightDp = 3000
)
private fun EditOrNewRuleScreenPreview() {
    MaterialTheme {
        EditOrNewRuleScreen(
            onNavigateBack = {},
            editOrNewRuleViewModel = viewModel {
                EditOrNewRuleViewModel(
                    ruleRepository = FakeRuleRepository(),
                    uiMessageManager = UiMessageManager()
                )
            },
            title = "New Rule",
            buttonText = "Create rule"
        )
    }
}
