package com.jeysi.pawstry.engine

import android.content.Context
import com.jeysi.pawstry.model.DecorId
import com.jeysi.pawstry.model.GameState
import com.jeysi.pawstry.model.HelperId
import com.jeysi.pawstry.model.MilestoneId
import com.jeysi.pawstry.model.OfflineEarningsReport
import com.jeysi.pawstry.model.RecipeId
import com.jeysi.pawstry.model.RegularId
import com.jeysi.pawstry.model.WeatherMode
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.min

class BakeryPersistence(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun save(state: GameState, nowEpochMs: Long = System.currentTimeMillis()) {
        val root = JSONObject().apply {
            put("version", 1)
            put("acorns", state.acorns)
            put("lifetimeAcorns", state.lifetimeAcorns)
            put("runAcorns", state.runAcorns)
            put("starFlour", state.starFlour)
            put("festivalsHosted", state.festivalsHosted)
            put("bonusWarmth", state.bonusWarmth)
            put("totalServed", state.totalServed)
            put("totalCrafted", state.totalCrafted)
            put("totalHandmadeServes", state.totalHandmadeServes)
            put("streakCount", state.streakCount)
            put("dayTime", state.dayTime.toDouble())
            put("weatherMode", state.weatherMode.name)
            put("soundEnabled", state.soundEnabled)
            put("hapticsEnabled", state.hapticsEnabled)
            put("lastSavedEpochMs", nowEpochMs)

            put("recipeLevels", JSONObject().apply {
                state.recipeLevels.forEach { (id, lv) -> put(id.name, lv) }
            })
            put("helperLevels", JSONObject().apply {
                state.helperLevels.forEach { (id, lv) -> put(id.name, lv) }
            })
            put("ownedDecor", JSONArray().apply {
                state.ownedDecor.forEach { put(it.name) }
            })
            put("claimedMilestones", JSONArray().apply {
                state.claimedMilestones.forEach { put(it.name) }
            })
            put("regularVisits", JSONObject().apply {
                state.regularVisits.forEach { (id, visits) -> put(id.name, visits) }
            })
        }
        prefs.edit().putString(KEY_SAVE_JSON, root.toString()).apply()
    }

    fun load(nowEpochMs: Long = System.currentTimeMillis()): GameState {
        val raw = prefs.getString(KEY_SAVE_JSON, null) ?: return GameState(lastSavedEpochMs = nowEpochMs)
        return runCatching {
            val json = JSONObject(raw)

            val recipeLevels = mutableMapOf<RecipeId, Int>()
            json.optJSONObject("recipeLevels")?.let { obj ->
                for (id in RecipeId.entries) {
                    val lv = obj.optInt(id.name, 0)
                    if (lv > 0) recipeLevels[id] = lv
                }
            }
            if (recipeLevels.isEmpty()) {
                recipeLevels[RecipeId.BUTTER_CROISSANT] = 1
                recipeLevels[RecipeId.WOODLAND_DRIP] = 1
            }

            val helperLevels = mutableMapOf<HelperId, Int>()
            json.optJSONObject("helperLevels")?.let { obj ->
                for (id in HelperId.entries) {
                    val lv = obj.optInt(id.name, 0)
                    if (lv > 0) helperLevels[id] = lv
                }
            }

            val ownedDecor = mutableSetOf<DecorId>()
            json.optJSONArray("ownedDecor")?.let { arr ->
                for (i in 0 until arr.length()) {
                    runCatching { DecorId.valueOf(arr.getString(i)) }.getOrNull()?.let(ownedDecor::add)
                }
            }

            val claimedMilestones = mutableSetOf<MilestoneId>()
            json.optJSONArray("claimedMilestones")?.let { arr ->
                for (i in 0 until arr.length()) {
                    runCatching { MilestoneId.valueOf(arr.getString(i)) }.getOrNull()?.let(claimedMilestones::add)
                }
            }

            val regularVisits = mutableMapOf<RegularId, Int>()
            json.optJSONObject("regularVisits")?.let { obj ->
                for (id in RegularId.entries) {
                    val c = obj.optInt(id.name, 0)
                    if (c > 0) regularVisits[id] = c
                }
            }

            val weatherMode = runCatching {
                WeatherMode.valueOf(json.optString("weatherMode", WeatherMode.AUTO.name))
            }.getOrDefault(WeatherMode.AUTO)

            val lastSaved = json.optLong("lastSavedEpochMs", nowEpochMs)
            val baseState = GameState(
                acorns = json.optDouble("acorns", 25.0).coerceAtLeast(0.0),
                lifetimeAcorns = json.optDouble("lifetimeAcorns", 25.0).coerceAtLeast(0.0),
                runAcorns = json.optDouble("runAcorns", 25.0).coerceAtLeast(0.0),
                starFlour = json.optInt("starFlour", 0).coerceAtLeast(0),
                festivalsHosted = json.optInt("festivalsHosted", 0).coerceAtLeast(0),
                bonusWarmth = json.optInt("bonusWarmth", 0).coerceAtLeast(0),
                recipeLevels = recipeLevels,
                helperLevels = helperLevels,
                ownedDecor = ownedDecor,
                claimedMilestones = claimedMilestones,
                regularVisits = regularVisits,
                totalServed = json.optLong("totalServed", 0L).coerceAtLeast(0L),
                totalCrafted = json.optLong("totalCrafted", 0L).coerceAtLeast(0L),
                totalHandmadeServes = json.optLong("totalHandmadeServes", 0L).coerceAtLeast(0L),
                streakCount = json.optInt("streakCount", 0).coerceIn(0, 4),
                dayTime = json.optDouble("dayTime", 0.22).toFloat().coerceIn(0f, 1f),
                weatherMode = weatherMode,
                soundEnabled = json.optBoolean("soundEnabled", true),
                hapticsEnabled = json.optBoolean("hapticsEnabled", true),
                lastSavedEpochMs = nowEpochMs
            )

            // Apply generous offline idle earnings when returning after >= 45 seconds (capped at 12 hours)
            val awaySec = ((nowEpochMs - lastSaved) / 1000L).coerceAtLeast(0L)
            if (awaySec >= 45L) {
                val cappedSec = min(awaySec, MAX_OFFLINE_SECONDS)
                val otisLv = BakeryEconomy.helperLevel(baseState, HelperId.OTIS_BEAR)
                val efficiency = (0.70 + otisLv * 0.04).coerceAtMost(1.0)
                val earned = BakeryEconomy.passiveAcornsPerSecond(baseState) * cappedSec * efficiency
                if (earned >= 1.0) {
                    val avgOrder = max(8.0, BakeryEconomy.unlockedRecipes(baseState)
                        .map { BakeryEconomy.recipeValue(baseState, it, includeActiveBoosts = false) }
                        .average())
                    val estOrders = max(1, (earned / avgOrder).toInt())
                    baseState.copy(
                        acorns = baseState.acorns + earned,
                        lifetimeAcorns = baseState.lifetimeAcorns + earned,
                        runAcorns = baseState.runAcorns + earned,
                        totalServed = baseState.totalServed + estOrders,
                        totalCrafted = baseState.totalCrafted + estOrders,
                        offlineReport = OfflineEarningsReport(
                            awaySeconds = awaySec,
                            acornsEarned = earned,
                            ordersEstimated = estOrders
                        )
                    )
                } else baseState
            } else baseState
        }.getOrElse {
            GameState(lastSavedEpochMs = nowEpochMs)
        }
    }

    fun clear() {
        prefs.edit().remove(KEY_SAVE_JSON).apply()
    }

    companion object {
        private const val PREFS_NAME = "pawstry_save"
        private const val KEY_SAVE_JSON = "bakery_state_v1"
        private const val MAX_OFFLINE_SECONDS = 12L * 3600L
    }
}
