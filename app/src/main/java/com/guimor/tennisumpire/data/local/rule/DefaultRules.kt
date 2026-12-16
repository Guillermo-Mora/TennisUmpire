package com.guimor.tennisumpire.data.local.rule

import com.guimor.tennisumpire.domain.model.rule.RuleOnGameDeuce
import com.guimor.tennisumpire.domain.model.rule.RuleServerChangesOn
import com.guimor.tennisumpire.domain.model.rule.RuleSetDecider
import com.guimor.tennisumpire.domain.model.rule.RuleSetType
import com.guimor.tennisumpire.domain.model.rule.RuleSetsQuantityType
import com.guimor.tennisumpire.domain.model.rule.RuleTiebreakDecider

/**
 * The rules a fresh install starts with. [DefaultRulesInitializer] inserts this list once and
 * then records that seeding happened.
 *
 * Keep `uid` at its default 0 so Room assigns it and the row can never collide with a
 * user-created rule. `RuleRepositoryImpl.insertRules` filters out defaults whose `name`
 * already exists, so the name is the identity that matters here.
 */
object DefaultRules {
    val all: List<Rule> = listOf(
        Rule(
            name = "ATP Tour",
            setsQuantityType = RuleSetsQuantityType.BEST_OF,
            setsQuantity = 3,
            setRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.ADVANTAGE,
                setDecider = RuleSetDecider.TIEBREAK,
                tiebreakStartsOn = 6,
                pointsPerTiebreak = 7,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                tiebreaksServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2)
            ),
            decidingSetRules = null,
            favourite = false,
            isSystem = true
        ),
        Rule(
            name = "WTA Tour",
            setsQuantityType = RuleSetsQuantityType.BEST_OF,
            setsQuantity = 3,
            setRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.ADVANTAGE,
                setDecider = RuleSetDecider.TIEBREAK,
                tiebreakStartsOn = 6,
                pointsPerTiebreak = 7,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                tiebreaksServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2)
            ),
            decidingSetRules = null,
            favourite = false,
            isSystem = true
        ),
        Rule(
            name = "Men's Grand Slam",
            setsQuantityType = RuleSetsQuantityType.BEST_OF,
            setsQuantity = 5,
            setRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.ADVANTAGE,
                setDecider = RuleSetDecider.TIEBREAK,
                tiebreakStartsOn = 6,
                pointsPerTiebreak = 7,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                tiebreaksServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2)
            ),
            decidingSetRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.ADVANTAGE,
                setDecider = RuleSetDecider.TIEBREAK,
                tiebreakStartsOn = 6,
                pointsPerTiebreak = 10,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                tiebreaksServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2)
            ),
            favourite = false,
            isSystem = true
        ),
        Rule(
            name = "Women's Grand Slam",
            setsQuantityType = RuleSetsQuantityType.BEST_OF,
            setsQuantity = 3,
            setRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.ADVANTAGE,
                setDecider = RuleSetDecider.TIEBREAK,
                tiebreakStartsOn = 6,
                pointsPerTiebreak = 7,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                tiebreaksServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2)
            ),
            decidingSetRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.ADVANTAGE,
                setDecider = RuleSetDecider.TIEBREAK,
                tiebreakStartsOn = 6,
                pointsPerTiebreak = 10,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                tiebreaksServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2)
            ),
            favourite = false,
            isSystem = true
        ),
        Rule(
            name = "Men's Grand Slam (Classic)",
            setsQuantityType = RuleSetsQuantityType.BEST_OF,
            setsQuantity = 5,
            setRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.ADVANTAGE,
                setDecider = RuleSetDecider.TIEBREAK,
                tiebreakStartsOn = 6,
                pointsPerTiebreak = 7,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                tiebreaksServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2)
            ),
            decidingSetRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.ADVANTAGE,
                setDecider = RuleSetDecider.TWO_GAMES_DIFFERENCE,
                pointsPerTiebreak = null,
                tiebreakDecider = null,
                tiebreaksServerChangesOn = null
            ),
            favourite = false,
            isSystem = true
        ),
        Rule(
            name = "Women's Grand Slam (Classic)",
            setsQuantityType = RuleSetsQuantityType.BEST_OF,
            setsQuantity = 3,
            setRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.ADVANTAGE,
                setDecider = RuleSetDecider.TIEBREAK,
                tiebreakStartsOn = 6,
                pointsPerTiebreak = 7,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                tiebreaksServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2)
            ),
            decidingSetRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.ADVANTAGE,
                setDecider = RuleSetDecider.TWO_GAMES_DIFFERENCE,
                pointsPerTiebreak = null,
                tiebreakDecider = null,
                tiebreaksServerChangesOn = null
            ),
            favourite = false,
            isSystem = true
        ),
        Rule(
            name = "Padel FIP",
            setsQuantityType = RuleSetsQuantityType.BEST_OF,
            setsQuantity = 3,
            setRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.STAR_POINT,
                setDecider = RuleSetDecider.TIEBREAK,
                tiebreakStartsOn = 6,
                pointsPerTiebreak = 7,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                tiebreaksServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2)
            ),
            decidingSetRules = null,
            favourite = false,
            isSystem = true
        ),
        Rule(
            name = "ATP/WTA Doubles",
            setsQuantityType = RuleSetsQuantityType.BEST_OF,
            setsQuantity = 3,
            setRules = SetRules(
                setType = RuleSetType.GAMES,
                setsServerChangesOn = RuleServerChangesOn.EveryQuantity(1),
                gamesPerSet = 6,
                onGameDeuce = RuleOnGameDeuce.GOLDEN_POINT,
                setDecider = RuleSetDecider.TIEBREAK,
                tiebreakStartsOn = 6,
                pointsPerTiebreak = 7,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                tiebreaksServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2)
            ),
            decidingSetRules = SetRules(
                setType = RuleSetType.TIEBREAK,
                setsServerChangesOn = null,
                gamesPerSet = null,
                onGameDeuce = null,
                setDecider = null,
                pointsPerTiebreak = 10,
                tiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
                tiebreaksServerChangesOn = RuleServerChangesOn.OneThenEveryQuantity(2)
            ),
            favourite = false,
            isSystem = true
        ),
    )
}