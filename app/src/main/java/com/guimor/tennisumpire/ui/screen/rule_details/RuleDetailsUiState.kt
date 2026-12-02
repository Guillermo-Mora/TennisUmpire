package com.guimor.tennisumpire.ui.screen.rule_details

import com.guimor.tennisumpire.room_database.rule.Rule
import com.guimor.tennisumpire.domain.operation_result.result_type.ResultType

data class RuleDetailsUiState(
    val rule: Rule? = null,
    val messageResult: ResultType? = null,
    val ruleName: String? = null
)