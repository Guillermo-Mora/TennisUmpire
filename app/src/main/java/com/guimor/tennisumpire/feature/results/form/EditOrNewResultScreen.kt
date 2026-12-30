package com.guimor.tennisumpire.feature.results.form

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.model.surface.Surface
import com.guimor.tennisumpire.domain.search.SearchText
import com.guimor.tennisumpire.domain.uimessage.asString
import com.guimor.tennisumpire.ui.designsystem.BigSpacer
import com.guimor.tennisumpire.ui.designsystem.DefaultSpacer
import com.guimor.tennisumpire.ui.designsystem.FilterChipGroup
import com.guimor.tennisumpire.ui.designsystem.FormDateField
import com.guimor.tennisumpire.ui.designsystem.FormDropDownMenuWithSearch
import com.guimor.tennisumpire.ui.designsystem.FormHoursMinutesPicker
import com.guimor.tennisumpire.ui.designsystem.FormInformativeText
import com.guimor.tennisumpire.ui.designsystem.FormPagedPlayerPicker
import com.guimor.tennisumpire.ui.designsystem.FormSingleChoiceSegmentedButtonRow
import com.guimor.tennisumpire.ui.designsystem.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.designsystem.MainTopAppBar
import com.guimor.tennisumpire.ui.designsystem.NavigateBackIconButton
import com.guimor.tennisumpire.ui.designsystem.OperationSnackBarHost
import com.guimor.tennisumpire.ui.designsystem.SmallSpacer
import com.guimor.tennisumpire.ui.designsystem.UnsavedChangesDialog
import com.guimor.tennisumpire.ui.form.SegmentedButtonOption
import com.guimor.tennisumpire.ui.icons.date_rangeIcon
import com.guimor.tennisumpire.ui.icons.library_booksIcon
import com.guimor.tennisumpire.ui.message.toUiText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditOrNewResultScreen(
    uiState: EditOrNewResultUiState,
    players: LazyPagingItems<Player>,
    scrollBehavior: TopAppBarScrollBehavior,
    onEvent: (ResultFormEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val snackBarHostState = LocalSnackbarHostState.current
    val playedOnRequester = remember { BringIntoViewRequester() }
    val winnerRequester = remember { BringIntoViewRequester() }
    var openPlayerSlot by remember { mutableStateOf<ResultPlayerSlot?>(null) }
    val saveButtonLabel = stringResource(
        if (uiState.isEditing) R.string.save_changes else R.string.result_create
    )
    LaunchedEffect(uiState.saveAttempt) {
        when (uiState.firstInvalidField) {
            EditOrNewResultRequestableFieldIDs.PLAYED_ON -> playedOnRequester.bringIntoView()
            EditOrNewResultRequestableFieldIDs.WINNER_SIDE -> winnerRequester.bringIntoView()
            null -> Unit
        }
    }
    val matchTypeOptions = listOf(
        SegmentedButtonOption(
            label = stringResource(R.string.result_match_type_singles),
            value = MatchType.SINGLES,
        ),
        SegmentedButtonOption(
            label = stringResource(R.string.result_match_type_doubles),
            value = MatchType.DOUBLES,
        ),
    )
    val slotLabels = ResultPlayerSlot.entries.associateWith { slot ->
        stringResource(R.string.result_player_slot, slot.labelNumber)
    }
    val teamOneLabel = if (uiState.matchType == MatchType.SINGLES) {
        uiState.playerSlotDisplayName(
            slot = ResultPlayerSlot.PLAYER_1,
            fallbackLabel = slotLabels.getValue(ResultPlayerSlot.PLAYER_1),
        )
    } else {
        stringResource(
            R.string.result_team_pair,
            uiState.playerSlotDisplayName(
                slot = ResultPlayerSlot.PLAYER_1,
                fallbackLabel = slotLabels.getValue(ResultPlayerSlot.PLAYER_1),
            ),
            uiState.playerSlotDisplayName(
                slot = ResultPlayerSlot.PLAYER_2,
                fallbackLabel = slotLabels.getValue(ResultPlayerSlot.PLAYER_2),
            ),
        )
    }
    val teamTwoLabel = if (uiState.matchType == MatchType.SINGLES) {
        uiState.playerSlotDisplayName(
            slot = ResultPlayerSlot.PLAYER_2,
            fallbackLabel = slotLabels.getValue(ResultPlayerSlot.PLAYER_2),
        )
    } else {
        stringResource(
            R.string.result_team_pair,
            uiState.playerSlotDisplayName(
                slot = ResultPlayerSlot.PLAYER_3,
                fallbackLabel = slotLabels.getValue(ResultPlayerSlot.PLAYER_3),
            ),
            uiState.playerSlotDisplayName(
                slot = ResultPlayerSlot.PLAYER_4,
                fallbackLabel = slotLabels.getValue(ResultPlayerSlot.PLAYER_4),
            ),
        )
    }
    val winnerOptions = listOf(
        SegmentedButtonOption(label = teamOneLabel, value = TeamSide.TEAM_ONE),
        SegmentedButtonOption(label = teamTwoLabel, value = TeamSide.TEAM_TWO),
    )
    val activeSlots = activeResultSlots(uiState.matchType)
    val teamOneSlots = activeSlots.filter { slot ->
        resultSlotPlacement(slot, uiState.matchType)?.side == TeamSide.TEAM_ONE
    }
    val teamTwoSlots = activeSlots.filter { slot ->
        resultSlotPlacement(slot, uiState.matchType)?.side == TeamSide.TEAM_TWO
    }

    Scaffold(
        snackbarHost = {
            OperationSnackBarHost(snackBarHostState = snackBarHostState)
        },
        topBar = {
            MainTopAppBar(
                title = stringResource(
                    if (uiState.isEditing) R.string.result_edit else R.string.result_new
                ),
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
                .padding(horizontal = 16.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DefaultSpacer()
            FormSingleChoiceSegmentedButtonRow(
                label = stringResource(R.string.result_match_type),
                selectedOption = uiState.matchType,
                options = matchTypeOptions,
                onClick = { onEvent(ResultFormEvent.MatchTypeChanged(it)) },
            )
            DefaultSpacer()
            FormDateField(
                icon = date_rangeIcon,
                formFieldDataType = uiState.playedOn,
                onDateSelected = { onEvent(ResultFormEvent.PlayedOnChanged(it)) },
                label = stringResource(R.string.result_date),
                required = true,
                modifier = Modifier.bringIntoViewRequester(playedOnRequester),
            )
            DefaultSpacer()
            FilterChipGroup(
                title = stringResource(R.string.result_surface),
                options = Surface.entries,
                selectedOptions = uiState.surface?.let { setOf(it) } ?: emptySet(),
                optionLabel = { surface -> stringResource(surface.displayName) },
                onToggle = { onEvent(ResultFormEvent.SurfaceToggled(it)) },
            )
            DefaultSpacer()
            FormHoursMinutesPicker(
                totalMinutes = uiState.durationMinutes,
                onMinutesChange = { onEvent(ResultFormEvent.DurationChanged(it)) },
                label = stringResource(R.string.result_duration),
            )
            DefaultSpacer()
            Text(
                text = stringResource(R.string.result_players),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
            )
            SmallSpacer()
            PlayerTeamGroup(
                title = stringResource(R.string.result_team_one),
                slots = teamOneSlots,
                slotLabels = slotLabels,
                uiState = uiState,
                onSlotClick = { openPlayerSlot = it },
            )
            DefaultSpacer()
            PlayerTeamGroup(
                title = stringResource(R.string.result_team_two),
                slots = teamTwoSlots,
                slotLabels = slotLabels,
                uiState = uiState,
                onSlotClick = { openPlayerSlot = it },
            )
            DefaultSpacer()
            FormDropDownMenuWithSearch(
                icon = library_booksIcon,
                label = stringResource(R.string.result_rule),
                value = uiState.rules
                    .firstOrNull { rule -> rule.uid == uiState.ruleId }
                    ?.name,
                onItemSelected = { rule ->
                    onEvent(ResultFormEvent.RuleSelected(rule?.uid))
                },
                options = uiState.rules,
                getItemValue = { rule -> rule.name },
                searchFilter = { searchValue, rules ->
                    rules.filter { rule -> SearchText.matches(query = searchValue, target = rule.name) }
                },
                required = false,
            ) { option, _ ->
                Text(
                    text = option.name,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            DefaultSpacer()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(winnerRequester),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (uiState.ruleId == null) {
                    FormSingleChoiceSegmentedButtonRow(
                        label = stringResource(R.string.result_winner),
                        selectedOption = uiState.winnerSide.value,
                        options = winnerOptions,
                        onClick = { onEvent(ResultFormEvent.WinnerSideChanged(it)) },
                    )
                    uiState.winnerSide.error?.let { error ->
                        SmallSpacer()
                        Text(
                            text = error.toUiText().asString(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                        )
                    }
                } else {
                    FormInformativeText(
                        title = stringResource(R.string.result_winner),
                        text = stringResource(R.string.result_winner_from_result),
                    )
                }
            }
            BigSpacer()
            Button(
                onClick = { onEvent(ResultFormEvent.OnSave) },
                enabled = !uiState.isSaving && uiState.ruleId == null,
            ) {
                Text(saveButtonLabel)
            }
            DefaultSpacer()
        }
    }

    openPlayerSlot?.let { slot ->
        FormPagedPlayerPicker(
            slotLabel = slotLabels.getValue(slot),
            selectedPlayerUid = uiState.selectedPlayerUid(slot),
            excludedPlayerIds = uiState.excludedPlayerIds(slot),
            players = players,
            searchQuery = uiState.playerSearchQuery,
            onSearchQueryChange = { onEvent(ResultFormEvent.PlayerSearchQueryChanged(it)) },
            onPlayerSelected = { player ->
                onEvent(ResultFormEvent.PlayerSelected(slot, player))
                openPlayerSlot = null
                onEvent(ResultFormEvent.PlayerSearchQueryChanged(""))
            },
            onDismiss = {
                openPlayerSlot = null
                onEvent(ResultFormEvent.PlayerSearchQueryChanged(""))
            },
            searchPlaceholder = stringResource(R.string.result_player_search_placeholder),
        )
    }

    if (uiState.showUnsavedChangesDialog) {
        UnsavedChangesDialog(
            onDismissRequest = { onEvent(ResultFormEvent.OnUnsavedChangesDialogDismissed) },
            onDiscard = { onEvent(ResultFormEvent.OnDiscardChanges) },
        )
    }
}

@Composable
private fun PlayerTeamGroup(
    title: String,
    slots: List<ResultPlayerSlot>,
    slotLabels: Map<ResultPlayerSlot, String>,
    uiState: EditOrNewResultUiState,
    onSlotClick: (ResultPlayerSlot) -> Unit,
) {
    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
        )
        slots.forEach { slot ->
            val slotLabel = slotLabels.getValue(slot)
            OutlinedButton(
                onClick = { onSlotClick(slot) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = slotLabel,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = uiState.playerSlotDisplayName(
                            slot = slot,
                            fallbackLabel = slotLabel,
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
