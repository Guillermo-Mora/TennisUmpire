package com.guimor.tennisumpire.data.local.match

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.domain.model.match.TeamSide

@Entity(
    primaryKeys = ["match_uid", "side", "slot"],
    foreignKeys = [
        ForeignKey(
            entity = Match::class,
            parentColumns = ["uid"],
            childColumns = ["match_uid"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = Player::class,
            parentColumns = ["uid"],
            childColumns = ["player_uid"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["player_uid"]),
    ],
)
data class MatchParticipant(
    @ColumnInfo(name = "match_uid") val matchUid: Int,
    @ColumnInfo(name = "side") val side: TeamSide,
    @ColumnInfo(name = "slot") val slot: Int,
    @ColumnInfo(name = "player_uid") val playerUid: Int? = null,
    @ColumnInfo(name = "display_name") val displayName: String? = null,
)
