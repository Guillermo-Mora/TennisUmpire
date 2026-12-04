package com.guimor.tennisumpire.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.guimor.tennisumpire.domain.model.rule.RuleServerChangesOn
import com.guimor.tennisumpire.data.local.converter.LocalDateConverter
import com.guimor.tennisumpire.data.local.converter.RuleServerChangesOnConverter
import com.guimor.tennisumpire.data.local.converter.UriConverter
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.data.local.player.PlayerDao
import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.data.local.rule.RuleDao

@Database(
    version = 1,
    entities = [
        Player::class,
        Rule::class
    ],
    exportSchema = true,
    autoMigrations = [
        //AutoMigration(from = 1, to = 2)
    ]
)
@TypeConverters(
    LocalDateConverter::class,
    UriConverter::class,
    RuleServerChangesOnConverter::class
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun ruleDao(): RuleDao
}