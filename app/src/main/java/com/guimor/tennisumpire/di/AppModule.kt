package com.guimor.tennisumpire.di

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.guimor.tennisumpire.data.file.AppFileManager
import com.guimor.tennisumpire.data.file.AppPhotoStore
import com.guimor.tennisumpire.data.file.PhotoStore
import com.guimor.tennisumpire.data.local.AppDatabase
import com.guimor.tennisumpire.data.local.MIGRATION_1_2
import com.guimor.tennisumpire.data.local.player.PlayerRepositoryImpl
import com.guimor.tennisumpire.data.local.rule.RuleRepositoryImpl
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.data.preferences.dataStore
import com.guimor.tennisumpire.ui.message.UiMessageManager

interface AppModule {
    val db : AppDatabase
    val userPreferencesRepository: UserPreferencesRepository
    val playerRepository: PlayerRepositoryImpl
    val ruleRepository: RuleRepositoryImpl
    val appFileManager: AppFileManager
    val photoStore: PhotoStore
    val uiMessageManager: UiMessageManager
}

class AppModuleImpl(
    private val appContext: Context
) : AppModule {
    override val db = Room.databaseBuilder<AppDatabase>(
        context = appContext,
        name = "tennis-umpire-db"
    ).setDriver(AndroidSQLiteDriver())
        .addMigrations(MIGRATION_1_2)
        .build()
    //Same repository for all app, as the value is only instantiated once
    // With get() = I could do new repositories for each time I need them, but in this
    // case I want to use the same, so just '='.
    override val userPreferencesRepository: UserPreferencesRepository =
        UserPreferencesRepository(dataStore = appContext.dataStore)
    override val playerRepository: PlayerRepositoryImpl = PlayerRepositoryImpl(
        playerDao = db.playerDao()
    )
    override val ruleRepository: RuleRepositoryImpl = RuleRepositoryImpl(
        ruleDao = db.ruleDao()
    )
    override val appFileManager: AppFileManager =
        AppFileManager(context = appContext)
    override val photoStore: PhotoStore =
        AppPhotoStore(appFileManager = appFileManager)
    override val uiMessageManager: UiMessageManager = UiMessageManager()
}