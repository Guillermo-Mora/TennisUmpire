package com.guimor.tennisumpire.testing.builders

import com.guimor.tennisumpire.data.local.rule.Rule
import com.guimor.tennisumpire.data.local.rule.RuleTimingRules
import com.guimor.tennisumpire.data.local.rule.SetRules
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType

/**
 * Configurable test rule with realistic defaults.
 */
class RuleBuilder {
    private var uid: Int = 1
    private var name: String = "Demo rule"
    private var setsQuantityType: RuleSetsQuantityType = RuleSetsQuantityType.BEST_OF
    private var setsQuantity: Int = 3
    private var setRules: SetRules = SetRulesBuilder().build()
    private var decidingSetRules: SetRules? = null
    private var sideChangesEnabled: Boolean = true
    private var timingRules: RuleTimingRules = RuleTimingRules()
    private var favourite: Boolean = false
    private var isSystem: Boolean = false
    private var isDeleted: Boolean = false

    fun withUid(value: Int) = apply { uid = value }
    fun withName(value: String) = apply { name = value }
    fun withSetsQuantityType(value: RuleSetsQuantityType) = apply {
        setsQuantityType = value
    }

    fun withSetsQuantity(value: Int) = apply { setsQuantity = value }
    fun withSetRules(value: SetRules) = apply { setRules = value }
    fun withDecidingSetRules(value: SetRules?) = apply { decidingSetRules = value }
    fun withSideChangesEnabled(value: Boolean) = apply { sideChangesEnabled = value }
    fun withTimingRules(value: RuleTimingRules) = apply { timingRules = value }
    fun withFavourite(value: Boolean) = apply { favourite = value }
    fun withIsSystem(value: Boolean) = apply { isSystem = value }
    fun withIsDeleted(value: Boolean) = apply { isDeleted = value }

    fun build(): Rule = Rule(
        uid = uid,
        name = name,
        setsQuantityType = setsQuantityType,
        setsQuantity = setsQuantity,
        setRules = setRules,
        decidingSetRules = decidingSetRules,
        sideChangesEnabled = sideChangesEnabled,
        timingRules = timingRules,
        favourite = favourite,
        isSystem = isSystem,
        isDeleted = isDeleted,
    )
}
