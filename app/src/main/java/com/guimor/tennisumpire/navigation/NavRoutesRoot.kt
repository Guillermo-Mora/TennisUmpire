package com.guimor.tennisumpire.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface NavRoutesRoot {
    @Serializable
    data object Onboarding :
        NavKey

    @Serializable
    data object Main :
        NavKey

    @Serializable
    data object Settings :
        NavKey

    @Serializable
    data object SettingsUserInterface :
        NavKey

    @Serializable
    data object SettingsUnits :
        NavKey

    @Serializable
    data object SettingsAbout :
        NavKey

    @Serializable
    data object NewMatch :
        NavKey

    @Serializable
    data object NewResult :
        NavKey

    @Serializable
    data object NewPlayer :
        NavKey

    @Serializable
    data class EditPlayer(
        val playerUid: Int
    ) :
        NavKey

    @Serializable
    data class DuplicatePlayer(
        val playerUid: Int
    ) :
        NavKey

    @Serializable
    data class PlayerProfile(
        val playerUid: Int
    ) :
        NavKey

    @Serializable
    data object NewRule :
        NavKey

    @Serializable
    data class EditRule(
        val ruleUid: Int,
    ) :
        NavKey

    @Serializable
    data class DuplicateRule(
        val ruleUid: Int,
    ) :
        NavKey

    @Serializable
    data class RuleDetails(
        val ruleUid: Int
    ) :
        NavKey
}