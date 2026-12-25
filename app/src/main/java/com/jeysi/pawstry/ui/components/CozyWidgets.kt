package com.jeysi.pawstry.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeysi.pawstry.engine.BakeryEconomy
import com.jeysi.pawstry.model.DecorId
import com.jeysi.pawstry.model.GameState
import com.jeysi.pawstry.model.GuestStage
import com.jeysi.pawstry.model.HelperId
import com.jeysi.pawstry.model.OfflineEarningsReport
import com.jeysi.pawstry.model.RecipeId
import com.jeysi.pawstry.model.RegularId
import com.jeysi.pawstry.model.StationType
import com.jeysi.pawstry.ui.canvas.CozyHeartRed
import com.jeysi.pawstry.ui.canvas.WoodlandArtPrimitives.drawAcornIcon
import com.jeysi.pawstry.ui.canvas.WoodlandArtPrimitives.drawDecorIcon
import com.jeysi.pawstry.ui.canvas.WoodlandArtPrimitives.drawHeartIcon
import com.jeysi.pawstry.ui.canvas.WoodlandArtPrimitives.drawHelperCritter
import com.jeysi.pawstry.ui.canvas.WoodlandArtPrimitives.drawRecipeArt
import com.jeysi.pawstry.ui.canvas.WoodlandArtPrimitives.drawRegularCritter
import com.jeysi.pawstry.ui.theme.CozyColors
import com.jeysi.pawstry.updater.GitHubUpdater
import com.jeysi.pawstry.updater.ReleaseInfo
import com.jeysi.pawstry.updater.UpdateState

@Composable
fun AcornMiniIcon(size: Dp = 18.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        drawAcornIcon(Offset(this.size.width / 2f, this.size.height / 2f), this.size.minDimension * 0.44f)
    }
}

@Composable
fun HeartMiniIcon(size: Dp = 14.dp, color: Color = CozyHeartRed, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        drawHeartIcon(Offset(this.size.width / 2f, this.size.height / 2f), this.size.minDimension * 0.44f, color)
    }
}

@Composable
fun RecipeArtBadge(recipe: RecipeId, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(CozyColors.WarmSand),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.78f)) {
            drawRecipeArt(recipe, Offset(this.size.width / 2f, this.size.height / 2f), this.size.minDimension * 0.44f)
        }
    }
}

@Composable
fun HelperArtBadge(helper: HelperId, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(CozyColors.WarmSand),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.84f)) {
            drawHelperCritter(
                helper = helper,
                center = Offset(this.size.width / 2f, this.size.height * 0.56f),
                scale = this.size.minDimension * 0.42f,
                animTime = 0f,
                portraitMode = true
            )
        }
    }
}

@Composable
fun DecorArtBadge(decor: DecorId, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(CozyColors.WarmSand),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.78f)) {
            drawDecorIcon(decor, Offset(this.size.width / 2f, this.size.height / 2f), this.size.minDimension * 0.44f)
        }
    }
}

@Composable
fun RegularArtBadge(regular: RegularId, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(CozyColors.WarmSand),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.84f)) {
            drawRegularCritter(
                regular = regular,
                center = Offset(this.size.width / 2f, this.size.height * 0.56f),
                scale = this.size.minDimension * 0.40f,
                animTime = 0f
            )
        }
    }
}

@Composable
fun TopCafeHud(
    state: GameState,
    onCycleWeather: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rank = BakeryEconomy.cafeRank(state)
    val warmth = BakeryEconomy.totalWarmth(state)
    val aps = BakeryEconomy.passiveAcornsPerSecond(state)
    val rankProgress = if (rank.nextWarmth != null && rank.nextWarmth > rank.minWarmth) {
        ((warmth - rank.minWarmth).toFloat() / (rank.nextWarmth - rank.minWarmth).toFloat()).coerceIn(0f, 1f)
    } else 1f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Acorns balance pill
        Surface(
            color = CozyColors.CreamCard.copy(alpha = 0.96f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CozyColors.CardBorder),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AcornMiniIcon(size = 19.dp)
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        text = BakeryEconomy.formatAcorns(state.acorns),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = CozyColors.EspressoInk,
                        maxLines = 1
                    )
                    Text(
                        text = "+${BakeryEconomy.formatAcorns(aps)}/s",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = CozyColors.SageGreen,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        // Shop Rank & Warmth progress pill
        Surface(
            modifier = Modifier.weight(1f),
            color = CozyColors.CreamCard.copy(alpha = 0.96f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CozyColors.CardBorder),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = rank.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                        color = CozyColors.EspressoInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.starFlour > 0) {
                            Text(
                                text = "\u2605${state.starFlour}  ",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = CozyColors.StarPlum,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        HeartMiniIcon(size = 10.dp)
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = if (rank.nextWarmth != null) "$warmth/${rank.nextWarmth}" else "$warmth",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = CozyColors.CocoaMuted,
                            maxLines = 1
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { rankProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = CozyColors.Terracotta,
                    trackColor = CozyColors.WarmSand
                )
            }
        }

        // Weather toggle button
        Surface(
            color = CozyColors.CreamCard.copy(alpha = 0.96f),
            shape = CircleShape,
            border = BorderStroke(1.dp, CozyColors.CardBorder),
            shadowElevation = 2.dp,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onCycleWeather)
        ) {
            Box(contentAlignment = Alignment.Center) {
                CozyVectorIcon(
                    kind = weatherIconKind(state.weatherMode),
                    tint = CozyColors.Terracotta,
                    size = 19.dp
                )
            }
        }
    }
}

