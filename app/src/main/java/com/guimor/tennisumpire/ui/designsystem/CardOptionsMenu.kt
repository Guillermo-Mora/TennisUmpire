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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R

/**
 * One entry in a card's options menu. A [Divider] splits the flat list into groups, so callers
 * can declare actions conditionally and still keep Material 3 group shapes.
 */
sealed interface CardMenuItem {
    data class Action(
        @param:StringRes val text: Int,
        val icon: ImageVector,
        val onClick: () -> Unit,
        val isDestructive: Boolean = false,
        val confirmation: CardMenuConfirmation? = null,
    ) : CardMenuItem

    data object Divider : CardMenuItem
}

/**
 * Optional dialog shown before a menu action runs.
 */
data class CardMenuConfirmation(
    @param:StringRes val title: Int,
    @param:StringRes val body: Int,
    @param:StringRes val confirmText: Int,
    val titleArgs: List<Any> = emptyList(),
)

@Composable
fun CardOptionsMenu(
    items: List<CardMenuItem>,
    modifier: Modifier = Modifier,
    button: @Composable (onOpenMenu: () -> Unit) -> Unit,
) {
    if (items.isEmpty()) return

    var expanded by rememberSaveable { mutableStateOf(false) }
    // The confirmation is a pending action, so it cannot be remembered across process death.
    var pendingConfirmation by remember { mutableStateOf<CardMenuItem.Action?>(null) }
    val flatActions = items.flatSections()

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
                    flatActions.forEachIndexed { flatIndex, item ->
                        when (item) {
                            is FlatAction -> {
                                DropdownMenuItem(
                                    onClick = {
                                        expanded = false
                                        if (item.confirmation != null) {
                                            pendingConfirmation = CardMenuItem.Action(
                                                text = item.text,
                                                icon = item.icon,
                                                onClick = item.onClick,
                                                isDestructive = item.isDestructive,
                                                confirmation = item.confirmation,
                                            )
                                        } else {
                                            item.onClick()
                                        }
                                    },
                                    text = { Text(stringResource(item.text)) },
                                    shape = MenuDefaults.itemShape(
                                        index = flatIndex,
                                        count = flatActions.size
                                    ).shape,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = null
                                        )
                                    },
                                    colors = if (item.isDestructive) {
                                        MenuDefaults.itemColors(
                                            textColor = MaterialTheme.colorScheme.error,
                                            leadingIconColor = MaterialTheme.colorScheme.error
                                        )
                                    } else {
                                        MenuDefaults.itemColors()
                                    }
                                )
                            }
                            is FlatDivider -> {
                                HorizontalDivider(
                                    modifier = Modifier.padding(MenuDefaults.HorizontalDividerPadding)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    pendingConfirmation?.let { action ->
        CardMenuConfirmationDialog(
            action = action,
            onDismissRequest = { pendingConfirmation = null }
        )
    }
}

private sealed interface FlatSectionItem {
    val isDivider: Boolean
}

private data class FlatAction(
    val text: Int,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val isDestructive: Boolean,
    val confirmation: CardMenuConfirmation?,
    override val isDivider: Boolean = false
) : FlatSectionItem

private object FlatDivider : FlatSectionItem {
    override val isDivider = true
}

private fun List<CardMenuItem>.flatSections(): List<FlatSectionItem> {
    val result = mutableListOf<FlatSectionItem>()
    val currentSection = mutableListOf<CardMenuItem.Action>()
    for (item in this) {
        when (item) {
            is CardMenuItem.Action -> currentSection.add(item)
            CardMenuItem.Divider -> {
                // Add all actions from the current section
                currentSection.forEach { action ->
                    result.add(FlatAction(
                        text = action.text,
                        icon = action.icon,
                        onClick = action.onClick,
                        isDestructive = action.isDestructive,
                        confirmation = action.confirmation,
                    ))
                }
                currentSection.clear()
                // Add the divider if there were actions before it and more will follow
                if (result.isNotEmpty()) {
                    result.add(FlatDivider)
                }
            }
        }
    }
    // Add remaining actions from the last section
    currentSection.forEach { action ->
        result.add(FlatAction(
            text = action.text,
            icon = action.icon,
            onClick = action.onClick,
            isDestructive = action.isDestructive,
            confirmation = action.confirmation,
        ))
    }
    // Remove trailing divider if present (shouldn't happen with current callers, but defensive)
    if (result.lastOrNull() is FlatDivider) {
        result.removeAt(result.lastIndex)
    }
    return result
}

@Composable
private fun CardMenuConfirmationDialog(
    action: CardMenuItem.Action,
    onDismissRequest: () -> Unit,
) {
    val confirmation = action.confirmation ?: return
    ConfirmationDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(confirmation.title, *confirmation.titleArgs.toTypedArray()),
        body = stringResource(confirmation.body),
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
                    action.onClick()
                    onDismissRequest()
                },
                border = if (action.isDestructive) {
                    BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    ButtonDefaults.outlinedButtonBorder()
                },
                colors = if (action.isDestructive) {
                    ButtonColors(
                        containerColor = ButtonDefaults.outlinedButtonColors().containerColor,
                        contentColor = MaterialTheme.colorScheme.error,
                        disabledContainerColor = ButtonDefaults.outlinedButtonColors().disabledContainerColor,
                        disabledContentColor = ButtonDefaults.outlinedButtonColors().disabledContentColor
                    )
                } else {
                    ButtonDefaults.outlinedButtonColors()
                }
            ) {
                Text(stringResource(confirmation.confirmText))
            }
        }
    }
}