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

/**
 * Surfaces are now a fixed domain enum stored by name on the match. Rebuild the match table
 * without the surface foreign key and index, map the old default surface names to enum names,
 * clear custom or unknown references to null, and drop the Surface table.
 */
val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE `Match_new` (
                `uid` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `status` TEXT NOT NULL DEFAULT 'COMPLETED',
                `match_type` TEXT NOT NULL,
                `played_on` TEXT NOT NULL,
                `winner_side` TEXT,
                `surface` TEXT,
                `rule_id` INTEGER,
                `is_deleted` INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(`rule_id`) REFERENCES `Rule`(`uid`) ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent()
        )
        connection.execSQL(
            """
            INSERT INTO `Match_new` (
                `uid`, `status`, `match_type`, `played_on`, `winner_side`, `surface`,
                `rule_id`, `is_deleted`
            )
            SELECT
                m.`uid`,
                m.`status`,
                m.`match_type`,
                m.`played_on`,
                m.`winner_side`,
                CASE s.`name`
                    WHEN 'Cemento' THEN 'HARD_COURT'
                    WHEN 'Hierba' THEN 'GRASS'
                    WHEN 'Tierra batida' THEN 'CLAY'
                    WHEN 'Moqueta' THEN 'CARPET'
                    ELSE NULL
                END,
                m.`rule_id`,
                m.`is_deleted`
            FROM `Match` m
            LEFT JOIN `Surface` s ON s.`uid` = m.`surface_id`
            """.trimIndent()
        )
        connection.execSQL("DROP TABLE `Match`")
        connection.execSQL("ALTER TABLE `Match_new` RENAME TO `Match`")
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_Match_rule_id` ON `Match` (`rule_id`)"
        )
        connection.execSQL("DROP TABLE `Surface`")
    }
}
