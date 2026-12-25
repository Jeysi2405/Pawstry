package com.jeysi.pawstry.engine

import com.jeysi.pawstry.model.CafeGuest
import com.jeysi.pawstry.model.DecorId
import com.jeysi.pawstry.model.DroppedTip
import com.jeysi.pawstry.model.FloatingFeedback
import com.jeysi.pawstry.model.GameState
import com.jeysi.pawstry.model.GuestStage
import com.jeysi.pawstry.model.HelperId
import com.jeysi.pawstry.model.MilestoneId
import com.jeysi.pawstry.model.RecipeId
import com.jeysi.pawstry.model.RegularId
import com.jeysi.pawstry.model.SpecialVisitorState
import com.jeysi.pawstry.model.StationRuntime
import com.jeysi.pawstry.model.StationType
import com.jeysi.pawstry.model.WeatherMode
import kotlin.math.max
import kotlin.random.Random

enum class SimEvent {
    TAP_STATION,
    TREAT_BAKED,
    GUEST_ARRIVED,
    GUEST_SERVED,
    TIP_COLLECTED,
    UPGRADE_PURCHASED,
    OVEN_RUSH_STARTED,
    FESTIVAL_STARTED,
    MILESTONE_CLAIMED
}

data class SimResult(
    val state: GameState,
    val events: List<SimEvent> = emptyList()
)

/**
 * Pure Kotlin real-time simulation step and player interaction handlers for Pawstry.
 * Coordinates use normalized 0..1 cafÃ© canvas space so rendering adapts cleanly to any screen.
 */
object BakerySimulation {

    // Normalized seat positions (x, y) inside the cozy 2D cafÃ© interior
    val seatPositions: List<Pair<Float, Float>> = listOf(
        0.24f to 0.80f, // Seat 0: Starter Oak Table
        0.50f to 0.82f, // Seat 1: Second Bistro Table
        0.76f to 0.80f, // Seat 2: Window Nook Table
        0.37f to 0.88f  // Seat 3: Fireside Plush Booth
    )

    val doorwayPosition: Pair<Float, Float> = 0.94f to 0.67f
    val ovenFeedbackPosition: Pair<Float, Float> = 0.19f to 0.50f
    val espressoFeedbackPosition: Pair<Float, Float> = 0.72f to 0.50f

