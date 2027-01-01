package com.guimor.tennisumpire.navigation

import android.annotation.SuppressLint
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.guimor.tennisumpire.di.AppDependenciesEntryPoint
import com.guimor.tennisumpire.data.preferences.UserPreferences
import com.guimor.tennisumpire.ui.designsystem.LocalSnackbarHostState
import com.guimor.tennisumpire.ui.designsystem.OperationSnackBarVisuals
import com.guimor.tennisumpire.feature.players.form.PlayerFormRoot
import com.guimor.tennisumpire.feature.rules.form.RuleFormRoot
import com.guimor.tennisumpire.feature.main.MainRoot
import com.guimor.tennisumpire.feature.matches.NewMatchScreen
import com.guimor.tennisumpire.feature.results.form.EditOrNewResultRoot
import com.guimor.tennisumpire.feature.onboarding.OnboardingRoot
import com.guimor.tennisumpire.feature.players.profile.PlayerProfileRoot
import com.guimor.tennisumpire.feature.rules.details.RuleDetailsRoot
import com.guimor.tennisumpire.feature.settings.SettingsAboutScreen
import com.guimor.tennisumpire.feature.settings.SettingsRoot
import com.guimor.tennisumpire.feature.settings.SettingsUnitsRoot
import com.guimor.tennisumpire.feature.settings.SettingsUserInterfaceRoot
import com.guimor.tennisumpire.ui.message.UiMessageAction
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.collect

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun NavigationRoot(
    preferences: UserPreferences.LoadedUserPreferences,
) {
    val navigationState = rememberNavigationState(
        startRoute = startRouteFor(preferences),
        topLevelRoutes =
            setOf(
                NavRoutesRoot.Onboarding,
                NavRoutesRoot.Main
            )
    )
    val navigator = remember { Navigator(navigationState) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val appDependencies = remember(context) {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            AppDependenciesEntryPoint::class.java
        )
    }
    val uiMessageManager = appDependencies.uiMessageManager()
    val undoDeleteHandler = appDependencies.undoDeleteHandler()
    LaunchedEffect(uiMessageManager, undoDeleteHandler) {
        uiMessageManager.messages.collect { message ->
            val result = snackbarHostState.showSnackbar(
                visuals = OperationSnackBarVisuals(
                    uiMessage = message,
                    duration = if (message.action != null) {
                        SnackbarDuration.Long
                    } else {
                        SnackbarDuration.Short
                    },
                    actionLabel = message.action?.let { action ->
                        context.getString(
                            action.label.resourceId,
                            *action.label.args.toTypedArray()
                        )
                    },
                    message = context.getString(
                        message.text.resourceId,
                        *message.text.args.toTypedArray()
                    ),
                    withDismissAction = true
                )
            )
            val action = message.action
            if (result == SnackbarResult.ActionPerformed && action is UiMessageAction.UndoDelete) {
                undoDeleteHandler.undo(action)
            }
        }
    }
    val entryProvider = entryProvider {
        entry<NavRoutesRoot.Onboarding> {
            OnboardingRoot(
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
                onNavigateToDuplicatePlayer = { playerUid ->
                    navigator.navigate(
                        NavRoutesRoot.DuplicatePlayer(playerUid)
                    )
                },
                onNavigateToPlayerProfile = { playerUid ->
                    navigator.navigate(NavRoutesRoot.PlayerProfile(playerUid))
                },
                onNavigateToNewRule = { navigator.navigate(NavRoutesRoot.NewRule) },
                onNavigateToEditRule = { ruleUid ->
                    navigator.navigate(NavRoutesRoot.EditRule(ruleUid))
                },
                onNavigateToDuplicateRule = { ruleUid ->
                    navigator.navigate(NavRoutesRoot.DuplicateRule(ruleUid))
                },
                onNavigateToRuleDetails = { ruleUid ->
                    navigator.navigate(NavRoutesRoot.RuleDetails(ruleUid))
                }
            )
        }
        entry<NavRoutesRoot.Settings> {
            SettingsRoot(
                onNavigateBack = navigator::goBack,
                onNavigateToUserInterface = {
                    navigator.navigate(NavRoutesRoot.SettingsUserInterface)
                },
                onNavigateToUnits = {
                    navigator.navigate(NavRoutesRoot.SettingsUnits)
                },
                onNavigateToAbout = {
                    navigator.navigate(NavRoutesRoot.SettingsAbout)
                },
            )
        }
        entry<NavRoutesRoot.SettingsUserInterface> {
            SettingsUserInterfaceRoot(
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.SettingsUnits> {
            SettingsUnitsRoot(
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.SettingsAbout> {
            SettingsAboutScreen(
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.NewMatch> {
            NewMatchScreen(
                onNavigateBack = navigator::goBack
            )
        }
        entry<NavRoutesRoot.NewResult> {
            EditOrNewResultRoot(
                matchUid = null,
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.NewPlayer> {
            PlayerFormRoot(
                playerUid = null,
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.EditPlayer> { navEntry ->
            PlayerFormRoot(
                playerUid = navEntry.playerUid,
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.DuplicatePlayer> { navEntry ->
            PlayerFormRoot(
                playerUid = null,
                duplicateFromUid = navEntry.playerUid,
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
                },
                onNavigateToDuplicatePlayer = { playerUid ->
                    navigator.navigate(
                        route = NavRoutesRoot.DuplicatePlayer(playerUid = playerUid)
                    )
                }
            )
        }
        entry<NavRoutesRoot.NewRule> {
            RuleFormRoot(
                ruleUid = null,
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.EditRule> { navEntry ->
            RuleFormRoot(
                ruleUid = navEntry.ruleUid,
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.DuplicateRule> { navEntry ->
            RuleFormRoot(
                ruleUid = null,
                duplicateFromUid = navEntry.ruleUid,
                onNavigateBack = navigator::goBack,
            )
        }
        entry<NavRoutesRoot.RuleDetails> { navEntry ->
            RuleDetailsRoot(
                ruleUid = navEntry.ruleUid,
                onNavigateBack = navigator::goBack,
                onNavigateToEditRule = { ruleUid ->
                    navigator.navigate(NavRoutesRoot.EditRule(ruleUid))
                },
                onNavigateToDuplicateRule = { ruleUid ->
                    navigator.navigate(NavRoutesRoot.DuplicateRule(ruleUid))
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
