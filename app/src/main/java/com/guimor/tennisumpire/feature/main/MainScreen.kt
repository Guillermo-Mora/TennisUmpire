package com.guimor.tennisumpire.feature.main

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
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
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.feature.main.navigation.NavRoutesMain
import com.guimor.tennisumpire.feature.matches.MatchesRoot
import com.guimor.tennisumpire.feature.players.list.PlayersRoot
import com.guimor.tennisumpire.feature.rules.list.RulesRoot
import com.guimor.tennisumpire.navigation.Navigator
import com.guimor.tennisumpire.navigation.rememberNavigationState
import com.guimor.tennisumpire.navigation.toEntries
import com.guimor.tennisumpire.ui.designsystem.BaseNavigationBarItemData
import com.guimor.tennisumpire.ui.designsystem.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.icons.addIcon
import com.guimor.tennisumpire.ui.icons.assignmentFilledIcon
import com.guimor.tennisumpire.ui.icons.assignmentIcon
import com.guimor.tennisumpire.ui.icons.assignment_addFilledIcon
import com.guimor.tennisumpire.ui.icons.closeIcon
import com.guimor.tennisumpire.ui.icons.groupsFilledIcon
import com.guimor.tennisumpire.ui.icons.groupsIcon
import com.guimor.tennisumpire.ui.icons.person_addIcon
import com.guimor.tennisumpire.ui.icons.scoreboardFilledIcon
import com.guimor.tennisumpire.ui.icons.sports_tennisFilledIcon
import com.guimor.tennisumpire.ui.icons.sports_tennisIcon

