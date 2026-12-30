package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.ui.icons.cancelIcon
import com.guimor.tennisumpire.ui.icons.closeIcon
import com.guimor.tennisumpire.ui.icons.searchIcon

/**
 * Searchable picker that accepts any number of values. The collapsed field summarises the
 * selection, selected values render as removable chips below it, and the menu stays open while
 * options are toggled so several matches can be selected in a row. The "all" row clears the
 * selection.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun <T> FormMultiSelectDropDownMenuWithSearch(
    label: String,
    options: List<T>,
    selectedOptions: Set<T>,
    onSelectionChange: (Set<T>) -> Unit,
    getItemValue: @Composable (T) -> String,
    allLabel: String,
    searchFilter: @Composable (searchValue: String, options: List<T>) -> List<T>,
    modifier: Modifier = Modifier,
    itemIcon: @Composable (T) -> Painter? = { null },
    countLabel: @Composable (count: Int) -> String = { count ->
        pluralStringResource(R.plurals.filter_selected_count, count, count)
    },
    menuModifier: Modifier = Modifier
        .width(560.dp)
        .height(240.dp),
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    var searchValue by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(expanded) { if (expanded) focusRequester.requestFocus() }

    val itemsList = if (searchValue.isNotBlank()) {
        searchFilter(searchValue, options)
    } else {
        options
    }
    val summary = when (selectedOptions.size) {
        0 -> allLabel
        1 -> getItemValue(selectedOptions.first())
        else -> countLabel(selectedOptions.size)
    }
    val orderedSelection = options.filter { option -> option in selectedOptions }
    Column(
        modifier = modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = {
                expanded = !expanded
                if (expanded) searchValue = ""
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = summary,
                onValueChange = {},
                readOnly = true,
                label = { Text(label) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                    keyboardController?.hide()
                },
                modifier = Modifier
                    .imePadding()
            ) {
                OutlinedTextField(
                    value = searchValue,
                    onValueChange = { searchValue = it },
                    placeholder = { Text(stringResource(R.string.search_placeholder)) },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = searchIcon,
                            contentDescription = stringResource(R.string.content_description_search)
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardOptions.Default.capitalization,
                        autoCorrectEnabled = KeyboardOptions.Default.autoCorrectEnabled,
                        keyboardType = KeyboardOptions.Default.keyboardType,
                        imeAction = KeyboardOptions.Default.imeAction,
                        platformImeOptions = KeyboardOptions.Default.platformImeOptions,
                        showKeyboardOnFocus = KeyboardOptions.Default.showKeyboardOnFocus,
                        hintLocales = KeyboardOptions.Default.hintLocales
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
                LazyColumn(modifier = menuModifier) {
                    item {
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = cancelIcon,
                                        contentDescription = stringResource(R.string.content_description_select_none)
                                    )
                                    Text(allLabel)
                                }
                            },
                            onClick = { onSelectionChange(emptySet()) }
                        )
                    }
                    items(items = itemsList) { option ->
                        val isSelected = option in selectedOptions
                        val optionIcon = itemIcon(option)
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = null,
                                    )
                                    if (optionIcon != null) {
                                        Image(
                                            painter = optionIcon,
                                            contentDescription = null,
                                        )
                                    }
                                    Text(text = getItemValue(option))
                                }
                            },
                            onClick = {
                                onSelectionChange(
                                    if (isSelected) {
                                        selectedOptions - option
                                    } else {
                                        selectedOptions + option
                                    }
                                )
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                            modifier = Modifier.semantics { selected = isSelected },
                        )
                    }
                }
            }
        }
        if (orderedSelection.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                orderedSelection.forEach { option ->
                    val optionLabel = getItemValue(option)
                    val optionIcon = itemIcon(option)
                    InputChip(
                        selected = true,
                        onClick = { onSelectionChange(selectedOptions - option) },
                        label = { Text(optionLabel) },
                        avatar = if (optionIcon != null) {
                            {
                                Image(
                                    painter = optionIcon,
                                    contentDescription = null,
                                )
                            }
                        } else {
                            null
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = closeIcon,
                                contentDescription = stringResource(
                                    R.string.content_description_remove_item,
                                    optionLabel,
                                )
                            )
                        },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun FormMultiSelectDropDownMenuWithSearchEmptyPreview() {
    MaterialTheme {
        FormMultiSelectDropDownMenuWithSearch(
            label = "Country",
            options = Country.entries.take(6),
            selectedOptions = emptySet(),
            onSelectionChange = {},
            getItemValue = { country -> stringResource(country.displayName) },
            allLabel = "All countries",
            searchFilter = { searchValue, countries ->
                countries.filter { country ->
                    stringResource(country.displayName)
                        .contains(searchValue.trim(), ignoreCase = true)
                }
            },
            itemIcon = { country -> painterResource(country.flag) },
            countLabel = { count ->
                pluralStringResource(R.plurals.filter_country_count, count, count)
            },
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun FormMultiSelectDropDownMenuWithSearchSinglePreview() {
    MaterialTheme {
        FormMultiSelectDropDownMenuWithSearch(
            label = "Country",
            options = Country.entries.take(6),
            selectedOptions = setOf(Country.ANDORRA),
            onSelectionChange = {},
            getItemValue = { country -> stringResource(country.displayName) },
            allLabel = "All countries",
            searchFilter = { searchValue, countries ->
                countries.filter { country ->
                    stringResource(country.displayName)
                        .contains(searchValue.trim(), ignoreCase = true)
                }
            },
            itemIcon = { country -> painterResource(country.flag) },
            countLabel = { count ->
                pluralStringResource(R.plurals.filter_country_count, count, count)
            },
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun FormMultiSelectDropDownMenuWithSearchSeveralPreview() {
    MaterialTheme {
        FormMultiSelectDropDownMenuWithSearch(
            label = "Country",
            options = Country.entries.take(6),
            selectedOptions = setOf(Country.AFGHANISTAN, Country.ALBANIA, Country.ANDORRA),
            onSelectionChange = {},
            getItemValue = { country -> stringResource(country.displayName) },
            allLabel = "All countries",
            searchFilter = { searchValue, countries ->
                countries.filter { country ->
                    stringResource(country.displayName)
                        .contains(searchValue.trim(), ignoreCase = true)
                }
            },
            itemIcon = { country -> painterResource(country.flag) },
            countLabel = { count ->
                pluralStringResource(R.plurals.filter_country_count, count, count)
            },
        )
    }
}
