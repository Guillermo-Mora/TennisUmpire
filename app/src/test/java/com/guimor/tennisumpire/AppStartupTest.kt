package com.guimor.tennisumpire

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.guimor.tennisumpire.data.local.SoftDeleteManager
import com.guimor.tennisumpire.data.local.match.FakeMatchRepository
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.data.local.rule.DefaultRules
import com.guimor.tennisumpire.data.local.rule.DefaultRulesInitializer
import com.guimor.tennisumpire.data.local.rule.FakeRuleRepository
import com.guimor.tennisumpire.data.local.surface.DefaultSurfaces
import com.guimor.tennisumpire.data.local.surface.DefaultSurfacesInitializer
import com.guimor.tennisumpire.data.local.surface.FakeSurfaceRepository
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.testing.builders.MatchBuilder
import com.guimor.tennisumpire.testing.builders.MatchWithDetailsBuilder
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.builders.RuleBuilder
import com.guimor.tennisumpire.testing.fakes.FakePreferencesDataStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class AppStartupTest {
    @Test
    fun `run clears the camera cache, purges deleted rows, and seeds rules and surfaces`() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val cameraCache = File(context.cacheDir, "camera_cache").apply { mkdirs() }
            val cachedPhoto = File(cameraCache, "photo.jpg").apply { writeText("cached") }
            assertTrue(cachedPhoto.exists())

            val activePlayer = PlayerBuilder().withUid(1).withIsDeleted(false).build()
            val deletedPlayer = PlayerBuilder().withUid(2).withIsDeleted(true).build()
            val activeRule = RuleBuilder()
                .withUid(1)
                .withName("My custom rule")
                .withIsDeleted(false)
                .build()
            val deletedDefaultRule = RuleBuilder()
                .withUid(2)
                .withName(DefaultRules.all.first().name)
                .withIsDeleted(true)
                .build()
            val activeMatch = MatchWithDetailsBuilder()
                .withMatch(MatchBuilder().withUid(1).withIsDeleted(false).build())
                .build()
            val deletedMatch = MatchWithDetailsBuilder()
                .withMatch(MatchBuilder().withUid(2).withIsDeleted(true).build())
                .build()
            val playerRepository = FakePlayerRepository(
                players = listOf(activePlayer, deletedPlayer)
            )
            val ruleRepository = FakeRuleRepository(
                rules = listOf(activeRule, deletedDefaultRule)
            )
            val matchRepository = FakeMatchRepository(
                matches = listOf(activeMatch, deletedMatch)
            )
            val surfaceRepository = FakeSurfaceRepository()
            val preferences = UserPreferencesRepository(
                dataStore = FakePreferencesDataStore(),
                appScope = backgroundScope,
            )
            val appStartup = AppStartup(
                context = context,
                softDeleteManager = SoftDeleteManager(
                    playerRepository,
                    ruleRepository,
                    matchRepository,
                ),
                defaultRulesInitializer = DefaultRulesInitializer(
                    ruleRepository = ruleRepository,
                    userPreferencesRepository = preferences,
                ),
                defaultSurfacesInitializer = DefaultSurfacesInitializer(
                    surfaceRepository = surfaceRepository,
                ),
            )

            appStartup.run()

            assertFalse(cachedPhoto.exists())
            assertEquals(listOf(activePlayer), playerRepository.allPlayers)
            assertEquals(listOf(activeMatch), matchRepository.allMatches)
            assertEquals(listOf(activeRule) + DefaultRules.all.map { rule ->
                    ruleRepository.allRules.first { it.name == rule.name }
                },
                ruleRepository.allRules
            )
            assertFalse(ruleRepository.allRules.any { it.isDeleted })
            assertTrue(preferences.areDefaultRulesSeeded())
            assertEquals(
                DefaultSurfaces.all.map { it.name }.toSet(),
                surfaceRepository.surfaces.map { it.name }.toSet()
            )
            assertEquals(DefaultSurfaces.all.size, surfaceRepository.surfaces.size)
        }

    @Test
    fun `a failed surface seed still lets startup purge matches and seed rules`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val ruleRepository = FakeRuleRepository()
        val matchRepository = FakeMatchRepository(
            matches = listOf(
                MatchWithDetailsBuilder()
                    .withMatch(MatchBuilder().withUid(1).withIsDeleted(false).build())
                    .build(),
                MatchWithDetailsBuilder()
                    .withMatch(MatchBuilder().withUid(2).withIsDeleted(true).build())
                    .build(),
            )
        )
        val surfaceRepository = FakeSurfaceRepository().apply { failNextInsert() }
        val preferences = UserPreferencesRepository(
            dataStore = FakePreferencesDataStore(),
            appScope = backgroundScope,
        )
        val appStartup = AppStartup(
            context = context,
            softDeleteManager = SoftDeleteManager(
                playerRepository = FakePlayerRepository(),
                ruleRepository = ruleRepository,
                matchRepository = matchRepository,
            ),
            defaultRulesInitializer = DefaultRulesInitializer(
                ruleRepository = ruleRepository,
                userPreferencesRepository = preferences,
            ),
            defaultSurfacesInitializer = DefaultSurfacesInitializer(
                surfaceRepository = surfaceRepository,
            ),
        )

        appStartup.run()

        assertEquals(listOf(1), matchRepository.allMatches.map { it.match.uid })
        assertEquals(
            DefaultRules.all.map { it.name }.toSet(),
            ruleRepository.rules.map { it.name }.toSet()
        )
        assertTrue(preferences.areDefaultRulesSeeded())
        assertTrue(surfaceRepository.surfaces.isEmpty())
    }
}
