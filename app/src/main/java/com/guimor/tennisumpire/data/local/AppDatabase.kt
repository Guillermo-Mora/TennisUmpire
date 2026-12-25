package com.guimor.tennisumpire.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.guimor.tennisumpire.data.local.converter.LocalDateConverter
import com.guimor.tennisumpire.data.local.converter.RuleServerChangesOnConverter
import com.guimor.tennisumpire.data.local.converter.UriConverter
import com.guimor.tennisumpire.data.local.match.Match
import com.guimor.tennisumpire.data.local.match.MatchDao
import com.guimor.tennisumpire.data.local.match.MatchParticipant
import com.guimor.tennisumpire.data.local.match.MatchSet
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.data.local.player.PlayerDao
import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.data.local.rule.RuleDao
import com.guimor.tennisumpire.data.local.surface.Surface
import com.guimor.tennisumpire.data.local.surface.SurfaceDao

@Database(
    version = 8,
    entities = [
        Player::class,
        Rule::class,
        Match::class,
        MatchParticipant::class,
        MatchSet::class,
        Surface::class,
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
    abstract fun matchDao(): MatchDao
    abstract fun surfaceDao(): SurfaceDao
}
