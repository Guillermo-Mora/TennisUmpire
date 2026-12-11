package com.guimor.tennisumpire.ui.designsystem

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.content_copyIcon
import com.guimor.tennisumpire.ui.icons.delete_foreverIcon
import com.guimor.tennisumpire.ui.icons.editIcon

@Composable
fun CardOptionsMenu(
    registryName: String,
    onClickDelete: () -> Unit,
    onClickEdit: () -> Unit,
    onClickDuplicate: () -> Unit,
    modifier: Modifier = Modifier,
    details: CardMenuDetails? = null,
    button: @Composable (onOpenMenu: () -> Unit) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var showConfirmationDialog by rememberSaveable { mutableStateOf(false) }
    val itemCount = if (details != null) 4 else 3

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        // The popup anchors to its parent layout node, so the button and the menu share this
        // wrap-content Box instead of the whole actions row.
        Box {
            button { expanded = true }
            DropdownMenuPopup(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuGroup(
                    shapes = MenuDefaults.groupShape(
                        index = 0,
                        count = 1
                    )
                ) {
                    details?.let {
                        DropdownMenuItem(
                            onClick = {
                                expanded = false
                                it.onClickDetails()
                            },
                            text = { Text(stringResource(it.text)) },
                            shape = MenuDefaults.itemShape(
                                index = 0,
                                count = itemCount
                            ).shape,
                            leadingIcon = {
                                Icon(
                                    imageVector = it.icon,
                                    contentDescription = null
                                )
                            }
                        )
                    }
                    DropdownMenuItem(
                        onClick = {
                            expanded = false
                            onClickEdit()
                        },
                        text = { Text(stringResource(R.string.edit)) },
                        shape = MenuDefaults.itemShape(
                            index = if (details != null) 1 else 0,
                            count = itemCount
                        ).shape,
                        leadingIcon = {
                            Icon(
                                imageVector = editIcon,
                                contentDescription = null
                            )
                        }
                    )
                    DropdownMenuItem(
                        onClick = {
                            expanded = false
                            onClickDuplicate()
                        },
                        text = { Text(stringResource(R.string.duplicate)) },
                        shape = MenuDefaults.itemShape(
                            index = if (details != null) 2 else 1,
                            count = itemCount
                        ).shape,
                        leadingIcon = {
                            Icon(
                                imageVector = content_copyIcon,
                                contentDescription = null
                            )
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(MenuDefaults.HorizontalDividerPadding)
                    )
                    DropdownMenuItem(
                        onClick = {
                            expanded = false
                            showConfirmationDialog = true
                        },
                        text = { Text(stringResource(R.string.delete)) },
                        shape = MenuDefaults.itemShape(
                            index = itemCount - 1,
                            count = itemCount
                        ).shape,
                        leadingIcon = {
                            Icon(
                                imageVector = delete_foreverIcon,
                                contentDescription = null
                            )
                        },
                        colors = MenuDefaults.itemColors(
                            textColor = MaterialTheme.colorScheme.error,
                            leadingIconColor = MaterialTheme.colorScheme.error
                        )
                    )
                }
            }
        }
    }
    if (showConfirmationDialog) {
        DeleteConfirmationDialog(
            onDismissRequest = { showConfirmationDialog = false },
            registryName = registryName,
            onClickDelete = {
                onClickDelete()
                showConfirmationDialog = false
            }
        )
    }
}

@Composable
private fun DeleteConfirmationDialog(
    onDismissRequest: () -> Unit,
    registryName: String,
    onClickDelete: () -> Unit
) {
    ConfirmationDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.delete_confirmation_title, registryName),
        body = stringResource(R.string.delete_confirmation_body),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(
                space = 16.dp,
                alignment = Alignment.End
            ),
            modifier = Modifier
                .fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = {
                    onDismissRequest()
                },
            ) {
                Text(stringResource(R.string.cancel))
            }
            OutlinedButton(
                onClick = {
                    onClickDelete()
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.error
                ),
                colors = ButtonColors(
                    containerColor = ButtonDefaults.outlinedButtonColors().containerColor,
                    contentColor = MaterialTheme.colorScheme.error,
                    disabledContainerColor = ButtonDefaults.outlinedButtonColors().disabledContainerColor,
                    disabledContentColor = ButtonDefaults.outlinedButtonColors().disabledContentColor
                )
            ) {
                Text(stringResource(R.string.delete))
            }
        }
    }
}

data class CardMenuDetails(
    @param:StringRes val text: Int,
    val icon: ImageVector,
    val onClickDetails: () -> Unit
)
