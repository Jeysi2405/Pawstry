package com.jeysi.pawstry.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jeysi.pawstry.BakeryViewModel
import com.jeysi.pawstry.engine.BakeryEconomy
import com.jeysi.pawstry.ui.canvas.CafeSceneCanvas
import com.jeysi.pawstry.ui.components.ActiveActionStrip
import com.jeysi.pawstry.ui.components.CozyIconKind
import com.jeysi.pawstry.ui.components.CozyVectorIcon
import com.jeysi.pawstry.ui.components.InAppUpdateDialog
import com.jeysi.pawstry.ui.components.OfflineWelcomeDialog
import com.jeysi.pawstry.ui.components.TopCafeHud
import com.jeysi.pawstry.ui.theme.CozyColors
import com.jeysi.pawstry.updater.UpdateState

private enum class CafeTab(val label: String, val icon: CozyIconKind) {
    MENU("Menu", CozyIconKind.MENU_CROISSANT),
    STAFF("Staff", CozyIconKind.STAFF_PAW),
    DECOR("Decor", CozyIconKind.DECOR_LAMP),
    JOURNAL("Journal", CozyIconKind.JOURNAL_BOOK),
    CAFE("Settings", CozyIconKind.SETTINGS_GEAR)
}

@Composable
fun BakeryGameScreen(viewModel: BakeryViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val animTime by viewModel.animTimeSec.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable { mutableStateOf(CafeTab.MENU) }
    var dismissedUpdateTag by rememberSaveable { mutableStateOf<String?>(null) }
    var showChangelog by rememberSaveable { mutableStateOf(false) }

    val claimableMilestones = BakeryEconomy.claimableMilestoneCount(state)
    val hasUpdateBadge = updateState is UpdateState.UpdateAvailable || updateState is UpdateState.ReadyToInstall

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CozyColors.ParchmentBg)
    ) {
        // Upper live animated 2D storybook bakery viewport + floating HUD
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.54f)
        ) {
            CafeSceneCanvas(
                state = state,
                animTimeSec = animTime,
                onTapStation = viewModel::tapStation,
                onTapGuest = viewModel::tapGuest,
                onTapTip = viewModel::tapTip,
                modifier = Modifier.fillMaxSize()
            )

            TopCafeHud(
                state = state,
                onCycleWeather = viewModel::cycleWeatherMode,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        // Tactile quick-action bar: Bake | Serve / Rush | Brew
        ActiveActionStrip(
            state = state,
            onTapStation = viewModel::tapStation,
            onQuickServe = viewModel::quickServeOrCollect,
            onWelcomeVisitor = viewModel::welcomeSpecialVisitor
        )

        // Bottom Storybook Management Drawer
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.46f),
            color = CozyColors.ParchmentBg,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            border = BorderStroke(1.2.dp, CozyColors.CardBorder),
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                // Active tab content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (activeTab) {
                        CafeTab.MENU -> MenuRecipesTab(
                            state = state,
                            onUpgradeRecipe = viewModel::upgradeOrUnlockRecipe
                        )

                        CafeTab.STAFF -> StaffHelpersTab(
                            state = state,
                            onHireHelper = viewModel::hireOrUpgradeHelper
                        )

                        CafeTab.DECOR -> DecorUpgradesTab(
                            state = state,
                            onBuyDecor = viewModel::purchaseDecor
                        )

                        CafeTab.JOURNAL -> JournalAndGuestbookTab(
                            state = state,
                            onClaimMilestone = viewModel::claimMilestone
                        )

                        CafeTab.CAFE -> CafeSettingsAndUpdatesTab(
                            state = state,
                            updateState = updateState,
                            onToggleSound = viewModel::toggleSound,
                            onToggleHaptics = viewModel::toggleHaptics,
                            onCycleWeather = viewModel::cycleWeatherMode,
                            onHostFestival = viewModel::hostHarvestFestival,
                            onCheckUpdates = { viewModel.checkForUpdates(silent = false) },
                            onDownloadUpdate = viewModel::downloadUpdate,
                            onInstallUpdate = viewModel::installDownloadedUpdate,
                            onOpenChangelog = { showChangelog = true },
                            onResetCafe = viewModel::resetCafeProgress
                        )
                    }
                }

                // Bottom 5-tab Storybook Navigation Bar
                Surface(
                    color = CozyColors.CreamCard,
                    border = BorderStroke(1.dp, CozyColors.CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (tab in CafeTab.entries) {
                            val selected = tab == activeTab
                            val showDot = (tab == CafeTab.JOURNAL && claimableMilestones > 0) ||
                                (tab == CafeTab.CAFE && hasUpdateBadge)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) CozyColors.WarmSand else Color.Transparent)
                                    .clickable { activeTab = tab }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box {
                                        CozyVectorIcon(
                                            kind = tab.icon,
                                            tint = if (selected) CozyColors.Terracotta else CozyColors.CocoaMuted,
                                            size = 20.dp
                                        )
                                        if (showDot) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = 3.dp, y = (-2).dp)
                                                    .clip(CircleShape)
                                                    .background(CozyColors.BerryBlush)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = if (selected) CozyColors.EspressoInk else CozyColors.CocoaMuted,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Welcome Back Offline Earnings receipt dialog
    state.offlineReport?.let { report ->
        OfflineWelcomeDialog(
            report = report,
            onCollect = viewModel::dismissOfflineReport
        )
    }

    // Automatic In-App Update prompt when a newer GitHub Release is available
    val activeReleaseTag = when (val u = updateState) {
        is UpdateState.UpdateAvailable -> u.release.tagName
        is UpdateState.Downloading -> u.release.tagName
        is UpdateState.ReadyToInstall -> u.release.tagName
        else -> null
    }
    if (state.offlineReport == null && activeReleaseTag != null && activeReleaseTag != dismissedUpdateTag) {
        InAppUpdateDialog(
            updateState = updateState,
            onDownload = viewModel::downloadUpdate,
            onInstall = viewModel::installDownloadedUpdate,
            onDismiss = { dismissedUpdateTag = activeReleaseTag }
        )
    }

    if (showChangelog) {
        ChangelogScreen(onClose = { showChangelog = false })
    }
    }
}
