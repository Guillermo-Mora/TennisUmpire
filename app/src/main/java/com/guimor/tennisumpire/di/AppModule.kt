package com.guimor.tennisumpire.di

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.guimor.tennisumpire.data.file.AppFileManager
import com.guimor.tennisumpire.data.file.AppPhotoStore
import com.guimor.tennisumpire.data.file.PhotoStore
import com.guimor.tennisumpire.data.local.AppDatabase
import com.guimor.tennisumpire.data.local.MIGRATION_1_2
import com.guimor.tennisumpire.data.local.SoftDeleteManager
import com.guimor.tennisumpire.data.local.match.MatchDao
import com.guimor.tennisumpire.data.local.match.MatchRepository
import com.guimor.tennisumpire.data.local.match.MatchRepositoryImpl
import com.guimor.tennisumpire.data.local.player.PlayerDao
import com.guimor.tennisumpire.data.local.player.PlayerRepository
import com.guimor.tennisumpire.data.local.player.PlayerRepositoryImpl
import com.guimor.tennisumpire.data.local.rule.DefaultRulesInitializer
import com.guimor.tennisumpire.data.local.rule.RuleDao
import com.guimor.tennisumpire.data.local.rule.RuleRepository
import com.guimor.tennisumpire.data.local.rule.RuleRepositoryImpl
import com.guimor.tennisumpire.data.local.surface.DefaultSurfacesInitializer
import com.guimor.tennisumpire.data.local.surface.SurfaceDao
import com.guimor.tennisumpire.data.local.surface.SurfaceRepository
import com.guimor.tennisumpire.data.local.surface.SurfaceRepositoryImpl
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.data.preferences.dataStore
import com.guimor.tennisumpire.ui.message.UiMessageManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = Room.databaseBuilder<AppDatabase>(
        context = context,
        name = "tennis-umpire-db"
    ).setDriver(AndroidSQLiteDriver())
        .addMigrations(MIGRATION_1_2)
        .build()

    @Provides
    fun providePlayerDao(db: AppDatabase): PlayerDao = db.playerDao()

    @Provides
    fun provideRuleDao(db: AppDatabase): RuleDao = db.ruleDao()

    @Provides
    fun provideMatchDao(db: AppDatabase): MatchDao = db.matchDao()

    @Provides
    fun provideSurfaceDao(db: AppDatabase): SurfaceDao = db.surfaceDao()

    @Provides
    @Singleton
    fun provideUserPreferencesRepository(
        @ApplicationContext context: Context,
        @ApplicationScope appScope: CoroutineScope,
    ): UserPreferencesRepository =
        UserPreferencesRepository(
            dataStore = context.dataStore,
            appScope = appScope,
        )

    @Provides
    @Singleton
    fun providePlayerRepository(playerDao: PlayerDao): PlayerRepository =
        PlayerRepositoryImpl(playerDao = playerDao)

    @Provides
    @Singleton
    fun provideRuleRepository(ruleDao: RuleDao): RuleRepository =
        RuleRepositoryImpl(ruleDao = ruleDao)

    @Provides
    @Singleton
    fun provideMatchRepository(matchDao: MatchDao): MatchRepository =
        MatchRepositoryImpl(matchDao = matchDao)

    @Provides
    @Singleton
    fun provideSurfaceRepository(surfaceDao: SurfaceDao): SurfaceRepository =
        SurfaceRepositoryImpl(surfaceDao = surfaceDao)

    @Provides
    @Singleton
    fun provideSoftDeleteManager(
        playerRepository: PlayerRepository,
        ruleRepository: RuleRepository,
        matchRepository: MatchRepository,
    ): SoftDeleteManager = SoftDeleteManager(
        playerRepository = playerRepository,
        ruleRepository = ruleRepository,
        matchRepository = matchRepository,
    )

    @Provides
    @Singleton
    fun provideAppFileManager(
        @ApplicationContext context: Context
    ): AppFileManager = AppFileManager(context = context)

    @Provides
    @Singleton
    fun providePhotoStore(appFileManager: AppFileManager): PhotoStore =
        AppPhotoStore(appFileManager = appFileManager)

    @Provides
    @Singleton
    fun provideUiMessageManager(): UiMessageManager = UiMessageManager()

    /**
     * Application-lifetime scope for work nobody waits for, such as seeding the default rules or
     * keeping the single preferences [kotlinx.coroutines.flow.StateFlow] warm.
     */
    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Provides
    @Singleton
    fun provideDefaultRulesInitializer(
        ruleRepository: RuleRepository,
        userPreferencesRepository: UserPreferencesRepository,
    ): DefaultRulesInitializer = DefaultRulesInitializer(
        ruleRepository = ruleRepository,
        userPreferencesRepository = userPreferencesRepository,
    )

    @Provides
    @Singleton
    fun provideDefaultSurfacesInitializer(
        surfaceRepository: SurfaceRepository,
    ): DefaultSurfacesInitializer = DefaultSurfacesInitializer(
        surfaceRepository = surfaceRepository,
    )
}
