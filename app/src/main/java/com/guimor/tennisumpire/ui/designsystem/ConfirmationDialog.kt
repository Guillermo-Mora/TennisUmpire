package com.guimor.tennisumpire.ui.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.warningIcon

/**
 * Shared presentation shell for confirmation dialogs: optional warning icon, title, explanatory
 * body and an action area supplied by the caller.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmationDialog(
    onDismissRequest: () -> Unit,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = warningIcon,
    actions: @Composable ColumnScope.() -> Unit,
) {
    BasicAlertDialog(
        onDismissRequest = { onDismissRequest() }
    ) {
        Surface(
            modifier = modifier
                .wrapContentWidth()
                .wrapContentHeight(),
            shape = MaterialTheme.shapes.large,
            tonalElevation = AlertDialogDefaults.TonalElevation,
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(
                    space = 16.dp,
                    alignment = Alignment.CenterVertically
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        space = 8.dp,
                        alignment = Alignment.CenterVertically
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier
                                .size(26.dp)
                        )
                    }
                    Text(
                        text = title,
                        fontSize = 22.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(body)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                ) {}
                actions()
            }
        }
    }
}

/**
 * Asks the user whether to keep editing or discard changes before leaving a form with unsaved
 * changes.
 *
 * Dismissing the dialog (outside tap or Android back) behaves like Keep Editing.
 */
@Composable
fun UnsavedChangesDialog(
    onDismissRequest: () -> Unit,
    onDiscard: () -> Unit,
) {
    ConfirmationDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.unsaved_changes_title),
        body = stringResource(R.string.unsaved_changes_body),
        icon = null,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.keep_editing))
            }
            TextButton(onClick = onDiscard) {
                Text(stringResource(R.string.discard))
            }
        }
    }
}

/**
 * Asks the user to confirm saving a record whose name matches another stored record.
 *
 * Dismissing the dialog (outside tap or Android back) cancels the save and keeps the form
 * editable. [confirmLabel] mirrors the form's bottom save button.
 */
@Composable
fun DuplicateNameDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    ConfirmationDialog(
        onDismissRequest = onDismiss,
        title = title,
        body = body,
        icon = null,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
            TextButton(onClick = onConfirm) {
                Text(confirmLabel)
            }
        }
    }
}
