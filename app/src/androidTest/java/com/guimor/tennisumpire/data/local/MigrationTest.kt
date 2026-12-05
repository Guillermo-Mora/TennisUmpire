package com.guimor.tennisumpire.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
    )

    @Test
    fun migrate1To2_convertsCentimetersToMetersAndKeepsWeight() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                "INSERT INTO Player (uid, first_name, last_name, height, weight, favourite) " +
                    "VALUES (1, 'Nina', 'Larsson', 183, 75, 0)"
            )
            execSQL(
                "INSERT INTO Player (uid, first_name, last_name, height, weight, favourite) " +
                    "VALUES (2, 'Guillermo', 'Mora', NULL, 68.5, 0)"
            )
            close()
        }

        val database = helper.runMigrationsAndValidate(TEST_DB, 2, true, MIGRATION_1_2)

        database.query("SELECT uid, height, weight FROM Player ORDER BY uid").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
            assertEquals(1.83f, cursor.getFloat(1), 0.0001f)
            assertEquals(75f, cursor.getFloat(2), 0.0001f)

            assertTrue(cursor.moveToNext())
            assertEquals(2, cursor.getInt(0))
            assertTrue(cursor.isNull(1))
            assertEquals(68.5f, cursor.getFloat(2), 0.0001f)
        }
    }

    private companion object {
        const val TEST_DB = "migration-test.db"
    }
}