    fun tick(state: GameState, dtSec: Float, rng: Random = Random): SimResult {
        val dt = dtSec.coerceIn(0f, 0.25f)
        if (dt <= 0f) return SimResult(state)

        val events = mutableListOf<SimEvent>()
        var nextId = state.nextEntityId
        var acorns = state.acorns
        var lifetimeAcorns = state.lifetimeAcorns
        var runAcorns = state.runAcorns
        var totalCrafted = state.totalCrafted
        var totalServed = state.totalServed
        val regularVisits = state.regularVisits.toMutableMap()
        val feedbacks = state.floatingFeedbacks
            .map { it.copy(age = it.age + dt, y = it.y - dt * 0.085f) }
            .filter { it.age < 1.35f }
            .toMutableList()
        val tips = state.droppedTips
            .map { it.copy(age = it.age + dt) }
            .toMutableList()

        // 1. Advance daylight cycle (~210 seconds per full cozy day)
        val nextDayTime = (state.dayTime + dt / 210f) % 1f
        val isRainingAuto = if (nextDayTime < state.dayTime) {
            // New day â€” 30% chance of gentle cozy rain
            rng.nextFloat() < 0.30f
        } else {
            state.isRainingAuto
        }

        // 2. Active boost timers
        val nextOvenRush = (state.ovenRushRemainingSec - dt).coerceAtLeast(0f)
        var visitor = state.specialVisitor
        visitor = if (visitor.activeRemainingSec > 0f) {
            visitor.copy(activeRemainingSec = (visitor.activeRemainingSec - dt).coerceAtLeast(0f))
        } else if (!visitor.visitorWaiting) {
            val cd = visitor.cooldownSec - dt
            if (cd <= 0f) {
                visitor.copy(
                    visitorWaiting = true,
                    visitorName = pickVisitorName(rng),
                    cooldownSec = 85f + rng.nextFloat() * 40f
                )
            } else {
                visitor.copy(cooldownSec = cd)
            }
        } else {
            visitor
        }

        // 3. Advance Oven & Espresso stations
        val maxStock = BakeryEconomy.maxTrayStock(state)
        val ovenUpdated = advanceStation(
            state = state,
            runtime = state.ovenStation,
            dt = dt,
            maxStock = maxStock,
            hasAutoHelper = BakeryEconomy.helperLevel(state, HelperId.PIP_FOX) > 0,
            rng = rng
        ) { bakedRecipe ->
            totalCrafted++
            events.add(SimEvent.TREAT_BAKED)
            feedbacks.add(
                FloatingFeedback(
                    id = nextId++,
                    x = ovenFeedbackPosition.first + (rng.nextFloat() - 0.5f) * 0.06f,
                    y = ovenFeedbackPosition.second,
                    text = "+1 ${bakedRecipe.displayName.substringBefore(' ')}",
                    colorHex = 0xFFFFE0A3
                )
            )
        }

        val espressoUpdated = advanceStation(
            state = state,
            runtime = state.espressoStation,
            dt = dt,
            maxStock = maxStock,
            hasAutoHelper = BakeryEconomy.helperLevel(state, HelperId.MOCHI_CAT) > 0,
            rng = rng
        ) { brewedRecipe ->
            totalCrafted++
            events.add(SimEvent.TREAT_BAKED)
            feedbacks.add(
                FloatingFeedback(
                    id = nextId++,
                    x = espressoFeedbackPosition.first + (rng.nextFloat() - 0.5f) * 0.06f,
                    y = espressoFeedbackPosition.second,
                    text = "+1 ${brewedRecipe.displayName.substringAfterLast(' ')}",
                    colorHex = 0xFFFFF2DD
                )
            )
        }

        var ovenStock = ovenUpdated.readyStock
        var espressoStock = espressoUpdated.readyStock
        val brambleLevel = BakeryEconomy.helperLevel(state, HelperId.BRAMBLE_HEDGEHOG)

        // 4. Advance seated & walking woodland regulars
        val updatedGuests = mutableListOf<CafeGuest>()
        for (guest in state.guests) {
            val seatPos = seatPositions[guest.seatIndex.coerceIn(0, seatPositions.lastIndex)]
            when (guest.stage) {
                GuestStage.ENTERING -> {
                    val prog = (guest.stageProgress + dt * 0.72f).coerceAtMost(1f)
                    val gx = lerp(doorwayPosition.first, seatPos.first, smoothStep(prog))
                    val gy = lerp(doorwayPosition.second, seatPos.second, smoothStep(prog))
                    if (prog >= 1f) {
                        updatedGuests.add(
                            guest.copy(
                                stage = GuestStage.WAITING,
                                x = seatPos.first,
                                y = seatPos.second,
                                stageProgress = 0f
                            )
                        )
                    } else {
                        updatedGuests.add(guest.copy(x = gx, y = gy, stageProgress = prog))
                    }
                }

                GuestStage.WAITING -> {
                    val patience = (guest.patienceRemaining - dt).coerceAtLeast(0f)
                    val stockAvailable = when (guest.wantedRecipe.station) {
                        StationType.OVEN -> ovenStock > 0
                        StationType.ESPRESSO_BAR -> espressoStock > 0
                    }
                    val matchingHelperLv = when (guest.wantedRecipe.station) {
                        StationType.OVEN -> BakeryEconomy.helperLevel(state, HelperId.PIP_FOX)
                        StationType.ESPRESSO_BAR -> BakeryEconomy.helperLevel(state, HelperId.MOCHI_CAT)
                    }

                    // Give players an unhurried window to tap guests early on; hired helpers serve briskly!
                    val requiredAutoDelay = if (matchingHelperLv > 0) {
                        (1.25f - (matchingHelperLv - 1) * 0.08f).coerceAtLeast(0.55f)
                    } else {
                        4.5f
                    }
                    val nextDelay = if (stockAvailable) guest.autoServeDelay + dt else 0f

                    if (stockAvailable && nextDelay >= requiredAutoDelay) {
                        if (guest.wantedRecipe.station == StationType.OVEN) ovenStock-- else espressoStock--
                        val payout = computeOrderPayout(state, guest, handmade = false)
                        acorns += payout
                        lifetimeAcorns += payout
                        runAcorns += payout
                        totalServed++
                        regularVisits[guest.regularId] = (regularVisits[guest.regularId] ?: 0) + 1
                        events.add(SimEvent.GUEST_SERVED)

                        feedbacks.add(
                            FloatingFeedback(
                                id = nextId++,
                                x = guest.x,
                                y = guest.y - 0.11f,
                                text = "+${BakeryEconomy.formatAcorns(payout)}",
                                colorHex = 0xFFFFD86B
                            )
                        )
                        feedbacks.add(
                            FloatingFeedback(
                                id = nextId++,
                                x = guest.x + 0.05f,
                                y = guest.y - 0.13f,
                                text = "â™¥",
                                colorHex = 0xFFE56B5B,
                                isHeart = true
                            )
                        )

                        // Chance to leave a sparkly golden tip on the table
                        if (tips.size < 6 && rng.nextFloat() < (0.35f + if (guest.isFavoriteOrder) 0.25f else 0f)) {
                            val tipAmount = max(3.0, payout * 0.28 * BakeryEconomy.tipMultiplier(state))
                            tips.add(
                                DroppedTip(
                                    id = nextId++,
                                    x = (guest.x + (rng.nextFloat() - 0.5f) * 0.08f).coerceIn(0.12f, 0.88f),
                                    y = (guest.y + 0.04f).coerceIn(0.68f, 0.92f),
                                    amount = tipAmount
                                )
                            )
                        }

                        updatedGuests.add(
                            guest.copy(
                                stage = GuestStage.EATING,
                                stageProgress = 0f,
                                patienceRemaining = patience,
                                autoServeDelay = 0f,
                                servedHandmade = false
                            )
                        )
                    } else {
                        updatedGuests.add(
                            guest.copy(
                                patienceRemaining = patience,
                                autoServeDelay = nextDelay
                            )
                        )
                    }
                }

                GuestStage.EATING -> {
                    val eatProg = (guest.stageProgress + dt * 0.34f).coerceAtMost(1f)
                    if (eatProg >= 1f) {
                        updatedGuests.add(
                            guest.copy(
                                stage = GuestStage.LEAVING,
                                stageProgress = 0f
                            )
                        )
                    } else {
                        updatedGuests.add(guest.copy(stageProgress = eatProg))
                    }
                }

                GuestStage.LEAVING -> {
                    val leaveProg = (guest.stageProgress + dt * 0.78f).coerceAtMost(1f)
                    if (leaveProg < 1f) {
                        val gx = lerp(seatPos.first, doorwayPosition.first, smoothStep(leaveProg))
                        val gy = lerp(seatPos.second, doorwayPosition.second, smoothStep(leaveProg))
                        updatedGuests.add(guest.copy(x = gx, y = gy, stageProgress = leaveProg))
                    }
                }
            }
        }

        // 5. Bramble the Hedgehog automatically collects tips that linger > 1.8s
        if (brambleLevel > 0 && tips.isNotEmpty()) {
            val iter = tips.iterator()
            while (iter.hasNext()) {
                val tip = iter.next()
                val autoCollectAge = (2.4f - brambleLevel * 0.15f).coerceAtLeast(0.8f)
                if (tip.age >= autoCollectAge) {
                    iter.remove()
                    acorns += tip.amount
                    lifetimeAcorns += tip.amount
                    runAcorns += tip.amount
                    events.add(SimEvent.TIP_COLLECTED)
                    feedbacks.add(
                        FloatingFeedback(
                            id = nextId++,
                            x = tip.x,
                            y = tip.y - 0.05f,
                            text = "+${BakeryEconomy.formatAcorns(tip.amount)} tip",
                            colorHex = 0xFFFFD86B
                        )
                    )
                }
            }
        }

        // 6. Spawn a new woodland regular if a seat is free
        val maxSeats = BakeryEconomy.maxSeats(state)
        val occupiedSeats = updatedGuests.map { it.seatIndex }.toSet()
        var spawnCooldown = (state.guestSpawnCooldown - dt).coerceAtLeast(0f)
        if (occupiedSeats.size < maxSeats && spawnCooldown <= 0f) {
            val freeSeats = (0 until maxSeats).filter { it !in occupiedSeats }
            if (freeSeats.isNotEmpty()) {
                val chosenSeat = freeSeats.random(rng)
                val presentRegulars = updatedGuests.map { it.regularId }.toSet()
                val candidates = RegularId.entries.filter { it !in presentRegulars }.ifEmpty { RegularId.entries }
                val regular = candidates.random(rng)
                val unlocked = BakeryEconomy.unlockedRecipes(state)
                val wantsFav = regular.favoriteRecipe in unlocked && rng.nextFloat() < 0.55f
                val wanted = if (wantsFav) regular.favoriteRecipe else unlocked.random(rng)
                val maxPatience = if (DecorId.VINYL_PLAYER in state.ownedDecor) 28f else 22f

                updatedGuests.add(
                    CafeGuest(
                        id = nextId++,
                        regularId = regular,
                        seatIndex = chosenSeat,
                        stage = GuestStage.ENTERING,
                        x = doorwayPosition.first,
                        y = doorwayPosition.second,
                        stageProgress = 0f,
                        wantedRecipe = wanted,
                        isFavoriteOrder = wanted == regular.favoriteRecipe,
                        patienceRemaining = maxPatience,
                        maxPatience = maxPatience
                    )
                )
                events.add(SimEvent.GUEST_ARRIVED)
                spawnCooldown = BakeryEconomy.guestSpawnIntervalSec(state)
            }
        }

        val nextState = state.copy(
            acorns = acorns,
            lifetimeAcorns = lifetimeAcorns,
            runAcorns = runAcorns,
            totalCrafted = totalCrafted,
            totalServed = totalServed,
            regularVisits = regularVisits,
            ovenRushRemainingSec = nextOvenRush,
            dayTime = nextDayTime,
            isRainingAuto = isRainingAuto,
            ovenStation = ovenUpdated.copy(readyStock = ovenStock),
            espressoStation = espressoUpdated.copy(readyStock = espressoStock),
            guests = updatedGuests,
            droppedTips = tips,
            floatingFeedbacks = feedbacks.takeLast(18),
            specialVisitor = visitor,
            nextEntityId = nextId,
            guestSpawnCooldown = spawnCooldown
        )
        return SimResult(nextState, events)
    }

