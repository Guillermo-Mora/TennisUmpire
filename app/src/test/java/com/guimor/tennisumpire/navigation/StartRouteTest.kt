package com.guimor.tennisumpire.navigation

import com.guimor.tennisumpire.data.preferences.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Test

class StartRouteTest {
    @Test
    fun `completed onboarding starts on main`() {
        val preferences = UserPreferences.LoadedUserPreferences(isOnboardingFinished = true)

        assertEquals(NavRoutesRoot.Main, startRouteFor(preferences))
    }

    @Test
    fun `pending onboarding starts on onboarding`() {
        val preferences = UserPreferences.LoadedUserPreferences(isOnboardingFinished = false)

        assertEquals(NavRoutesRoot.Onboarding, startRouteFor(preferences))
    }
}
