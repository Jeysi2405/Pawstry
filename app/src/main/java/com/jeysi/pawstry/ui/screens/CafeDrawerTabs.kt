package com.jeysi.pawstry.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeysi.pawstry.BuildConfig
import com.jeysi.pawstry.engine.BakeryEconomy
import com.jeysi.pawstry.model.DecorId
import com.jeysi.pawstry.model.GameState
import com.jeysi.pawstry.model.HelperId
import com.jeysi.pawstry.model.MilestoneId
import com.jeysi.pawstry.model.RecipeId
import com.jeysi.pawstry.model.RegularId
import com.jeysi.pawstry.ui.components.AcornMiniIcon
import com.jeysi.pawstry.ui.components.DecorArtBadge
import com.jeysi.pawstry.ui.components.FestivalConfirmDialog
import com.jeysi.pawstry.ui.components.HelperArtBadge
import com.jeysi.pawstry.ui.components.RecipeArtBadge
import com.jeysi.pawstry.ui.components.RegularArtBadge
import com.jeysi.pawstry.ui.theme.CozyColors
import com.jeysi.pawstry.updater.ReleaseInfo
import com.jeysi.pawstry.updater.UpdateState

@Composable
fun MenuRecipesTab(
    state: GameState,
    onUpgradeRecipe: (RecipeId) -> Unit
) {
    // Keep the menu uncluttered: show all unlocked items plus the next 2 upcoming unlocks
    val unlocked = RecipeId.entries.filter { BakeryEconomy.recipeLevel(state, it) > 0 }
    val nextLocked = RecipeId.entries.filter { BakeryEconomy.recipeLevel(state, it) == 0 }.take(2)
    val visibleRecipes = unlocked + nextLocked

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(visibleRecipes, key = { it.name }) { recipe ->
            val level = BakeryEconomy.recipeLevel(state, recipe)
            val cost = BakeryEconomy.recipeNextCost(state, recipe)
            val canAfford = state.acorns >= cost
            val currentVal = BakeryEconomy.recipeValue(state, recipe)
            val bakeTime = BakeryEconomy.recipeBakeTimeSec(state, recipe)
            val nextMilestone = BakeryEconomy.nextRecipeMilestone(level)

            ShopCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RecipeArtBadge(recipe = recipe)
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = recipe.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = CozyColors.EspressoInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (level > 0) {
                                Spacer(Modifier.width(6.dp))
                                TagPill("Lv.$level", CozyColors.WarmSand, CozyColors.EspressoInk)
                            }
                        }
                        Text(
                            text = if (level > 0) {
                                "${BakeryEconomy.formatAcorns(currentVal)} Acorns \u00B7 ${String.format("%.1fs", bakeTime)}"
                            } else {
                                "${recipe.station.displayName} \u00B7 ${recipe.subtitle}"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 11.5.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = CozyColors.CocoaMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (level > 0 && nextMilestone != null) {
                            val prevMilestone = when (nextMilestone) {
                                5 -> 0
                                10 -> 5
                                25 -> 10
                                else -> 25
                            }
                            val prog = ((level - prevMilestone).toFloat() / (nextMilestone - prevMilestone).toFloat()).coerceIn(0f, 1f)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { prog },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = CozyColors.HoneyAmber,
                                    trackColor = CozyColors.WarmSand
                                )
                                Text(
                                    text = "Bonus Lv.$nextMilestone",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = CozyColors.CocoaMuted
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    PurchaseAcornButton(
                        label = if (level == 0) "Unlock" else "Upgrade",
                        cost = cost,
                        enabled = canAfford,
                        accent = if (level == 0) CozyColors.SageGreen else CozyColors.Terracotta,
                        onClick = { onUpgradeRecipe(recipe) }
                    )
                }
            }
        }
    }
}

