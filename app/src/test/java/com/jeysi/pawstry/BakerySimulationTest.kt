package com.jeysi.pawstry

import com.jeysi.pawstry.engine.BakeryEconomy
import com.jeysi.pawstry.engine.BakerySimulation
import com.jeysi.pawstry.engine.SimEvent
import com.jeysi.pawstry.model.DecorId
import com.jeysi.pawstry.model.GameState
import com.jeysi.pawstry.model.GuestStage
import com.jeysi.pawstry.model.HelperId
import com.jeysi.pawstry.model.MilestoneId
import com.jeysi.pawstry.model.RecipeId
import com.jeysi.pawstry.model.StationType
import com.jeysi.pawstry.updater.GitHubUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BakerySimulationTest {

    @Test
    fun tapStationAcceleratesBakingAndSellsTakeawayWhenFull() {
        var state = GameState(
            ovenStation = GameState().ovenStation.copy(progress = 0f, readyStock = 0)
        )
        val rng = Random(42)

        // 3 taps of +0.34 each should complete 1 bake (>= 1.0)
        repeat(3) {
            state = BakerySimulation.tapStation(state, StationType.OVEN, rng).state
        }
        assertEquals(1, state.ovenStation.readyStock)
        assertEquals(1L, state.totalCrafted)

        // Fill tray to max and tap again -> sells fresh takeaway for acorns
        val maxStock = BakeryEconomy.maxTrayStock(state)
        state = state.copy(ovenStation = state.ovenStation.copy(readyStock = maxStock))
        val beforeAcorns = state.acorns
        val takeaway = BakerySimulation.tapStation(state, StationType.OVEN, rng)
        assertTrue(takeaway.state.acorns > beforeAcorns)
    }

    @Test
    fun guestsArriveAndHandmadeServingTriggersOvenRushOnFiveStreak() {
        var state = GameState(guestSpawnCooldown = 0f)
        val rng = Random(7)

        // Advance simulation until a guest arrives and reaches WAITING
        var steps = 0
        while (state.guests.none { it.stage == GuestStage.WAITING } && steps < 40) {
            state = BakerySimulation.tick(state, 0.1f, rng).state
            steps++
        }
        val waiting = state.guests.firstOrNull { it.stage == GuestStage.WAITING }
        assertTrue("Expected a waiting guest to arrive", waiting != null)

        // Verify idle auto-service also works when player doesn't tap
        var idleState = state
        repeat(60) {
            idleState = BakerySimulation.tick(idleState, 0.1f, rng).state
        }
        assertTrue("Expected idle auto-service to eventually serve waiting guests", idleState.totalServed >= 1L)

        // Set streak to 4 so next handmade serve triggers Oven Rush!
        state = state.copy(streakCount = 4)
        val served = BakerySimulation.serveGuestByTap(state, waiting!!.id, rng)
        assertTrue(SimEvent.GUEST_SERVED in served.events)
        assertTrue(SimEvent.OVEN_RUSH_STARTED in served.events)
        assertEquals(0, served.state.streakCount)
        assertTrue(served.state.ovenRushRemainingSec > 15f)
        assertEquals(1L, served.state.totalServed)
        assertEquals(1L, served.state.totalHandmadeServes)
    }

    @Test
    fun upgradesHelpersDecorAndMilestonesScaleEconomyProperly() {
        var state = GameState(acorns = 10_000.0, lifetimeAcorns = 10_000.0, runAcorns = 10_000.0)
        val baseCroissantVal = BakeryEconomy.recipeValue(state, RecipeId.BUTTER_CROISSANT, includeActiveBoosts = false)

        // Upgrade croissant to level 5 to hit first milestone multiplier
        repeat(4) {
            state = BakerySimulation.upgradeOrUnlockRecipe(state, RecipeId.BUTTER_CROISSANT).state
        }
        assertEquals(5, BakeryEconomy.recipeLevel(state, RecipeId.BUTTER_CROISSANT))
        val lv5Val = BakeryEconomy.recipeValue(state, RecipeId.BUTTER_CROISSANT, includeActiveBoosts = false)
        assertTrue(lv5Val > baseCroissantVal * 3.0)

        // Hire Pip & buy 2nd table + Hearth Fireplace
        state = BakerySimulation.hireOrUpgradeHelper(state, HelperId.PIP_FOX).state
        assertEquals(1, BakeryEconomy.helperLevel(state, HelperId.PIP_FOX))

        assertEquals(1, BakeryEconomy.maxSeats(state))
        state = BakerySimulation.purchaseDecor(state, DecorId.SECOND_TABLE).state
        assertEquals(2, BakeryEconomy.maxSeats(state))

        // Claim HIRE_FIRST milestone
        assertTrue(BakeryEconomy.isMilestoneClaimable(state, MilestoneId.HIRE_FIRST))
        val beforeClaim = state.acorns
        state = BakerySimulation.claimMilestone(state, MilestoneId.HIRE_FIRST).state
        assertTrue(MilestoneId.HIRE_FIRST in state.claimedMilestones)
        assertTrue(state.acorns >= beforeClaim + MilestoneId.HIRE_FIRST.rewardAcorns)
    }

    @Test
    fun harvestFestivalPrestigeGrantsPermanentStarFlourAndKeepsGuestbook() {
        val state = GameState(
            acorns = 30_000.0,
            lifetimeAcorns = 30_000.0,
            runAcorns = 30_000.0,
            totalServed = 50L,
            claimedMilestones = setOf(MilestoneId.FIRST_SERVE)
        )
        val potential = BakeryEconomy.potentialStarFlourFromRun(state)
        assertTrue(potential >= 1)

        val result = BakerySimulation.hostHarvestFestival(state)
        assertTrue(SimEvent.FESTIVAL_STARTED in result.events)
        assertEquals(potential, result.state.starFlour)
        assertEquals(1, result.state.festivalsHosted)
        assertEquals(50L, result.state.totalServed)
        assertTrue(MilestoneId.FIRST_SERVE in result.state.claimedMilestones)
        assertTrue(result.state.ownedDecor.isEmpty())
    }

    @Test
    fun githubUpdaterVersionComparisonWorks() {
        assertTrue(GitHubUpdater.isNewerVersion("1.0.1", "1.0.0"))
        assertTrue(GitHubUpdater.isNewerVersion("1.2.0", "1.1.9"))
        assertTrue(GitHubUpdater.isNewerVersion("2.0.0", "1.9.9"))
        assertFalse(GitHubUpdater.isNewerVersion("1.0.0", "1.0.0"))
        assertFalse(GitHubUpdater.isNewerVersion("0.9.9", "1.0.0"))
    }
}
