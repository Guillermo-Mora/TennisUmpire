package com.guimor.tennisumpire.data.preferences

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object PreferencesDataStoreKeys {
    val IS_ONBOARDING_FINISHED = booleanPreferencesKey("is_onboarding_finished")

    /**
     * True once the default rules have been inserted. It means "ever seeded", so a future
     * release that adds defaults needs an integer version key and a `<` comparison instead of
     * this boolean.
     */
    val DEFAULT_RULES_SEEDED = booleanPreferencesKey("default_rules_seeded")

    val HEIGHT_FORMAT = stringPreferencesKey("height_format")
    val WEIGHT_FORMAT = stringPreferencesKey("weight_format")
    val THEME = stringPreferencesKey("theme")
}