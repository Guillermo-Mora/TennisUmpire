package com.guimor.tennisumpire.data.local.match

import androidx.room.Embedded
import androidx.room.Relation

data class MatchWithDetails(
    @Embedded val match: Match,
    @Relation(
        parentColumn = "uid",
        entityColumn = "match_uid",
    )
    val participants: List<MatchParticipant>,
    @Relation(
        parentColumn = "uid",
        entityColumn = "match_uid",
    )
    val sets: List<MatchSet>,
)
