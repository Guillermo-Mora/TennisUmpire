package com.guimor.tennisumpire.feature.main

import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.navigation3.runtime.NavKey
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.feature.main.navigation.NavRoutesMain
import com.guimor.tennisumpire.ui.icons.addIcon
import com.guimor.tennisumpire.ui.icons.assignment_addFilledIcon
import com.guimor.tennisumpire.ui.icons.person_addIcon
import com.guimor.tennisumpire.ui.icons.scoreboardFilledIcon
import com.guimor.tennisumpire.ui.icons.sports_tennisFilledIcon

fun NavKey.getCurrentScreenData(
    onNavigateToNewMatch: () -> Unit,
    onNavigateToNewResult: () -> Unit,
    onNavigateToNewPlayer: () -> Unit,
    onNavigateToNewRule: () -> Unit,
    matchesScrollBehavior: () -> TopAppBarScrollBehavior,
    playersScrollBehavior: () -> TopAppBarScrollBehavior,
    rulesScrollBehavior: () -> TopAppBarScrollBehavior,
): MainScreenData {
    return when (this) {
        NavRoutesMain.Matches -> MainScreenData(
            title = R.string.matches,

            fab = FabData(
                description = null,
                icon = addIcon,
                action = null
            ),
            fabOptions = listOf(
                FabData(
                    text = R.string.new_match,
                    description = R.string.new_match,
                    icon = sports_tennisFilledIcon,
                    action = onNavigateToNewMatch
                ),
                FabData(
                    text = R.string.add_result,
                    description = R.string.add_result,
                    icon = scoreboardFilledIcon,
                    action = onNavigateToNewResult
                ),
            ),
            scrollBehavior = matchesScrollBehavior,
        )

        NavRoutesMain.Players -> MainScreenData(
            title = R.string.players,
            fab = FabData(
                description = R.string.new_player,
                icon = person_addIcon,
                action = onNavigateToNewPlayer
            ),
            scrollBehavior = playersScrollBehavior,
        )

        NavRoutesMain.Rules -> MainScreenData(
            title = R.string.rules,
            fab = FabData(
                description = R.string.new_rule,
                icon = assignment_addFilledIcon,
                action = onNavigateToNewRule
            ),
            scrollBehavior = rulesScrollBehavior,
        )

        else -> MainScreenData(
            title = R.string.matches,
            scrollBehavior = matchesScrollBehavior,
        )
    }
}