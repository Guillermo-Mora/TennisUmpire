package com.guimor.tennisumpire.feature.rules.form

/**
 * Identifies which whole-match timer an edit belongs to.
 */
enum class RuleTimerKind {
    POINT_INTERVAL,
    CHANGEOVER,
    SET_BREAK,
}

/**
 * The changes the whole-match timing section asks for. The wrapper
 * [RuleFormEvent.OnTimingChange] carries the change.
 */
sealed interface TimingEvent {
    data class OnSideChangesEnabledChange(val value: Boolean) : TimingEvent
    data class OnTimerEnabledChange(
        val timer: RuleTimerKind,
        val value: Boolean,
    ) : TimingEvent

    data class OnTimerSecondsChange(
        val timer: RuleTimerKind,
        val seconds: Int,
    ) : TimingEvent
}
