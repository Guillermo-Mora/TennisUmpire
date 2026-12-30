package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.model.surface.Surface
import com.guimor.tennisumpire.ui.form.FormFieldDataType
import java.time.LocalDate

enum class ResultPlayerSlot(val labelNumber: Int) {
    PLAYER_1(1),
    PLAYER_2(2),
    PLAYER_3(3),
    PLAYER_4(4),
}

data class PlayerSlotSelection(
    val playerUid: Int? = null,
    val displayName: String? = null,
) {
    val isSelected: Boolean get() = playerUid != null
}

fun defaultPlayerSlots(): Map<ResultPlayerSlot, PlayerSlotSelection> =
    ResultPlayerSlot.entries.associateWith { PlayerSlotSelection() }

data class EditOrNewResultUiState(
    val isEditing: Boolean = false,
    val saveAttempt: Int = 0,
    val firstInvalidField: EditOrNewResultRequestableFieldIDs? = null,
    val matchType: MatchType = MatchType.SINGLES,
    val playedOn: FormFieldDataType<LocalDate> = FormFieldDataType(value = LocalDate.now()),
    val winnerSide: FormFieldDataType<TeamSide> = FormFieldDataType(),
    val surface: Surface? = null,
    val durationMinutes: Int? = null,
    val playerSlots: Map<ResultPlayerSlot, PlayerSlotSelection> = defaultPlayerSlots(),
    val rules: List<Rule> = emptyList(),
    val ruleId: Int? = null,
    val playerSearchQuery: String = "",
    val showUnsavedChangesDialog: Boolean = false,
    val isSaving: Boolean = false,
)
