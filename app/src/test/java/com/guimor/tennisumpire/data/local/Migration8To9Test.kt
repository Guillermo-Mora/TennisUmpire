package com.guimor.tennisumpire.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.useWriterConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.guimor.tennisumpire.data.local.match.MatchRepositoryImpl
import com.guimor.tennisumpire.domain.model.match.MatchStatus
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.model.surface.Surface
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class Migration8To9Test {
    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private var database: AppDatabase? = null

    @Before
    fun setUp() {
        context.deleteDatabase(DB_NAME)
    }

    @After
    fun tearDown() {
        database?.close()
        context.deleteDatabase(DB_NAME)
    }

    @Test
    fun `migrates default surface names to fixed surfaces and preserves matches and children`() =
        runTest {
            createVersion8Database { db ->
                db.execSQL("INSERT INTO Surface (uid, name) VALUES (1, 'Cemento')")
                db.execSQL("INSERT INTO Surface (uid, name) VALUES (2, 'Hierba')")
                db.execSQL("INSERT INTO Surface (uid, name) VALUES (3, 'Tierra batida')")
                db.execSQL("INSERT INTO Surface (uid, name) VALUES (4, 'Moqueta')")
                db.execSQL(insertMatchSql(uid = 1, surfaceId = 1, winnerSide = "TEAM_ONE"))
                db.execSQL(insertMatchSql(uid = 2, surfaceId = 2, winnerSide = "TEAM_TWO"))
                db.execSQL(insertMatchSql(uid = 3, surfaceId = 3, winnerSide = "TEAM_ONE"))
                db.execSQL(insertMatchSql(uid = 4, surfaceId = 4, winnerSide = "TEAM_TWO"))
                db.execSQL(
                    "INSERT INTO MatchParticipant (match_uid, side, slot, player_uid, display_name) " +
                        "VALUES (1, 'TEAM_ONE', 1, NULL, 'Nina Larsson')"
                )
                db.execSQL(
                    "INSERT INTO MatchSet (match_uid, set_number, team_one_games, " +
                        "team_two_games, team_one_tiebreak_points, team_two_tiebreak_points) " +
                        "VALUES (1, 1, 6, 4, NULL, NULL)"
                )
            }

            val migrated = openMigratedDatabase()
            val matches = MatchRepositoryImpl(migrated.matchDao())

            assertEquals(Surface.HARD_COURT, matches.getMatch(1).match.surface)
            assertEquals(Surface.GRASS, matches.getMatch(2).match.surface)
            assertEquals(Surface.CLAY, matches.getMatch(3).match.surface)
            assertEquals(Surface.CARPET, matches.getMatch(4).match.surface)
            val first = matches.getMatch(1)
            assertEquals(MatchStatus.COMPLETED, first.match.status)
            assertEquals(MatchType.SINGLES, first.match.matchType)
            assertEquals(LocalDate.of(2026, 6, 14), first.match.playedOn)
            assertEquals(TeamSide.TEAM_ONE, first.match.winnerSide)
            assertEquals("Nina Larsson", first.participants.single().displayName)
            assertEquals(6, first.sets.single().teamOneGames)
            assertEquals(4, first.sets.single().teamTwoGames)
        }

    @Test
    fun `custom and unknown surface references become null while matches and children remain`() =
        runTest {
            createVersion8Database { db ->
                db.execSQL("INSERT INTO Surface (uid, name) VALUES (1, 'Synthetic')")
                db.execSQL("INSERT INTO Surface (uid, name) VALUES (2, 'Unknown surface')")
                db.execSQL(insertMatchSql(uid = 1, surfaceId = 1, winnerSide = "TEAM_ONE"))
                db.execSQL(insertMatchSql(uid = 2, surfaceId = 2, winnerSide = "TEAM_TWO"))
                db.execSQL(insertMatchSql(uid = 3, surfaceId = null, winnerSide = null))
                db.execSQL(
                    "INSERT INTO MatchParticipant (match_uid, side, slot, player_uid, display_name) " +
                        "VALUES (1, 'TEAM_ONE', 1, NULL, 'Guest')"
                )
                db.execSQL(
                    "INSERT INTO MatchSet (match_uid, set_number, team_one_games, " +
                        "team_two_games, team_one_tiebreak_points, team_two_tiebreak_points) " +
                        "VALUES (1, 1, 6, 4, NULL, NULL)"
                )
            }

            val migrated = openMigratedDatabase()
            val matches = MatchRepositoryImpl(migrated.matchDao())

            val custom = matches.getMatch(1)
            assertNull(custom.match.surface)
            assertEquals(TeamSide.TEAM_ONE, custom.match.winnerSide)
            assertEquals("Guest", custom.participants.single().displayName)
            assertEquals(6, custom.sets.single().teamOneGames)
            assertNull(matches.getMatch(2).match.surface)
            assertNull(matches.getMatch(3).match.surface)
        }

    @Test
    fun `migration drops the Surface table and the old surface column and index`() = runTest {
        createVersion8Database { db ->
            db.execSQL("INSERT INTO Surface (uid, name) VALUES (1, 'Cemento')")
            db.execSQL(insertMatchSql(uid = 1, surfaceId = 1, winnerSide = "TEAM_ONE"))
        }

        val migrated = openMigratedDatabase()

        val leftovers = migrated.useWriterConnection { transactor ->
            transactor.usePrepared(
                """
                SELECT COUNT(*) FROM sqlite_master
                WHERE (type = 'table' AND name = 'Surface')
                   OR (type = 'index' AND name = 'index_Match_surface_id')
                """
            ) { statement ->
                statement.step()
                statement.getInt(0)
            }
        }
        assertEquals(0, leftovers)

        val columns = migrated.useWriterConnection { transactor ->
            transactor.usePrepared("PRAGMA table_info(`Match`)") { statement ->
                val names = mutableListOf<String>()
                while (statement.step()) {
                    names.add(statement.getText(1))
                }
                names
            }
        }
        assertEquals(
            listOf(
                "uid",
                "status",
                "match_type",
                "played_on",
                "winner_side",
                "surface",
                "rule_id",
                "is_deleted",
            ),
            columns,
        )
        assertEquals(
            Surface.HARD_COURT,
            MatchRepositoryImpl(migrated.matchDao()).getMatch(1).match.surface,
        )
    }

    private fun openMigratedDatabase(): AppDatabase {
        val opened = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            DB_NAME,
        )
            .setDriver(AndroidSQLiteDriver())
            .addMigrations(MIGRATION_8_9)
            .allowMainThreadQueries()
            .build()
        database = opened
        return opened
    }

    private fun createVersion8Database(inserts: (SQLiteDatabase) -> Unit) {
        val file = context.getDatabasePath(DB_NAME)
        file.parentFile?.mkdirs()
        val db = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            db.execSQL(
                "CREATE TABLE `Player` (`uid` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`first_name` TEXT NOT NULL, `last_name` TEXT NOT NULL, `birthdate` TEXT, " +
                    "`height` REAL, `weight` REAL, `country` TEXT, `gender` TEXT, " +
                    "`dominant_hand` TEXT, `backhand` TEXT, `photo` TEXT, " +
                    "`favourite` INTEGER NOT NULL, `is_deleted` INTEGER NOT NULL DEFAULT 0)"
            )
            db.execSQL(
                "CREATE TABLE `Rule` (`uid` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`name` TEXT NOT NULL, `setsQuantityType` TEXT NOT NULL, " +
                    "`setsQuantity` INTEGER NOT NULL, `sideChangesEnabled` INTEGER NOT NULL, " +
                    "`favourite` INTEGER NOT NULL, `isSystem` INTEGER NOT NULL DEFAULT 0, " +
                    "`is_deleted` INTEGER NOT NULL DEFAULT 0, `set_setType` TEXT NOT NULL, " +
                    "`set_setsServerChangesOn` TEXT, `set_gamesPerSet` INTEGER, " +
                    "`set_onGameDeuce` TEXT, `set_setDecider` TEXT, " +
                    "`set_tiebreakStartsOn` INTEGER, `set_pointsPerTiebreak` INTEGER, " +
                    "`set_tiebreakDecider` TEXT, `set_tiebreaksServerChangesOn` TEXT, " +
                    "`deciding_set_setType` TEXT, " +
                    "`deciding_set_setsServerChangesOn` TEXT, " +
                    "`deciding_set_gamesPerSet` INTEGER, " +
                    "`deciding_set_onGameDeuce` TEXT, `deciding_set_setDecider` TEXT, " +
                    "`deciding_set_tiebreakStartsOn` INTEGER, " +
                    "`deciding_set_pointsPerTiebreak` INTEGER, " +
                    "`deciding_set_tiebreakDecider` TEXT, " +
                    "`deciding_set_tiebreaksServerChangesOn` TEXT, " +
                    "`timing_pointIntervalEnabled` INTEGER NOT NULL, " +
                    "`timing_pointIntervalSeconds` INTEGER NOT NULL, " +
                    "`timing_changeoverEnabled` INTEGER NOT NULL, " +
                    "`timing_changeoverSeconds` INTEGER NOT NULL, " +
                    "`timing_setBreakEnabled` INTEGER NOT NULL, " +
                    "`timing_setBreakSeconds` INTEGER NOT NULL)"
            )
            db.execSQL("CREATE INDEX `index_Rule_name` ON `Rule` (`name`)")
            db.execSQL(
                "CREATE TABLE `Match` (`uid` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`status` TEXT NOT NULL DEFAULT 'COMPLETED', `match_type` TEXT NOT NULL, " +
                    "`played_on` TEXT NOT NULL, `winner_side` TEXT, `surface_id` INTEGER, " +
                    "`rule_id` INTEGER, `is_deleted` INTEGER NOT NULL DEFAULT 0, " +
                    "FOREIGN KEY(`rule_id`) REFERENCES `Rule`(`uid`) ON UPDATE NO ACTION ON DELETE SET NULL, " +
                    "FOREIGN KEY(`surface_id`) REFERENCES `Surface`(`uid`) ON UPDATE NO ACTION ON DELETE SET NULL)"
            )
            db.execSQL("CREATE INDEX `index_Match_rule_id` ON `Match` (`rule_id`)")
            db.execSQL("CREATE INDEX `index_Match_surface_id` ON `Match` (`surface_id`)")
            db.execSQL(
                "CREATE TABLE `MatchParticipant` (`match_uid` INTEGER NOT NULL, " +
                    "`side` TEXT NOT NULL, `slot` INTEGER NOT NULL, `player_uid` INTEGER, " +
                    "`display_name` TEXT, PRIMARY KEY(`match_uid`, `side`, `slot`), " +
                    "FOREIGN KEY(`match_uid`) REFERENCES `Match`(`uid`) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                    "FOREIGN KEY(`player_uid`) REFERENCES `Player`(`uid`) ON UPDATE NO ACTION ON DELETE SET NULL)"
            )
            db.execSQL(
                "CREATE INDEX `index_MatchParticipant_player_uid` " +
                    "ON `MatchParticipant` (`player_uid`)"
            )
            db.execSQL(
                "CREATE TABLE `MatchSet` (`match_uid` INTEGER NOT NULL, " +
                    "`set_number` INTEGER NOT NULL, `team_one_games` INTEGER, " +
                    "`team_two_games` INTEGER, `team_one_tiebreak_points` INTEGER, " +
                    "`team_two_tiebreak_points` INTEGER, " +
                    "PRIMARY KEY(`match_uid`, `set_number`), " +
                    "FOREIGN KEY(`match_uid`) REFERENCES `Match`(`uid`) ON UPDATE NO ACTION ON DELETE CASCADE)"
            )
            db.execSQL(
                "CREATE TABLE `Surface` (`uid` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`name` TEXT NOT NULL)"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS room_master_table " +
                    "(id INTEGER PRIMARY KEY,identity_hash TEXT)"
            )
            db.execSQL(
                "INSERT OR REPLACE INTO room_master_table (id,identity_hash) " +
                    "VALUES(42, '$IDENTITY_HASH_8')"
            )
            inserts(db)
            db.version = 8
        } finally {
            db.close()
        }
    }

    private fun insertMatchSql(uid: Int, surfaceId: Int?, winnerSide: String?): String {
        val surfaceValue = surfaceId?.toString() ?: "NULL"
        val winnerValue = winnerSide?.let { "'$it'" } ?: "NULL"
        return "INSERT INTO `Match` (uid, status, match_type, played_on, winner_side, " +
            "surface_id, rule_id, is_deleted) VALUES " +
            "($uid, 'COMPLETED', 'SINGLES', '2026-06-14', $winnerValue, $surfaceValue, NULL, 0)"
    }

    private companion object {
        const val DB_NAME = "migration-8-9-test.db"
        const val IDENTITY_HASH_8 = "6a7d7ab2bbe0ae220ce74f0865f9e733"
    }
}
