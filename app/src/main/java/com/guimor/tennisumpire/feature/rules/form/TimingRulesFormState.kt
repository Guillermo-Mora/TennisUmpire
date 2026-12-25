package com.guimor.tennisumpire.feature.rules.form

data class RuleTimerFormState(
    val enabled: Boolean,
    val seconds: Int,
)

data class TimingRulesFormState(
    val pointInterval: RuleTimerFormState = RuleTimerFormState(enabled = true, seconds = 25),
    val changeover: RuleTimerFormState = RuleTimerFormState(enabled = true, seconds = 90),
    val setBreak: RuleTimerFormState = RuleTimerFormState(enabled = true, seconds = 120),
)
