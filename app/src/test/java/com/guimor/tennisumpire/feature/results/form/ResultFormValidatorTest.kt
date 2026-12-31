package com.guimor.tennisumpire.feature.results.form

import com.guimor.tennisumpire.R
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
    fun `no sets fails score validation`() {
        val result = ResultFormValidator.validateScore(emptyList())

        assertEquals(R.string.result_score_validation_error, result?.resourceId)
    }

    @Test
    fun `a set missing either score fails score validation`() {
        val missingTeamTwo = ResultFormValidator.validateScore(
            listOf(ResultSetEntry(teamOne = "6", teamTwo = ""))
        )
        val missingTeamOne = ResultFormValidator.validateScore(
            listOf(ResultSetEntry(teamOne = "", teamTwo = "4"))
        )

        assertEquals(R.string.result_score_validation_error, missingTeamTwo?.resourceId)
        assertEquals(R.string.result_score_validation_error, missingTeamOne?.resourceId)
    }

    @Test
    fun `equal scores are valid`() {
        val result = ResultFormValidator.validateScore(
            listOf(ResultSetEntry(teamOne = "6", teamTwo = "6"))
        )

        assertNull(result)
    }

    @Test
    fun `complete scores across games and tiebreak sets are valid`() {
        val result = ResultFormValidator.validateScore(
            listOf(
                ResultSetEntry(type = ResultSetType.GAMES, teamOne = "6", teamTwo = "4"),
                ResultSetEntry(type = ResultSetType.TIEBREAK, teamOne = "10", teamTwo = "8"),
            )
        )

        assertNull(result)
    }
}
