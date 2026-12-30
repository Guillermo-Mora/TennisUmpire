package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.closeIcon
import com.guimor.tennisumpire.ui.icons.searchIcon

/**
 * Pure UI state for a single-select form menu. Opening resets any previous search, and clearing,
 * selecting, or dismissing closes the menu and clears the search.
 */
data class SingleSelectMenuState(
    val expanded: Boolean = false,
    val searchQuery: String = "",
) {
    fun opened(): SingleSelectMenuState = SingleSelectMenuState(expanded = true)

    fun dismissed(): SingleSelectMenuState = SingleSelectMenuState()

    fun withSearchQuery(query: String): SingleSelectMenuState = copy(searchQuery = query)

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
 * Actions exposed to the menu content adapters. Selecting closes the menu and resets the search.
 */
class FormSingleSelectMenuContentScope internal constructor(
    val searchQuery: String,
    private val onSelect: (action: () -> Unit) -> Unit,
) {
    fun select(action: () -> Unit) {
        onSelect(action)
    }
}

/**
 * Shared single-select form field. The field is read-only; while the menu is open its trailing
 * icon clears the current value and closes the menu. There is no `None` row; leaving the field
 * empty is expressed with the clear action. Content adapters render the options and may opt into
 * a search field with [searchPlaceholder].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormSingleSelectMenu(
    label: String,
    value: String,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    searchPlaceholder: String? = null,
    onSearchQueryChange: (String) -> Unit = {},
    content: @Composable (FormSingleSelectMenuContentScope) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val clearDescription = stringResource(R.string.content_description_clear_field, label)

    LaunchedEffect(expanded) {
        if (expanded && searchPlaceholder != null) {
            focusRequester.requestFocus()
        }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { shouldExpand ->
            val current = SingleSelectMenuState(expanded = expanded, searchQuery = searchQuery)
            if (shouldExpand) {
                if (!current.expanded) {
                    val next = current.opened()
                    expanded = next.expanded
                    searchQuery = next.searchQuery
                    if (current.searchQuery.isNotEmpty()) onSearchQueryChange("")
                }
            } else {
                val next = current.dismissed()
                expanded = next.expanded
                searchQuery = next.searchQuery
                onSearchQueryChange("")
                keyboardController?.hide()
            }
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
            trailingIcon = {
                if (expanded) {
                    IconButton(
                        onClick = {
                            val next = SingleSelectMenuState(
                                expanded = expanded,
                                searchQuery = searchQuery,
                            ).cleared(onClear)
                            expanded = next.expanded
                            searchQuery = next.searchQuery
                            onSearchQueryChange("")
                            keyboardController?.hide()
                        }
                    ) {
                        Icon(
                            imageVector = closeIcon,
                            contentDescription = clearDescription,
                        )
                    }
                } else {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = false)
                }
            },
            colors = ExposedDropdownMenuDefaults.textFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                val next = SingleSelectMenuState(
                    expanded = expanded,
                    searchQuery = searchQuery,
                ).dismissed()
                expanded = next.expanded
                searchQuery = next.searchQuery
                onSearchQueryChange("")
                keyboardController?.hide()
            },
            modifier = Modifier.imePadding(),
        ) {
            if (searchPlaceholder != null) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { query ->
                        searchQuery = query
                        onSearchQueryChange(query)
                    },
                    placeholder = { Text(searchPlaceholder) },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = searchIcon,
                            contentDescription = stringResource(R.string.content_description_search),
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
            }
            val contentScope = FormSingleSelectMenuContentScope(
                searchQuery = searchQuery,
                onSelect = { action ->
                    val next = SingleSelectMenuState(
                        expanded = expanded,
                        searchQuery = searchQuery,
                    ).selected(action)
                    expanded = next.expanded
                    searchQuery = next.searchQuery
                    onSearchQueryChange("")
                    keyboardController?.hide()
                },
            )
            content(contentScope)
        }
    }
}
