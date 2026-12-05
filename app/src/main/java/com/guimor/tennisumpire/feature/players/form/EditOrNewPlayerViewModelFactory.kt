package com.guimor.tennisumpire.feature.players.form

import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guimor.tennisumpire.di.MyApplication
import java.util.Locale

fun editOrNewPlayerViewModelFactory(
    playerUid: Int? = null,
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val appModule = MyApplication.appModule
        EditOrNewPlayerViewModel(
            playerRepository = appModule.playerRepository,
            photoStore = appModule.photoStore,
            uiMessageManager = appModule.uiMessageManager,
            userPreferencesRepository = appModule.userPreferencesRepository,
            locale = AppCompatDelegate.getApplicationLocales().get(0) ?: Locale.getDefault(),
            playerUid = playerUid
        )
    }
}
