package com.guimor.tennisumpire.navigation

import androidx.navigation3.runtime.NavKey
import com.guimor.tennisumpire.data.preferences.UserPreferences

/**
 * The first screen for the stored onboarding state. Kept as a pure function so the decision is
 * covered by an L1 test and does not depend on Compose or Android.
 */
fun startRouteFor(preferences: UserPreferences.LoadedUserPreferences): NavKey =
    if (preferences.isOnboardingFinished) NavRoutesRoot.Main else NavRoutesRoot.Onboarding