    /**
     * Active player tap on either the Stone Oven or Espresso Bar.
     * Speeds baking by +32% (or sells a warm counter takeaway if the display tray is already full!).
     */
    fun tapStation(state: GameState, station: StationType, rng: Random = Random): SimResult {
        val events = mutableListOf(SimEvent.TAP_STATION)
        val maxStock = BakeryEconomy.maxTrayStock(state)
        val runtime = if (station == StationType.OVEN) state.ovenStation else state.espressoStation
        val pos = if (station == StationType.OVEN) ovenFeedbackPosition else espressoFeedbackPosition

        var nextId = state.nextEntityId
        var acorns = state.acorns
        var lifetimeAcorns = state.lifetimeAcorns
        var runAcorns = state.runAcorns
        var totalCrafted = state.totalCrafted
        val feedbacks = state.floatingFeedbacks.toMutableList()

        val updatedRuntime = if (runtime.readyStock >= maxStock) {
            // Tray is already full -> sell a fresh walk-up takeaway for instant cozy reward!
            val takeawayPay = BakeryEconomy.recipeValue(state, runtime.activeRecipe) * 0.65
            acorns += takeawayPay
            lifetimeAcorns += takeawayPay
            runAcorns += takeawayPay
            totalCrafted++
            events.add(SimEvent.TREAT_BAKED)
            feedbacks.add(
                FloatingFeedback(
                    id = nextId++,
                    x = pos.first + (rng.nextFloat() - 0.5f) * 0.06f,
                    y = pos.second - 0.03f,
                    text = "+${BakeryEconomy.formatAcorns(takeawayPay)} fresh!",
                    colorHex = 0xFFFFD86B
                )
            )
            runtime.copy(tapBounce = 1f)
        } else {
            val boosted = runtime.progress + 0.34f
            if (boosted >= 1f) {
                totalCrafted++
                events.add(SimEvent.TREAT_BAKED)
                val nextRecipe = pickNextStationRecipe(state, station, rng)
                feedbacks.add(
                    FloatingFeedback(
                        id = nextId++,
                        x = pos.first,
                        y = pos.second - 0.03f,
                        text = "Fresh ${runtime.activeRecipe.displayName.substringBefore(' ')}!",
                        colorHex = 0xFFFFE5A8
                    )
                )
                runtime.copy(
                    activeRecipe = nextRecipe,
                    progress = boosted - 1f,
                    readyStock = (runtime.readyStock + 1).coerceAtMost(maxStock),
                    tapBounce = 1f
                )
            } else {
                feedbacks.add(
                    FloatingFeedback(
                        id = nextId++,
                        x = pos.first + (rng.nextFloat() - 0.5f) * 0.05f,
                        y = pos.second,
                        text = if (station == StationType.OVEN) "Knead!" else "Pour!",
                        colorHex = 0xFFFFF5E1
                    )
                )
                runtime.copy(progress = boosted, tapBounce = 1f)
            }
        }

        val nextState = state.copy(
            acorns = acorns,
            lifetimeAcorns = lifetimeAcorns,
            runAcorns = runAcorns,
            totalCrafted = totalCrafted,
            ovenStation = if (station == StationType.OVEN) updatedRuntime else state.ovenStation,
            espressoStation = if (station == StationType.ESPRESSO_BAR) updatedRuntime else state.espressoStation,
            floatingFeedbacks = feedbacks.takeLast(18),
            nextEntityId = nextId
        )
        return SimResult(nextState, events)
    }

