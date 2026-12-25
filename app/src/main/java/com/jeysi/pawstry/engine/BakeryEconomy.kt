package com.jeysi.pawstry.engine

import com.jeysi.pawstry.model.DecorId
import com.jeysi.pawstry.model.GameState
import com.jeysi.pawstry.model.HelperId
import com.jeysi.pawstry.model.MilestoneId
import com.jeysi.pawstry.model.RecipeId
import com.jeysi.pawstry.model.StationType
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt

data class CafeRank(
    val level: Int,
    val title: String,
    val minWarmth: Int,
    val nextWarmth: Int?
)

object BakeryEconomy {

    private val cafeRanks = listOf(
        CafeRank(1, "Hillside Nook", 0, 50),
        CafeRank(2, "Mossy Corner Bakery", 50, 140),
        CafeRank(3, "Sunlit CafÃ©", 140, 290),
        CafeRank(4, "Woodland Patisserie", 290, 520),
        CafeRank(5, "Golden Hearth House", 520, 860),
        CafeRank(6, "Starlight Conservatory", 860, 1_350),
        CafeRank(7, "Grand Pawstry House", 1_350, null)
    )

    fun recipeLevel(state: GameState, recipe: RecipeId): Int =
        state.recipeLevels[recipe] ?: 0

    fun helperLevel(state: GameState, helper: HelperId): Int =
        state.helperLevels[helper] ?: 0

    fun isRecipeUnlocked(state: GameState, recipe: RecipeId): Boolean =
        recipeLevel(state, recipe) > 0

    fun unlockedRecipes(state: GameState): List<RecipeId> =
        RecipeId.entries.filter { isRecipeUnlocked(state, it) }

    fun unlockedRecipesForStation(state: GameState, station: StationType): List<RecipeId> =
        RecipeId.entries.filter { it.station == station && isRecipeUnlocked(state, it) }

    fun maxSeats(state: GameState): Int {
        var seats = 1
        if (DecorId.SECOND_TABLE in state.ownedDecor) seats++
        if (DecorId.THIRD_TABLE in state.ownedDecor) seats++
        if (DecorId.FOURTH_TABLE in state.ownedDecor) seats++
        return seats
    }

    fun maxTrayStock(state: GameState): Int {
        var stock = 4
        if (DecorId.COPPER_OVEN_HOOD in state.ownedDecor) stock += 2
        if (helperLevel(state, HelperId.PIP_FOX) > 0 || helperLevel(state, HelperId.MOCHI_CAT) > 0) {
            stock += 1
        }
        return stock
    }

    fun milestoneMultiplierForRecipeLevel(level: Int): Double {
        var mult = 1.0
        if (level >= 5) mult *= 1.75
        if (level >= 10) mult *= 2.0
        if (level >= 25) mult *= 2.5
        if (level >= 50) mult *= 3.0
        return mult
    }

    fun nextRecipeMilestone(level: Int): Int? = when {
        level < 5 -> 5
        level < 10 -> 10
        level < 25 -> 25
        level < 50 -> 50
        else -> null
    }

    fun globalEarningsMultiplier(state: GameState): Double {
        val willowLv = helperLevel(state, HelperId.WILLOW_OWL)
        val otisLv = helperLevel(state, HelperId.OTIS_BEAR)

        var mult = 1.0
        mult *= (1.0 + willowLv * 0.20)
        mult *= (1.0 + otisLv * 0.28)
        if (DecorId.HEARTH_FIREPLACE in state.ownedDecor) mult *= 1.25
        // Permanent Star Flour bonus (+25% each)
        mult *= (1.0 + state.starFlour * 0.25)
        // Warmth reputation subtle bonus (+2% per rank beyond rank 1)
        val rank = cafeRank(state)
        mult *= (1.0 + (rank.level - 1) * 0.08)
        // Active Oven Rush!
        if (state.ovenRushRemainingSec > 0f) mult *= 2.0
        // Special Visitor Bard Fox boost!
        if (state.specialVisitor.isBoostActive) mult *= 2.0
        return mult
    }

