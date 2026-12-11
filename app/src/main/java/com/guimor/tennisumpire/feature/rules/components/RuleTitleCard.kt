package com.guimor.tennisumpire.feature.rules.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.designsystem.CardOptionsMenu
import com.guimor.tennisumpire.ui.designsystem.NavigateBackIconButton
import com.guimor.tennisumpire.ui.designsystem.TitleCustomTopAppBar
import com.guimor.tennisumpire.ui.icons.more_vertIcon
import com.guimor.tennisumpire.ui.icons.lockIcon
import com.guimor.tennisumpire.ui.icons.starFilledIcon
import com.guimor.tennisumpire.ui.icons.starIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleTitleCard(
    ruleName: String?,
    isFavourite: Boolean?,
    onClickToggleAddRuleToFavourites: () -> Unit,
    onClickEditRule: (() -> Unit)? = null,
    onClickDuplicateRule: (() -> Unit)? = null,
    onClickDeleteRule: (() -> Unit)? = null,
    isSystem: Boolean = false,
) {
    val menuItems = ruleMenuItems(
        isSystem = isSystem,
        registryName = ruleName ?: "",
        includeDetails = false,
        onClickDeleteRule = onClickDeleteRule,
        onClickEditRule = onClickEditRule,
        onClickDuplicateRule = onClickDuplicateRule,
        onClickRuleDetails = null,
    )
    val hasMenu = menuItems.isNotEmpty()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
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
        ) {

            if (isSystem) {
                Icon(
                    imageVector = lockIcon,
                    contentDescription = stringResource(R.string.content_description_system_rule),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(16.dp)
                )
            }
            Text(
                text = ruleName ?: "",
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .weight(
                        weight = 10f,
                        fill = false
                    )
            )
        }
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier
                .weight(if (hasMenu) 2f else 1f)
        ) {
            IconButton(
                onClick = { onClickToggleAddRuleToFavourites() },
                modifier = Modifier
                    .weight(1f)
            ) {
                Icon(
                    imageVector =
                        if (isFavourite == true) starFilledIcon
                        else starIcon,
                    contentDescription = stringResource(R.string.content_description_toggle_favourite),
                    tint =
                        if (isFavourite == true) MaterialTheme.colorScheme.tertiary
                        else LocalContentColor.current,
                )
            }
            if (hasMenu) {
                CardOptionsMenu(
                    items = menuItems,
                    modifier = Modifier.weight(1f),
                ) { onOpenMenu ->
                    IconButton(
                        onClick = onOpenMenu
                    ) {
                        Icon(
                            imageVector = more_vertIcon,
                            contentDescription = stringResource(R.string.content_description_more_options),
                            tint = LocalContentColor.current
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview(name = "RuleTitleCard without edit/delete")
private fun RuleTitleCardWithoutCallbacksPreview() {
    Scaffold(
        topBar = {
            TitleCustomTopAppBar(
                titleContent = {
                    RuleTitleCard(
                        ruleName = "Normal rule loooooooong",
                        onClickToggleAddRuleToFavourites = {},
                        isFavourite = false,
                    )
                },
                navigationIcon = { NavigateBackIconButton(onNavigateBack = {}) },
            )
        }
    ) { paddingValues -> Column(modifier = Modifier.padding(paddingValues)) {} }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview(name = "RuleTitleCard with edit/delete")
private fun RuleTitleCardWithCallbacksPreview() {
    Scaffold(
        topBar = {
            TitleCustomTopAppBar(
                titleContent = {
                    RuleTitleCard(
                        ruleName = "Normal rule loooooooong",
                        onClickToggleAddRuleToFavourites = {},
                        isFavourite = false,
                        onClickEditRule = {},
                        onClickDuplicateRule = {},
                        onClickDeleteRule = {}
                    )
                },
                navigationIcon = { NavigateBackIconButton(onNavigateBack = {}) },
            )
        }
    ) { paddingValues -> Column(modifier = Modifier.padding(paddingValues)) {} }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview(name = "RuleTitleCard system rule")
private fun RuleTitleCardSystemRulePreview() {
    Scaffold(
        topBar = {
            TitleCustomTopAppBar(
                titleContent = {
                    RuleTitleCard(
                        ruleName = "ATP Tour",
                        onClickToggleAddRuleToFavourites = {},
                        isFavourite = false,
                        onClickDuplicateRule = {},
                        isSystem = true,
                    )
                },
                navigationIcon = { NavigateBackIconButton(onNavigateBack = {}) },
            )
        }
    ) { paddingValues -> Column(modifier = Modifier.padding(paddingValues)) {} }
}