package com.jeysi.pawstry.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeysi.pawstry.ui.theme.CozyColors

val APP_CHANGELOG: List<Pair<String, List<String>>> = listOf(
    "v1.4.0" to listOf(
        "+ Added a one-tap Serve Guest / Collect Tip button in the center bar for effortless one-hand play.",
        "~ Redesigned the 2D bakery scene with oak floorboards, a center rug, chairs, detailed espresso and oven art, and cleaner spacing.",
        "~ Moved station badges onto the counter and lowered windows so the top bar and badges never overlap.",
        "~ Simplified the Menu and Decor lists to show active items and upcoming unlocks first with aligned buttons and recipe bonus bars.",
        "~ Unified typography with steady tabular numbers, quieter popups, and grouped Settings cards."
    ),
    "v1.1.3" to listOf(
        "+ Added an in-app Changelog screen in Settings to view version history."
    ),
    "v1.0.5" to listOf(
        "~ Fixed garbled symbols and broken accented characters across tabs, menus, dialogs, and popups.",
        "~ Shortened and cleaned up menu items, staff perks, decor labels, goals, and guest quotes.",
        "~ Made shop terms consistent everywhere (Menu, Staff, Decor, Journal, Settings, Acorns, Warmth, and Rush)."
    ),
    "v1.0.0" to listOf(
        "+ Launched Pawstry with a live 2D bakery scene, day-to-night skies, and rain.",
        "+ Added 10 menu items across the Oven and Coffee Bar, 5 animated staff members, and 8 decor upgrades.",
        "+ Added Rush streaks, surprise visitors, offline earnings, Goals, Guests book, and Harvest Festival prestige.",
        "+ Added sound effects, haptics, and automatic GitHub in-app updates."
    )
)

@Composable
fun ChangelogScreen(onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val scrollState = rememberScrollState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = CozyColors.ParchmentBg,
        contentColor = CozyColors.EspressoInk
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CHANGELOG",
                        style = MaterialTheme.typography.labelSmall,
                        color = CozyColors.CocoaMuted,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Version History",
                        style = MaterialTheme.typography.titleLarge,
                        color = CozyColors.EspressoInk
                    )
                }
                OutlinedButton(
                    onClick = onClose,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CozyColors.CardBorder)
                ) {
                    Text("Close", color = CozyColors.EspressoInk)
                }
            }

            HorizontalDivider(thickness = 1.dp, color = CozyColors.CardBorder)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                APP_CHANGELOG.forEachIndexed { index, (version, entries) ->
                    Surface(
                        color = CozyColors.CreamCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CozyColors.CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = version,
                                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                    color = CozyColors.EspressoInk
                                )
                                if (index == 0) {
                                    Text(
                                        text = "Latest",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CozyColors.SageGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color(0xFFDDEBD8))
                                            .padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            entries.forEach { entry ->
                                ChangelogEntryRow(entry)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun ChangelogEntryRow(entry: String) {
    val trimmed = entry.trim()
    val symbol = when {
        trimmed.startsWith("+") -> "+"
        trimmed.startsWith("~") -> "~"
        trimmed.startsWith("-") -> "-"
        else -> "+"
    }
    val text = if (trimmed.startsWith("+") || trimmed.startsWith("~") || trimmed.startsWith("-")) {
        trimmed.drop(1).trim()
    } else {
        trimmed
    }
    val symbolColor = when (symbol) {
        "+" -> CozyColors.SageGreen
        "-" -> CozyColors.BerryBlush
        else -> CozyColors.Terracotta
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.titleSmall,
            color = symbolColor,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.width(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = CozyColors.EspressoInk,
            modifier = Modifier.weight(1f)
        )
    }
}
