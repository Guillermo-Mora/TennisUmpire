package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * List-backed single-select menu for bounded form options. Search is optional and only shown
 * when [searchPlaceholder] is provided. There is no `None` row; the field's clear action removes
 * the selection.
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
    searchPlaceholder: String? = null,
    searchFilter: (String, List<T>) -> List<T> = { _, all -> all },
    menuModifier: Modifier = Modifier
        .width(560.dp)
        .heightIn(max = 320.dp),
) {
    FormSingleSelectMenu(
        label = label,
        value = value,
        onClear = onClear,
        modifier = modifier,
        searchPlaceholder = searchPlaceholder,
    ) { contentScope ->
        val visibleOptions = if (searchPlaceholder != null && contentScope.searchQuery.isNotBlank()) {
            searchFilter(contentScope.searchQuery, options)
        } else {
            options
        }
        LazyColumn(modifier = menuModifier) {
            items(items = visibleOptions) { option ->
                val isSelected = option == selectedOption
                val itemModifier = if (isSelected) {
                    Modifier
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .semantics { selected = true }
                } else {
                    Modifier
                }
                DropdownMenuItem(
                    text = { Text(text = optionLabel(option)) },
                    onClick = { contentScope.select { onSelected(option) } },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                    modifier = itemModifier,
                )
            }
        }
    }
}
