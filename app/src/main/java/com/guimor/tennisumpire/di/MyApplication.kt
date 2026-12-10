package com.guimor.tennisumpire.di

import android.app.Application
import com.guimor.tennisumpire.data.local.rule.DefaultRulesInitializer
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
    lateinit var defaultRulesInitializer: DefaultRulesInitializer

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch { defaultRulesInitializer.ensureDefaults() }
    }
}
