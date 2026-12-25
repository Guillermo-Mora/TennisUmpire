package com.guimor.tennisumpire.data.local.rule

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleServerChangesOn
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider

@Entity(
    indices = [
        Index(value = ["name"]),
    ]
)
data class Rule (
    //In the UI, the rules will be separated in these sections for better readability
    // and understanding
    @PrimaryKey(autoGenerate = true) val uid: Int = 0,
    @ColumnInfo val name: String,
    //Sets
    @ColumnInfo val setsQuantityType: RuleSetsQuantityType,
    @ColumnInfo val setsQuantity: Int,
    @Embedded(prefix = "set_") val setRules: SetRules,

    //Deciding set
    //If RuleSetsQuantityType = FIXED_QUANTITY, there will be no possibility for setting this
    //In the UI, this will be enabled/disabled with a boolean check selector or a multiselection
    // button row. For selection same as normal sets / different
    //In case different is selected, the options for the deciding set will appear, in case not, it
    //will be sent as null.
    @Embedded(prefix = "deciding_set_") val decidingSetRules: SetRules? = null,
    //Whole-match timing
    @ColumnInfo val sideChangesEnabled: Boolean = true,
    @Embedded(prefix = "timing_") val timingRules: RuleTimingRules = RuleTimingRules(),
    @ColumnInfo val favourite: Boolean = false,
    //Persisted marker for the rules the app ships. It is never derived from the name.
    @ColumnInfo(defaultValue = "0") val isSystem: Boolean = false,
    @ColumnInfo(name = "is_deleted", defaultValue = "0") val isDeleted: Boolean = false
)

data class SetRules(
    @ColumnInfo val setType: RuleSetType,
    @ColumnInfo val setsServerChangesOn: RuleServerChangesOn? = RuleServerChangesOn.EveryQuantity(1),
    @ColumnInfo val gamesPerSet: Int? = null,
    @ColumnInfo val onGameDeuce: RuleOnGameDeuce? = null,
    @ColumnInfo val setDecider: RuleSetDecider? = null,
    //N means the set tiebreak starts when both players reach N games (N-N).
    //Null means the setting does not apply to this set block.
    @ColumnInfo val tiebreakStartsOn: Int? = null,
    @ColumnInfo val pointsPerTiebreak: Int? = null,
    @ColumnInfo val tiebreakDecider: RuleTiebreakDecider? = null,
    @ColumnInfo val tiebreaksServerChangesOn: RuleServerChangesOn? = RuleServerChangesOn.OneThenEveryQuantity(2)
)

data class RuleTimingRules(
    @ColumnInfo val pointIntervalEnabled: Boolean = true,
    @ColumnInfo val pointIntervalSeconds: Int = 25,
    @ColumnInfo val changeoverEnabled: Boolean = true,
    @ColumnInfo val changeoverSeconds: Int = 90,
    @ColumnInfo val setBreakEnabled: Boolean = true,
    @ColumnInfo val setBreakSeconds: Int = 120,
)