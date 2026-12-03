package com.guimor.tennisumpire.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.guimor.tennisumpire.preferences_data_store.PreferencesDataStoreViewModel
import com.guimor.tennisumpire.ui.components.snackbar_host.ResultKeys
import com.guimor.tennisumpire.ui.screen.edit_player.EditPlayerScreen
import com.guimor.tennisumpire.ui.screen.edit_rule.EditRuleScreen
import com.guimor.tennisumpire.ui.screen.main.MainScreen
import com.guimor.tennisumpire.ui.screen.main.MainViewModel
import com.guimor.tennisumpire.ui.screen.new_match.NewMatchScreen
import com.guimor.tennisumpire.ui.screen.new_player.NewPlayerScreen
import com.guimor.tennisumpire.ui.screen.new_result.NewResultScreen
import com.guimor.tennisumpire.ui.screen.new_rule.NewRuleScreen
import com.guimor.tennisumpire.ui.screen.onboarding.OnBoardingScreen
import com.guimor.tennisumpire.ui.screen.player_profile.PlayerProfileScreen
import com.guimor.tennisumpire.ui.screen.player_profile.PlayerProfileViewModel
import com.guimor.tennisumpire.ui.screen.rule_details.RuleDetailsScreen
import com.guimor.tennisumpire.ui.screen.rule_details.RuleDetailsViewModel
import com.guimor.tennisumpire.ui.screen.settings.SettingsRoot
import com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_player.EditOrNewPlayerViewModel
import com.guimor.tennisumpire.ui.screen.shared_screen.edit_or_new_rule.EditOrNewRuleViewModel
import kotlinx.coroutines.runBlocking