    fun passiveEarningsMultiplier(state: GameState): Double {
        val willowLv = helperLevel(state, HelperId.WILLOW_OWL)
        val otisLv = helperLevel(state, HelperId.OTIS_BEAR)
        var mult = 1.0
        mult *= (1.0 + willowLv * 0.20)
        mult *= (1.0 + otisLv * 0.28)
        if (DecorId.HEARTH_FIREPLACE in state.ownedDecor) mult *= 1.25
        mult *= (1.0 + state.starFlour * 0.25)
        val rank = cafeRank(state)
        mult *= (1.0 + (rank.level - 1) * 0.08)
        return mult
    }

    fun tipMultiplier(state: GameState): Double {
        val brambleLv = helperLevel(state, HelperId.BRAMBLE_HEDGEHOG)
        var mult = 1.0 + brambleLv * 0.16
        if (DecorId.FAIRY_LIGHTS in state.ownedDecor) mult *= 1.18
        if (DecorId.VINYL_PLAYER in state.ownedDecor) mult *= 1.18
        if (DecorId.FOURTH_TABLE in state.ownedDecor) mult *= 1.25
        return mult
    }

    fun stationSpeedMultiplier(state: GameState, station: StationType): Float {
        val helperLv = when (station) {
            StationType.OVEN -> helperLevel(state, HelperId.PIP_FOX)
            StationType.ESPRESSO_BAR -> helperLevel(state, HelperId.MOCHI_CAT)
        }
        var mult = 1.0f + helperLv * 0.22f
        if (DecorId.COPPER_OVEN_HOOD in state.ownedDecor) mult *= 1.35f
        if (state.ovenRushRemainingSec > 0f) mult *= 1.45f
        return mult
    }

    fun recipeValue(state: GameState, recipe: RecipeId, includeActiveBoosts: Boolean = true): Double {
        val level = recipeLevel(state, recipe).coerceAtLeast(1)
        val levelScale = 1.0 + (level - 1) * 0.34
        val milestone = milestoneMultiplierForRecipeLevel(level)
        val global = if (includeActiveBoosts) globalEarningsMultiplier(state) else passiveEarningsMultiplier(state)
        return recipe.baseValue * levelScale * milestone * global
    }

    fun recipeNextCost(state: GameState, recipe: RecipeId): Double {
        val level = recipeLevel(state, recipe)
        if (level <= 0) return recipe.unlockCost
        return floor(recipe.baseUpgradeCost * 1.24.pow(level - 1))
    }

    fun recipeBakeTimeSec(state: GameState, recipe: RecipeId): Float {
        val level = recipeLevel(state, recipe).coerceAtLeast(1)
        val levelSpeed = 1f + ((level - 1).coerceAtMost(35) * 0.02f)
        val stationSpeed = stationSpeedMultiplier(state, recipe.station)
        return (recipe.baseTimeSec / (levelSpeed * stationSpeed)).coerceAtLeast(0.55f)
    }

    fun helperNextCost(state: GameState, helper: HelperId): Double {
        val level = helperLevel(state, helper)
        return floor(helper.baseHireCost * 1.48.pow(level))
    }

    fun ovenRushDurationSec(state: GameState): Float {
        var base = 20f
        if (DecorId.VINYL_PLAYER in state.ownedDecor) base *= 1.35f
        return base
    }

    fun guestSpawnIntervalSec(state: GameState): Float {
        var base = 5.4f - (maxSeats(state) - 1) * 0.65f
        if (DecorId.SUNROOM_PLANTS in state.ownedDecor) base *= 0.80f
        if (state.ovenRushRemainingSec > 0f || state.specialVisitor.isBoostActive) base *= 0.72f
        return base.coerceAtLeast(1.8f)
    }

    fun totalWarmth(state: GameState): Int {
        var warmth = state.bonusWarmth
        for ((recipe, lv) in state.recipeLevels) {
            if (lv > 0) {
                warmth += recipe.warmthOnUnlock + (lv - 1) * 2
            }
        }
        for ((helper, lv) in state.helperLevels) {
            if (lv > 0) {
                warmth += helper.warmthBonus + (lv - 1) * 6
            }
        }
        for (decor in state.ownedDecor) {
            warmth += decor.warmthBonus
        }
        return warmth
    }

