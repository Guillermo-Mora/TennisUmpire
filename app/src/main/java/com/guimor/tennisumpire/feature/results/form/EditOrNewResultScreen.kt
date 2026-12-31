package com.guimor.tennisumpire.feature.results.form

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.model.surface.Surface
import com.guimor.tennisumpire.ui.designsystem.BigSpacer
import com.guimor.tennisumpire.ui.designsystem.DefaultSpacer
import com.guimor.tennisumpire.ui.designsystem.FormDateField
import com.guimor.tennisumpire.ui.designsystem.FormHoursMinutesPicker
import com.guimor.tennisumpire.ui.designsystem.FormListSingleSelectMenu
import com.guimor.tennisumpire.ui.designsystem.FormPagedPlayerSheet
import com.guimor.tennisumpire.ui.designsystem.FormSingleChoiceSegmentedButtonRow
import com.guimor.tennisumpire.ui.designsystem.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.designsystem.MainTopAppBar
import com.guimor.tennisumpire.ui.designsystem.NavigateBackIconButton
import com.guimor.tennisumpire.ui.designsystem.OperationSnackBarHost
import com.guimor.tennisumpire.ui.designsystem.SectionHeaderText
import com.guimor.tennisumpire.ui.designsystem.SmallSpacer
import com.guimor.tennisumpire.ui.designsystem.UnsavedChangesDialog
import com.guimor.tennisumpire.ui.form.SegmentedButtonOption
import com.guimor.tennisumpire.ui.icons.date_rangeIcon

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
    val scoreRequester = remember { BringIntoViewRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    var openPlayerSlot by remember { mutableStateOf<ResultPlayerSlot?>(null) }
    var showAddSetDialog by rememberSaveable { mutableStateOf(false) }
    var focusNewSet by remember { mutableStateOf(false) }
    val saveButtonLabel = stringResource(
        if (uiState.isEditing) R.string.save_changes else R.string.result_create
    )

    fun openPlayerSelector(slot: ResultPlayerSlot) {
        openPlayerSlot = slot
        onEvent(ResultFormEvent.PlayerSearchQueryChanged(""))
    }

    fun closeSelector() {
        openPlayerSlot = null
        onEvent(ResultFormEvent.PlayerSearchQueryChanged(""))
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    LaunchedEffect(uiState.saveAttempt) {
        when (uiState.firstInvalidField) {
            EditOrNewResultRequestableFieldIDs.PLAYED_ON -> playedOnRequester.bringIntoView()
            EditOrNewResultRequestableFieldIDs.SCORE -> scoreRequester.bringIntoView()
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
    val teamOneParts = uiState.scoreTeamLabelParts(TeamSide.TEAM_ONE, slotLabels)
    val teamOneScoreLabel = if (teamOneParts.size > 1) {
        stringResource(R.string.result_team_pair, teamOneParts[0], teamOneParts[1])
    } else {
        teamOneParts.firstOrNull().orEmpty()
    }
    val teamTwoParts = uiState.scoreTeamLabelParts(TeamSide.TEAM_TWO, slotLabels)
    val teamTwoScoreLabel = if (teamTwoParts.size > 1) {
        stringResource(R.string.result_team_pair, teamTwoParts[0], teamTwoParts[1])
    } else {
        teamTwoParts.firstOrNull().orEmpty()
    }
    val playerGroups = resultPlayerGroups(uiState.matchType)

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
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ResultFormSection {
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
                FormListSingleSelectMenu(
                    label = stringResource(R.string.result_surface),
                    value = uiState.surface
                        ?.let { surface -> stringResource(surface.displayName) }
                        .orEmpty(),
                    options = Surface.entries,
                    selectedOption = uiState.surface,
                    onSelected = { onEvent(ResultFormEvent.SurfaceSelected(it)) },
                    onClear = { onEvent(ResultFormEvent.SurfaceSelected(null)) },
                    optionLabel = { surface -> stringResource(surface.displayName) },
                )
                DefaultSpacer()
                FormHoursMinutesPicker(
                    totalMinutes = uiState.durationMinutes,
                    onMinutesChange = { onEvent(ResultFormEvent.DurationChanged(it)) },
                    label = stringResource(R.string.result_duration),
                )
                DefaultSpacer()
            }
            HorizontalDivider(modifier = Modifier.fillMaxWidth())
            ResultFormSection {
                DefaultSpacer()
                SectionHeaderText(
                    text = stringResource(R.string.result_players),
                    modifier = Modifier.fillMaxWidth(),
                )
                SmallSpacer()
                playerGroups.forEachIndexed { index, group ->
                    if (index > 0) DefaultSpacer()
                    PlayerSlotGroup(
                        title = group.teamSide?.let { side ->
                            when (side) {
                                TeamSide.TEAM_ONE -> stringResource(R.string.result_team_one)
                                TeamSide.TEAM_TWO -> stringResource(R.string.result_team_two)
                            }
                        },
                        slots = group.slots,
                        slotLabels = slotLabels,
                        uiState = uiState,
                        players = players,
                        openPlayerSlot = openPlayerSlot,
                        onOpenSlot = { slot -> openPlayerSelector(slot) },
                        onSearchQueryChange = { query ->
                            onEvent(ResultFormEvent.PlayerSearchQueryChanged(query))
                        },
                        onCloseSelector = { closeSelector() },
                        onEvent = onEvent,
                    )
                }
                DefaultSpacer()
            }
            HorizontalDivider(modifier = Modifier.fillMaxWidth())
            ResultFormSection(
                modifier = Modifier.bringIntoViewRequester(scoreRequester),
            ) {
                DefaultSpacer()
                ResultScoreSection(
                    sets = uiState.sets,
                    scoreError = uiState.scoreError,
                    teamOneLabel = teamOneScoreLabel,
                    teamTwoLabel = teamTwoScoreLabel,
                    addSetEnabled = canAddResultSet(uiState.sets),
                    showAddSetDialog = showAddSetDialog,
                    onAddSetClick = { showAddSetDialog = true },
                    onDismissAddSetDialog = { showAddSetDialog = false },
                    onAddSet = { type ->
                        focusNewSet = true
                        onEvent(ResultFormEvent.AddSet(type))
                    },
                    onRemoveLastSet = {
                        onEvent(ResultFormEvent.RemoveLastSet)
                    },
                    onScoreChanged = { setIndex, side, value ->
                        onEvent(ResultFormEvent.SetScoreChanged(setIndex, side, value))
                    },
                    focusNewSet = focusNewSet,
                    onNewSetFocused = { focusNewSet = false },
                )
                DefaultSpacer()
            }
            HorizontalDivider(modifier = Modifier.fillMaxWidth())
            ResultFormSection {
                BigSpacer()
                Button(
                    onClick = { onEvent(ResultFormEvent.OnSave) },
                    enabled = !uiState.isSaving,
                ) {
                    Text(saveButtonLabel)
                }
                DefaultSpacer()
            }
        }
    }

    if (uiState.showUnsavedChangesDialog) {
        UnsavedChangesDialog(
            onDismissRequest = { onEvent(ResultFormEvent.OnUnsavedChangesDialogDismissed) },
            onDiscard = { onEvent(ResultFormEvent.OnDiscardChanges) },
        )
    }
}

@Composable
private fun ResultFormSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .animateContentSize()
            .then(modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

@Composable
private fun PlayerSlotGroup(
    title: String?,
    slots: List<ResultPlayerSlot>,
    slotLabels: Map<ResultPlayerSlot, String>,
    uiState: EditOrNewResultUiState,
    players: LazyPagingItems<Player>,
    openPlayerSlot: ResultPlayerSlot?,
    onOpenSlot: (ResultPlayerSlot) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCloseSelector: () -> Unit,
    onEvent: (ResultFormEvent) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        title?.let { title ->
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
            )
        }
        slots.forEach { slot ->
            FormPagedPlayerSheet(
                label = slotLabels.getValue(slot),
                value = uiState.selectedPlayerName(slot).orEmpty(),
                selectedPlayerUid = uiState.selectedPlayerUid(slot),
                excludedPlayerIds = uiState.excludedPlayerIds(slot),
                players = players,
                isOpen = openPlayerSlot == slot,
                searchQuery = uiState.playerSearchQuery,
                onOpen = { onOpenSlot(slot) },
                onDismissRequest = onCloseSelector,
                onPlayerSelected = { player ->
                    onEvent(ResultFormEvent.PlayerSelected(slot, player))
                    onCloseSelector()
                },
                onClear = {
                    onEvent(ResultFormEvent.PlayerSelected(slot, null))
                    onCloseSelector()
                },
                onSearchQueryChange = onSearchQueryChange,
                searchPlaceholder = stringResource(R.string.result_player_search_placeholder),
            )
        }
    }
}
