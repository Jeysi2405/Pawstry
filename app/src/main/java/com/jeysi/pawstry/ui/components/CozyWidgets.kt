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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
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
fun RecipeArtBadge(recipe: RecipeId, size: Dp = 46.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(CozyColors.WarmSand),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.78f)) {
            drawRecipeArt(recipe, Offset(this.size.width / 2f, this.size.height / 2f), this.size.minDimension * 0.44f)
        }
    }
}

@Composable
fun HelperArtBadge(helper: HelperId, size: Dp = 48.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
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
fun DecorArtBadge(decor: DecorId, size: Dp = 46.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(CozyColors.WarmSand),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.78f)) {
            drawDecorIcon(decor, Offset(this.size.width / 2f, this.size.height / 2f), this.size.minDimension * 0.44f)
        }
    }
}

@Composable
fun RegularArtBadge(regular: RegularId, size: Dp = 46.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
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

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Golden Acorns balance pill
        Surface(
            color = CozyColors.CreamCard.copy(alpha = 0.94f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, CozyColors.CardBorder),
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AcornMiniIcon(size = 20.dp)
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        text = BakeryEconomy.formatAcorns(state.acorns),
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                        color = CozyColors.EspressoInk,
                        maxLines = 1
                    )
                    Text(
                        text = "+${BakeryEconomy.formatAcorns(aps)}/s",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CozyColors.SageGreen,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        // CafÃ© Rank & Warmth pill
        Surface(
            modifier = Modifier.weight(1f),
            color = CozyColors.CreamCard.copy(alpha = 0.94f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, CozyColors.CardBorder),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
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
                    if (state.starFlour > 0) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "â˜…${state.starFlour}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CozyColors.StarPlum,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HeartMiniIcon(size = 11.dp)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (rank.nextWarmth != null) "$warmth / ${rank.nextWarmth} Warmth" else "$warmth Warmth (Max)",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CozyColors.CocoaMuted,
                        maxLines = 1
                    )
                }
            }
        }

        // Compact weather/lighting cycle chip
        Surface(
            color = CozyColors.CreamCard.copy(alpha = 0.94f),
            shape = CircleShape,
            border = BorderStroke(1.5.dp, CozyColors.CardBorder),
            shadowElevation = 3.dp,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .clickable(onClick = onCycleWeather)
        ) {
            Box(contentAlignment = Alignment.Center) {
                CozyVectorIcon(
                    kind = weatherIconKind(state.weatherMode),
                    tint = CozyColors.Terracotta,
                    size = 20.dp
                )
            }
        }
    }
}

