package com.guimor.tennisumpire.feature.rules.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.ui.designsystem.CardMenuConfirmation
import com.guimor.tennisumpire.ui.designsystem.CardMenuItem
import com.guimor.tennisumpire.ui.designsystem.CardOptionsMenu
import com.guimor.tennisumpire.ui.icons.articleIcon
import com.guimor.tennisumpire.ui.icons.content_copyIcon
import com.guimor.tennisumpire.ui.icons.delete_foreverIcon
import com.guimor.tennisumpire.ui.icons.editIcon
import com.guimor.tennisumpire.ui.icons.lockIcon
import com.guimor.tennisumpire.ui.icons.more_vertIcon
import com.guimor.tennisumpire.ui.icons.starFilledIcon
import com.guimor.tennisumpire.ui.icons.starIcon

@Composable
fun RuleListCard(
    rule: Rule,
    onClickToggleAddRuleToFavourites: () -> Unit,
    onClickDeleteRule: (() -> Unit)? = null,
    onClickEditRule: (() -> Unit)? = null,
    onClickDuplicateRule: (() -> Unit)? = null,
    onClickRuleDetails: (() -> Unit)? = null
) {
    val menuItems = ruleMenuItems(
        isSystem = rule.isSystem,
        registryName = rule.name,
        includeDetails = true,
        onClickDeleteRule = onClickDeleteRule,
        onClickEditRule = onClickEditRule,
        onClickDuplicateRule = onClickDuplicateRule,
        onClickRuleDetails = onClickRuleDetails,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(
                onClick = { onClickRuleDetails?.invoke() }
            )
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(
                space = 8.dp,
                alignment = Alignment.Start
            ),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(
                    horizontal = 10.dp,
                    vertical = 10.dp
                )
                .weight(6f)
                .height(47.dp)
        ) {
            if (rule.isSystem) {
                Icon(
                    imageVector = lockIcon,
                    contentDescription = stringResource(R.string.content_description_system_rule),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(16.dp)
                )
            }
            Text(
                text = rule.name,
                overflow = TextOverflow.Ellipsis,
                softWrap = false
            )
        }
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier
                .weight(2f)
        ) {
            IconButton(
                onClick = { onClickToggleAddRuleToFavourites() },
                modifier = Modifier
                    .weight(1f)
            ) {
                Icon(
                    imageVector =
                        if (rule.favourite) starFilledIcon
                        else starIcon,
                    contentDescription = stringResource(R.string.content_description_toggle_favourite),
                    tint =
                        if (rule.favourite) MaterialTheme.colorScheme.tertiary
                        else LocalContentColor.current,
                )
            }
            if (menuItems.isNotEmpty()) {
                CardOptionsMenu(
                    items = menuItems,
                    modifier = Modifier
                        .weight(1f),
                ) { onOpenMenu ->
                    IconButton(
                        onClick = onOpenMenu
                    ) {
                        Icon(
                            imageVector = more_vertIcon,
                            contentDescription = stringResource(R.string.content_description_rule_options)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Maps the rule menu policy to the items the shared options menu renders. Actions whose callback
 * was not provided are left out, so a card renders the options control only when it has actions.
 */
internal fun ruleMenuItems(
    isSystem: Boolean,
    registryName: String,
    includeDetails: Boolean,
    onClickDeleteRule: (() -> Unit)?,
    onClickEditRule: (() -> Unit)?,
    onClickDuplicateRule: (() -> Unit)?,
    onClickRuleDetails: (() -> Unit)?,
): List<CardMenuItem> = buildList {
    ruleCardMenuActions(isSystem = isSystem, includeDetails = includeDetails).forEach { action ->
        when (action) {
            RuleCardMenuAction.DETAILS -> onClickRuleDetails?.let { callback ->
                add(
                    CardMenuItem.Action(
                        text = R.string.details,
                        icon = articleIcon,
                        onClick = callback
                    )
                )
            }

            RuleCardMenuAction.EDIT -> onClickEditRule?.let { callback ->
                add(
                    CardMenuItem.Action(
                        text = R.string.edit,
                        icon = editIcon,
                        onClick = callback
                    )
                )
            }

            RuleCardMenuAction.DUPLICATE -> onClickDuplicateRule?.let { callback ->
                add(
                    CardMenuItem.Action(
                        text = R.string.duplicate,
                        icon = content_copyIcon,
                        onClick = callback
                    )
                )
            }

            RuleCardMenuAction.DELETE -> onClickDeleteRule?.let { callback ->
                if (lastOrNull() is CardMenuItem.Action) add(CardMenuItem.Divider)
                add(
                    CardMenuItem.Action(
                        text = R.string.delete,
                        icon = delete_foreverIcon,
                        onClick = callback,
                        isDestructive = true,
                        confirmation = CardMenuConfirmation(
                            title = R.string.delete_confirmation_title,
                            body = R.string.delete_confirmation_body,
                            confirmText = R.string.delete,
                            titleArgs = listOf(registryName)
                        )
                    )
                )
            }
        }
    }
}
