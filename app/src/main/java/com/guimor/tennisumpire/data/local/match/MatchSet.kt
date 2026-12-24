package com.guimor.tennisumpire.data.local.match

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    primaryKeys = ["match_uid", "set_number"],
    foreignKeys = [
        ForeignKey(
            entity = Match::class,
            parentColumns = ["uid"],
            childColumns = ["match_uid"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class MatchSet(
    @ColumnInfo(name = "match_uid") val matchUid: Int,
    @ColumnInfo(name = "set_number") val setNumber: Int,
    @ColumnInfo(name = "team_one_games") val teamOneGames: Int? = null,
    @ColumnInfo(name = "team_two_games") val teamTwoGames: Int? = null,
    @ColumnInfo(name = "team_one_tiebreak_points") val teamOneTiebreakPoints: Int? = null,
    @ColumnInfo(name = "team_two_tiebreak_points") val teamTwoTiebreakPoints: Int? = null,
)
