package com.guimor.tennisumpire.feature.rules.details

import com.guimor.tennisumpire.data.local.rule.Rule

data class RuleDetailsUiState(
    val ruleUid: Int,
    val rule: Rule? = null,
)
