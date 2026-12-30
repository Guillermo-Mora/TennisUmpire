package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.cancelIcon
import com.guimor.tennisumpire.ui.icons.closeIcon
import com.guimor.tennisumpire.ui.icons.searchIcon
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first

/**
 * Read-only form field that opens a selection sheet. It has no trailing chevron; the sheet owns
 * search and clear actions.
 */
@Composable
fun FormSingleSelectSheetField(
    label: String,
    value: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    canClear: Boolean = false,
    onClear: () -> Unit = {},
) {
    val clearDescription = stringResource(R.string.content_description_clear_field, label)
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        trailingIcon = if (canClear) {
            {
                IconButton(onClick = onClear) {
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
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .openReadOnlySelector(
                onOpen = onOpen,
                hasTrailingClearIcon = canClear,
            ),
    )
}

/**
 * Shared modal bottom sheet chrome for single-select fields: an auto-focused search field in the
 * header, an optional clear-selection action when a value is selected, and content below. The
 * content receives the sheet's column scope so a lazy list can take a bounded weight with IME
 * padding applied.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormSingleSelectSheet(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchPlaceholder: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    canClear: Boolean = false,
    onClear: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val clearLabel = stringResource(R.string.result_selector_clear)

    LaunchedEffect(sheetState) {
        snapshotFlow { sheetState.targetValue }
            .filter { target -> target == SheetValue.Expanded }
            .first()
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .then(modifier),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(searchPlaceholder) },
                    leadingIcon = {
                        Icon(
                            imageVector = searchIcon,
                            contentDescription = stringResource(R.string.content_description_search),
                        )
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = closeIcon,
                                    contentDescription = stringResource(
                                        R.string.content_description_clear_search
                                    ),
                                )
                            }
                        }
                    } else {
                        null
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { keyboardController?.hide() }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                )
                if (canClear) {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = cancelIcon,
                            contentDescription = clearLabel,
                        )
                    }
                }
            }
            content()
        }
    }
}

private fun Modifier.openReadOnlySelector(
    onOpen: () -> Unit,
    hasTrailingClearIcon: Boolean,
): Modifier =
    this
        .semantics {
            role = Role.Button
            onClick {
                onOpen()
                true
            }
        }
        .pointerInput(onOpen, hasTrailingClearIcon) {
            val clearIconTouchWidth = 48.dp.toPx()
            awaitEachGesture {
                val downEvent = awaitFirstDown(pass = PointerEventPass.Initial)
                val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                val tappedClearIcon = hasTrailingClearIcon &&
                    downEvent.position.x >= size.width - clearIconTouchWidth
                if (upEvent != null && !tappedClearIcon) onOpen()
            }
        }