    /**
     * Player taps a waiting guest (or taps "Serve Now") to deliver handmade cozy service
     * with a +40% Handmade Bonus and builds the 5-serve Oven Rush streak!
     */
    fun serveGuestByTap(state: GameState, guestId: Long, rng: Random = Random): SimResult {
        val target = state.guests.firstOrNull { it.id == guestId && it.stage == GuestStage.WAITING }
            ?: return SimResult(state)

        val events = mutableListOf(SimEvent.GUEST_SERVED)
        var nextId = state.nextEntityId
        var ovenStation = state.ovenStation
        var espressoStation = state.espressoStation

        // Consume stock if available; if empty, handmade instant-craft still serves them lovingly!
        if (target.wantedRecipe.station == StationType.OVEN && ovenStation.readyStock > 0) {
            ovenStation = ovenStation.copy(readyStock = ovenStation.readyStock - 1, tapBounce = 0.7f)
        } else if (target.wantedRecipe.station == StationType.ESPRESSO_BAR && espressoStation.readyStock > 0) {
            espressoStation = espressoStation.copy(readyStock = espressoStation.readyStock - 1, tapBounce = 0.7f)
        }

        val payout = computeOrderPayout(state, target, handmade = true)
        val regularVisits = state.regularVisits.toMutableMap()
        regularVisits[target.regularId] = (regularVisits[target.regularId] ?: 0) + 1

        var streak = state.streakCount + 1
        var rushRemaining = state.ovenRushRemainingSec
        if (streak >= 5) {
            streak = 0
            rushRemaining = max(rushRemaining, BakeryEconomy.ovenRushDurationSec(state))
            events.add(SimEvent.OVEN_RUSH_STARTED)
        }

        val feedbacks = state.floatingFeedbacks.toMutableList()
        feedbacks.add(
            FloatingFeedback(
                id = nextId++,
                x = target.x,
                y = target.y - 0.12f,
                text = "+${BakeryEconomy.formatAcorns(payout)} Handmade!",
                colorHex = 0xFFFFD86B
            )
        )
        feedbacks.add(
            FloatingFeedback(
                id = nextId++,
                x = target.x + 0.06f,
                y = target.y - 0.14f,
                text = if (target.isFavoriteOrder) "â™¥ Favorite!" else "â™¥",
                colorHex = 0xFFE56B5B,
                isHeart = true
            )
        )

        val tips = state.droppedTips.toMutableList()
        if (tips.size < 6) {
            val tipAmount = max(4.0, payout * 0.30 * BakeryEconomy.tipMultiplier(state))
            tips.add(
                DroppedTip(
                    id = nextId++,
                    x = (target.x + (rng.nextFloat() - 0.5f) * 0.08f).coerceIn(0.12f, 0.88f),
                    y = (target.y + 0.04f).coerceIn(0.68f, 0.92f),
                    amount = tipAmount
                )
            )
        }

        val updatedGuests = state.guests.map { g ->
            if (g.id == guestId) {
                g.copy(stage = GuestStage.EATING, stageProgress = 0f, servedHandmade = true)
            } else {
                g
            }
        }

        val nextState = state.copy(
            acorns = state.acorns + payout,
            lifetimeAcorns = state.lifetimeAcorns + payout,
            runAcorns = state.runAcorns + payout,
            totalServed = state.totalServed + 1,
            totalHandmadeServes = state.totalHandmadeServes + 1,
            streakCount = streak,
            ovenRushRemainingSec = rushRemaining,
            regularVisits = regularVisits,
            ovenStation = ovenStation,
            espressoStation = espressoStation,
            guests = updatedGuests,
            droppedTips = tips,
            floatingFeedbacks = feedbacks.takeLast(18),
            nextEntityId = nextId
        )
        return SimResult(nextState, events)
    }