@Composable
fun StaffHelpersTab(
    state: GameState,
    onHireHelper: (HelperId) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(HelperId.entries, key = { it.name }) { helper ->
            val level = BakeryEconomy.helperLevel(state, helper)
            val cost = BakeryEconomy.helperNextCost(state, helper)
            val canAfford = state.acorns >= cost

            ShopCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HelperArtBadge(helper = helper)
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${helper.displayName} \u00B7 ${helper.roleTitle}",
                                style = MaterialTheme.typography.titleSmall,
                                color = CozyColors.EspressoInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (level > 0) {
                                Spacer(Modifier.width(6.dp))
                                TagPill("Lv.$level", CozyColors.SageSoft, CozyColors.SageGreen)
                            }
                        }
                        Text(
                            text = helper.effectSummary,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                            color = CozyColors.CocoaMuted,
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    PurchaseAcornButton(
                        label = if (level == 0) "Hire" else "Train",
                        cost = cost,
                        enabled = canAfford,
                        accent = if (level == 0) CozyColors.SageGreen else CozyColors.Terracotta,
                        onClick = { onHireHelper(helper) }
                    )
                }
            }
        }
    }
}

@Composable
fun DecorUpgradesTab(
    state: GameState,
    onBuyDecor: (DecorId) -> Unit
) {
    // Show available upgrades first so you never scroll past already-placed decor
    val sortedDecor = DecorId.entries.sortedBy { it in state.ownedDecor }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(sortedDecor, key = { it.name }) { decor ->
            val owned = decor in state.ownedDecor
            val canAfford = !owned && state.acorns >= decor.cost

            ShopCard(highlighted = owned) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DecorArtBadge(decor = decor)
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = decor.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = CozyColors.EspressoInk
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            TagPill(decor.effectLabel, CozyColors.HoneySoft, CozyColors.Terracotta)
                            TagPill("+${decor.warmthBonus} Warmth", CozyColors.BerrySoft, CozyColors.BerryBlush)
                        }
                        Text(
                            text = decor.description,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                            color = CozyColors.CocoaMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    if (owned) {
                        Surface(
                            color = CozyColors.SageSoft,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.width(88.dp)
                        ) {
                            Text(
                                text = "Placed \u2713",
                                style = MaterialTheme.typography.labelMedium,
                                color = CozyColors.SageGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 10.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    } else {
                        PurchaseAcornButton(
                            label = "Place",
                            cost = decor.cost,
                            enabled = canAfford,
                            accent = CozyColors.Terracotta,
                            onClick = { onBuyDecor(decor) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun JournalAndGuestbookTab(
    state: GameState,
    onClaimMilestone: (MilestoneId) -> Unit
) {
    var showGuests by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Segmented toggle
        Surface(
            color = CozyColors.WarmSand,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val claimable = BakeryEconomy.claimableMilestoneCount(state)
                SegmentTab(
                    text = if (claimable > 0) "Goals ($claimable)" else "Goals",
                    selected = !showGuests,
                    onClick = { showGuests = false },
                    modifier = Modifier.weight(1f)
                )
                SegmentTab(
                    text = "Guests (${state.regularVisits.size}/${RegularId.entries.size})",
                    selected = showGuests,
                    onClick = { showGuests = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (!showGuests) {
            val ordered = MilestoneId.entries.sortedWith(
                compareBy<MilestoneId>(
                    { !BakeryEconomy.isMilestoneClaimable(state, it) },
                    { it in state.claimedMilestones }
                )
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ordered, key = { it.name }) { ms ->
                    val progress = BakeryEconomy.milestoneProgress(state, ms)
                    val claimed = ms in state.claimedMilestones
                    val claimable = BakeryEconomy.isMilestoneClaimable(state, ms)
                    val frac = (progress.toFloat() / ms.target.toFloat()).coerceIn(0f, 1f)

                    ShopCard(highlighted = claimable) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ms.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = ms.description,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp)
                                )
                                Spacer(Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { frac },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = if (claimable || claimed) CozyColors.SageGreen else CozyColors.HoneyAmber,
                                    trackColor = CozyColors.WarmSand
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "${minOf(progress, ms.target)}/${ms.target} \u00B7 +${BakeryEconomy.formatAcorns(ms.rewardAcorns)} Acorns \u00B7 +${ms.rewardWarmth} Warmth",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = CozyColors.CocoaMuted
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            when {
                                claimed -> {
                                    Text(
                                        text = "Done \u2713",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CozyColors.SageGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                claimable -> {
                                    Button(
                                        onClick = { onClaimMilestone(ms) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CozyColors.SageGreen),
                                        shape = RoundedCornerShape(10.dp),
                                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Text("Claim", fontSize = 12.sp)
                                    }
                                }
                                else -> {
                                    Text(
                                        text = "${(frac * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                        color = CozyColors.CocoaMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(RegularId.entries, key = { it.name }) { regular ->
                    val visits = state.regularVisits[regular] ?: 0
                    ShopCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RegularArtBadge(regular = regular)
                            Spacer(Modifier.width(10.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${regular.displayName} \u00B7 ${regular.species}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    TagPill(
                                        text = if (visits > 0) "${visits}x" else "Unmet",
                                        bg = if (visits > 0) CozyColors.SageSoft else CozyColors.WarmSand,
                                        fg = if (visits > 0) CozyColors.SageGreen else CozyColors.CocoaMuted
                                    )
                                }
                                Text(
                                    text = "Favorite: ${regular.favoriteRecipe.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CozyColors.Terracotta
                                )
                                if (visits > 0) {
                                    Text(
                                        text = "\"${regular.quote}\"",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 11.5.sp,
                                            fontStyle = FontStyle.Italic
                                        ),
                                        color = CozyColors.CocoaMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CafeSettingsAndUpdatesTab(
    state: GameState,
    updateState: UpdateState,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onCycleWeather: () -> Unit,
    onHostFestival: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit,
    onInstallUpdate: () -> Unit,
    onOpenChangelog: () -> Unit,
    onResetCafe: () -> Unit
) {
    var showFestivalDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    val potentialFlour = BakeryEconomy.potentialStarFlourFromRun(state)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Harvest Festival (Prestige)
        item {
            ShopCard(highlighted = potentialFlour > 0) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Harvest Festival", style = MaterialTheme.typography.titleMedium)
                        TagPill("\u2605 ${state.starFlour} Star Flour", CozyColors.StarSoft, CozyColors.StarPlum)
                    }
                    Text(
                        text = if (potentialFlour > 0) {
                            "Ready to start! Earn +$potentialFlour Star Flour (+${potentialFlour * 25}% permanent income)."
                        } else {
                            "Reach 25K Acorns this season for Star Flour (+25% income each). Current: ${BakeryEconomy.formatAcorns(state.runAcorns)} / 25K"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
                    )
                    Button(
                        onClick = { showFestivalDialog = true },
                        enabled = potentialFlour > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CozyColors.StarPlum,
                            disabledContainerColor = CozyColors.WarmSand,
                            disabledContentColor = CozyColors.CocoaMuted
                        ),
                        shape = RoundedCornerShape(10.dp),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (potentialFlour > 0) "Start Festival (+$potentialFlour \u2605)" else "Unlocks at 25K Acorns"
                        )
                    }
                }
            }
        }

        // 2. Preferences
        item {
            ShopCard {
                Column {
                    Text(
                        text = "Preferences",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    PreferenceToggleRow("Sound Effects", state.soundEnabled, onToggleSound)
                    HorizontalDivider(color = CozyColors.Hairline, thickness = 1.dp)
                    PreferenceToggleRow("Haptics", state.hapticsEnabled, onToggleHaptics)
                    HorizontalDivider(color = CozyColors.Hairline, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Sky & Weather", style = MaterialTheme.typography.titleSmall)
                            Text("Current: ${state.weatherMode.label}", style = MaterialTheme.typography.bodyMedium)
                        }
                        OutlinedButton(
                            onClick = onCycleWeather,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CozyColors.Terracotta),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Change", color = CozyColors.Terracotta, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 3. Updates & Changelog
        item {
            ShopCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Updates", style = MaterialTheme.typography.titleMedium)
                        TagPill("v${BuildConfig.VERSION_NAME}", CozyColors.WarmSand, CozyColors.EspressoInk)
                    }

                    when (updateState) {
                        UpdateState.Idle -> {
                            Text(
                                "Check GitHub for the latest version of Pawstry.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        UpdateState.Checking -> {
                            Text("Checking for updates...", style = MaterialTheme.typography.bodyMedium)
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = CozyColors.Terracotta,
                                trackColor = CozyColors.WarmSand
                            )
                        }

                        is UpdateState.UpToDate -> {
                            Text(
                                "Up to date (v${updateState.currentVersion}).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CozyColors.SageGreen
                            )
                        }

                        is UpdateState.UpdateAvailable -> {
                            Text(
                                "Version v${updateState.release.versionName} is available.",
                                style = MaterialTheme.typography.titleSmall,
                                color = CozyColors.Terracotta
                            )
                            Text(updateState.release.releaseNotes, style = MaterialTheme.typography.bodyMedium)
                            Button(
                                onClick = { onDownloadUpdate(updateState.release) },
                                colors = ButtonDefaults.buttonColors(containerColor = CozyColors.SageGreen),
                                shape = RoundedCornerShape(10.dp),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Download & Install v${updateState.release.versionName}")
                            }
                        }

                        is UpdateState.Downloading -> {
                            Text(
                                "Downloading v${updateState.release.versionName}... ${updateState.progressPercent}%",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
                            )
                            LinearProgressIndicator(
                                progress = { updateState.progressPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = CozyColors.SageGreen,
                                trackColor = CozyColors.WarmSand
                            )
                        }

                        is UpdateState.ReadyToInstall -> {
                            Text(
                                "v${updateState.release.versionName} is downloaded and ready.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CozyColors.SageGreen
                            )
                            Button(
                                onClick = onInstallUpdate,
                                colors = ButtonDefaults.buttonColors(containerColor = CozyColors.Terracotta),
                                shape = RoundedCornerShape(10.dp),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Install Now")
                            }
                        }

                        is UpdateState.Error -> {
                            Text(
                                updateState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CozyColors.BerryBlush
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (updateState !is UpdateState.Checking && updateState !is UpdateState.Downloading) {
                            OutlinedButton(
                                onClick = onCheckUpdates,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CozyColors.CardBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Check Updates", color = CozyColors.EspressoInk, fontSize = 12.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenChangelog,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CozyColors.CardBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Changelog", color = CozyColors.EspressoInk, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 4. Stats 2x2 Grid & Reset
        item {
            ShopCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Stats", style = MaterialTheme.typography.titleMedium)
                        TextButton(
                            onClick = { showResetDialog = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Reset Save", color = CozyColors.BerryBlush, fontSize = 12.sp)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatTile("Total Acorns", BakeryEconomy.formatAcorns(state.lifetimeAcorns), Modifier.weight(1f))
                        StatTile("Guests Served", "${state.totalServed}", Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatTile("Items Made", "${state.totalCrafted}", Modifier.weight(1f))
                        StatTile("Festivals", "${state.festivalsHosted}", Modifier.weight(1f))
                    }
                }
            }
        }
    }

    if (showFestivalDialog) {
        FestivalConfirmDialog(
            potentialStarFlour = potentialFlour,
            currentStarFlour = state.starFlour,
            onConfirm = {
                showFestivalDialog = false
                onHostFestival()
            },
            onDismiss = { showFestivalDialog = false }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = CozyColors.CreamCard,
            title = { Text("Reset Pawstry?", style = MaterialTheme.typography.titleMedium) },
            text = { Text("This clears all Acorns, menu items, staff, decor, and Star Flour.", style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetCafe()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CozyColors.BerryBlush)
                ) {
                    Text("Reset Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = CozyColors.CocoaMuted)
                }
            }
        )
    }
}

@Composable
private fun ShopCard(
    highlighted: Boolean = false,
    content: @Composable () -> Unit
) {
    Surface(
        color = CozyColors.CreamCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (highlighted) 1.4.dp else 1.dp,
            color = if (highlighted) CozyColors.HoneyAmber else CozyColors.CardBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            content()
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = CozyColors.ParchmentBg,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = CozyColors.EspressoInk
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CozyColors.CocoaMuted
            )
        }
    }
}

@Composable
private fun PurchaseAcornButton(
    label: String,
    cost: Double,
    enabled: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.width(88.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = Color.White,
            disabledContainerColor = CozyColors.WarmSand,
            disabledContentColor = CozyColors.CocoaMuted
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                AcornMiniIcon(size = 11.dp)
                Spacer(Modifier.width(3.dp))
                Text(
                    text = BakeryEconomy.formatAcorns(cost),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TagPill(text: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontFeatureSettings = "tnum"
            ),
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun SegmentTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(34.dp),
        shape = RoundedCornerShape(9.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) CozyColors.CreamCard else Color.Transparent,
            contentColor = if (selected) CozyColors.EspressoInk else CozyColors.CocoaMuted
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (selected) 1.dp else 0.dp,
            pressedElevation = 0.dp
        ),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun PreferenceToggleRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall)
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CozyColors.SageGreen,
                uncheckedBorderColor = CozyColors.CardBorder,
                uncheckedTrackColor = CozyColors.WarmSand
            )
        )
    }
}
