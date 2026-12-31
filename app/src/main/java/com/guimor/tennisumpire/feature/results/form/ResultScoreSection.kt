package com.guimor.tennisumpire.feature.results.form

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.uimessage.UiText
import com.guimor.tennisumpire.domain.uimessage.asString
import com.guimor.tennisumpire.ui.designsystem.ConfirmationDialog
import com.guimor.tennisumpire.ui.designsystem.SectionHeaderText
import com.guimor.tennisumpire.ui.designsystem.SmallSpacer
import com.guimor.tennisumpire.ui.icons.add_2Icon
import com.guimor.tennisumpire.ui.icons.check_circleIcon
import com.guimor.tennisumpire.ui.icons.removeIcon
import kotlinx.coroutines.launch

private val SCORE_LABEL_WIDTH = 104.dp
private val SET_COLUMN_WIDTH = 56.dp
private val SET_HEADER_HEIGHT = 24.dp
private val SCORE_ROW_HEIGHT = 48.dp
private val SCORE_ROW_SPACING = 8.dp
private val SCORE_COLUMN_SPACING = 8.dp

@Composable
fun ResultScoreSection(
    sets: List<ResultSetEntry>,
    scoreError: UiText?,
    teamOneLabel: String,
    teamTwoLabel: String,
    addSetEnabled: Boolean,
    showAddSetDialog: Boolean,
    onAddSetClick: () -> Unit,
    onDismissAddSetDialog: () -> Unit,
    onAddSet: (ResultSetType) -> Unit,
    onRemoveLastSet: () -> Unit,
    onScoreChanged: (setIndex: Int, side: TeamSide, value: String) -> Unit,
    focusNewSet: Boolean,
    onNewSetFocused: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outcome = resultMatchOutcome(sets)

    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeaderText(
            text = stringResource(R.string.result_score),
            modifier = Modifier.fillMaxWidth(),
        )
        SmallSpacer()
        if (sets.isEmpty()) {
            Button(
                onClick = onAddSetClick,
                enabled = addSetEnabled,
            ) {
                Icon(
                    imageVector = add_2Icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.result_add_set))
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .width(SCORE_LABEL_WIDTH)
                        .padding(end = 8.dp),
                ) {
                    Spacer(modifier = Modifier.height(SET_HEADER_HEIGHT))
                    TeamScoreLabel(
                        label = teamOneLabel,
                        isWinner = (outcome as? MatchOutcome.Winner)?.side == TeamSide.TEAM_ONE,
                        modifier = Modifier.height(SCORE_ROW_HEIGHT),
                    )
                    Spacer(modifier = Modifier.height(SCORE_ROW_SPACING))
                    TeamScoreLabel(
                        label = teamTwoLabel,
                        isWinner = (outcome as? MatchOutcome.Winner)?.side == TeamSide.TEAM_TWO,
                        modifier = Modifier.height(SCORE_ROW_HEIGHT),
                    )
                }
                ScoreGrid(
                    sets = sets,
                    teamOneLabel = teamOneLabel,
                    teamTwoLabel = teamTwoLabel,
                    onScoreChanged = onScoreChanged,
                    focusNewSet = focusNewSet,
                    onNewSetFocused = onNewSetFocused,
                    modifier = Modifier.weight(1f),
                )
            }
            SmallSpacer()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onAddSetClick,
                    enabled = addSetEnabled,
                ) {
                    Icon(
                        imageVector = add_2Icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.result_add_set))
                }
                OutlinedButton(onClick = onRemoveLastSet) {
                    Icon(
                        imageVector = removeIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.result_remove_last_set))
                }
            }
        }
        if (outcome == MatchOutcome.Draw) {
            val drawDescription = stringResource(R.string.content_description_match_draw)
            SmallSpacer()
            Text(
                text = stringResource(R.string.result_match_draw),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics {
                    contentDescription = drawDescription
                },
            )
        }
        scoreError?.let { error ->
            SmallSpacer()
            Text(
                text = error.asString(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }

    if (showAddSetDialog) {
        AddSetDialog(
            onDismissRequest = onDismissAddSetDialog,
            onAddSet = { type ->
                onAddSet(type)
                onDismissAddSetDialog()
            },
        )
    }
}

@Composable
private fun AddSetDialog(
    onDismissRequest: () -> Unit,
    onAddSet: (ResultSetType) -> Unit,
) {
    ConfirmationDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.result_add_set),
        body = stringResource(R.string.result_add_set_dialog_body),
        icon = null,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SetTypeOption(
                title = stringResource(R.string.result_set_type_games),
                example = stringResource(R.string.result_set_type_games_example),
                onClick = { onAddSet(ResultSetType.GAMES) },
            )
            SetTypeOption(
                title = stringResource(R.string.result_set_type_tiebreak),
                example = stringResource(R.string.result_set_type_tiebreak_example),
                onClick = { onAddSet(ResultSetType.TIEBREAK) },
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.cancel))
            }
        }
    }
}

