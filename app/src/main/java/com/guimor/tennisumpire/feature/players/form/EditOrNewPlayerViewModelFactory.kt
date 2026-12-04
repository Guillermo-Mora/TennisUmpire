package com.guimor.tennisumpire.feature.players.form

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guimor.tennisumpire.di.MyApplication

fun editOrNewPlayerViewModelFactory(
    playerUid: Int? = null,
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val appModule = MyApplication.appModule
        EditOrNewPlayerViewModel(
            playerRepository = appModule.playerRepository,
            photoStore = appModule.photoStore,
            uiMessageManager = appModule.uiMessageManager,
            playerUid = playerUid
        )
    }
}