    fun collectTip(state: GameState, tipId: Long): SimResult {
        val tip = state.droppedTips.firstOrNull { it.id == tipId } ?: return SimResult(state)
        val bonus = tip.amount * 1.25 // Active sparkle tap bonus!
        var nextId = state.nextEntityId
        val feedbacks = state.floatingFeedbacks + FloatingFeedback(
            id = nextId++,
            x = tip.x,
            y = tip.y - 0.05f,
            text = "+${BakeryEconomy.formatAcorns(bonus)} â˜…",
            colorHex = 0xFFFFDF73
        )
        return SimResult(
            state = state.copy(
                acorns = state.acorns + bonus,
                lifetimeAcorns = state.lifetimeAcorns + bonus,
                runAcorns = state.runAcorns + bonus,
                droppedTips = state.droppedTips.filterNot { it.id == tipId },
                floatingFeedbacks = feedbacks.takeLast(18),
                nextEntityId = nextId
            ),
            events = listOf(SimEvent.TIP_COLLECTED)
        )
    }

    fun welcomeSpecialVisitor(state: GameState): SimResult {
        if (!state.specialVisitor.visitorWaiting) return SimResult(state)
        val gift = max(45.0, BakeryEconomy.passiveAcornsPerSecond(state) * 28.0)
        var nextId = state.nextEntityId
        val feedbacks = state.floatingFeedbacks + FloatingFeedback(
            id = nextId++,
            x = 0.50f,
            y = 0.36f,
            text = "2x Cozy Glow! +${BakeryEconomy.formatAcorns(gift)}",
            colorHex = 0xFFFFE082
        )
        return SimResult(
            state = state.copy(
                acorns = state.acorns + gift,
                lifetimeAcorns = state.lifetimeAcorns + gift,
                runAcorns = state.runAcorns + gift,
                specialVisitor = state.specialVisitor.copy(
                    visitorWaiting = false,
                    activeRemainingSec = state.specialVisitor.activeTotalSec
                ),
                floatingFeedbacks = feedbacks.takeLast(18),
                nextEntityId = nextId
            ),
            events = listOf(SimEvent.OVEN_RUSH_STARTED)
        )
    }