@Composable
fun ActiveActionStrip(
    state: GameState,
    onTapStation: (StationType) -> Unit,
    onQuickServe: () -> Unit,
    onWelcomeVisitor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val maxStock = BakeryEconomy.maxTrayStock(state)
    val ovenFull = state.ovenStation.readyStock >= maxStock
    val espressoFull = state.espressoStation.readyStock >= maxStock
    val waitingCount = state.guests.count { it.stage == GuestStage.WAITING }
    val tipCount = state.droppedTips.size

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (state.specialVisitor.visitorWaiting) {
            Surface(
                color = CozyColors.HoneySoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, CozyColors.HoneyAmber),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onWelcomeVisitor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        CozyVectorIcon(CozyIconKind.SPARKLE, CozyColors.Terracotta, size = 16.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${state.specialVisitor.visitorName} dropped by!",
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp),
                            color = CozyColors.EspressoInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Greet (2x)",
                        style = MaterialTheme.typography.labelMedium,
                        color = CozyColors.Terracotta,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuickStationButton(
                label = if (ovenFull) "Sell" else "Bake",
                stockText = "${state.ovenStation.readyStock}/$maxStock",
                accent = CozyColors.Terracotta,
                onClick = { onTapStation(StationType.OVEN) },
                modifier = Modifier.weight(1f)
            )

            // One-tap Serve / Tip / Rush button
            val isBoostActive = state.ovenRushRemainingSec > 0f || state.specialVisitor.isBoostActive
            val canAct = waitingCount > 0 || tipCount > 0
            Surface(
                color = when {
                    waitingCount > 0 -> CozyColors.HoneyAmber
                    isBoostActive -> CozyColors.HoneySoft
                    tipCount > 0 -> CozyColors.HoneySoft
                    else -> CozyColors.CreamCard
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (waitingCount > 0 || isBoostActive || tipCount > 0) CozyColors.HoneyAmber else CozyColors.CardBorder
                ),
                modifier = Modifier
                    .weight(1.22f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = canAct, onClick = onQuickServe)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val activeBoostSec = maxOf(state.ovenRushRemainingSec, state.specialVisitor.activeRemainingSec)
                    when {
                        waitingCount > 0 -> {
                            Text(
                                text = if (waitingCount == 1) "Serve Guest" else "Serve ($waitingCount)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 12.5.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = CozyColors.EspressoInk,
                                maxLines = 1
                            )
                            if (activeBoostSec > 0f) {
                                val mult = if (state.ovenRushRemainingSec > 0f && state.specialVisitor.isBoostActive) "4x" else "2x"
                                Text(
                                    text = "RUSH $mult \u00B7 ${activeBoostSec.toInt()}s",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = CozyColors.EspressoInk.copy(alpha = 0.8f)
                                )
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    for (i in 0 until 5) {
                                        HeartMiniIcon(
                                            size = 9.dp,
                                            color = if (i < state.streakCount) CozyHeartRed else CozyColors.EspressoInk.copy(alpha = 0.25f)
                                        )
                                    }
                                }
                            }
                        }
                        tipCount > 0 -> {
                            Text(
                                text = if (tipCount == 1) "Collect Tip" else "Collect Tips ($tipCount)",
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp),
                                color = CozyColors.Terracotta,
                                maxLines = 1
                            )
                        }
                        activeBoostSec > 0f -> {
                            val mult = if (state.ovenRushRemainingSec > 0f && state.specialVisitor.isBoostActive) "4x" else "2x"
                            Text(
                                text = "RUSH $mult",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = CozyColors.Terracotta,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${activeBoostSec.toInt()}s left",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = CozyColors.EspressoInk
                            )
                        }
                        else -> {
                            Text(
                                text = "Rush ${state.streakCount}/5",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = CozyColors.CocoaMuted,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (i in 0 until 5) {
                                    HeartMiniIcon(
                                        size = 9.5.dp,
                                        color = if (i < state.streakCount) CozyHeartRed else CozyColors.CardBorder
                                    )
                                }
                            }
                        }
                    }
                }
            }

            QuickStationButton(
                label = if (espressoFull) "Sell" else "Brew",
                stockText = "${state.espressoStation.readyStock}/$maxStock",
                accent = CozyColors.SageGreen,
                onClick = { onTapStation(StationType.ESPRESSO_BAR) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickStationButton(
    label: String,
    stockText: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
            color = Color.White
        )
        Spacer(Modifier.width(6.dp))
        Surface(
            color = Color.White.copy(alpha = 0.22f),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = stockText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
fun OfflineWelcomeDialog(
    report: OfflineEarningsReport,
    onCollect: () -> Unit
) {
    val minutes = (report.awaySeconds / 60L).coerceAtLeast(1L)
    val durationLabel = if (minutes >= 60L) {
        val h = minutes / 60L
        val m = minutes % 60L
        if (m == 0L) "${h}h" else "${h}h ${m}m"
    } else {
        "${minutes}m"
    }

    AlertDialog(
        onDismissRequest = onCollect,
        containerColor = CozyColors.CreamCard,
        title = {
            Text(text = "Welcome Back!", style = MaterialTheme.typography.titleMedium)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "You were away for $durationLabel. Your shop kept baking while you were gone.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    color = CozyColors.WarmSand,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AcornMiniIcon(size = 22.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "+${BakeryEconomy.formatAcorns(report.acornsEarned)} Acorns",
                            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                            color = CozyColors.EspressoInk
                        )
                    }
                }
                Text(
                    text = "Guests served: ${report.ordersEstimated}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = CozyColors.SageGreen
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onCollect,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CozyColors.Terracotta)
            ) {
                Text("Collect")
            }
        }
    )
}

