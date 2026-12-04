package com.guimor.tennisumpire.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.preferencesDataStore
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Theme
import com.guimor.tennisumpire.domain.model.preferences.Weight

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    corruptionHandler = ReplaceFileCorruptionHandler {
        preferencesOf(
            PreferencesDataStoreKeys.IS_ONBOARDING_FINISHED to true,
            PreferencesDataStoreKeys.HEIGHT_FORMAT to Height.CENTIMETERS.name,
            PreferencesDataStoreKeys.WEIGHT_FORMAT to Weight.KILOGRAMS.name,
            PreferencesDataStoreKeys.THEME to Theme.SYSTEM.name
        )
    }
)