    fun upgradeOrUnlockRecipe(state: GameState, recipe: RecipeId): SimResult {
        val cost = BakeryEconomy.recipeNextCost(state, recipe)
        if (state.acorns < cost) return SimResult(state)
        val currentLv = BakeryEconomy.recipeLevel(state, recipe)
        val nextLevels = state.recipeLevels + (recipe to (currentLv + 1))

        // Immediately switch the corresponding station to showcase a newly unlocked recipe!
        val oven = if (currentLv == 0 && recipe.station == StationType.OVEN) {
            state.ovenStation.copy(activeRecipe = recipe, tapBounce = 1f)
        } else state.ovenStation
        val espresso = if (currentLv == 0 && recipe.station == StationType.ESPRESSO_BAR) {
            state.espressoStation.copy(activeRecipe = recipe, tapBounce = 1f)
        } else state.espressoStation

        return SimResult(
            state = state.copy(
                acorns = state.acorns - cost,
                recipeLevels = nextLevels,
                ovenStation = oven,
                espressoStation = espresso
            ),
            events = listOf(SimEvent.UPGRADE_PURCHASED)
        )
    }

    fun hireOrUpgradeHelper(state: GameState, helper: HelperId): SimResult {
        val cost = BakeryEconomy.helperNextCost(state, helper)
        if (state.acorns < cost) return SimResult(state)
        val nextLv = BakeryEconomy.helperLevel(state, helper) + 1
        return SimResult(
            state = state.copy(
                acorns = state.acorns - cost,
                helperLevels = state.helperLevels + (helper to nextLv)
            ),
            events = listOf(SimEvent.UPGRADE_PURCHASED)
        )
    }

