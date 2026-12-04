package com.guimor.tennisumpire.data.preferences

import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Theme
import com.guimor.tennisumpire.domain.model.preferences.Weight

sealed class UserPreferences {
        data class LoadedUserPreferences(
                val isOnboardingFinished: Boolean = false,
                val heightFormat: Height = Height.CENTIMETERS,
                val weightFormat: Weight = Weight.KILOGRAMS,
                val theme: Theme = Theme.SYSTEM
        ) : UserPreferences()

        object LoadingUserPreferences : UserPreferences()
}

fun <T>UserPreferences.value(
        function: (UserPreferences.LoadedUserPreferences) -> T
): T? = when(this) {
        is UserPreferences.LoadedUserPreferences -> function(this)
        UserPreferences.LoadingUserPreferences -> null
}