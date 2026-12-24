package com.guimor.tennisumpire.data.local.match

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.data.local.surface.Surface
import com.guimor.tennisumpire.domain.model.match.MatchStatus
import com.guimor.tennisumpire.domain.model.match.MatchType
import com.guimor.tennisumpire.domain.model.match.TeamSide
import java.time.LocalDate

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Rule::class,
            parentColumns = ["uid"],
            childColumns = ["rule_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = Surface::class,
            parentColumns = ["uid"],
            childColumns = ["surface_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["rule_id"]),
        Index(value = ["surface_id"]),
    ],
)
data class Match(
    @PrimaryKey(autoGenerate = true) val uid: Int = 0,
    @ColumnInfo(name = "status", defaultValue = "'COMPLETED'")
    val status: MatchStatus = MatchStatus.COMPLETED,
    @ColumnInfo(name = "match_type") val matchType: MatchType,
    @ColumnInfo(name = "played_on") val playedOn: LocalDate = LocalDate.now(),
    @ColumnInfo(name = "winner_side") val winnerSide: TeamSide? = null,
    @ColumnInfo(name = "surface_id") val surfaceId: Int? = null,
    @ColumnInfo(name = "rule_id") val ruleId: Int? = null,
    @ColumnInfo(name = "is_deleted", defaultValue = "0") val isDeleted: Boolean = false,
)
