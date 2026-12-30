package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Bounded single-select menu for short fixed option lists. Options are rendered in a grouped
 * Material 3 expressive menu inside a non-lazy column so the popup's intrinsic measurement is
 * always supported. There is no `None` row; the field's clear action removes the selection.
 */
@Composable
fun <T> FormListSingleSelectMenu(
    label: String,
    value: String,
    options: List<T>,
    selectedOption: T?,
    onSelected: (T) -> Unit,
    onClear: () -> Unit,
    optionLabel: @Composable (T) -> String,
    modifier: Modifier = Modifier,
) {
    FormSingleSelectMenu(
        label = label,
        value = value,
        onClear = onClear,
        modifier = modifier,
        canClear = selectedOption != null,
    ) { contentScope ->
        DropdownMenuGroup(
            shapes = MenuDefaults.groupShape(
                index = 0,
                count = 1,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                options.forEachIndexed { index, option ->
                    SelectableDropdownMenuItem(
                        selected = option == selectedOption,
                        onClick = { contentScope.select { onSelected(option) } },
                        text = { Text(text = optionLabel(option)) },
                        shapes = MenuDefaults.itemShape(
                            index = index,
                            count = options.size,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