@Composable
fun FestivalConfirmDialog(
    potentialStarFlour: Int,
    currentStarFlour: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CozyColors.CreamCard,
        title = {
            Text("Start Harvest Festival?", style = MaterialTheme.typography.titleMedium)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Earn +$potentialStarFlour Star Flour (total ${currentStarFlour + potentialStarFlour}, +${(currentStarFlour + potentialStarFlour) * 25}% permanent income).",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Menu, staff, and decor reset for the new season. Star Flour, Guests, Goals, and Stats carry over.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CozyColors.StarPlum)
            ) {
                Text("Start (+$potentialStarFlour \u2605)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = CozyColors.CocoaMuted)
            }
        }
    )
}

@Composable
fun InAppUpdateDialog(
    updateState: UpdateState,
    onDownload: (ReleaseInfo) -> Unit,
    onInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val release = when (updateState) {
        is UpdateState.UpdateAvailable -> updateState.release
        is UpdateState.Downloading -> updateState.release
        is UpdateState.ReadyToInstall -> updateState.release
        else -> return
    }
    val needsPermission = !GitHubUpdater.canInstallPackages(context)

    AlertDialog(
        onDismissRequest = {
            if (updateState !is UpdateState.Downloading) onDismiss()
        },
        containerColor = CozyColors.CreamCard,
        title = {
            Text(
                text = "Pawstry v${release.versionName} Available",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = release.releaseNotes,
                    style = MaterialTheme.typography.bodyMedium
                )

                when (updateState) {
                    is UpdateState.Downloading -> {
                        Text(
                            text = "Downloading update... ${updateState.progressPercent}%",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = CozyColors.SageGreen
                        )
                        LinearProgressIndicator(
                            progress = { updateState.progressPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CozyColors.SageGreen,
                            trackColor = CozyColors.WarmSand
                        )
                    }

                    is UpdateState.ReadyToInstall -> {
                        Text(
                            text = if (needsPermission) {
                                "Update downloaded. Tap Install to allow Pawstry to install updates, then return here."
                            } else {
                                "Update downloaded and ready to install."
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = CozyColors.SageGreen
                        )
                    }

                    else -> {
                        if (needsPermission) {
                            Text(
                                text = "First-time update: Android will ask to allow installs from Pawstry.",
                                style = MaterialTheme.typography.labelSmall,
                                color = CozyColors.CocoaMuted
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            when (updateState) {
                is UpdateState.UpdateAvailable -> {
                    Button(
                        onClick = { onDownload(release) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CozyColors.SageGreen)
                    ) {
                        Text("Download & Install")
                    }
                }

                is UpdateState.Downloading -> {
                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CozyColors.WarmSand)
                    ) {
                        Text("Downloading...")
                    }
                }

                is UpdateState.ReadyToInstall -> {
                    Button(
                        onClick = onInstall,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CozyColors.Terracotta)
                    ) {
                        Text("Install Now")
                    }
                }

                else -> Unit
            }
        },
        dismissButton = {
            if (updateState !is UpdateState.Downloading) {
                TextButton(onClick = onDismiss) {
                    Text("Later", color = CozyColors.CocoaMuted)
                }
            }
        }
    )
}