@Composable
private fun SetTypeOption(
    title: String,
    example: String,
    onClick: () -> Unit,
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = example,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ScoreGrid(
    sets: List<ResultSetEntry>,
    teamOneLabel: String,
    teamTwoLabel: String,
    onScoreChanged: (setIndex: Int, side: TeamSide, value: String) -> Unit,
    focusNewSet: Boolean,
    onNewSetFocused: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequesters = remember(sets.size) {
        List(sets.size * CELLS_PER_SET) { FocusRequester() }
    }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val lastCellIndex = sets.size * CELLS_PER_SET - 1

    LaunchedEffect(sets.size, focusNewSet) {
        if (focusNewSet && sets.isNotEmpty()) {
            focusRequesters[(sets.size - 1) * CELLS_PER_SET].requestFocus()
            keyboardController?.show()
            onNewSetFocused()
        }
    }

    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(SCORE_COLUMN_SPACING),
    ) {
        sets.forEachIndexed { setIndex, entry ->
            val setWinner = entry.setWinner()
            val teamOneCellIndex = setIndex * CELLS_PER_SET
            val teamTwoCellIndex = teamOneCellIndex + 1
            Column(
                modifier = Modifier.width(SET_COLUMN_WIDTH),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier.height(SET_HEADER_HEIGHT),
                    contentAlignment = Alignment.Center,
                ) {
                    if (entry.type == ResultSetType.TIEBREAK) {
                        TiebreakBadge()
                    }
                }
                ScoreCell(
                    value = entry.teamOne,
                    isWinning = setWinner == TeamSide.TEAM_ONE,
                    winningTeamLabel = teamOneLabel,
                    focusRequester = focusRequesters[teamOneCellIndex],
                    imeAction = if (teamOneCellIndex == lastCellIndex) {
                        ImeAction.Done
                    } else {
                        ImeAction.Next
                    },
                    onValueChange = { value ->
                        onScoreChanged(setIndex, TeamSide.TEAM_ONE, value)
                    },
                    onImeAction = {
                        if (teamOneCellIndex == lastCellIndex) {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        } else {
                            focusRequesters[teamOneCellIndex + 1].requestFocus()
                        }
                    },
                )
                Spacer(modifier = Modifier.height(SCORE_ROW_SPACING))
                ScoreCell(
                    value = entry.teamTwo,
                    isWinning = setWinner == TeamSide.TEAM_TWO,
                    winningTeamLabel = teamTwoLabel,
                    focusRequester = focusRequesters[teamTwoCellIndex],
                    imeAction = if (teamTwoCellIndex == lastCellIndex) {
                        ImeAction.Done
                    } else {
                        ImeAction.Next
                    },
                    onValueChange = { value ->
                        onScoreChanged(setIndex, TeamSide.TEAM_TWO, value)
                    },
                    onImeAction = {
                        if (teamTwoCellIndex == lastCellIndex) {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        } else {
                            focusRequesters[teamTwoCellIndex + 1].requestFocus()
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun TeamScoreLabel(
    label: String,
    isWinner: Boolean,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isWinner) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = 200),
        label = "winnerLabelContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isWinner) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 200),
        label = "winnerLabelContent",
    )
    val scale by animateFloatAsState(
        targetValue = if (isWinner) 1f else 0.98f,
        animationSpec = tween(durationMillis = 200),
        label = "winnerLabelScale",
    )
    val winnerDescription = stringResource(
        R.string.content_description_match_winner,
        label,
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .then(
                if (isWinner) {
                    Modifier.semantics { contentDescription = winnerDescription }
                } else {
                    Modifier
                }
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            color = containerColor,
            contentColor = contentColor,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (isWinner) {
                    Icon(
                        imageVector = check_circleIcon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (isWinner) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TiebreakBadge() {
    val tiebreakDescription = stringResource(R.string.content_description_tiebreak_set)
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(
            text = stringResource(R.string.result_set_tiebreak_badge),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .padding(horizontal = 6.dp, vertical = 2.dp)
                .semantics { contentDescription = tiebreakDescription },
        )
    }
}

@Suppress("DEPRECATION")
@Composable
private fun ScoreCell(
    value: String,
    isWinning: Boolean,
    winningTeamLabel: String,
    focusRequester: FocusRequester,
    imeAction: ImeAction,
    onValueChange: (String) -> Unit,
    onImeAction: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val containerColor by animateColorAsState(
        targetValue = if (isWinning) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(durationMillis = 200),
        label = "scoreCellContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isWinning) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 200),
        label = "scoreCellContent",
    )
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()
    val winnerDescription = stringResource(
        R.string.content_description_set_winner,
        winningTeamLabel,
    )
    val borderWidth = if (isFocused) 2.dp else 1.dp
    val borderColor = MaterialTheme.colorScheme.outline

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(SCORE_ROW_HEIGHT)
            .focusRequester(focusRequester)
            .bringIntoViewRequester(bringIntoViewRequester)
            .onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    coroutineScope.launch {
                        bringIntoViewRequester.bringIntoView()
                    }
                }
            }
            .semantics {
                if (isWinning) {
                    stateDescription = winnerDescription
                }
            },
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(
            textAlign = TextAlign.Center,
            color = contentColor,
            fontWeight = if (isWinning) FontWeight.SemiBold else FontWeight.Normal,
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onNext = { onImeAction() },
            onDone = { onImeAction() },
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(containerColor, RoundedCornerShape(8.dp))
                    .border(borderWidth, borderColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                innerTextField()
            }
        },
    )
}

private const val CELLS_PER_SET = 2
