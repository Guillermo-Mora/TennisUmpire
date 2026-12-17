package com.guimor.tennisumpire.di

import android.app.Application
import com.guimor.tennisumpire.AppStartup
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class MyApplication : Application() {
    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    @Inject
    lateinit var appStartup: AppStartup

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch { appStartup.run() }
    }
}
