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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(RecipeId.entries, key = { it.name }) { recipe ->
            val level = BakeryEconomy.recipeLevel(state, recipe)
            val cost = BakeryEconomy.recipeNextCost(state, recipe)
            val canAfford = state.acorns >= cost
            val currentVal = BakeryEconomy.recipeValue(state, recipe)
            val bakeTime = BakeryEconomy.recipeBakeTimeSec(state, recipe)
            val nextMilestone = BakeryEconomy.nextRecipeMilestone(level)

            CozyItemCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RecipeArtBadge(recipe = recipe)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = recipe.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = CozyColors.EspressoInk
                            )
                            if (level > 0) {
                                Spacer(Modifier.width(6.dp))
                                SmallPillBadge("Lv.$level", CozyColors.WarmSand, CozyColors.EspressoInk)
                            }
                        }
                        Text(
                            text = if (level > 0) {
                                val msText = if (nextMilestone != null) " \u00B7 Bonus at Lv.$nextMilestone" else " \u00B7 Maxed"
                                "${BakeryEconomy.formatAcorns(currentVal)} Acorns \u00B7 ${String.format("%.1fs", bakeTime)}$msText"
                            } else {
                                "${recipe.station.displayName} \u00B7 ${recipe.subtitle}"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                            color = CozyColors.CocoaMuted,
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.width(8.dp))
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

            CozyItemCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HelperArtBadge(helper = helper)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${helper.displayName} \u00B7 ${helper.roleTitle}",
                                style = MaterialTheme.typography.titleSmall,
                                color = CozyColors.EspressoInk
                            )
                            if (level > 0) {
                                Spacer(Modifier.width(6.dp))
                                SmallPillBadge("Lv.$level", Color(0xFFDDEBD8), CozyColors.SageGreen)
                            }
                        }
                        Text(
                            text = helper.effectSummary,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                            color = CozyColors.CocoaMuted
                        )
                    }
                    Spacer(Modifier.width(8.dp))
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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(DecorId.entries, key = { it.name }) { decor ->
            val owned = decor in state.ownedDecor
            val canAfford = !owned && state.acorns >= decor.cost

            CozyItemCard(highlighted = owned) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DecorArtBadge(decor = decor)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = decor.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = CozyColors.EspressoInk
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            SmallPillBadge(decor.effectLabel, Color(0xFFF7E5C6), CozyColors.Terracotta)
                            SmallPillBadge("+${decor.warmthBonus} Warmth", Color(0xFFF7DFDC), CozyColors.BerryBlush)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = decor.description,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                            color = CozyColors.CocoaMuted,
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (owned) {
                        Surface(
                            color = Color(0xFFDDEBD8),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Placed \u2713",
                                style = MaterialTheme.typography.labelMedium,
                                color = CozyColors.SageGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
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
    var showGuestbook by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sub-toggle between Cozy Milestones & Woodland Regulars Guestbook
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val claimable = BakeryEconomy.claimableMilestoneCount(state)
            SegmentChip(
                text = if (claimable > 0) "Goals ($claimable ready)" else "Goals",
                selected = !showGuestbook,
                onClick = { showGuestbook = false },
                modifier = Modifier.weight(1f)
            )
            SegmentChip(
                text = "Guests (${state.regularVisits.size}/${RegularId.entries.size})",
                selected = showGuestbook,
                onClick = { showGuestbook = true },
                modifier = Modifier.weight(1f)
            )
        }

        if (!showGuestbook) {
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

                    CozyItemCard(highlighted = claimable) {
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
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (claimable || claimed) CozyColors.SageGreen else CozyColors.HoneyAmber,
                                    trackColor = CozyColors.WarmSand
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "${minOf(progress, ms.target)} / ${ms.target} \u00B7 +${BakeryEconomy.formatAcorns(ms.rewardAcorns)} Acorns \u00B7 +${ms.rewardWarmth} Warmth",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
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
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("Claim", fontSize = 12.sp)
                                    }
                                }
                                else -> {
                                    Text(
                                        text = "${(frac * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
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
                    CozyItemCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RegularArtBadge(regular = regular)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${regular.displayName} \u00B7 ${regular.species}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    SmallPillBadge(
                                        text = if (visits > 0) "${visits}x" else "Unmet",
                                        bg = if (visits > 0) Color(0xFFDDEBD8) else CozyColors.WarmSand,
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
        // 1. Autumn Harvest Festival (Cozy Prestige)
        item {
            CozyItemCard(highlighted = potentialFlour > 0) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Harvest Festival", style = MaterialTheme.typography.titleMedium)
                        SmallPillBadge("\u2605 ${state.starFlour} Star Flour", Color(0xFFEAE1F2), CozyColors.StarPlum)
                    }
                    Text(
                        text = if (potentialFlour > 0) {
                            "Ready to start! Earn +$potentialFlour Star Flour (+${potentialFlour * 25}% permanent income)."
                        } else {
                            "Earn 25K Acorns this season to unlock Star Flour (+25% permanent income each). Progress: ${BakeryEconomy.formatAcorns(state.runAcorns)} / 25K"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp)
                    )
                    Button(
                        onClick = { showFestivalDialog = true },
                        enabled = potentialFlour > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = CozyColors.StarPlum),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (potentialFlour > 0) "Start Festival (+$potentialFlour \u2605)" else "Unlocks at 25K Acorns"
                        )
                    }
                }
            }
        }

        // 2. Settings
        item {
            CozyItemCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Settings", style = MaterialTheme.typography.titleMedium)
                    PreferenceToggleRow("Sound Effects", state.soundEnabled, onToggleSound)
                    PreferenceToggleRow("Haptics", state.hapticsEnabled, onToggleHaptics)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Sky & Weather", style = MaterialTheme.typography.titleSmall)
                            Text("Current: ${state.weatherMode.label}", style = MaterialTheme.typography.bodyMedium)
                        }
                        OutlinedButton(
                            onClick = onCycleWeather,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CozyColors.Terracotta)
                        ) {
                            Text("Change", color = CozyColors.Terracotta)
                        }
                    }
                }
            }
        }

        // 3. In-App Updates (GitHub Releases)
        item {
            CozyItemCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Updates", style = MaterialTheme.typography.titleMedium)
                        SmallPillBadge("v${BuildConfig.VERSION_NAME}", CozyColors.WarmSand, CozyColors.EspressoInk)
                    }

                    when (updateState) {
                        UpdateState.Idle -> {
                            Text(
                                "Check GitHub for the latest version of Pawstry.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            OutlinedButton(
                                onClick = onCheckUpdates,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Check for Updates", color = CozyColors.EspressoInk)
                            }
                        }

                        UpdateState.Checking -> {
                            Text("Checking for updates...", style = MaterialTheme.typography.bodyMedium)
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp)),
                                color = CozyColors.Terracotta
                            )
                        }

                        is UpdateState.UpToDate -> {
                            Text(
                                "Up to date (v${updateState.currentVersion}).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CozyColors.SageGreen
                            )
                            OutlinedButton(
                                onClick = onCheckUpdates,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Check Again", color = CozyColors.EspressoInk)
                            }
                        }

                        is UpdateState.UpdateAvailable -> {
                            Text(
                                "Version v${updateState.release.versionName} is available.",
                                style = MaterialTheme.typography.titleSmall,
                                color = CozyColors.Terracotta
                            )
                            Text(
                                updateState.release.releaseNotes,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = { onDownloadUpdate(updateState.release) },
                                colors = ButtonDefaults.buttonColors(containerColor = CozyColors.SageGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Download & Install v${updateState.release.versionName}")
                            }
                        }

                        is UpdateState.Downloading -> {
                            Text(
                                "Downloading v${updateState.release.versionName}... ${updateState.progressPercent}%",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            LinearProgressIndicator(
                                progress = { updateState.progressPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp)),
                                color = CozyColors.SageGreen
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
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Install Update Now")
                            }
                        }

                        is UpdateState.Error -> {
                            Text(
                                updateState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CozyColors.BerryBlush
                            )
                            OutlinedButton(
                                onClick = onCheckUpdates,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Try Again", color = CozyColors.EspressoInk)
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenChangelog,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CozyColors.CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Changelog", color = CozyColors.EspressoInk)
                    }
                }
            }
        }

        // 4. Stats & Reset
        item {
            CozyItemCard {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Stats", style = MaterialTheme.typography.titleMedium)
                    Text("Total Acorns: ${BakeryEconomy.formatAcorns(state.lifetimeAcorns)}", style = MaterialTheme.typography.bodyMedium)
                    Text("Guests Served: ${state.totalServed} (${state.totalHandmadeServes} tapped)", style = MaterialTheme.typography.bodyMedium)
                    Text("Items Made: ${state.totalCrafted}", style = MaterialTheme.typography.bodyMedium)
                    Text("Festivals Hosted: ${state.festivalsHosted}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = { showResetDialog = true }) {
                        Text("Reset Save", color = CozyColors.BerryBlush)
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
private fun CozyItemCard(
    highlighted: Boolean = false,
    content: @Composable () -> Unit
) {
    Surface(
        color = CozyColors.CreamCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (highlighted) 1.6.dp else 1.dp,
            color = if (highlighted) CozyColors.HoneyAmber else CozyColors.CardBorder
        ),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            content()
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
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = Color.White,
            disabledContainerColor = CozyColors.WarmSand,
            disabledContentColor = CozyColors.CocoaMuted
        ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                fontWeight = FontWeight.Bold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                AcornMiniIcon(size = 12.dp)
                Spacer(Modifier.width(3.dp))
                Text(
                    text = BakeryEconomy.formatAcorns(cost),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SmallPillBadge(text: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun SegmentChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) CozyColors.Terracotta else CozyColors.WarmSand,
            contentColor = if (selected) Color.White else CozyColors.EspressoInk
        ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun PreferenceToggleRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall)
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CozyColors.SageGreen
            )
        )
    }
}
