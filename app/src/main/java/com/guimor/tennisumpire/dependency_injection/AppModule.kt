package com.guimor.tennisumpire.dependency_injection

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.guimor.tennisumpire.dataStore
import com.guimor.tennisumpire.file_manager.AppFileManager
import com.guimor.tennisumpire.preferences_data_store.UserPreferencesRepository
import com.guimor.tennisumpire.room_database.AppDatabase
import com.guimor.tennisumpire.room_database.player.PlayerRepositoryImpl
import com.guimor.tennisumpire.room_database.rule.RuleRepositoryImpl
import com.guimor.tennisumpire.ui.messages.UiMessageManager

interface AppModule {
    val db : AppDatabase
    val userPreferencesRepository: UserPreferencesRepository
    val playerRepository: PlayerRepositoryImpl
    val ruleRepository: RuleRepositoryImpl
    val appFileManager: AppFileManager
    val uiMessageManager: UiMessageManager
}

class AppModuleImpl(
    private val appContext: Context
) : AppModule {
    override val db = Room.databaseBuilder<AppDatabase>(
        context = appContext,
        name = "tennis-umpire-db"
    ).setDriver(AndroidSQLiteDriver()).build()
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
    override val uiMessageManager: UiMessageManager = UiMessageManager()
}