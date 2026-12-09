package com.guimor.tennisumpire.feature.rules.list.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.rule.DecidingSetMode
import com.guimor.tennisumpire.domain.model.rule.RuleFilters
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import com.guimor.tennisumpire.feature.rules.list.RuleFiltersSaver
import com.guimor.tennisumpire.ui.designsystem.FilterChipGroup
import com.guimor.tennisumpire.ui.designsystem.FilterSheetSection
import com.guimor.tennisumpire.ui.designsystem.FilterSheetShell
import com.guimor.tennisumpire.ui.designsystem.SmallSpacer
import com.guimor.tennisumpire.ui.icons.closeIcon
import com.guimor.tennisumpire.ui.icons.starFilledIcon
import com.guimor.tennisumpire.ui.icons.starIcon

/**
 * Modal sheet that edits a draft of the rule filters. Applying commits the draft; cancelling or
 * dismissing discards it. Reset clears the draft in place and never commits.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleFiltersSheet(
    appliedFilters: RuleFilters,
    onApply: (RuleFilters) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by rememberSaveable(appliedFilters, stateSaver = RuleFiltersSaver) {
        mutableStateOf(appliedFilters)
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        RuleFiltersSheetContent(
            draft = draft,
            onDraftChange = { filters -> draft = filters },
            onApply = { onApply(draft) },
            onCancel = onDismiss,
        )
    }
}

/**
 * Sheet body separated from the modal container so it can be previewed at phone and tablet
 * widths. The favourites-only chip is the last section, right above the action buttons.
 */
@Composable
internal fun RuleFiltersSheetContent(
    draft: RuleFilters,
    onDraftChange: (RuleFilters) -> Unit,
    onApply: () -> Unit,
    onCancel: () -> Unit,
) {
    FilterSheetShell(
        title = stringResource(R.string.rule_filters_title),
        onCancel = onCancel,
        onReset = { onDraftChange(RuleFilters()) },
        resetEnabled = draft.isActive,
        onApply = onApply,
    ) {
        FilterChipGroup(
            title = stringResource(R.string.rule_sets_type),
            options = RuleSetsQuantityType.entries,
            selectedOptions = draft.setsQuantityTypes,
            optionLabel = { type -> stringResource(type.displayName) },
            onToggle = { type ->
                onDraftChange(
                    draft.copy(setsQuantityTypes = draft.setsQuantityTypes.toggle(type))
                )
            },
        )
        HorizontalDivider()
        FilterChipGroup(
            title = stringResource(R.string.rule_set_type),
            options = RuleSetType.entries,
            selectedOptions = draft.setTypes,
            optionLabel = { type -> stringResource(type.displayName) },
            onToggle = { type ->
                onDraftChange(draft.copy(setTypes = draft.setTypes.toggle(type)))
            },
        )
        HorizontalDivider()
        FilterChipGroup(
            title = stringResource(R.string.rule_set_decider),
            options = RuleSetDecider.entries,
            selectedOptions = draft.setDeciders,
            optionLabel = { decider -> stringResource(decider.displayName) },
            onToggle = { decider ->
                onDraftChange(draft.copy(setDeciders = draft.setDeciders.toggle(decider)))
            },
        )
        HorizontalDivider()
        FilterChipGroup(
            title = stringResource(R.string.rule_on_game_deuce),
            options = RuleOnGameDeuce.entries,
            selectedOptions = draft.onGameDeuces,
            optionLabel = { deuce -> stringResource(deuce.displayName) },
            onToggle = { deuce ->
                onDraftChange(draft.copy(onGameDeuces = draft.onGameDeuces.toggle(deuce)))
            },
        )
        HorizontalDivider()
        FilterChipGroup(
            title = stringResource(R.string.rule_tiebreak_decider),
            options = RuleTiebreakDecider.entries,
            selectedOptions = draft.tiebreakDeciders,
            optionLabel = { decider -> stringResource(decider.displayName) },
            onToggle = { decider ->
                onDraftChange(
                    draft.copy(tiebreakDeciders = draft.tiebreakDeciders.toggle(decider))
                )
            },
        )
        HorizontalDivider()
        FilterChipGroup(
            title = stringResource(R.string.rule_deciding_set),
            options = DecidingSetMode.entries,
            selectedOptions = draft.decidingSetMode,
            optionLabel = { stringResource(it.displayName)},
            onToggle = {
                onDraftChange(
                    draft.copy(decidingSetMode = draft.decidingSetMode.toggle(it))
                )
            }
        )
        HorizontalDivider()
        FilterSheetSection {
            Row {
                FilterChip(
                    selected = draft.onlyFavourites,
                    onClick = {
                        onDraftChange(
                            draft.copy(onlyFavourites = !draft.onlyFavourites)
                        )
                    },
                    label = { Text(stringResource(R.string.filter_favourites_only)) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (draft.onlyFavourites) {
                                starFilledIcon
                            } else {
                                starIcon
                            },
                            contentDescription = null,
                        )
                    },
                    trailingIcon = if (draft.onlyFavourites) {
                        {
                            Icon(
                                imageVector = closeIcon,
                                contentDescription = stringResource(
                                    R.string.content_description_remove_item,
                                    stringResource(R.string.filter_favourites_only),
                                ),
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

/**
 * Mutually exclusive deciding-set options. Tapping the selected chip clears the selection, which
 * restores the "only the normal block is in scope" behaviour.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DecidingSetModeChipGroup(
    selectedMode: DecidingSetMode?,
    onSelectionChange: (DecidingSetMode?) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.rule_deciding_set),
            style = MaterialTheme.typography.titleSmall,
        )
        SmallSpacer()
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DecidingSetMode.entries.forEach { mode ->
                val isSelected = selectedMode == mode
                val label = stringResource(mode.label)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        onSelectionChange(if (isSelected) null else mode)
                    },
                    label = { Text(label) },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = closeIcon,
                                contentDescription = stringResource(
                                    R.string.content_description_remove_item,
                                    label,
                                ),
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

private val DecidingSetMode.label: Int
    get() = when (this) {
        DecidingSetMode.SAME -> R.string.rule_deciding_set_same
        DecidingSetMode.DIFFERENT -> R.string.rule_deciding_set_different
    }

private fun <T> Set<T>.toggle(value: T): Set<T> =
    if (value in this) this - value else this + value

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun RuleFiltersSheetContentPhonePreview() {
    MaterialTheme {
        var draft by remember {
            mutableStateOf(
                RuleFilters(
                    setsQuantityTypes = setOf(RuleSetsQuantityType.BEST_OF),
                    setTypes = setOf(RuleSetType.GAMES),
                    setDeciders = setOf(RuleSetDecider.TIEBREAK),
                    onGameDeuces = setOf(RuleOnGameDeuce.ADVANTAGE),
                    tiebreakDeciders = setOf(RuleTiebreakDecider.TWO_POINTS_DIFFERENCE),
                    decidingSetMode = setOf(DecidingSetMode.DIFFERENT),
                    onlyFavourites = true,
                )
            )
        }
        RuleFiltersSheetContent(
            draft = draft,
            onDraftChange = { draft = it },
            onApply = {},
            onCancel = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 600, heightDp = 720)
@Composable
private fun RuleFiltersSheetContentTabletPreview() {
    MaterialTheme {
        RuleFiltersSheetContent(
            draft = RuleFilters(),
            onDraftChange = {},
            onApply = {},
            onCancel = {},
        )
    }
}