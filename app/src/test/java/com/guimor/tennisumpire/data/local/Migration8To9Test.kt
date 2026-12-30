package com.guimor.tennisumpire.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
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
    private var connection: SQLiteConnection? = null

    @Before
    fun setUp() {
        context.deleteDatabase(DB_NAME)
    }

    @After
    fun tearDown() {
        connection?.close()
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

            assertEquals("HARD_COURT", migrated.stringValue("SELECT surface FROM Match WHERE uid = 1"))
            assertEquals("GRASS", migrated.stringValue("SELECT surface FROM Match WHERE uid = 2"))
            assertEquals("CLAY", migrated.stringValue("SELECT surface FROM Match WHERE uid = 3"))
            assertEquals("CARPET", migrated.stringValue("SELECT surface FROM Match WHERE uid = 4"))
            assertEquals(
                MatchStatus.COMPLETED.name,
                migrated.stringValue("SELECT status FROM Match WHERE uid = 1")
            )
            assertEquals(
                MatchType.SINGLES.name,
                migrated.stringValue("SELECT match_type FROM Match WHERE uid = 1")
            )
            assertEquals(
                LocalDate.of(2026, 6, 14).toString(),
                migrated.stringValue("SELECT played_on FROM Match WHERE uid = 1")
            )
            assertEquals(
                TeamSide.TEAM_ONE.name,
                migrated.stringValue("SELECT winner_side FROM Match WHERE uid = 1")
            )
            assertEquals(
                "Nina Larsson",
                migrated.stringValue(
                    "SELECT display_name FROM MatchParticipant " +
                        "WHERE match_uid = 1 AND side = 'TEAM_ONE' AND slot = 1"
                )
            )
            assertEquals(
                6,
                migrated.intValue(
                    "SELECT team_one_games FROM MatchSet WHERE match_uid = 1 AND set_number = 1"
                )
            )
            assertEquals(
                4,
                migrated.intValue(
                    "SELECT team_two_games FROM MatchSet WHERE match_uid = 1 AND set_number = 1"
                )
            )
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

            assertNull(migrated.stringValue("SELECT surface FROM Match WHERE uid = 1"))
            assertEquals(
                TeamSide.TEAM_ONE.name,
                migrated.stringValue("SELECT winner_side FROM Match WHERE uid = 1")
            )
            assertEquals(
                "Guest",
                migrated.stringValue(
                    "SELECT display_name FROM MatchParticipant " +
                        "WHERE match_uid = 1 AND side = 'TEAM_ONE' AND slot = 1"
                )
            )
            assertEquals(
                6,
                migrated.intValue(
                    "SELECT team_one_games FROM MatchSet WHERE match_uid = 1 AND set_number = 1"
                )
            )
            assertNull(migrated.stringValue("SELECT surface FROM Match WHERE uid = 2"))
            assertNull(migrated.stringValue("SELECT surface FROM Match WHERE uid = 3"))
        }

    @Test
    fun `migration drops the Surface table and the old surface column and index`() = runTest {
        createVersion8Database { db ->
            db.execSQL("INSERT INTO Surface (uid, name) VALUES (1, 'Cemento')")
            db.execSQL(insertMatchSql(uid = 1, surfaceId = 1, winnerSide = "TEAM_ONE"))
        }

        val migrated = openMigratedDatabase()

        val leftovers = migrated.intValue(
            """
            SELECT COUNT(*) FROM sqlite_master
            WHERE (type = 'table' AND name = 'Surface')
               OR (type = 'index' AND name = 'index_Match_surface_id')
            """.trimIndent()
        )
        assertEquals(0, leftovers)

        val columns = migrated.stringList("PRAGMA table_info(`Match`)", columnIndex = 1)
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
            Surface.HARD_COURT.name,
            migrated.stringValue("SELECT surface FROM Match WHERE uid = 1")
        )
    }

    private fun openMigratedDatabase(): SQLiteConnection {
        val opened = AndroidSQLiteDriver().open(
            context.getDatabasePath(DB_NAME).absolutePath
        )
        connection = opened
        MIGRATION_8_9.migrate(opened)
        return opened
    }

    private fun SQLiteConnection.stringValue(sql: String): String? =
        prepare(sql).use { statement ->
            if (statement.step()) {
                if (statement.isNull(0)) null else statement.getText(0)
            } else {
                null
            }
        }

    private fun SQLiteConnection.intValue(sql: String): Int =
        prepare(sql).use { statement ->
            check(statement.step()) { "Expected a row for: $sql" }
            statement.getInt(0)
        }

    private fun SQLiteConnection.stringList(sql: String, columnIndex: Int): List<String> =
        prepare(sql).use { statement ->
            val values = mutableListOf<String>()
            while (statement.step()) {
                values.add(statement.getText(columnIndex))
            }
            values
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
