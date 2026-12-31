package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.uimessage.UiText
import com.guimor.tennisumpire.ui.form.FormFieldDataType
import com.guimor.tennisumpire.ui.form.ViewModelHelper
import java.time.LocalDate

object ResultFormValidator {
    fun validatePlayedOn(
        formFieldData: FormFieldDataType<LocalDate>,
    ): FormFieldDataType<LocalDate>? = ViewModelHelper.validateField(
        formFieldData = formFieldData,
        required = true,
    )

    fun validateScore(sets: List<ResultSetEntry>): UiText? = when {
        sets.isEmpty() -> UiText(R.string.result_score_validation_error_empty)
        sets.any { entry -> !entry.isComplete() } ->
            UiText(R.string.result_score_validation_error_incomplete)
        else -> null
    }
}