    fun purchaseDecor(state: GameState, decor: DecorId): SimResult {
        if (decor in state.ownedDecor || state.acorns < decor.cost) return SimResult(state)
        return SimResult(
            state = state.copy(
                acorns = state.acorns - decor.cost,
                ownedDecor = state.ownedDecor + decor
            ),
            events = listOf(SimEvent.UPGRADE_PURCHASED)
        )
    }

    fun claimMilestone(state: GameState, milestone: MilestoneId): SimResult {
        if (!BakeryEconomy.isMilestoneClaimable(state, milestone)) return SimResult(state)
        return SimResult(
            state = state.copy(
                acorns = state.acorns + milestone.rewardAcorns,
                lifetimeAcorns = state.lifetimeAcorns + milestone.rewardAcorns,
                runAcorns = state.runAcorns + milestone.rewardAcorns,
                bonusWarmth = state.bonusWarmth + milestone.rewardWarmth,
                claimedMilestones = state.claimedMilestones + milestone
            ),
            events = listOf(SimEvent.MILESTONE_CLAIMED)
        )
    }

    /**
     * Cozy Prestige: Host the Autumn Harvest Festival to gain permanent Star Flour (+25% each)
     * while keeping your Guestbook, Milestones, Lifetime stats, and Settings!
     */
    fun hostHarvestFestival(state: GameState): SimResult {
        val earnedFlour = BakeryEconomy.potentialStarFlourFromRun(state)
        if (earnedFlour <= 0) return SimResult(state)

        val resetState = GameState(
            acorns = 40.0 + earnedFlour * 20.0,
            lifetimeAcorns = state.lifetimeAcorns,
            runAcorns = 40.0 + earnedFlour * 20.0,
            starFlour = state.starFlour + earnedFlour,
            festivalsHosted = state.festivalsHosted + 1,
            bonusWarmth = state.bonusWarmth,
            claimedMilestones = state.claimedMilestones,
            regularVisits = state.regularVisits,
            totalServed = state.totalServed,
            totalCrafted = state.totalCrafted,
            totalHandmadeServes = state.totalHandmadeServes,
            weatherMode = state.weatherMode,
            soundEnabled = state.soundEnabled,
            hapticsEnabled = state.hapticsEnabled,
            dayTime = 0.22f
        )
        return SimResult(resetState, listOf(SimEvent.FESTIVAL_STARTED))
    }

