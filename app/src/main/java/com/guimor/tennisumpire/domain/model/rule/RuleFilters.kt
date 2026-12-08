package com.guimor.tennisumpire.domain.model.rule

/**
 * How the deciding set relates to the normal sets.
 *
 * [SAME] means the rule has no separate deciding rules; [DIFFERENT] means it declares its own
 * deciding-set block.
 */
enum class DecidingSetMode {
    SAME,
    DIFFERENT,
}

/**
 * Restriction applied to the Rules list. An empty set means "no restriction" for that attribute;
 * a non-empty set matches any of its values. The deciding mode and the favourites toggle are
 * off by default.
 *
 * Selecting every known value of an attribute is intentionally different from leaving it empty:
 * rules with a missing value are only included when the attribute has no selection.
 */
data class RuleFilters(
    val setsQuantityTypes: Set<RuleSetsQuantityType> = emptySet(),
    val setTypes: Set<RuleSetType> = emptySet(),
    val setDeciders: Set<RuleSetDecider> = emptySet(),
    val onGameDeuces: Set<RuleOnGameDeuce> = emptySet(),
    val tiebreakDeciders: Set<RuleTiebreakDecider> = emptySet(),
    val decidingSetMode: DecidingSetMode? = null,
    val onlyFavourites: Boolean = false,
) {
    val isActive: Boolean
        get() = activeCount > 0

    val activeCount: Int
        get() = setsQuantityTypes.size +
                setTypes.size +
                setDeciders.size +
                onGameDeuces.size +
                tiebreakDeciders.size +
                (if (decidingSetMode != null) 1 else 0) +
                (if (onlyFavourites) 1 else 0)
}