    fun cafeRank(state: GameState): CafeRank {
        val w = totalWarmth(state)
        return cafeRanks.lastOrNull { w >= it.minWarmth } ?: cafeRanks.first()
    }

    /**
     * Steady-state passive Acorn income per second used for HUD and offline earnings.
     */
    fun passiveAcornsPerSecond(state: GameState): Double {
        val unlocked = unlockedRecipes(state)
        if (unlocked.isEmpty()) return 0.0

        val avgRecipeValue = unlocked.map { recipeValue(state, it, includeActiveBoosts = false) }.average()
        val seatFactor = 0.55 + maxSeats(state) * 0.28
        val helperAutomation = 0.45 +
            helperLevel(state, HelperId.PIP_FOX) * 0.24 +
            helperLevel(state, HelperId.MOCHI_CAT) * 0.24 +
            helperLevel(state, HelperId.BRAMBLE_HEDGEHOG) * 0.16

        val baseRate = (avgRecipeValue / 6.2) * seatFactor * helperAutomation
        return baseRate * (1.0 + (tipMultiplier(state) - 1.0) * 0.45)
    }

    fun potentialStarFlourFromRun(state: GameState): Int {
        if (state.runAcorns < 25_000.0) return 0
        val raw = kotlin.math.sqrt(state.runAcorns / 12_500.0).toInt()
        return raw.coerceAtLeast(1)
    }

    fun milestoneProgress(state: GameState, milestone: MilestoneId): Long = when (milestone) {
        MilestoneId.FIRST_SERVE -> state.totalServed
        MilestoneId.BAKE_10 -> state.totalCrafted
        MilestoneId.HIRE_FIRST -> state.helperLevels.count { it.value > 0 }.toLong()
        MilestoneId.SERVE_25 -> state.totalServed
        MilestoneId.UNLOCK_4_RECIPES -> state.recipeLevels.count { it.value > 0 }.toLong()
        MilestoneId.BUY_3_DECOR -> state.ownedDecor.size.toLong()
        MilestoneId.SERVE_100 -> state.totalServed
        MilestoneId.HIRE_ALL_STAFF -> state.helperLevels.count { it.value > 0 }.toLong()
        MilestoneId.UNLOCK_8_RECIPES -> state.recipeLevels.count { it.value > 0 }.toLong()
        MilestoneId.BUY_ALL_DECOR -> state.ownedDecor.size.toLong()
        MilestoneId.EARN_50K -> state.lifetimeAcorns.toLong()
        MilestoneId.SERVE_300 -> state.totalServed
    }

    fun isMilestoneClaimable(state: GameState, milestone: MilestoneId): Boolean =
        milestone !in state.claimedMilestones && milestoneProgress(state, milestone) >= milestone.target

    fun claimableMilestoneCount(state: GameState): Int =
        MilestoneId.entries.count { isMilestoneClaimable(state, it) }

    fun formatAcorns(amount: Double): String {
        if (amount.isNaN() || amount.isInfinite()) return "0"
        val absVal = kotlin.math.abs(amount)
        return when {
            absVal < 1_000.0 -> amount.roundToInt().toString()
            absVal < 1_000_000.0 -> formatCompact(amount / 1_000.0, "K")
            absVal < 1_000_000_000.0 -> formatCompact(amount / 1_000_000.0, "M")
            else -> formatCompact(amount / 1_000_000_000.0, "B")
        }
    }

    private fun formatCompact(scaled: Double, suffix: String): String {
        return if (scaled >= 100.0) {
            "${scaled.roundToInt()}$suffix"
        } else {
            val rounded = (scaled * 10.0).roundToInt() / 10.0
            if (rounded == floor(rounded)) "${rounded.toInt()}$suffix" else "${rounded}$suffix"
        }
    }
}