    fun cycleWeatherMode(state: GameState): GameState {
        val all = WeatherMode.entries
        val next = all[(all.indexOf(state.weatherMode) + 1) % all.size]
        return state.copy(weatherMode = next)
    }

    private fun advanceStation(
        state: GameState,
        runtime: StationRuntime,
        dt: Float,
        maxStock: Int,
        hasAutoHelper: Boolean,
        rng: Random,
        onBaked: (RecipeId) -> Unit
    ): StationRuntime {
        val nextBounce = (runtime.tapBounce - dt * 3.8f).coerceAtLeast(0f)
        if (runtime.readyStock >= maxStock) {
            return runtime.copy(progress = 0f, tapBounce = nextBounce)
        }
        val bakeTime = BakeryEconomy.recipeBakeTimeSec(state, runtime.activeRecipe)
        // Base gentle autonomous speed (0.48x) so early idle works, jumping to full 1.0x+ when helper is hired
        val autoFactor = if (hasAutoHelper) 1.0f else 0.50f
        val nextProg = runtime.progress + (dt / bakeTime) * autoFactor
        return if (nextProg >= 1f) {
            onBaked(runtime.activeRecipe)
            runtime.copy(
                activeRecipe = pickNextStationRecipe(state, runtime.station, rng),
                progress = nextProg - 1f,
                readyStock = (runtime.readyStock + 1).coerceAtMost(maxStock),
                tapBounce = 0.75f
            )
        } else {
            runtime.copy(progress = nextProg, tapBounce = nextBounce)
        }
    }

    private fun pickNextStationRecipe(state: GameState, station: StationType, rng: Random): RecipeId {
        val unlocked = BakeryEconomy.unlockedRecipesForStation(state, station)
        if (unlocked.isEmpty()) {
            return if (station == StationType.OVEN) RecipeId.BUTTER_CROISSANT else RecipeId.WOODLAND_DRIP
        }
        // Prefer whatever waiting guest currently wants on this station
        val waitingWanted = state.guests
            .firstOrNull { it.stage == GuestStage.WAITING && it.wantedRecipe.station == station }
            ?.wantedRecipe
        if (waitingWanted != null && waitingWanted in unlocked) return waitingWanted
        return unlocked.random(rng)
    }

    private fun computeOrderPayout(state: GameState, guest: CafeGuest, handmade: Boolean): Double {
        var amount = BakeryEconomy.recipeValue(state, guest.wantedRecipe)
        if (guest.isFavoriteOrder) amount *= 1.35
        if (handmade) amount *= 1.40
        // "Fresh & Warm" promptness bonus (no penalty if slowâ€”pure cozy bonus!)
        if (guest.patienceRemaining > guest.maxPatience * 0.35f) {
            amount *= 1.15
        }
        return amount
    }

    private fun pickVisitorName(rng: Random): String {
        val names = listOf("Traveling Bard Fox", "Lantern Moth Merchant", "Wandering Tea Badger", "Sunbeam Songbird")
        return names.random(rng)
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
    private fun smoothStep(t: Float): Float = t * t * (3f - 2f * t)
}
