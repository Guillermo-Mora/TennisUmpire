package com.guimor.tennisumpire.feature.main

import androidx.navigation3.runtime.NavKey
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.assignment_addFilledIcon
import com.guimor.tennisumpire.ui.icons.person_addIcon
import com.guimor.tennisumpire.ui.icons.sportsIcon
import com.guimor.tennisumpire.ui.icons.sports_tennisFilledIcon
import com.guimor.tennisumpire.feature.main.navigation.NavRoutesMain
import com.guimor.tennisumpire.ui.icons.addIcon
import com.guimor.tennisumpire.ui.icons.scoreboardFilledIcon

//Outside the object to get the context without problems (memory leaks)
fun NavKey.getCurrentScreenData(
    onNavigateToNewMatch: () -> Unit,
    onNavigateToNewResult: () -> Unit,
    onNavigateToNewPlayer: () -> Unit,
    onNavigateToNewRule: () -> Unit,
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
                    text = R.string.new_result,
                    description = R.string.new_result,
                    icon = scoreboardFilledIcon,
                    action = onNavigateToNewResult
                ),
            ),
        )

        NavRoutesMain.Players -> MainScreenData(
            title = R.string.players,
            fab = FabData(
                description = R.string.new_player,
                icon = person_addIcon,
                action = onNavigateToNewPlayer
            )
        )

        NavRoutesMain.Rules -> MainScreenData(
            title = R.string.rules,
            fab = FabData(
                description = R.string.new_rule,
                icon = assignment_addFilledIcon,
                action = onNavigateToNewRule
            ),
        )

        else -> MainScreenData(title = R.string.matches)
    }
}