@Composable
fun NavigationRoot(
    preferencesDataStoreViewModel: PreferencesDataStoreViewModel = viewModel(factory = PreferencesDataStoreViewModel.Factory)
) {
    //Get settings as reactive flow
    //val settings by settingsViewModel.userSettings.collectAsStateWithLifecycle()

    //I run it blocking for preventing the app ui to build anything before the first screen
    //is decided.
    val settings = runBlocking { preferencesDataStoreViewModel.getUserSettingsValue() }
    val navigationState = rememberNavigationState(
        startRoute =
            if (settings.isOnBoardingFinished) NavRoutesRoot.Main
            else NavRoutesRoot.OnBoarding,
        topLevelRoutes =
            setOf(
                NavRoutesRoot.OnBoarding,
                NavRoutesRoot.Main
            )
    )
    val navigator = remember { Navigator(navigationState) }
    val entryProvider = entryProvider {
        entry<NavRoutesRoot.OnBoarding> {
            OnBoardingScreen(
                onNavigateToMainScreen = {
                    navigator.clearPreviousRoutesAndNavigate(NavRoutesRoot.Main)
                }
            )
        }
        entry<NavRoutesRoot.Main> {
            MainScreen(
                mainViewModel = viewModel { MainViewModel() },
                onNavigateBack = navigator::goBack,
                onNavigateToSettings = { navigator.navigate(NavRoutesRoot.Settings) },
                onNavigateToNewMatch = { navigator.navigate(NavRoutesRoot.NewMatch) },
                onNavigateToNewResult = { navigator.navigate(NavRoutesRoot.NewResult) },
                onNavigateToNewPlayer = { navigator.navigate(NavRoutesRoot.NewPlayer) },
                onNavigateToEditPlayer = { playerUid, previousScreen ->
                    navigator.navigate(
                        NavRoutesRoot.EditPlayer(
                            playerUid,
                            previousScreen
                        )
                    )
                },
                onNavigateToPlayerProfile = { playerUid ->
                    navigator.navigate(NavRoutesRoot.PlayerProfile(playerUid))
                },
                onNavigateToNewRule = { navigator.navigate(NavRoutesRoot.NewRule) },
                onNavigateToEditRule = { ruleUid ->
                    navigator.navigate(NavRoutesRoot.EditRule(ruleUid))
                },
                onNavigateToRuleDetails = { ruleUid ->
                    navigator.navigate(NavRoutesRoot.RuleDetails(ruleUid))
                }
            )
        }
        entry<NavRoutesRoot.Settings> {
            SettingsRoot(
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.NewMatch> {
            NewMatchScreen(
                onNavigateBack = navigator::goBack
            )
        }
        entry<NavRoutesRoot.NewResult> {
            NewResultScreen(
                onNavigateBack = navigator::goBack
            )
        }
        entry<NavRoutesRoot.NewPlayer> {
            val resultBus = LocalResultEventBus.current
            NewPlayerScreen(
                onOperationSuccess = { result ->
                    resultBus.sendResult(
                        resultKey = ResultKeys.MAIN,
                        result = result
                    )
                },
                newPlayerViewModel = viewModel(factory = EditOrNewPlayerViewModel.Factory()),
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.EditPlayer> { navEntry ->
            val resultBus = LocalResultEventBus.current
            val playerUid = navEntry.playerUid
            val previousScreen = navEntry.previousScreen
            EditPlayerScreen(
                onOperationSuccess = { result ->
                    resultBus.sendResult(
                        resultKey = if (previousScreen == "profile") ResultKeys.PLAYER_PROFILE
                        else ResultKeys.MAIN,
                        result = result
                    )
                },
                editPlayerViewModel = viewModel(
                    factory = EditOrNewPlayerViewModel
                        .Factory(playerUid = playerUid),
                ),
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.PlayerProfile> { navEntry ->
            val playerUid = navEntry.playerUid
            val resultBus = LocalResultEventBus.current
            PlayerProfileScreen(
                onNavigateBack = navigator::goBack,
                playerProfileViewModel = viewModel(
                    factory = PlayerProfileViewModel
                        .Factory(playerUid = playerUid)
                ),
                onNavigateToEditPlayer = { playerUid ->
                    navigator.navigate(
                        route = NavRoutesRoot.EditPlayer(
                            playerUid = playerUid,
                            previousScreen = "profile"
                        )
                    )
                },
                onOperationSuccess = { result ->
                    resultBus.sendResult(
                        resultKey = ResultKeys.MAIN,
                        result = result
                    )
                }
            )
        }
        entry<NavRoutesRoot.NewRule> {
            val resultBus = LocalResultEventBus.current
            NewRuleScreen(
                onNavigateBack = navigator::goBack,
                newRuleViewModel = viewModel(
                    factory = EditOrNewRuleViewModel
                        .Factory()
                ),
                onOperationSuccess = { result ->
                    resultBus.sendResult(
                        resultKey = ResultKeys.MAIN,
                        result = result
                    )
                }
            )
        }
        entry<NavRoutesRoot.EditRule> { navEntry ->
            val resultBus = LocalResultEventBus.current
            val ruleUid = navEntry.ruleUid
            EditRuleScreen(
                onNavigateBack = navigator::goBack,
                editRuleViewModel = viewModel(
                    factory = EditOrNewRuleViewModel
                        .Factory(ruleUid = ruleUid)
                ),
                onOperationSuccess = { result ->
                    resultBus.sendResult(
                        resultKey = ResultKeys.MAIN,
                        result = result
                    )
                }
            )
        }
        entry<NavRoutesRoot.RuleDetails> { navEntry ->
            val ruleUid = navEntry.ruleUid
            val resultBus = LocalResultEventBus.current
            RuleDetailsScreen(
                onNavigateBack = navigator::goBack,
                ruleDetailsViewModel = viewModel(
                    factory = RuleDetailsViewModel
                        .Factory(ruleUid = ruleUid)
                ),
                onNavigateToEditRule = { ruleUid ->
                    navigator.navigate(NavRoutesRoot.EditRule(ruleUid))
                },
                onOperationSuccess = { result ->
                    resultBus.sendResult(
                        resultKey = ResultKeys.MAIN,
                        result = result
                    )
                }
            )
        }
    }
    NavDisplay(
        entries = rememberDecoratedNavEntries(
            entries = navigationState.toEntries(entryProvider),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                //Each entry with its own ViewModelStoreOwner. So ViewModels get destroyed on
                // back navigation (When it gets cleared from the backstack)
                rememberViewModelStoreNavEntryDecorator(),
                rememberResultEventBusNavEntryDecorator()
            )
        ),
        onBack = navigator::goBack,
        transitionSpec = {
            slideInHorizontally { it } + fadeIn() togetherWith
                    slideOutHorizontally { -it }
        },
        popTransitionSpec = {
            slideInHorizontally { -it } + fadeIn() togetherWith
                    slideOutHorizontally { it }
        },
        predictivePopTransitionSpec = {
            slideInHorizontally { -it } + fadeIn() togetherWith
                    slideOutHorizontally { it }
        },
    )
}