/*
Text("On app launch, you will appear in matches screen")
Text("Inside here, you will be able to se matches ordered by date")
Text("You will also be able to filter them by player")
Text("You will also be able to delete matches")
Text("You will also be able to create folders for storing matches in custom folders" +
" Such as tournament x, or summer matches, etc")
Text("You will also be able to add matches to favourites")
Text("Inside each match, you can see all statistics (Do it like Sofascore)")
Text("On the players tab, you can create new players, add name, style (" +
"Backhand, weight, height, born date, profile picture, etc)")
Text("On each player tab, you can see their matches and global stats")
Text("When tapping on creating a new match, you will navigate to a different new window" +
" where you select all details before starting it, such as best of x, etc")
Text("For storing everything, I think I will use SQLDelight")
Text("I will also add an option for exporting the data from the app database")
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToNewMatch: () -> Unit,
    onNavigateToNewResult: () -> Unit,
    onNavigateToNewPlayer: () -> Unit,
    onNavigateToEditPlayer: (Int) -> Unit,
    onNavigateToPlayerProfile: (Int) -> Unit,
    onNavigateToNewRule: () -> Unit,
    onNavigateToEditRule: (Int) -> Unit,
    onNavigateToRuleDetails: (Int) -> Unit
) {
    val topLevelRoutes = setOf(
        NavRoutesMain.Matches,
        NavRoutesMain.Players,
        NavRoutesMain.Rules
    )
    val navigationState = rememberNavigationState(
        startRoute = NavRoutesMain.Matches,
        topLevelRoutes = topLevelRoutes
    )
    val navigator = remember { Navigator(navigationState) }
    val navigationBarItemsData = listOf(
        BaseNavigationBarItemData(
            newRoute = NavRoutesMain.Matches,
            label = stringResource(R.string.matches),
            icon = sports_tennisIcon,
            iconSelected = sports_tennisFilledIcon
        ),
        BaseNavigationBarItemData(
            newRoute = NavRoutesMain.Players,
            label = stringResource(R.string.players),
            icon = groupsIcon,
            iconSelected = groupsFilledIcon
        ),
        BaseNavigationBarItemData(
            newRoute = NavRoutesMain.Rules,
            label = stringResource(R.string.rules),
            icon = assignmentIcon,
            iconSelected = assignmentFilledIcon
        )
    )
    //INSTEAD OF ADDING A LOT OF WHEN FOR THE SAME NAVKEYS, ADD A SINGLE CALL HERE TO GET
    // THE CURRENT SCREEN DATA, AND USE ITS RESULTS ACROSS ALL THIS FILE.
    val currentScreenData = navigationState.topLevelRoute.getCurrentScreenData()

    //Scroll behavior for each individual screen
    val matchesScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val playersScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val rulesScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val entryProvider = entryProvider {
        entry<NavRoutesMain.Matches> {
            MatchesRoot(
                scrollBehavior = matchesScrollBehavior
            )
        }
        entry<NavRoutesMain.Players> {
            PlayersRoot(
                scrollBehavior = playersScrollBehavior,
                onNavigateBack = { navigator.goBackAndGetNewRoute() },
                onNavigateToEditPlayer = { playerUid -> onNavigateToEditPlayer(playerUid) },
                onNavigateToPlayerProfile = { playerUid -> onNavigateToPlayerProfile(playerUid) }
            )
        }
        entry<NavRoutesMain.Rules> {
            RulesRoot(
                scrollBehavior = rulesScrollBehavior,
                onNavigateBack = { navigator.goBackAndGetNewRoute() },
                onNavigateToEditRule = { ruleUid -> onNavigateToEditRule(ruleUid) },
                onNavigateToRuleDetails = { ruleUid -> onNavigateToRuleDetails(ruleUid) }
            )
        }
    }

    val currentScrollBehavior: TopAppBarScrollBehavior =
        when (navigationState.topLevelRoute) {
            is NavRoutesMain.Matches -> matchesScrollBehavior
            is NavRoutesMain.Players -> playersScrollBehavior
            is NavRoutesMain.Rules -> rulesScrollBehavior
            else -> matchesScrollBehavior
        }
    MainScaffold(
        title = when (navigationState.topLevelRoute) {
            is NavRoutesMain.Matches -> stringResource(R.string.matches)
            is NavRoutesMain.Players -> stringResource(R.string.players)
            is NavRoutesMain.Rules -> stringResource(R.string.rules)
            else -> ""
        },
        onNavigateToSettings = { onNavigateToSettings() },
        scrollBehavior = currentScrollBehavior,
        snackBarHostState = LocalSnackbarHostState.current,
        floatingActionButton = {
            when (navigationState.topLevelRoute) {
                is NavRoutesMain.Matches -> {
                    var expanded by rememberSaveable { mutableStateOf(false) }

                    data class FabMenuOption(
                        val icon: ImageVector,
                        val text: String,
                        val action: () -> Unit,
                    )

                    val items = listOf(
                        FabMenuOption(
                            icon = sports_tennisFilledIcon,
                            text = "New match",
                            action = onNavigateToNewMatch
                        ),
                        FabMenuOption(
                            icon = scoreboardFilledIcon,
                            text = "Add result",
                            action = onNavigateToNewResult
                        )
                    )
                    FloatingActionButtonMenu(
                        expanded = expanded,
                        button = {
                            ToggleFloatingActionButton(
                                checked = expanded,
                                onCheckedChange = { expanded = it }
                            ) {
                                Icon(
                                    imageVector = if (expanded) closeIcon else addIcon,
                                    contentDescription = null,
                                    tint = if (expanded) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        },
                    ) {
                        items.forEach {
                            FloatingActionButtonMenuItem(
                                onClick = {
                                    expanded = false
                                    it.action()
                                },
                                text = { Text(it.text) },
                                icon = {
                                    Icon(
                                        imageVector = it.icon,
                                        contentDescription = null
                                    )
                                }
                            )
                        }
                    }
                }

                is NavRoutesMain.Players -> {
                    MainFab(
                        icon = person_addIcon,
                        description = R.string.new_player,
                        onClick = onNavigateToNewPlayer
                    )
                }

                is NavRoutesMain.Rules -> {
                    MainFab(
                        icon = assignment_addFilledIcon,
                        description = R.string.new_rule,
                        onClick = onNavigateToNewRule
                    )
                }
            }
        },
        bottomBar = {
            MainNavigationBar(
                items = navigationBarItemsData,
                onNavigate = navigator::navigate,
                isSelected = { route: NavKey -> navigationState.topLevelRoute == route }
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NavDisplay(
                entries = navigationState.toEntries(entryProvider),
                onBack = navigator::goBack,
                transitionSpec = {
                    slideInHorizontally { it } + fadeIn() togetherWith
                            slideOutHorizontally { -it } + fadeOut()
                },
                popTransitionSpec = {
                    slideInHorizontally { -it } + fadeIn() togetherWith
                            slideOutHorizontally { it } + fadeOut()
                },
                predictivePopTransitionSpec = {
                    slideInHorizontally { -it } + fadeIn() togetherWith
                            slideOutHorizontally { it } + fadeOut()
                },
            )
        }
    }
}