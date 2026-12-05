package com.guimor.tennisumpire.feature.main

import androidx.navigation3.runtime.NavKey
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.ui.icons.assignment_addFilledIcon
import com.guimor.tennisumpire.ui.icons.person_addIcon
import com.guimor.tennisumpire.ui.icons.sportsIcon
import com.guimor.tennisumpire.ui.icons.sports_tennisFilledIcon
import com.guimor.tennisumpire.feature.main.navigation.NavRoutesMain

//Outside the object to get the context without problems (memory leaks)
fun NavKey.getCurrentScreenData(): MainScreenData {
    return when (this) {
        NavRoutesMain.Matches -> MainScreenData(
            title = R.string.matches,
            fabDescription = R.string.new_match,
            fabIcon = sports_tennisFilledIcon
        )

        NavRoutesMain.Players -> MainScreenData(
            title = R.string.players,
            fabDescription = R.string.new_player,
            fabIcon = person_addIcon
        )

        NavRoutesMain.Rules -> MainScreenData(
            title = R.string.rules,
            fabDescription = R.string.new_rule,
            fabIcon = assignment_addFilledIcon
        )

        else -> MainScreenData(
            title = R.string.matches,
            fabDescription = R.string.new_match,
            fabIcon = sportsIcon
        )
    }
}