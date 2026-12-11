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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.model.player.PlayerFilters
import com.guimor.tennisumpire.domain.model.rule.RuleFilters
import com.guimor.tennisumpire.feature.main.components.MainFab
import com.guimor.tennisumpire.feature.main.components.MainSearchTopAppBar
import com.guimor.tennisumpire.feature.main.navigation.NavRoutesMain
import com.guimor.tennisumpire.feature.matches.MatchesRoot
import com.guimor.tennisumpire.feature.players.list.PlayerFiltersSaver
import com.guimor.tennisumpire.feature.players.list.PlayersRoot
import com.guimor.tennisumpire.feature.players.list.components.PlayerFiltersSheet
import com.guimor.tennisumpire.feature.rules.list.RuleFiltersSaver
import com.guimor.tennisumpire.feature.rules.list.RulesRoot
import com.guimor.tennisumpire.feature.rules.list.components.RuleFiltersSheet
import com.guimor.tennisumpire.navigation.Navigator
import com.guimor.tennisumpire.navigation.rememberNavigationState
import com.guimor.tennisumpire.navigation.toEntries
import com.guimor.tennisumpire.ui.designsystem.BaseNavigationBarItemData
import com.guimor.tennisumpire.ui.designsystem.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.designsystem.MainTopAppBar
import com.guimor.tennisumpire.ui.icons.assignmentFilledIcon
import com.guimor.tennisumpire.ui.icons.assignmentIcon
import com.guimor.tennisumpire.ui.icons.groupsFilledIcon
import com.guimor.tennisumpire.ui.icons.groupsIcon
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
    onNavigateToDuplicatePlayer: (Int) -> Unit,
    onNavigateToPlayerProfile: (Int) -> Unit,
    onNavigateToNewRule: () -> Unit,
    onNavigateToEditRule: (Int) -> Unit,
    onNavigateToDuplicateRule: (Int) -> Unit,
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

    var playersQuery by rememberSaveable { mutableStateOf("") }
    var rulesQuery by rememberSaveable { mutableStateOf("") }
    var matchesQuery by rememberSaveable { mutableStateOf("") }
    var playersFilters by rememberSaveable(stateSaver = PlayerFiltersSaver) {
        mutableStateOf(PlayerFilters())
    }
    var showPlayersFilters by rememberSaveable { mutableStateOf(false) }
    var rulesFilters by rememberSaveable(stateSaver = RuleFiltersSaver) {
        mutableStateOf(RuleFilters())
    }
    var showRulesFilters by rememberSaveable { mutableStateOf(false) }

    val matchesScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val playersScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val rulesScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val currentScreenData: MainScreenData = navigationState.topLevelRoute.getCurrentScreenData(
        onNavigateToNewMatch = onNavigateToNewMatch,
        onNavigateToNewResult = onNavigateToNewResult,
        onNavigateToNewPlayer = onNavigateToNewPlayer,
        onNavigateToNewRule = onNavigateToNewRule
    )

    val entryProvider = entryProvider {
        entry<NavRoutesMain.Matches> {
            MatchesRoot(
                scrollBehavior = matchesScrollBehavior
            )
        }
        entry<NavRoutesMain.Players> {
            PlayersRoot(
                searchQuery = playersQuery,
                filters = playersFilters,
                scrollBehavior = playersScrollBehavior,
                onNavigateBack = navigator::goBackAndGetNewRoute,
                onNavigateToEditPlayer = onNavigateToEditPlayer,
                onNavigateToDuplicatePlayer = onNavigateToDuplicatePlayer,
                onNavigateToPlayerProfile = onNavigateToPlayerProfile
            )
        }
        entry<NavRoutesMain.Rules> {
            RulesRoot(
                searchQuery = rulesQuery,
                filters = rulesFilters,
                scrollBehavior = rulesScrollBehavior,
                onNavigateBack = navigator::goBackAndGetNewRoute,
                onNavigateToEditRule = onNavigateToEditRule,
                onNavigateToDuplicateRule = onNavigateToDuplicateRule,
                onNavigateToRuleDetails = onNavigateToRuleDetails
            )
        }
    }

    MainScaffold(
        topBar = {
            when (navigationState.topLevelRoute) {
                is NavRoutesMain.Matches -> MainSearchTopAppBar(
                    query = matchesQuery,
                    onQueryChange = { matchesQuery = it },
                    onFilterClick = { },
                    activeFilterCount = 0,
                    onNavigateToSettings = onNavigateToSettings,
                    scrollBehavior = matchesScrollBehavior,
                )

                is NavRoutesMain.Players -> MainSearchTopAppBar(
                    query = playersQuery,
                    onQueryChange = { playersQuery = it },
                    onFilterClick = { showPlayersFilters = true },
                    activeFilterCount = playersFilters.activeCount,
                    onNavigateToSettings = onNavigateToSettings,
                    scrollBehavior = playersScrollBehavior,
                )

                is NavRoutesMain.Rules -> MainSearchTopAppBar(
                    query = rulesQuery,
                    onQueryChange = { rulesQuery = it },
                    onFilterClick = { showRulesFilters = true },
                    activeFilterCount = rulesFilters.activeCount,
                    onNavigateToSettings = onNavigateToSettings,
                    scrollBehavior = rulesScrollBehavior,
                )

                else -> {}
            }
        },
        snackBarHostState = LocalSnackbarHostState.current,
        floatingActionButton = {
            currentScreenData.fab?.let { fab ->
                MainFab(
                    fab = fab,
                    fabOptions = currentScreenData.fabOptions
                )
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
    if (showPlayersFilters && navigationState.topLevelRoute is NavRoutesMain.Players) {
        PlayerFiltersSheet(
            appliedFilters = playersFilters,
            onApply = { filters ->
                playersFilters = filters
                showPlayersFilters = false
            },
            onDismiss = { showPlayersFilters = false },
        )
    }
    if (showRulesFilters && navigationState.topLevelRoute is NavRoutesMain.Rules) {
        RuleFiltersSheet(
            appliedFilters = rulesFilters,
            onApply = { filters ->
                rulesFilters = filters
                showRulesFilters = false
            },
            onDismiss = { showRulesFilters = false },
        )
    }
}