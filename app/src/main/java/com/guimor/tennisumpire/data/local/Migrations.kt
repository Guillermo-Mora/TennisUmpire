package com.guimor.tennisumpire.data.local

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Player heights used to be stored in centimeters. The canonical unit is now meters, so
 * existing values are divided by 100 once. Weights are already stored in kilograms.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "UPDATE player SET height = height / 100.0 WHERE height IS NOT NULL"
        )
    }
}
