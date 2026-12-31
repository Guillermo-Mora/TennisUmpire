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
    fun `no sets fails score validation with the empty sets message`() {
        val result = ResultFormValidator.validateScore(emptyList())

        assertEquals(R.string.result_score_validation_error_empty, result?.resourceId)
    }

    @Test
    fun `an empty set fails score validation with the incomplete sets message`() {
        val result = ResultFormValidator.validateScore(
            listOf(ResultSetEntry(teamOne = "", teamTwo = ""))
        )

        assertEquals(R.string.result_score_validation_error_incomplete, result?.resourceId)
    }

    @Test
    fun `a set missing either score fails score validation with the incomplete sets message`() {
        val missingTeamTwo = ResultFormValidator.validateScore(
            listOf(ResultSetEntry(teamOne = "6", teamTwo = ""))
        )
        val missingTeamOne = ResultFormValidator.validateScore(
            listOf(ResultSetEntry(teamOne = "", teamTwo = "4"))
        )

        assertEquals(
            R.string.result_score_validation_error_incomplete,
            missingTeamTwo?.resourceId,
        )
        assertEquals(
            R.string.result_score_validation_error_incomplete,
            missingTeamOne?.resourceId,
        )
    }

    @Test
    fun `mixed complete and incomplete sets fail score validation with the incomplete sets message`() {
        val result = ResultFormValidator.validateScore(
            listOf(
                ResultSetEntry(type = ResultSetType.GAMES, teamOne = "6", teamTwo = "4"),
                ResultSetEntry(type = ResultSetType.GAMES, teamOne = "6", teamTwo = ""),
            )
        )

        assertEquals(R.string.result_score_validation_error_incomplete, result?.resourceId)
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
