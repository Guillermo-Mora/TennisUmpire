package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.domain.model.match.TeamSide
import com.guimor.tennisumpire.domain.validation.ValidationError
import com.guimor.tennisumpire.ui.form.FormFieldDataType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ResultFormValidatorTest {
    @Test
    fun `date is required`() {
        val result = ResultFormValidator.validatePlayedOn(FormFieldDataType())

        assertEquals(ValidationError.IS_REQUIRED, result?.error)
    }

    @Test
    fun `a present date is valid`() {
        val result = ResultFormValidator.validatePlayedOn(
            FormFieldDataType(value = LocalDate.of(2026, 6, 14))
        )

        assertNull(result)
    }

    @Test
    fun `winner is required when no rule is selected`() {
        val result = ResultFormValidator.validateWinnerSide(
            formFieldData = FormFieldDataType(),
            ruleId = null,
        )

        assertEquals(ValidationError.IS_REQUIRED, result?.error)
    }

    @Test
    fun `winner is valid when selected`() {
        val result = ResultFormValidator.validateWinnerSide(
            formFieldData = FormFieldDataType(value = TeamSide.TEAM_ONE),
            ruleId = null,
        )

        assertNull(result)
    }

    @Test
    fun `winner is not required when a rule is selected`() {
        val result = ResultFormValidator.validateWinnerSide(
            formFieldData = FormFieldDataType(),
            ruleId = 3,
        )

        assertNull(result)
    }
}
