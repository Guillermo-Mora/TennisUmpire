package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuItemColors
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import androidx.compose.ui.window.PopupProperties
import com.guimor.tennisumpire.ui.designsystem.SmallSpacer
import com.guimor.tennisumpire.ui.icons.cancelIcon
import com.guimor.tennisumpire.ui.icons.searchIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.time.delay
import kotlin.math.exp
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T>FormDropDownMenuWithSearch(
    labelTitle: String? = null,
    iconTitle: ImageVector? = null,
    icon: ImageVector? = null,
    iconSpace: Boolean = false,
    value: String? = null,
    valueIcon: Painter? = null,
    rowLabel: String? = null,
    label: String,
    onItemSelected: (T?) -> Unit,
    getItemValue: @Composable (T) -> String,
    options: List<T>,
    keyboardType: KeyboardType = KeyboardOptions.Default.keyboardType,
    searchFilter: @Composable (searchValue: String, options: List<T>) -> List<T>,
    required: Boolean = false,
    noneLabel: String = stringResource(R.string.none),
    menuModifier: Modifier = Modifier
        .width(560.dp)
        .height(200.dp),
    menuItem: @Composable (itemValue: T, selectedValue: String?) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var searchValue by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(expanded) { if (expanded) focusRequester.requestFocus() }
    val itemsList = if (
        searchValue.isNotBlank()
    ) searchFilter(searchValue, options)
    else options
    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        if (rowLabel == null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                iconTitle?.let { iconTitle ->
                    Icon(
                        imageVector = iconTitle,
                        contentDescription = null,
                        modifier = Modifier
                            .size(24.dp),
                    )
                }
                labelTitle?.let { labelTitle -> Text(labelTitle) }
            }
            SmallSpacer()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (rowLabel != null) {
                        Modifier.semantics(mergeDescendants = true) {}
                    } else {
                        Modifier
                    }
                ),
            horizontalArrangement = Arrangement.spacedBy(
                space = 16.dp,
                alignment = Alignment.CenterHorizontally
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (rowLabel != null) {
                Text(
                    text = rowLabel,
                    modifier = Modifier.weight(1f),
                )
            } else {
                icon?.let {
                    Icon(
                        modifier = Modifier
                            .padding(bottom = 20.dp),
                        imageVector = it,
                        contentDescription = null,
                    )
                }
                if (iconSpace) Spacer(modifier = Modifier.size(24.dp))
            }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = {
                    expanded = !expanded
                    if (expanded) searchValue = ""
                },
                modifier = if (rowLabel != null) {
                    Modifier.weight(1f)
                } else {
                    Modifier.fillMaxWidth()
                }
            ) {
                TextField(
                    value = value ?: if (rowLabel != null) noneLabel else label,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    leadingIcon =
                        valueIcon?.let {
                            {
                                Image(
                                    painter = it,
                                    contentDescription = null
                                )
                            }
                        },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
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
                            keyboardType = keyboardType,
                            imeAction = KeyboardOptions.Default.imeAction,
                            platformImeOptions = KeyboardOptions.Default.platformImeOptions,
                            showKeyboardOnFocus = KeyboardOptions.Default.showKeyboardOnFocus,
                            hintLocales = KeyboardOptions.Default.hintLocales
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )
                    LazyColumn(
                        modifier = menuModifier
                    ) {
                        if (!required) {
                            item {
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(
                                                space = 8.dp,
                                                alignment = Alignment.Start
                                            )
                                        ) {
                                            Icon(
                                                imageVector = cancelIcon,
                                                contentDescription = stringResource(R.string.content_description_select_none)
                                            )
                                            Text(noneLabel)
                                        }
                                    },
                                    onClick = {
                                        onItemSelected(null)
                                        expanded = false
                                    }
                                )
                            }
                        }
                        items(
                            items = itemsList
                        ) { option ->
                            DropdownMenuItem(
                                text = { menuItem(option, value) },
                                onClick = {
                                    onItemSelected(option)
                                    expanded = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                                modifier = if (value == getItemValue(option)) Modifier.background(
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                                ) else Modifier
                            )
                        }
                    }
                }
            }
        }
    }
}