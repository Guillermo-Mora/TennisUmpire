package com.guimor.tennisumpire.ui.navigation

import android.annotation.SuppressLint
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
import com.guimor.tennisumpire.ui.screen.edit_player.EditPlayerRoot
import com.guimor.tennisumpire.ui.screen.edit_rule.EditRuleRoot
import com.guimor.tennisumpire.ui.screen.main.MainRoot
import com.guimor.tennisumpire.ui.screen.new_match.NewMatchScreen
import com.guimor.tennisumpire.ui.screen.new_player.NewPlayerRoot
import com.guimor.tennisumpire.ui.screen.new_result.NewResultScreen
import com.guimor.tennisumpire.ui.screen.new_rule.NewRuleRoot
import com.guimor.tennisumpire.ui.screen.onboarding.OnBoardingRoot
import com.guimor.tennisumpire.ui.screen.player_profile.PlayerProfileRoot
import com.guimor.tennisumpire.ui.screen.rule_details.RuleDetailsRoot
import com.guimor.tennisumpire.ui.screen.settings.SettingsRoot
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking

@SuppressLint("LocalContextGetResourceValueCall")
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
            OnBoardingRoot(
                onNavigateToMainScreen = {
                    navigator.clearPreviousRoutesAndNavigate(NavRoutesRoot.Main)
                }
            )
        }
        entry<NavRoutesRoot.Main> {
            MainRoot(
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
            NewPlayerRoot(
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.EditPlayer> { navEntry ->
            EditPlayerRoot(
                playerUid = navEntry.playerUid,
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.PlayerProfile> { navEntry ->
            PlayerProfileRoot(
                playerUid = navEntry.playerUid,
                onNavigateBack = navigator::goBack,
                onNavigateToEditPlayer = { playerUid ->
                    navigator.navigate(
                        route = NavRoutesRoot.EditPlayer(playerUid = playerUid)
                    )
                }
            )
        }
        entry<NavRoutesRoot.NewRule> {
            NewRuleRoot(
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.EditRule> { navEntry ->
            EditRuleRoot(
                ruleUid = navEntry.ruleUid,
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.RuleDetails> { navEntry ->
            RuleDetailsRoot(
                ruleUid = navEntry.ruleUid,
                onNavigateBack = navigator::goBack,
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
