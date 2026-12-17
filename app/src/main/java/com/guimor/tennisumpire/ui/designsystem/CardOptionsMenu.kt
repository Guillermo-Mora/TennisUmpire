package com.guimor.tennisumpire.ui.designsystem

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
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
    ) : CardMenuItem

    data object Divider : CardMenuItem
}

@Composable
fun CardOptionsMenu(
    items: List<CardMenuItem>,
    modifier: Modifier = Modifier,
    button: @Composable (onOpenMenu: () -> Unit) -> Unit,
) {
    if (items.isEmpty()) return

    var expanded by rememberSaveable { mutableStateOf(false) }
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
                                        item.onClick()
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
}

private sealed interface FlatSectionItem {
    val isDivider: Boolean
}

private data class FlatAction(
    val text: Int,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val isDestructive: Boolean,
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
        ))
    }
    // Remove trailing divider if present (shouldn't happen with current callers, but defensive)
    if (result.lastOrNull() is FlatDivider) {
        result.removeAt(result.lastIndex)
    }
    return result
}
