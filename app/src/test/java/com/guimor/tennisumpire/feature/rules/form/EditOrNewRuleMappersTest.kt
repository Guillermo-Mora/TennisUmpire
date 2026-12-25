package com.guimor.tennisumpire.feature.rules.form

import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleServerChangesOn
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider
import com.guimor.tennisumpire.data.local.rule.RuleTimingRules
import com.guimor.tennisumpire.data.local.rule.SetRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EditOrNewRuleMappersTest {
    @Test
    fun `games with tiebreak decider keeps every field`() {
        val formState = SetRulesFormState(
            setType = RuleSetType.GAMES,
            gamesPerSet = 4,
            onGameDeuce = RuleOnGameDeuce.GOLDEN_POINT,
            setDecider = RuleSetDecider.TIEBREAK,
            pointsPerTiebreak = 9,
            tiebreakDecider = RuleTiebreakDecider.GOLDEN_POINT,
            setsServerChangesOrder = ServerChangesOrder.ONE_THEN_EVERY_QUANTITY,
            setsServerChangesQuantity = 3,
            tiebreaksServerChangesOrder = ServerChangesOrder.EVERY_QUANTITY,
            tiebreaksServerChangesQuantity = 5,
        )

        val setRules = formState.toSetRules()

        assertEquals(RuleSetType.GAMES, setRules.setType)
        assertEquals(4, setRules.gamesPerSet)
        assertEquals(RuleOnGameDeuce.GOLDEN_POINT, setRules.onGameDeuce)
        assertEquals(RuleSetDecider.TIEBREAK, setRules.setDecider)
        assertEquals(9, setRules.pointsPerTiebreak)
        assertEquals(RuleTiebreakDecider.GOLDEN_POINT, setRules.tiebreakDecider)
        assertEquals(
            RuleServerChangesOn.OneThenEveryQuantity(3),
            setRules.setsServerChangesOn
        )
        assertEquals(
            RuleServerChangesOn.EveryQuantity(5),
            setRules.tiebreaksServerChangesOn
        )
    }

    @Test
    fun `games without tiebreak decider nulls tiebreak fields and serving order`() {
        val formState = SetRulesFormState(
            setType = RuleSetType.GAMES,
            setDecider = RuleSetDecider.TWO_GAMES_DIFFERENCE,
        )

        val setRules = formState.toSetRules()

        assertEquals(RuleSetType.GAMES, setRules.setType)
        assertEquals(RuleSetDecider.TWO_GAMES_DIFFERENCE, setRules.setDecider)
        assertNull(setRules.pointsPerTiebreak)
        assertNull(setRules.tiebreakDecider)
        assertNull(setRules.tiebreaksServerChangesOn)
    }

    @Test
    fun `tiebreak set with non tiebreak decider keeps current asymmetry`() {
        val formState = SetRulesFormState(
            setType = RuleSetType.TIEBREAK,
            setDecider = RuleSetDecider.TWO_GAMES_DIFFERENCE,
            pointsPerTiebreak = 13,
        )

        val setRules = formState.toSetRules()

        assertEquals(RuleSetType.TIEBREAK, setRules.setType)
        assertNull(setRules.gamesPerSet)
        assertNull(setRules.onGameDeuce)
        assertNull(setRules.setDecider)
        // Preserved asymmetry: points and tiebreak decider depend only on setDecider.
        assertNull(setRules.pointsPerTiebreak)
        assertNull(setRules.tiebreakDecider)
        assertNull(setRules.setsServerChangesOn)
        assertEquals(
            RuleServerChangesOn.OneThenEveryQuantity(2),
            setRules.tiebreaksServerChangesOn
        )
    }

    @Test
    fun `tiebreak set keeps the tiebreak serving order and round trips`() {
        val formState = SetRulesFormState(
            setType = RuleSetType.TIEBREAK,
            setDecider = RuleSetDecider.TIEBREAK,
            pointsPerTiebreak = 7,
            tiebreakDecider = RuleTiebreakDecider.GOLDEN_POINT,
            tiebreaksServerChangesOrder = ServerChangesOrder.ONE_THEN_EVERY_QUANTITY,
            tiebreaksServerChangesQuantity = 4,
        )

        val setRules = formState.toSetRules()

        assertEquals(RuleSetType.TIEBREAK, setRules.setType)
        assertNull(setRules.gamesPerSet)
        assertNull(setRules.setsServerChangesOn)
        assertEquals(7, setRules.pointsPerTiebreak)
        assertEquals(RuleTiebreakDecider.GOLDEN_POINT, setRules.tiebreakDecider)
        assertEquals(
            RuleServerChangesOn.OneThenEveryQuantity(4),
            setRules.tiebreaksServerChangesOn
        )

        val restored = setRules.toFormState()

        assertEquals(RuleSetType.TIEBREAK, restored.setType)
        assertEquals(7, restored.pointsPerTiebreak)
        assertEquals(RuleTiebreakDecider.GOLDEN_POINT, restored.tiebreakDecider)
        assertEquals(
            ServerChangesOrder.ONE_THEN_EVERY_QUANTITY,
            restored.tiebreaksServerChangesOrder
        )
        assertEquals(4, restored.tiebreaksServerChangesQuantity)
    }

    @Test
    fun `server changes round trip for every quantity in both sections`() {
        val formState = SetRulesFormState(
            setType = RuleSetType.GAMES,
            setDecider = RuleSetDecider.TIEBREAK,
            setsServerChangesOrder = ServerChangesOrder.EVERY_QUANTITY,
            setsServerChangesQuantity = 5,
            tiebreaksServerChangesOrder = ServerChangesOrder.ONE_THEN_EVERY_QUANTITY,
            tiebreaksServerChangesQuantity = 3,
        )

        val restored = formState.toSetRules().toFormState()

        assertEquals(ServerChangesOrder.EVERY_QUANTITY, restored.setsServerChangesOrder)
        assertEquals(5, restored.setsServerChangesQuantity)
        assertEquals(
            ServerChangesOrder.ONE_THEN_EVERY_QUANTITY,
            restored.tiebreaksServerChangesOrder
        )
        assertEquals(3, restored.tiebreaksServerChangesQuantity)
    }

    @Test
    fun `missing fields are filled with the previous defaults`() {
        val setRules = SetRules(
            setType = RuleSetType.GAMES,
            setsServerChangesOn = null,
            gamesPerSet = null,
            onGameDeuce = null,
            setDecider = null,
            pointsPerTiebreak = null,
            tiebreakDecider = null,
            tiebreaksServerChangesOn = null,
        )

        val globalFormState = setRules.toFormState()
        assertEquals(6, globalFormState.gamesPerSet)
        assertEquals(RuleOnGameDeuce.ADVANTAGE, globalFormState.onGameDeuce)
        assertEquals(RuleSetDecider.TIEBREAK, globalFormState.setDecider)
        assertEquals(
            TiebreakStartsOnOption.MAXIMUM_GAMES_DRAW,
            globalFormState.tiebreakStartsOnOption
        )
        assertEquals(6, globalFormState.tiebreakStartsOnGames)
        assertEquals(7, globalFormState.pointsPerTiebreak)
        assertEquals(RuleTiebreakDecider.TWO_POINTS_DIFFERENCE, globalFormState.tiebreakDecider)
        assertEquals(ServerChangesOrder.EVERY_QUANTITY, globalFormState.setsServerChangesOrder)
        assertEquals(1, globalFormState.setsServerChangesQuantity)
        assertEquals(
            ServerChangesOrder.ONE_THEN_EVERY_QUANTITY,
            globalFormState.tiebreaksServerChangesOrder
        )
        assertEquals(2, globalFormState.tiebreaksServerChangesQuantity)

        val decidingFormState = setRules.toFormState(defaultPointsPerTiebreak = 10)
        assertEquals(10, decidingFormState.pointsPerTiebreak)
    }

    @Test
    fun `serving order and quantity survive a round trip`() {
        val formState = SetRulesFormState(
            setType = RuleSetType.GAMES,
            setDecider = RuleSetDecider.TIEBREAK,
            setsServerChangesOrder = ServerChangesOrder.ONE_THEN_EVERY_QUANTITY,
            setsServerChangesQuantity = 4,
            tiebreaksServerChangesOrder = ServerChangesOrder.EVERY_QUANTITY,
            tiebreaksServerChangesQuantity = 6,
        )

        val restored = formState.toSetRules().toFormState()

        assertEquals(ServerChangesOrder.ONE_THEN_EVERY_QUANTITY, restored.setsServerChangesOrder)
        assertEquals(4, restored.setsServerChangesQuantity)
        assertEquals(ServerChangesOrder.EVERY_QUANTITY, restored.tiebreaksServerChangesOrder)
        assertEquals(6, restored.tiebreaksServerChangesQuantity)
    }

    @Test
    fun `maximum games draw stores the games per set`() {
        val formState = SetRulesFormState(
            setType = RuleSetType.GAMES,
            gamesPerSet = 4,
            setDecider = RuleSetDecider.TIEBREAK,
            tiebreakStartsOnOption = TiebreakStartsOnOption.MAXIMUM_GAMES_DRAW,
            tiebreakStartsOnGames = 8,
        )

        assertEquals(4, formState.toSetRules().tiebreakStartsOn)
    }

    @Test
    fun `custom tiebreak start stores the chosen count`() {
        val formState = SetRulesFormState(
            setType = RuleSetType.GAMES,
            gamesPerSet = 6,
            setDecider = RuleSetDecider.TIEBREAK,
            tiebreakStartsOnOption = TiebreakStartsOnOption.CUSTOM,
            tiebreakStartsOnGames = 8,
        )

        assertEquals(8, formState.toSetRules().tiebreakStartsOn)
    }

    @Test
    fun `two games difference decider stores no tiebreak start`() {
        val formState = SetRulesFormState(
            setType = RuleSetType.GAMES,
            setDecider = RuleSetDecider.TWO_GAMES_DIFFERENCE,
            tiebreakStartsOnOption = TiebreakStartsOnOption.CUSTOM,
            tiebreakStartsOnGames = 8,
        )

        assertNull(formState.toSetRules().tiebreakStartsOn)
    }

    @Test
    fun `tiebreak set type stores no tiebreak start even with a tiebreak decider`() {
        val formState = SetRulesFormState(
            setType = RuleSetType.TIEBREAK,
            setDecider = RuleSetDecider.TIEBREAK,
            tiebreakStartsOnOption = TiebreakStartsOnOption.CUSTOM,
            tiebreakStartsOnGames = 8,
        )

        assertNull(formState.toSetRules().tiebreakStartsOn)
    }

    @Test
    fun `maximum tiebreak start survives a round trip`() {
        val formState = SetRulesFormState(
            setType = RuleSetType.GAMES,
            gamesPerSet = 6,
            setDecider = RuleSetDecider.TIEBREAK,
            tiebreakStartsOnOption = TiebreakStartsOnOption.MAXIMUM_GAMES_DRAW,
            tiebreakStartsOnGames = 6,
        )

        val restored = formState.toSetRules().toFormState()

        assertEquals(TiebreakStartsOnOption.MAXIMUM_GAMES_DRAW, restored.tiebreakStartsOnOption)
        assertEquals(6, restored.tiebreakStartsOnGames)
    }

    @Test
    fun `timing form defaults map to traditional timing rules`() {
        val timingRules = TimingRulesFormState().toRuleTimingRules()

        assertEquals(RuleTimingRules(), timingRules)
        assertEquals(true, timingRules.pointIntervalEnabled)
        assertEquals(25, timingRules.pointIntervalSeconds)
        assertEquals(true, timingRules.changeoverEnabled)
        assertEquals(90, timingRules.changeoverSeconds)
        assertEquals(true, timingRules.setBreakEnabled)
        assertEquals(120, timingRules.setBreakSeconds)
    }

    @Test
    fun `custom timing maps to persistent fields`() {
        val formState = TimingRulesFormState(
            pointInterval = RuleTimerFormState(enabled = false, seconds = 30),
            changeover = RuleTimerFormState(enabled = true, seconds = 105),
            setBreak = RuleTimerFormState(enabled = false, seconds = 180),
        )

        val timingRules = formState.toRuleTimingRules()

        assertEquals(false, timingRules.pointIntervalEnabled)
        assertEquals(30, timingRules.pointIntervalSeconds)
        assertEquals(true, timingRules.changeoverEnabled)
        assertEquals(105, timingRules.changeoverSeconds)
        assertEquals(false, timingRules.setBreakEnabled)
        assertEquals(180, timingRules.setBreakSeconds)
    }

    @Test
    fun `timing rules round trip and keep disabled timer seconds`() {
        val timingRules = RuleTimingRules(
            pointIntervalEnabled = false,
            pointIntervalSeconds = 45,
            changeoverEnabled = false,
            changeoverSeconds = 75,
            setBreakEnabled = false,
            setBreakSeconds = 150,
        )

        val restored = timingRules.toFormState()

        assertEquals(timingRules, restored.toRuleTimingRules())
        assertEquals(RuleTimerFormState(enabled = false, seconds = 45), restored.pointInterval)
        assertEquals(RuleTimerFormState(enabled = false, seconds = 75), restored.changeover)
        assertEquals(RuleTimerFormState(enabled = false, seconds = 150), restored.setBreak)
    }

    @Test
    fun `custom tiebreak start survives a round trip`() {
        val formState = SetRulesFormState(
            setType = RuleSetType.GAMES,
            gamesPerSet = 6,
            setDecider = RuleSetDecider.TIEBREAK,
            tiebreakStartsOnOption = TiebreakStartsOnOption.CUSTOM,
            tiebreakStartsOnGames = 4,
        )

        val restored = formState.toSetRules().toFormState()

        assertEquals(TiebreakStartsOnOption.CUSTOM, restored.tiebreakStartsOnOption)
        assertEquals(4, restored.tiebreakStartsOnGames)
    }
}