@Composable
fun ActiveActionStrip(
    state: GameState,
    onTapStation: (StationType) -> Unit,
    onWelcomeVisitor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val maxStock = BakeryEconomy.maxTrayStock(state)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Optional Special Visitor glowing banner!
        if (state.specialVisitor.visitorWaiting) {
            Surface(
                color = Color(0xFFFFE594),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, CozyColors.HoneyAmber),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onWelcomeVisitor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        CozyVectorIcon(CozyIconKind.SPARKLE, CozyColors.Terracotta, size = 18.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${state.specialVisitor.visitorName} is visiting!",
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                            color = CozyColors.EspressoInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Welcome (2x)",
                        style = MaterialTheme.typography.labelMedium,
                        color = CozyColors.Terracotta,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Main compact cozy action bar: Knead Oven | Rush Streak | Brew Coffee
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuickStationButton(
                label = "Bake",
                stockText = "${state.ovenStation.readyStock}/$maxStock",
                accent = CozyColors.Terracotta,
                onClick = { onTapStation(StationType.OVEN) },
                modifier = Modifier.weight(1f)
            )

            // Cozy Rush / Handmade Streak centerpiece
            Surface(
                color = if (state.ovenRushRemainingSec > 0f || state.specialVisitor.isBoostActive) {
                    Color(0xFFFFE49B)
                } else {
                    CozyColors.CreamCard
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.2.dp,
                    if (state.ovenRushRemainingSec > 0f || state.specialVisitor.isBoostActive) CozyColors.HoneyAmber else CozyColors.CardBorder
                ),
                modifier = Modifier.weight(1.15f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val activeBoostSec = maxOf(state.ovenRushRemainingSec, state.specialVisitor.activeRemainingSec)
                    if (activeBoostSec > 0f) {
                        val mult = if (state.ovenRushRemainingSec > 0f && state.specialVisitor.isBoostActive) "4x" else "2x"
                        Text(
                            text = "COZY RUSH $mult",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CozyColors.Terracotta,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${activeBoostSec.toInt()}s warm glow",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CozyColors.EspressoInk
                        )
                    } else {
                        Text(
                            text = "Tap Guests for Rush",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = CozyColors.CocoaMuted,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(3.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (i in 0 until 5) {
                                HeartMiniIcon(
                                    size = 11.dp,
                                    color = if (i < state.streakCount) CozyHeartRed else CozyColors.CardBorder
                                )
                            }
                        }
                    }
                }
            }

            QuickStationButton(
                label = "Brew",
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
        modifier = modifier.height(42.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
            color = Color.White
        )
        Spacer(Modifier.width(5.dp))
        Surface(
            color = Color.White.copy(alpha = 0.24f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = stockText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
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
            Text(
                text = "Welcome Back to Pawstry!",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "While you were away for $durationLabel, your cozy cafÃ© kept baking warm treats for the woodland village.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    color = CozyColors.WarmSand,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AcornMiniIcon(size = 24.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "+${BakeryEconomy.formatAcorns(report.acornsEarned)} Acorns",
                            style = MaterialTheme.typography.titleLarge,
                            color = CozyColors.EspressoInk
                        )
                    }
                }
                Text(
                    text = "Estimated regulars served: ${report.ordersEstimated}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CozyColors.SageGreen
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onCollect,
                colors = ButtonDefaults.buttonColors(containerColor = CozyColors.Terracotta)
            ) {
                Text("Warmly Collect")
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
            Text("Host the Autumn Harvest Festival?", style = MaterialTheme.typography.titleMedium)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Celebrate a season of baking! You will earn +$potentialStarFlour Star Flour (total ${currentStarFlour + potentialStarFlour}, granting +${(currentStarFlour + potentialStarFlour) * 25}% permanent earnings).",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Your cafÃ© recipes, staff, and dÃ©cor start fresh for the new season, while your Star Flour, Guestbook, Milestones, and Lifetime stats stay forever.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = CozyColors.StarPlum)
            ) {
                Text("Host Festival (+$potentialStarFlour â˜…)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Not Yet", color = CozyColors.CocoaMuted)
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
                text = "Pawstry v${release.versionName} Available!",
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
                            text = "Downloading update… ${updateState.progressPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = CozyColors.SageGreen
                        )
                        LinearProgressIndicator(
                            progress = { updateState.progressPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = CozyColors.SageGreen,
                            trackColor = CozyColors.WarmSand
                        )
                    }

                    is UpdateState.ReadyToInstall -> {
                        Text(
                            text = if (needsPermission) {
                                "Update downloaded! Tap Install to allow Pawstry to install updates, then return here to finish."
                            } else {
                                "Update downloaded and ready to install!"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = CozyColors.SageGreen
                        )
                    }

                    else -> {
                        if (needsPermission) {
                            Text(
                                text = "First-time in-app update: Android will ask to allow installs from Pawstry.",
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
                        colors = ButtonDefaults.buttonColors(containerColor = CozyColors.SageGreen)
                    ) {
                        Text("Download & Install")
                    }
                }

                is UpdateState.Downloading -> {
                    Button(
                        onClick = {},
                        enabled = false,
                        colors = ButtonDefaults.buttonColors(containerColor = CozyColors.WarmSand)
                    ) {
                        Text("Downloading…")
                    }
                }

                is UpdateState.ReadyToInstall -> {
                    Button(
                        onClick = onInstall,
                        colors = ButtonDefaults.buttonColors(containerColor = CozyColors.Terracotta)
                    ) {
                        Text("Install Update Now")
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

