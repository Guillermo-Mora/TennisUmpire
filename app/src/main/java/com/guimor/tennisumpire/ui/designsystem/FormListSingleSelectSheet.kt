package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.guimor.tennisumpire.R

/**
 * Searchable single-select sheet for bounded option lists. The sheet owns a lazy list while the
 * caller supplies the local search filter. There is no `None` row; the sheet header's clear
 * action removes the selection.
 */
@Composable
fun <T> FormListSingleSelectSheet(
    label: String,
    value: String,
    options: List<T>,
    selectedOption: T?,
    isOpen: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpen: () -> Unit,
    onDismissRequest: () -> Unit,
    onSelected: (T) -> Unit,
    onClear: () -> Unit,
    optionLabel: @Composable (T) -> String,
    searchFilter: (String, List<T>) -> List<T>,
    modifier: Modifier = Modifier,
    searchPlaceholder: String = stringResource(R.string.search_placeholder),
) {
    FormSingleSelectSheetField(
        label = label,
        value = value,
        onOpen = onOpen,
        modifier = modifier,
        canClear = selectedOption != null,
        onClear = onClear,
    )
    if (isOpen) {
        val visibleOptions = searchFilter(searchQuery, options)
        FormSingleSelectSheet(
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            searchPlaceholder = searchPlaceholder,
            onDismissRequest = onDismissRequest,
            canClear = selectedOption != null,
            onClear = onClear,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
            ) {
                items(items = visibleOptions) { option ->
                    val isSelected = option == selectedOption
                    ListItem(
                        headlineContent = { Text(text = optionLabel(option)) },
                        colors = ListItemDefaults.colors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            } else {
                                Color.Transparent
                            },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelected(option) }
                            .semantics { selected = isSelected },
                    )
                }
            }
        }
    }
}
