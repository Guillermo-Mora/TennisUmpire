package com.guimor.tennisumpire.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.guimor.tennisumpire.dependency_injection.MyApplication
import com.guimor.tennisumpire.preferences_data_store.PreferencesDataStoreViewModel
import com.guimor.tennisumpire.ui.components.snackbar_host.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.components.snackbar_host.OperationSnackBarVisuals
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
import kotlinx.coroutines.flow.collect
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
    val snackbarHostState = remember { SnackbarHostState() }
    val uiMessageManager = MyApplication.appModule.uiMessageManager
    val context = LocalContext.current
    LaunchedEffect(uiMessageManager) {
        uiMessageManager.messages.collect { message ->
            snackbarHostState.showSnackbar(
                visuals = OperationSnackBarVisuals(
                    uiMessage = message,
                    duration = SnackbarDuration.Short,
                    message = context.getString(
                        message.text.resourceId,
                        *message.text.args.toTypedArray()
                    )
                )
            )
        }
    }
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
                onNavigateToEditPlayer = { playerUid ->
                    navigator.navigate(
                        NavRoutesRoot.EditPlayer(playerUid)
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
            NewPlayerScreen(
                newPlayerViewModel = viewModel(factory = EditOrNewPlayerViewModel.Factory()),
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.EditPlayer> { navEntry ->
            val playerUid = navEntry.playerUid
            EditPlayerScreen(
                editPlayerViewModel = viewModel(
                    factory = EditOrNewPlayerViewModel
                        .Factory(playerUid = playerUid),
                ),
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.PlayerProfile> { navEntry ->
            val playerUid = navEntry.playerUid
            PlayerProfileScreen(
                onNavigateBack = navigator::goBack,
                playerProfileViewModel = viewModel(
                    factory = PlayerProfileViewModel
                        .Factory(playerUid = playerUid)
                ),
                onNavigateToEditPlayer = { playerUid ->
                    navigator.navigate(
                        route = NavRoutesRoot.EditPlayer(playerUid = playerUid)
                    )
                }
            )
        }
        entry<NavRoutesRoot.NewRule> {
            NewRuleScreen(
                onNavigateBack = navigator::goBack,
                newRuleViewModel = viewModel(
                    factory = EditOrNewRuleViewModel
                        .Factory()
                )
            )
        }
        entry<NavRoutesRoot.EditRule> { navEntry ->
            val ruleUid = navEntry.ruleUid
            EditRuleScreen(
                onNavigateBack = navigator::goBack,
                editRuleViewModel = viewModel(
                    factory = EditOrNewRuleViewModel
                        .Factory(ruleUid = ruleUid)
                )
            )
        }
        entry<NavRoutesRoot.RuleDetails> { navEntry ->
            val ruleUid = navEntry.ruleUid
            RuleDetailsScreen(
                onNavigateBack = navigator::goBack,
                ruleDetailsViewModel = viewModel(
                    factory = RuleDetailsViewModel
                        .Factory(ruleUid = ruleUid)
                ),
                onNavigateToEditRule = { ruleUid ->
                    navigator.navigate(NavRoutesRoot.EditRule(ruleUid))
                }
            )
        }
    }
    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        NavDisplay(
            entries = rememberDecoratedNavEntries(
                entries = navigationState.toEntries(entryProvider),
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    //Each entry with its own ViewModelStoreOwner. So ViewModels get destroyed on
                    // back navigation (When it gets cleared from the backstack)
                    rememberViewModelStoreNavEntryDecorator(),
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
}
