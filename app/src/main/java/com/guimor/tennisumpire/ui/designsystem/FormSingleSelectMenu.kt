package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.cancelIcon

/**
 * Pure UI state for a single-select form menu. Clearing, selecting, or dismissing closes the
 * menu.
 */
data class SingleSelectMenuState(
    val expanded: Boolean = false,
) {
    fun opened(): SingleSelectMenuState = SingleSelectMenuState(expanded = true)

    fun dismissed(): SingleSelectMenuState = SingleSelectMenuState()

    fun cleared(onClear: () -> Unit): SingleSelectMenuState {
        onClear()
        return dismissed()
    }

    fun selected(onSelected: () -> Unit): SingleSelectMenuState {
        onSelected()
        return dismissed()
    }
}

/**
 * Actions exposed to the menu content adapters. Selecting closes the menu.
 */
class FormSingleSelectMenuContentScope internal constructor(
    private val onSelect: (action: () -> Unit) -> Unit,
) {
    fun select(action: () -> Unit) {
        onSelect(action)
    }
}

/**
 * Shared single-select form field backed by an anchored Material 3 expressive dropdown. The
 * field is read-only and has no trailing chevron; when a value is selected its trailing circular
 * clear icon is always visible and removes the value without opening the menu. There is no
 * `None` row; leaving the field empty is expressed with the clear action.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormSingleSelectMenu(
    label: String,
    value: String,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    canClear: Boolean = value.isNotEmpty(),
    content: @Composable (FormSingleSelectMenuContentScope) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val clearDescription = stringResource(R.string.content_description_clear_field, label)

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { shouldExpand ->
            val next = if (shouldExpand) {
                SingleSelectMenuState(expanded = expanded).opened()
            } else {
                SingleSelectMenuState(expanded = expanded).dismissed()
            }
            expanded = next.expanded
        },
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = if (canClear) {
                {
                    IconButton(
                        onClick = {
                            val next = SingleSelectMenuState(expanded = expanded).cleared(onClear)
                            expanded = next.expanded
                        }
                    ) {
                        Icon(
                            imageVector = cancelIcon,
                            contentDescription = clearDescription,
                        )
                    }
                }
            } else {
                null
            },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        DropdownMenuPopup(
            expanded = expanded,
            onDismissRequest = {
                val next = SingleSelectMenuState(expanded = expanded).dismissed()
                expanded = next.expanded
            },
            modifier = Modifier
                .exposedDropdownSize(matchAnchorWidth = true)
                .imePadding(),
        ) {
            val contentScope = FormSingleSelectMenuContentScope(
                onSelect = { action ->
                    val next = SingleSelectMenuState(expanded = expanded).selected(action)
                    expanded = next.expanded
                },
            )
            content(contentScope)
        }
    }
}
