package com.guimor.tennisumpire.feature.main

import androidx.compose.material3.NavigationBar
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import com.guimor.tennisumpire.ui.designsystem.BaseNavigationBarItem
import com.guimor.tennisumpire.ui.designsystem.BaseNavigationBarItemData

@Composable
fun MainNavigationBar(
    items: List<BaseNavigationBarItemData>,
    onNavigate: (NavKey) -> Unit,
    isSelected: (NavKey) -> Boolean,
) {
    NavigationBar {
        items.forEach {
            BaseNavigationBarItem(
                newRoute = it.newRoute,
                onClick = onNavigate,
                selected = isSelected,
                label = it.label,
                icon = it.icon,
                iconSelected = it.iconSelected
            )
        }
    }
}
