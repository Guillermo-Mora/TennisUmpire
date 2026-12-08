package com.guimor.tennisumpire.feature.main.components

private const val MAX_BADGE_COUNT = 9

/**
 * Badge text for the filter action. The visible label is capped at `9+`; the accessibility
 * description keeps the real count so the announcement is not truncated.
 */
fun activeFilterBadgeLabel(activeCount: Int): String =
    if (activeCount > MAX_BADGE_COUNT) "$MAX_BADGE_COUNT+" else activeCount.toString()
