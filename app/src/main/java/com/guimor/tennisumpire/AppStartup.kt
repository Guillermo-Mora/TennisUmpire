package com.guimor.tennisumpire

import android.content.Context
import com.guimor.tennisumpire.data.local.SoftDeleteManager
import com.guimor.tennisumpire.data.local.rule.DefaultRulesInitializer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * All work the app performs once per process start, launched from `MyApplication.onCreate` in the
 * application scope:
 *
 * 1. Clear temporary camera cache files on [Dispatchers.IO].
 * 2. Permanently remove players, rules, and matches soft-deleted during previous sessions.
 * 3. Seed the default rules (after the purge so a deleted default rule can be re-seeded).
 */
@Singleton
class AppStartup @Inject constructor(
    @ApplicationContext private val context: Context,
    private val softDeleteManager: SoftDeleteManager,
    private val defaultRulesInitializer: DefaultRulesInitializer,
) {
    suspend fun run() {
        clearCameraCache()
        softDeleteManager.purgeAll()
        defaultRulesInitializer.ensureDefaults()
    }

    private suspend fun clearCameraCache() {
        withContext(Dispatchers.IO) {
            val cacheDir = File(context.cacheDir, "camera_cache")
            cacheDir.listFiles()?.forEach { it.delete() }
        }
    }
}
