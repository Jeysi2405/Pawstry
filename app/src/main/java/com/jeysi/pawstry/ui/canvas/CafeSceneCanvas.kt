package com.jeysi.pawstry.ui.canvas

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import com.jeysi.pawstry.engine.BakeryEconomy
import com.jeysi.pawstry.engine.BakerySimulation
import com.jeysi.pawstry.model.CafeGuest
import com.jeysi.pawstry.model.DecorId
import com.jeysi.pawstry.model.DroppedTip
import com.jeysi.pawstry.model.GameState
import com.jeysi.pawstry.model.GuestStage
import com.jeysi.pawstry.model.HelperId
import com.jeysi.pawstry.model.RecipeId
import com.jeysi.pawstry.model.StationType
import com.jeysi.pawstry.model.WeatherMode
import com.jeysi.pawstry.ui.canvas.WoodlandArtPrimitives.drawAcornIcon
import com.jeysi.pawstry.ui.canvas.WoodlandArtPrimitives.drawHeartIcon
import com.jeysi.pawstry.ui.canvas.WoodlandArtPrimitives.drawHelperCritter
import com.jeysi.pawstry.ui.canvas.WoodlandArtPrimitives.drawRecipeArt
import com.jeysi.pawstry.ui.canvas.WoodlandArtPrimitives.drawRegularCritter
import com.jeysi.pawstry.ui.canvas.WoodlandArtPrimitives.drawStarSparkle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Full-bleed 60fps interactive 2D storybook bakery & cafÃ© canvas.
 * Supports direct tapping on the Stone Oven, Coffee Bar, waiting woodland regulars' order bubbles,
 * and sparkling dropped tips on tables.
 */
@Composable
fun CafeSceneCanvas(
    state: GameState,
    animTimeSec: Float,
    onTapStation: (StationType) -> Unit,
    onTapGuest: (Long) -> Unit,
    onTapTip: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val feedbackTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            setShadowLayer(5f, 0f, 2f, android.graphics.Color.argb(160, 42, 24, 14))
        }
    }
    val badgePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            color = android.graphics.Color.rgb(66, 40, 25)
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(state.guests, state.droppedTips, state.ovenStation.readyStock, state.espressoStation.readyStock) {
                detectTapGestures { offset ->
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val h = size.height.toFloat().coerceAtLeast(1f)
                    val nx = offset.x / w
                    val ny = offset.y / h

                    // 1. Check sparkling dropped tips first (generous tap radius)
                    val hitTip = state.droppedTips.minByOrNull { hypot((nx - it.x).toDouble(), (ny - it.y).toDouble()) }
                    if (hitTip != null && hypot((nx - hitTip.x).toDouble(), (ny - hitTip.y).toDouble()) < 0.095) {
                        onTapTip(hitTip.id)
                        return@detectTapGestures
                    }

                    // 2. Check waiting woodland regulars & their order thought bubbles
                    val waitingHit = state.guests
                        .filter { it.stage == GuestStage.WAITING }
                        .minByOrNull { guest ->
                            val dBody = hypot((nx - guest.x).toDouble(), (ny - guest.y).toDouble())
                            val dBubble = hypot((nx - guest.x).toDouble(), (ny - (guest.y - 0.11f)).toDouble())
                            minOf(dBody, dBubble)
                        }
                    if (waitingHit != null) {
                        val dBody = hypot((nx - waitingHit.x).toDouble(), (ny - waitingHit.y).toDouble())
                        val dBubble = hypot((nx - waitingHit.x).toDouble(), (ny - (waitingHit.y - 0.11f)).toDouble())
                        if (minOf(dBody, dBubble) < 0.13) {
                            onTapGuest(waitingHit.id)
                            return@detectTapGestures
                        }
                    }

                    // 3. Direct taps on the Stone Oven (left) or Coffee Bar (right)
                    if (ny in 0.34f..0.72f) {
                        if (nx < 0.50f) {
                            onTapStation(StationType.OVEN)
                        } else {
                            onTapStation(StationType.ESPRESSO_BAR)
                        }
                        return@detectTapGestures
                    }

                    // 4. Anywhere else on lower floor gently helps whichever station needs progress
                    val preferred = if (state.ovenStation.readyStock <= state.espressoStation.readyStock) {
                        StationType.OVEN
                    } else {
                        StationType.ESPRESSO_BAR
                    }
                    onTapStation(preferred)
                }
            }
    ) {
        val w = size.width
        val h = size.height

        // Resolve effective sky lighting phase & rain
        val effectiveDay = when (state.weatherMode) {
            WeatherMode.AUTO -> state.dayTime
            WeatherMode.SUNNY -> 0.24f
            WeatherMode.RAINY -> 0.42f
            WeatherMode.TWILIGHT -> 0.84f
        }
        val isRaining = state.weatherMode == WeatherMode.RAINY ||
            (state.weatherMode == WeatherMode.AUTO && state.isRainingAuto)
        val nightFactor = computeNightFactor(effectiveDay)

        // 1. Interior timber wall & wainscoting backdrop
        drawInteriorWalls(w, h, nightFactor)

        // 2. Twin arched woodland windows with live sky, clouds, hills, stars, rain & fireflies
        drawArchedWoodlandWindow(w * 0.14f, h * 0.14f, w * 0.30f, h * 0.27f, effectiveDay, nightFactor, isRaining, animTimeSec)
        drawArchedWoodlandWindow(w * 0.56f, h * 0.14f, w * 0.30f, h * 0.27f, effectiveDay, nightFactor, isRaining, animTimeSec + 1.9f)

        // Optional Sunroom potted plants & trailing window ivy
        if (DecorId.SUNROOM_PLANTS in state.ownedDecor) {
            drawSunroomPlants(w, h, animTimeSec)
        }

        // Cozy chalkboard menu & copper pan shelf between windows
        drawCenterWallShelfAndChalkboard(w, h, state, animTimeSec)

        // Optional Crackling Brick Hearth Fireplace tucked along the left-center wall
        if (DecorId.HEARTH_FIREPLACE in state.ownedDecor) {
            drawHearthFireplace(w * 0.42f, h * 0.35f, w * 0.16f, h * 0.18f, animTimeSec)
        }

        // Optional Vintage Vinyl Player tucked on the far right cabinet
        if (DecorId.VINYL_PLAYER in state.ownedDecor) {
            drawVinylCorner(w * 0.88f, h * 0.44f, w * 0.10f, animTimeSec)
        }

        // Doorway on far right wall
        drawCafeDoorway(w, h)

        // 3. Timber ceiling beams, pendant lamps & optional Warm Fairy Lights
        drawCeilingBeamsAndLights(w, h, nightFactor, DecorId.FAIRY_LIGHTS in state.ownedDecor, animTimeSec)

        // 4. Warm tiled bakery floor
        drawBakeryFloor(w, h, nightFactor)

        // 5. Woodland Staff behind the counter (Willow & Otis appear in backwork areas; Pip & Mochi at stations)
        if (BakeryEconomy.helperLevel(state, HelperId.WILLOW_OWL) > 0) {
            drawHelperCritter(HelperId.WILLOW_OWL, Offset(w * 0.47f, h * 0.49f), w * 0.044f, animTimeSec)
        }
        if (BakeryEconomy.helperLevel(state, HelperId.OTIS_BEAR) > 0) {
            drawHelperCritter(HelperId.OTIS_BEAR, Offset(w * 0.85f, h * 0.50f), w * 0.048f, animTimeSec)
        }
        if (BakeryEconomy.helperLevel(state, HelperId.PIP_FOX) > 0) {
            drawHelperCritter(HelperId.PIP_FOX, Offset(w * 0.31f, h * 0.51f), w * 0.048f, animTimeSec)
        }
        if (BakeryEconomy.helperLevel(state, HelperId.MOCHI_CAT) > 0) {
            drawHelperCritter(HelperId.MOCHI_CAT, Offset(w * 0.65f, h * 0.51f), w * 0.046f, animTimeSec)
        }

        // 6. Main Interactive Bakery Counter: Stone Oven (left), Glass Pastry Case (center), Coffee Bar (right)
        drawBakeryCounterAndStations(w, h, state, animTimeSec, badgePaint)

        // 7. Cozy Dining Tables (1 starter + up to 3 unlocked)
        val maxSeats = BakeryEconomy.maxSeats(state)
        for (seatIdx in 0 until maxSeats) {
            val (sx, sy) = BakerySimulation.seatPositions[seatIdx]
            val isPlushBooth = seatIdx == 3
            drawDiningTable(Offset(w * sx, h * (sy + 0.045f)), w * 0.095f, isPlushBooth)
        }

        // 8. Bramble the Hedgehog scurrying joyfully across the floor collecting tips!
        if (BakeryEconomy.helperLevel(state, HelperId.BRAMBLE_HEDGEHOG) > 0) {
            val patrolX = 0.50f + sin(animTimeSec * 0.65f) * 0.28f
            val patrolY = 0.72f + cos(animTimeSec * 1.3f) * 0.015f
            drawHelperCritter(HelperId.BRAMBLE_HEDGEHOG, Offset(w * patrolX, h * patrolY), w * 0.040f, animTimeSec * 1.4f)
        }

        // 9. Woodland Regular Guests sorted back-to-front by Y for clean depth
        val sortedGuests = state.guests.sortedBy { it.y }
        for (guest in sortedGuests) {
            drawGuestWithOrder(w, h, guest, animTimeSec)
        }

        // 10. Sparkling Dropped Golden Acorn Tips on tables
        for (tip in state.droppedTips) {
            drawDroppedTip(w, h, tip, animTimeSec)
        }

        // 11. Diagonal golden morning sunbeams or warm cozy candlelight vignette
        drawAtmosphericLighting(w, h, nightFactor, isRaining, state.ovenRushRemainingSec > 0f || state.specialVisitor.isBoostActive, animTimeSec)

        // 12. Rising floating feedback texts & hearts
        feedbackTextPaint.textSize = (w * 0.036f).coerceIn(28f, 44f)
        for (fb in state.floatingFeedbacks) {
            val alpha = (1f - (fb.age / 1.35f)).coerceIn(0f, 1f)
            val cx = w * fb.x
            val cy = h * fb.y
            if (fb.isHeart && fb.text == "â™¥") {
                drawHeartIcon(Offset(cx, cy), w * 0.024f, CozyHeartRed.copy(alpha = alpha))
            } else {
                feedbackTextPaint.color = android.graphics.Color.argb(
                    (alpha * 255).toInt(),
                    ((fb.colorHex shr 16) and 0xFF).toInt(),
                    ((fb.colorHex shr 8) and 0xFF).toInt(),
                    (fb.colorHex and 0xFF).toInt()
                )
                drawContext.canvas.nativeCanvas.drawText(fb.text, cx, cy, feedbackTextPaint)
            }
        }
    }
}

private fun computeNightFactor(dayTime: Float): Float {
    // 0.00..0.15 dawn, 0.15..0.55 day, 0.55..0.74 sunset, 0.74..0.95 twilight/night, 0.95..1.0 dawn
    return when {
        dayTime < 0.12f -> 0.55f * (1f - dayTime / 0.12f)
        dayTime < 0.56f -> 0f
        dayTime < 0.74f -> ((dayTime - 0.56f) / 0.18f) * 0.45f
        dayTime < 0.92f -> 0.45f + ((dayTime - 0.74f) / 0.18f).coerceAtMost(1f) * 0.40f
        else -> 0.85f * (1f - (dayTime - 0.92f) / 0.08f)
    }.coerceIn(0f, 0.88f)
}

private fun DrawScope.drawInteriorWalls(w: Float, h: Float, nightFactor: Float) {
    val upperDay = Color(0xFFF6E6CD)
    val upperNight = Color(0xFFCBB195)
    val wallTop = lerp(upperDay, upperNight, nightFactor * 0.65f)
    val wallBottom = lerp(Color(0xFFEBD2B0), Color(0xFFB59474), nightFactor * 0.65f)

    // Upper warm plaster wall
    drawRect(
        brush = Brush.verticalGradient(listOf(wallTop, wallBottom)),
        topLeft = Offset.Zero,
        size = Size(w, h * 0.65f)
    )

    // Honey-oak wainscoting lower half of wall
    val wainscotTop = h * 0.43f
    drawRect(
        color = lerp(Color(0xFFBA8453), Color(0xFF8C5D38), nightFactor * 0.5f),
        topLeft = Offset(0f, wainscotTop),
        size = Size(w, h * 0.22f)
    )
    // Vertical beadboard grooves
    val grooveColor = StorybookInk.copy(alpha = 0.18f)
    val panelCount = 16
    for (i in 1 until panelCount) {
        val x = w * (i.toFloat() / panelCount)
        drawLine(grooveColor, Offset(x, wainscotTop), Offset(x, h * 0.65f), 2f)
    }
    // Chair rail molding
    drawRect(Color(0xFF8F5B34), Offset(0f, wainscotTop - 4f), Size(w, 10f))
    drawLine(StorybookInk.copy(alpha = 0.45f), Offset(0f, wainscotTop + 6f), Offset(w, wainscotTop + 6f), 2f)
}

private fun DrawScope.drawArchedWoodlandWindow(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    dayTime: Float,
    nightFactor: Float,
    isRaining: Boolean,
    animTime: Float
) {
    val skyTop: Color
    val skyBottom: Color
    when {
        isRaining -> {
            skyTop = lerp(Color(0xFF6B8196), Color(0xFF313F54), nightFactor)
            skyBottom = lerp(Color(0xFFB8C7CE), Color(0xFF566378), nightFactor)
        }
        dayTime < 0.18f -> { // Morning blush
            skyTop = Color(0xFF7CB4D4)
            skyBottom = Color(0xFFFAD3A5)
        }
        dayTime < 0.55f -> { // Sunlit blue
            skyTop = Color(0xFF6EAED6)
            skyBottom = Color(0xFFDFF0E6)
        }
        dayTime < 0.74f -> { // Golden apricot sunset
            skyTop = Color(0xFF7E6A99)
            skyBottom = Color(0xFFF3A166)
        }
        else -> { // Starlit indigo twilight
            skyTop = Color(0xFF253252)
            skyBottom = Color(0xFF5E5378)
        }
    }

    val radius = width / 2f
    val archPath = Path().apply {
        moveTo(left, top + height)
        lineTo(left, top + radius * 0.85f)
        quadraticTo(left, top, left + radius, top)
        quadraticTo(left + width, top, left + width, top + radius * 0.85f)
        lineTo(left + width, top + height)
        close()
    }

    drawPath(archPath, Brush.verticalGradient(listOf(skyTop, skyBottom), top, top + height))

    // Twinkling twilight stars & crescent moon
    if (nightFactor > 0.35f) {
        val starAlpha = ((nightFactor - 0.35f) / 0.5f).coerceIn(0f, 1f)
        for (i in 0..5) {
            val sx = left + width * (0.18f + (i * 0.14f) % 0.68f)
            val sy = top + height * (0.16f + ((i * 37) % 30) / 100f)
            val twinkle = 0.55f + 0.45f * sin(animTime * 2.6f + i * 1.4f)
            drawCircle(Color(0xFFFFF4C2).copy(alpha = starAlpha * twinkle), 2.5f, Offset(sx, sy))
        }
        drawCircle(Color(0xFFFFF0B8).copy(alpha = starAlpha * 0.9f), width * 0.085f, Offset(left + width * 0.72f, top + height * 0.24f))
    } else if (!isRaining) {
        // Soft drifting clouds
        val drift = ((animTime * 7f) % (width * 0.8f))
        val cx = left + width * 0.20f + drift * 0.55f
        val cy = top + height * 0.28f
        drawOval(Color.White.copy(alpha = 0.65f), Offset(cx - width * 0.14f, cy), Size(width * 0.28f, height * 0.10f))
        drawOval(Color.White.copy(alpha = 0.55f), Offset(cx - width * 0.04f, cy - height * 0.04f), Size(width * 0.22f, height * 0.10f))
    }

    // Rolling woodland hills & stylized pine silhouettes inside the window
    val farHill = lerp(Color(0xFF7FA37A), Color(0xFF33474A), nightFactor)
    val nearHill = lerp(Color(0xFF5D855A), Color(0xFF24383B), nightFactor)
    val hill1 = Path().apply {
        moveTo(left, top + height)
        lineTo(left, top + height * 0.66f)
        quadraticTo(left + width * 0.38f, top + height * 0.50f, left + width, top + height * 0.72f)
        lineTo(left + width, top + height)
        close()
    }
    drawPath(hill1, farHill)

    val hill2 = Path().apply {
        moveTo(left, top + height)
        lineTo(left, top + height * 0.80f)
        quadraticTo(left + width * 0.64f, top + height * 0.64f, left + width, top + height * 0.82f)
        lineTo(left + width, top + height)
        close()
    }
    drawPath(hill2, nearHill)

    // Tiny cozy pine trees along the ridge
    val pineCol = lerp(Color(0xFF426646), Color(0xFF1A2B2E), nightFactor)
    for (p in listOf(0.24f to 0.70f, 0.76f to 0.74f, 0.86f to 0.78f)) {
        val px = left + width * p.first
        val py = top + height * p.second
        val tree = Path().apply {
            moveTo(px, py - height * 0.16f)
            lineTo(px + width * 0.07f, py)
            lineTo(px - width * 0.07f, py)
            close()
        }
        drawPath(tree, pineCol)
    }

    // Gentle diagonal rain streaks when rainy
    if (isRaining) {
        val rainColor = Color(0xFFDCEBF5).copy(alpha = 0.55f)
        for (i in 0..8) {
            val phase = ((animTime * 1.4f + i * 0.23f) % 1f)
            val rx = left + width * (0.14f + (i * 0.11f) % 0.76f) - phase * 10f
            val ry = top + height * 0.12f + phase * height * 0.78f
            drawLine(rainColor, Offset(rx, ry), Offset(rx - 5f, ry + 14f), 2f, StrokeCap.Round)
        }
    }

    // Warm fireflies drifting outside at twilight
    if (nightFactor > 0.30f) {
        for (i in 0..2) {
            val fx = left + width * (0.25f + i * 0.25f) + sin(animTime * 1.4f + i * 2f) * 8f
            val fy = top + height * 0.72f + cos(animTime * 1.7f + i) * 7f
            drawCircle(Color(0xFFFFE57F).copy(alpha = 0.75f), 3.5f, Offset(fx, fy))
        }
    }

    // Wooden window muntins & arched frame
    val frameCol = Color(0xFF7B4B2A)
    drawLine(frameCol, Offset(left + radius, top), Offset(left + radius, top + height), 5f)
    drawLine(frameCol, Offset(left, top + height * 0.56f), Offset(left + width, top + height * 0.56f), 5f)
    drawPath(archPath, frameCol, style = Stroke(8f, join = StrokeJoin.Round))
    drawPath(archPath, StorybookInk, style = Stroke(2.2f, join = StrokeJoin.Round))

    // Wooden window sill
    drawRoundRect(
        color = Color(0xFF9E653A),
        topLeft = Offset(left - 8f, top + height - 2f),
        size = Size(width + 16f, 12f),
        cornerRadius = CornerRadius(5f, 5f)
    )
    drawRoundRect(
        color = StorybookInk,
        topLeft = Offset(left - 8f, top + height - 2f),
        size = Size(width + 16f, 12f),
        cornerRadius = CornerRadius(5f, 5f),
        style = Stroke(2f)
    )
}

private fun DrawScope.drawSunroomPlants(w: Float, h: Float, animTime: Float) {
    val sway = sin(animTime * 1.8f) * 4f
    // Potted ferns on both window sills
    for (px in listOf(w * 0.17f, w * 0.83f)) {
        val py = h * 0.405f
        val pot = Path().apply {
            moveTo(px - 14f, py - 16f)
            lineTo(px - 10f, py)
            lineTo(px + 10f, py)
            lineTo(px + 14f, py - 16f)
            close()
        }
        drawPath(pot, Color(0xFFC96A42))
        drawPath(pot, StorybookInk, style = Stroke(2f))
        drawOval(Color(0xFF5C8A52), Offset(px - 22f + sway * 0.4f, py - 34f), Size(24f, 18f))
        drawOval(Color(0xFF78A966), Offset(px - 2f + sway * 0.5f, py - 38f), Size(24f, 20f))
        drawOval(Color(0xFF699659), Offset(px - 12f + sway * 0.3f, py - 44f), Size(22f, 22f))
    }
    // Trailing ivy vines draping down from top beam beside windows
    for (ix in listOf(w * 0.12f, w * 0.45f, w * 0.88f)) {
        val vinePath = Path().apply {
            moveTo(ix, h * 0.08f)
            quadraticTo(ix + sway, h * 0.16f, ix - sway * 0.5f, h * 0.24f)
        }
        drawPath(vinePath, Color(0xFF4F7A48), style = Stroke(3.5f, cap = StrokeCap.Round))
        for (leaf in 0..3) {
            val ly = h * (0.11f + leaf * 0.036f)
            val lx = ix + (if (leaf % 2 == 0) -7f else 7f) + sway * (leaf * 0.15f)
            drawOval(Color(0xFF6F9F60), Offset(lx - 6f, ly - 4f), Size(12f, 8f))
        }
    }
}

private fun DrawScope.drawCenterWallShelfAndChalkboard(w: Float, h: Float, state: GameState, animTime: Float) {
    // Cozy hanging wooden chalkboard between the two windows
    val boardW = w * 0.105f
    val boardH = h * 0.13f
    val bx = w * 0.50f - boardW / 2f
    val by = h * 0.17f
    drawRoundRect(Color(0xFF7A4A29), Offset(bx - 4f, by - 4f), Size(boardW + 8f, boardH + 8f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFF2D3833), Offset(bx, by), Size(boardW, boardH), CornerRadius(5f, 5f))
    // Chalk doodles of croissants & coffee lines
    for (line in 0..3) {
        val ly = by + boardH * (0.24f + line * 0.18f)
        drawLine(WarmCream.copy(alpha = 0.72f), Offset(bx + 8f, ly), Offset(bx + boardW - 8f - (line % 2) * 8f, ly), 2.5f, StrokeCap.Round)
    }

    // Small wooden shelf holding decorative copper teapot & flour jars
    val shelfY = h * 0.34f
    drawRoundRect(Color(0xFF8C5832), Offset(w * 0.44f, shelfY), Size(w * 0.12f, 8f), CornerRadius(3f, 3f))
    // Cute ceramic flour jar
    drawRoundRect(WarmCream, Offset(w * 0.46f, shelfY - 18f), Size(14f, 18f), CornerRadius(4f, 4f))
    drawRoundRect(Color(0xFFC96A42), Offset(w * 0.46f, shelfY - 21f), Size(14f, 5f), CornerRadius(2f, 2f))
    // Copper kettle
    drawCircle(Color(0xFFD67D49), 9f, Offset(w * 0.53f, shelfY - 9f))

    // Subtle animated glowing hearth crest if Oven Rush is active
    if (state.ovenRushRemainingSec > 0f) {
        val pulse = 0.55f + 0.45f * sin(animTime * 6f)
        drawStarSparkle(Offset(w * 0.50f, by - 12f), 10f + pulse * 4f, Color(0xFFFFDE6B))
    }
}

private fun DrawScope.drawHearthFireplace(left: Float, top: Float, width: Float, height: Float, animTime: Float) {
    // Warm terracotta brick fireplace hearth
    drawRoundRect(Color(0xFFA9553B), Offset(left, top), Size(width, height), CornerRadius(8f, 8f))
    drawRoundRect(StorybookInk, Offset(left, top), Size(width, height), CornerRadius(8f, 8f), Stroke(2.2f))
    // Mantlepiece
    drawRoundRect(Color(0xFF7B4B2A), Offset(left - 6f, top - 6f), Size(width + 12f, 11f), CornerRadius(4f, 4f))
    // Recessed arched firebox
    val boxLeft = left + width * 0.18f
    val boxW = width * 0.64f
    val boxH = height * 0.66f
    val boxTop = top + height - boxH
    drawArc(Color(0xFF2B1810), 180f, 180f, true, Offset(boxLeft, boxTop), Size(boxW, boxH * 1.4f))
    drawRect(Color(0xFF2B1810), Offset(boxLeft, boxTop + boxH * 0.55f), Size(boxW, boxH * 0.45f))

    // Dancing warm flames & glow
    val flicker = sin(animTime * 11f) * 3.5f
    val cx = left + width / 2f
    val fireBaseY = top + height - 6f
    drawCircle(Color(0xFFFF9638).copy(alpha = 0.30f), width * 0.45f, Offset(cx, fireBaseY - 10f))
    val outerFlame = Path().apply {
        moveTo(cx - boxW * 0.30f, fireBaseY)
        quadraticTo(cx - boxW * 0.25f, fireBaseY - 22f, cx + flicker * 0.4f, fireBaseY - 30f - abs(flicker))
        quadraticTo(cx + boxW * 0.25f, fireBaseY - 22f, cx + boxW * 0.30f, fireBaseY)
        close()
    }
    drawPath(outerFlame, Color(0xFFEB7B2D))
    val innerFlame = Path().apply {
        moveTo(cx - boxW * 0.16f, fireBaseY)
        quadraticTo(cx, fireBaseY - 22f + flicker * 0.5f, cx + boxW * 0.16f, fireBaseY)
        close()
    }
    drawPath(innerFlame, Color(0xFFFFDF73))
}

private fun DrawScope.drawVinylCorner(cx: Float, cy: Float, width: Float, animTime: Float) {
    val h = width * 0.72f
    drawRoundRect(Color(0xFF7B4B2A), Offset(cx - width / 2f, cy - h / 2f), Size(width, h), CornerRadius(6f, 6f))
    drawRoundRect(StorybookInk, Offset(cx - width / 2f, cy - h / 2f), Size(width, h), CornerRadius(6f, 6f), Stroke(2f))
    // Spinning dark vinyl record
    val discR = width * 0.32f
    val discC = Offset(cx - width * 0.08f, cy)
    drawCircle(Color(0xFF241D1B), discR, discC)
    drawCircle(Color(0xFFD96A42), discR * 0.36f, discC)
    // Spinning specular glint
    val angle = animTime * 3.2f
    drawLine(
        Color.White.copy(alpha = 0.45f),
        Offset(discC.x + cos(angle) * discR * 0.45f, discC.y + sin(angle) * discR * 0.45f),
        Offset(discC.x + cos(angle) * discR * 0.85f, discC.y + sin(angle) * discR * 0.85f),
        2f, StrokeCap.Round
    )
    // Gently rising musical shimmer dot
    val notePhase = (animTime * 0.55f) % 1f
    val ny = cy - h * 0.6f - notePhase * 28f
    val nx = cx + sin(notePhase * PI.toFloat() * 2f) * 8f
    drawCircle(Color(0xFFFFE599).copy(alpha = 1f - notePhase), 4.5f, Offset(nx, ny))
}

private fun DrawScope.drawCafeDoorway(w: Float, h: Float) {
    val doorW = w * 0.105f
    val doorH = h * 0.25f
    val left = w * 0.895f
    val top = h * 0.41f
    drawRoundRect(Color(0xFF7A4A28), Offset(left, top), Size(doorW, doorH), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFFD6E6EB).copy(alpha = 0.55f), Offset(left + 7f, top + 10f), Size(doorW - 14f, doorH * 0.46f), CornerRadius(4f, 4f))
    drawRoundRect(StorybookInk, Offset(left, top), Size(doorW, doorH), CornerRadius(8f, 8f), Stroke(2.2f))
    // Brass door knob & welcome bell
    drawCircle(HoneyGold, 4.5f, Offset(left + 9f, top + doorH * 0.64f))
    drawCircle(HoneyGold, 5f, Offset(left + doorW * 0.5f, top - 6f))
}

private fun DrawScope.drawCeilingBeamsAndLights(
    w: Float,
    h: Float,
    nightFactor: Float,
    hasFairyLights: Boolean,
    animTime: Float
) {
    // Warm timber ceiling beam
    drawRect(Color(0xFF6B3E21), Offset.Zero, Size(w, h * 0.085f))
    drawLine(StorybookInk, Offset(0f, h * 0.085f), Offset(w, h * 0.085f), 2.5f)

    // Two cozy warm pendant lamps
    val glowAlpha = 0.16f + nightFactor * 0.30f
    for (lx in listOf(w * 0.29f, w * 0.71f)) {
        drawLine(StorybookInk, Offset(lx, h * 0.085f), Offset(lx, h * 0.145f), 2.5f)
        // Soft radial pool of amber light
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFDF8E).copy(alpha = glowAlpha), Color.Transparent),
                center = Offset(lx, h * 0.17f),
                radius = w * 0.18f
            ),
            radius = w * 0.18f,
            center = Offset(lx, h * 0.17f)
        )
        // Terracotta dome lamp shade
        drawArc(Color(0xFFC96A42), 180f, 180f, true, Offset(lx - 18f, h * 0.14f), Size(36f, 24f))
        drawArc(StorybookInk, 180f, 180f, true, Offset(lx - 18f, h * 0.14f), Size(36f, 24f), style = Stroke(2f))
        drawCircle(Color(0xFFFFF0B8), 5f, Offset(lx, h * 0.165f))
    }

    // Unlockable draped fairy string lights!
    if (hasFairyLights) {
        val swag1 = Path().apply {
            moveTo(0f, h * 0.09f)
            quadraticTo(w * 0.25f, h * 0.165f, w * 0.50f, h * 0.095f)
            quadraticTo(w * 0.75f, h * 0.165f, w, h * 0.09f)
        }
        drawPath(swag1, StorybookInk.copy(alpha = 0.65f), style = Stroke(2f))
        val bulbCount = 11
        for (i in 1 until bulbCount) {
            val t = i.toFloat() / bulbCount
            val bx = w * t
            val localT = if (t <= 0.5f) t * 2f else (t - 0.5f) * 2f
            val sag = 4f * localT * (1f - localT)
            val by = h * 0.092f + sag * h * 0.038f
            val shimmer = 0.72f + 0.28f * sin(animTime * 2.8f + i * 0.9f)
            drawCircle(Color(0xFFFFD86B).copy(alpha = (0.30f + nightFactor * 0.35f) * shimmer), 14f, Offset(bx, by))
            drawCircle(Color(0xFFFFF2B8), 4.5f, Offset(bx, by))
        }
    }
}

private fun DrawScope.drawBakeryFloor(w: Float, h: Float, nightFactor: Float) {
    val floorTop = h * 0.64f
    val floorH = h - floorTop
    val tileLight = lerp(Color(0xFFE7CAA2), Color(0xFFBC9670), nightFactor * 0.55f)
    val tileDark = lerp(Color(0xFFD6B284), Color(0xFFA67F5A), nightFactor * 0.55f)

    drawRect(tileLight, Offset(0f, floorTop), Size(w, floorH))

    // Warm subtle checkered tile floor
    val cols = 10
    val rows = 5
    val cellW = w / cols
    val cellH = floorH / rows
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            if ((r + c) % 2 == 0) {
                drawRect(tileDark.copy(alpha = 0.45f), Offset(c * cellW, floorTop + r * cellH), Size(cellW, cellH))
            }
        }
    }
    // Baseboard shadow
    drawRect(
        brush = Brush.verticalGradient(listOf(StorybookInk.copy(alpha = 0.22f), Color.Transparent), floorTop, floorTop + 26f),
        topLeft = Offset(0f, floorTop),
        size = Size(w, 26f)
    )
}

private fun DrawScope.drawBakeryCounterAndStations(
    w: Float,
    h: Float,
    state: GameState,
    animTime: Float,
    badgePaint: Paint
) {
    val counterLeft = w * 0.06f
    val counterRight = w * 0.86f
    val counterTop = h * 0.54f
    val counterH = h * 0.135f
    val counterW = counterRight - counterLeft

    // Main honey-wood cafÃ© counter body
    drawRoundRect(
        color = Color(0xFF9C6238),
        topLeft = Offset(counterLeft, counterTop),
        size = Size(counterW, counterH),
        cornerRadius = CornerRadius(12f, 12f)
    )
    // Decorative front inset panels
    for (p in 0..2) {
        val px = counterLeft + 14f + p * ((counterW - 28f) / 3f)
        val pw = ((counterW - 28f) / 3f) - 10f
        drawRoundRect(
            color = Color(0xFF87512C),
            topLeft = Offset(px, counterTop + 18f),
            size = Size(pw, counterH - 28f),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }
    // Cream marble & oak countertop lip
    drawRoundRect(
        color = WarmCream,
        topLeft = Offset(counterLeft - 6f, counterTop - 5f),
        size = Size(counterW + 12f, 15f),
        cornerRadius = CornerRadius(7f, 7f)
    )
    drawRoundRect(
        color = StorybookInk,
        topLeft = Offset(counterLeft, counterTop),
        size = Size(counterW, counterH),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(2.4f)
    )
    drawRoundRect(
        color = StorybookInk,
        topLeft = Offset(counterLeft - 6f, counterTop - 5f),
        size = Size(counterW + 12f, 15f),
        cornerRadius = CornerRadius(7f, 7f),
        style = Stroke(2.2f)
    )

    // --- LEFT STATION: STONE BRICK OVEN (interactive tappable!) ---
    val ovenBounce = 1f + sin(state.ovenStation.tapBounce * PI.toFloat()) * 0.09f
    val ovenCx = w * 0.19f
    val ovenBaseY = counterTop - 3f
    val ovenW = w * 0.21f * ovenBounce
    val ovenH = h * 0.14f * ovenBounce
    val hasCopperHood = DecorId.COPPER_OVEN_HOOD in state.ownedDecor

    // Chimney / Copper Hood
    if (hasCopperHood) {
        val hood = Path().apply {
            moveTo(ovenCx - ovenW * 0.24f, ovenBaseY - ovenH * 1.38f)
            lineTo(ovenCx + ovenW * 0.24f, ovenBaseY - ovenH * 1.38f)
            lineTo(ovenCx + ovenW * 0.46f, ovenBaseY - ovenH * 0.85f)
            lineTo(ovenCx - ovenW * 0.46f, ovenBaseY - ovenH * 0.85f)
            close()
        }
        drawPath(hood, Color(0xFFD67B46))
        drawPath(hood, StorybookInk, style = Stroke(2.2f, join = StrokeJoin.Round))
    } else {
        drawRect(Color(0xFFB7997B), Offset(ovenCx - ovenW * 0.16f, ovenBaseY - ovenH * 1.24f), Size(ovenW * 0.32f, ovenH * 0.35f))
    }

    // Rounded stone dome body
    val domeColor = if (hasCopperHood) Color(0xFFCD7A4B) else Color(0xFFC9A682)
    drawArc(domeColor, 180f, 180f, true, Offset(ovenCx - ovenW / 2f, ovenBaseY - ovenH), Size(ovenW, ovenH * 2f))
    drawArc(StorybookInk, 180f, 180f, true, Offset(ovenCx - ovenW / 2f, ovenBaseY - ovenH), Size(ovenW, ovenH * 2f), style = Stroke(2.5f))

    // Glowing hearth firebox opening
    val emberGlow = 0.80f + 0.20f * sin(animTime * 7f)
    drawArc(Color(0xFF3E1F14), 180f, 180f, true, Offset(ovenCx - ovenW * 0.30f, ovenBaseY - ovenH * 0.56f), Size(ovenW * 0.60f, ovenH * 1.12f))
    drawArc(Color(0xFFF28E36).copy(alpha = emberGlow), 180f, 180f, true, Offset(ovenCx - ovenW * 0.22f, ovenBaseY - ovenH * 0.38f), Size(ovenW * 0.44f, ovenH * 0.76f))
    drawArc(Color(0xFFFFDE73), 180f, 180f, true, Offset(ovenCx - ovenW * 0.12f, ovenBaseY - ovenH * 0.20f), Size(ovenW * 0.24f, ovenH * 0.40f))

    // Oven active progress ring + stock badge
    drawStationBadge(
        center = Offset(ovenCx, ovenBaseY - ovenH - 16f),
        radius = (w * 0.046f).coerceIn(22f, 36f),
        recipe = state.ovenStation.activeRecipe,
        progress = state.ovenStation.progress,
        stock = state.ovenStation.readyStock,
        maxStock = BakeryEconomy.maxTrayStock(state),
        animTime = animTime,
        badgePaint = badgePaint
    )

    // --- CENTER: GLASS PASTRY DISPLAY CASE ---
    val caseCx = w * 0.47f
    val caseW = w * 0.22f
    val caseH = h * 0.088f
    drawRoundRect(
        color = Color(0xFFE9F4F6).copy(alpha = 0.42f),
        topLeft = Offset(caseCx - caseW / 2f, counterTop - caseH - 3f),
        size = Size(caseW, caseH),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = StorybookInk.copy(alpha = 0.55f),
        topLeft = Offset(caseCx - caseW / 2f, counterTop - caseH - 3f),
        size = Size(caseW, caseH),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(2f)
    )
    // Display up to 3 unlocked recipes right inside the glass pastry case!
    val showcase = BakeryEconomy.unlockedRecipes(state).takeLast(3)
    showcase.forEachIndexed { idx, rec ->
        val slotX = caseCx - caseW * 0.30f + idx * (caseW * 0.30f)
        drawRecipeArt(rec, Offset(slotX, counterTop - caseH * 0.40f), w * 0.025f, animTime)
    }

    // --- RIGHT STATION: ESPRESSO & POUR-OVER COFFEE BAR (interactive tappable!) ---
    val espBounce = 1f + sin(state.espressoStation.tapBounce * PI.toFloat()) * 0.09f
    val espCx = w * 0.72f
    val espW = w * 0.16f * espBounce
    val espH = h * 0.115f * espBounce
    // Brass & sage-enamel artisan espresso machine
    drawRoundRect(
        color = Color(0xFF5D7C62),
        topLeft = Offset(espCx - espW / 2f, counterTop - espH - 4f),
        size = Size(espW, espH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = Color(0xFFD99A4E),
        topLeft = Offset(espCx - espW * 0.46f, counterTop - espH - 4f),
        size = Size(espW * 0.92f, espH * 0.28f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = Color(0xFF3E271C),
        topLeft = Offset(espCx - espW * 0.34f, counterTop - espH * 0.56f),
        size = Size(espW * 0.68f, espH * 0.46f),
        cornerRadius = CornerRadius(5f, 5f)
    )
    // Little steaming white mug under the brew head
    drawRoundRect(
        color = WarmCream,
        topLeft = Offset(espCx - espW * 0.14f, counterTop - espH * 0.34f),
        size = Size(espW * 0.28f, espH * 0.26f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    // Espresso steam wisps
    val sway = sin(animTime * 3.2f) * 5f
    drawLine(
        WarmCream.copy(alpha = 0.72f),
        Offset(espCx + espW * 0.26f, counterTop - espH - 6f),
        Offset(espCx + espW * 0.26f + sway, counterTop - espH - 24f),
        3f, StrokeCap.Round
    )
    drawRoundRect(
        color = StorybookInk,
        topLeft = Offset(espCx - espW / 2f, counterTop - espH - 4f),
        size = Size(espW, espH),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(2.4f)
    )

    drawStationBadge(
        center = Offset(espCx, counterTop - espH - 22f),
        radius = (w * 0.046f).coerceIn(22f, 36f),
        recipe = state.espressoStation.activeRecipe,
        progress = state.espressoStation.progress,
        stock = state.espressoStation.readyStock,
        maxStock = BakeryEconomy.maxTrayStock(state),
        animTime = animTime,
        badgePaint = badgePaint
    )
}

private fun DrawScope.drawStationBadge(
    center: Offset,
    radius: Float,
    recipe: RecipeId,
    progress: Float,
    stock: Int,
    maxStock: Int,
    animTime: Float,
    badgePaint: Paint
) {
    // Cream circular medallion
    drawCircle(WarmCream.copy(alpha = 0.96f), radius, center)
    // Background progress track
    drawCircle(Color(0xFFE5D2B5), radius, center, style = Stroke(5.5f))
    // Active progress arc
    val arcColor = if (stock >= maxStock) Color(0xFF6B995C) else HoneyGold
    drawArc(
        color = arcColor,
        startAngle = -90f,
        sweepAngle = if (stock >= maxStock) 360f else progress.coerceIn(0f, 1f) * 360f,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(5.5f, cap = StrokeCap.Round)
    )
    drawRecipeArt(recipe, center, radius * 0.62f, animTime)

    // Small stock pill at bottom-right of medallion
    val pillCenter = Offset(center.x + radius * 0.72f, center.y + radius * 0.68f)
    drawCircle(if (stock > 0) HoneyGold else Color(0xFFD5C1A5), radius * 0.40f, pillCenter)
    drawCircle(StorybookInk, radius * 0.40f, pillCenter, style = Stroke(1.8f))
    badgePaint.textSize = radius * 0.56f
    drawContext.canvas.nativeCanvas.drawText(
        "$stock",
        pillCenter.x,
        pillCenter.y + radius * 0.20f,
        badgePaint
    )
}

private fun DrawScope.drawDiningTable(center: Offset, radius: Float, isPlushBooth: Boolean) {
    // Floor shadow
    drawOval(StorybookInk.copy(alpha = 0.16f), Offset(center.x - radius * 0.92f, center.y + radius * 0.46f), Size(radius * 1.84f, radius * 0.42f))
    // Pedestal leg
    drawRoundRect(Color(0xFF6B3E21), Offset(center.x - radius * 0.12f, center.y + radius * 0.04f), Size(radius * 0.24f, radius * 0.64f), CornerRadius(4f, 4f))
    drawOval(Color(0xFF6B3E21), Offset(center.x - radius * 0.42f, center.y + radius * 0.54f), Size(radius * 0.84f, radius * 0.22f))

    // Table top
    val woodTop = if (isPlushBooth) Color(0xFFC46B48) else Color(0xFFBC7D47)
    drawOval(woodTop, Offset(center.x - radius, center.y - radius * 0.36f), Size(radius * 2f, radius * 0.74f))
    // Cream lace doily / cozy napkin in center
    drawOval(WarmCream.copy(alpha = 0.85f), Offset(center.x - radius * 0.46f, center.y - radius * 0.16f), Size(radius * 0.92f, radius * 0.32f))
    drawOval(StorybookInk, Offset(center.x - radius, center.y - radius * 0.36f), Size(radius * 2f, radius * 0.74f), style = Stroke(2.2f))
}

private fun DrawScope.drawGuestWithOrder(w: Float, h: Float, guest: CafeGuest, animTime: Float) {
    val gx = w * guest.x
    val gy = h * guest.y
    val critterScale = (w * 0.056f).coerceIn(24f, 42f)

    drawRegularCritter(
        regular = guest.regularId,
        center = Offset(gx, gy),
        scale = critterScale,
        animTime = animTime,
        happyEating = guest.stage == GuestStage.EATING,
        walking = guest.stage == GuestStage.ENTERING || guest.stage == GuestStage.LEAVING
    )

    // When eating, display their cozy treat right on the table in front of them!
    if (guest.stage == GuestStage.EATING) {
        drawRecipeArt(guest.wantedRecipe, Offset(gx, gy + critterScale * 0.92f), critterScale * 0.44f, animTime)
        val heartFloat = sin(animTime * 4f + guest.id) * 4f
        drawHeartIcon(Offset(gx + critterScale * 0.56f, gy - critterScale * 0.82f + heartFloat), critterScale * 0.22f)
    }

    // When waiting, show a crisp tappable storybook thought bubble above their head!
    if (guest.stage == GuestStage.WAITING) {
        val bob = sin(animTime * 4.2f + guest.id) * 4f
        val bubbleR = (w * 0.056f).coerceIn(26f, 42f)
        val bc = Offset(gx, gy - critterScale * 1.75f + bob)

        // Thought bubble tail dots
        drawCircle(WarmCream, 5f, Offset(gx, bc.y + bubbleR + 9f))
        drawCircle(StorybookInk, 5f, Offset(gx, bc.y + bubbleR + 9f), style = Stroke(1.6f))

        // Main bubble + warm promptness ring
        drawCircle(WarmCream, bubbleR, bc)
        val patienceFrac = (guest.patienceRemaining / guest.maxPatience).coerceIn(0f, 1f)
        val ringColor = if (patienceFrac > 0.35f) Color(0xFF72A362) else HoneyGold
        drawArc(
            color = ringColor,
            startAngle = -90f,
            sweepAngle = patienceFrac * 360f,
            useCenter = false,
            topLeft = Offset(bc.x - bubbleR, bc.y - bubbleR),
            size = Size(bubbleR * 2f, bubbleR * 2f),
            style = Stroke(4.2f, cap = StrokeCap.Round)
        )
        drawCircle(StorybookInk, bubbleR, bc, style = Stroke(1.8f))

        // Desired recipe art inside the thought bubble
        drawRecipeArt(guest.wantedRecipe, bc, bubbleR * 0.62f, animTime)

        // Gold star badge if this is their favorite recipe (+35% bonus!)
        if (guest.isFavoriteOrder) {
            drawStarSparkle(Offset(bc.x + bubbleR * 0.72f, bc.y - bubbleR * 0.68f), bubbleR * 0.34f, Color(0xFFFFD54F))
        }
    }
}

private fun DrawScope.drawDroppedTip(w: Float, h: Float, tip: DroppedTip, animTime: Float) {
    val tx = w * tip.x
    val ty = h * tip.y + sin(animTime * 4.5f + tip.id) * 3.5f
    val r = (w * 0.032f).coerceIn(14f, 24f)

    // Pulsing golden halo so tips are inviting to tap
    val pulse = 0.65f + 0.35f * sin(animTime * 5.2f + tip.id)
    drawCircle(Color(0xFFFFDF73).copy(alpha = 0.36f * pulse), r * 1.55f, Offset(tx, ty))
    drawAcornIcon(Offset(tx, ty), r)
    drawStarSparkle(Offset(tx + r * 0.75f, ty - r * 0.75f), r * 0.45f * pulse, Color(0xFFFFF8D6))
}

private fun DrawScope.drawAtmosphericLighting(
    w: Float,
    h: Float,
    nightFactor: Float,
    isRaining: Boolean,
    isRushActive: Boolean,
    animTime: Float
) {
    // Diagonal sunlit rays streaming through the windows during daytime!
    if (nightFactor < 0.45f && !isRaining) {
        val beamAlpha = (0.14f * (1f - nightFactor * 2f)).coerceAtLeast(0f)
        for (startX in listOf(w * 0.18f, w * 0.60f)) {
            val beam = Path().apply {
                moveTo(startX, h * 0.16f)
                lineTo(startX + w * 0.22f, h * 0.16f)
                lineTo(startX + w * 0.36f, h * 0.95f)
                lineTo(startX + w * 0.04f, h * 0.95f)
                close()
            }
            drawPath(
                beam,
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF1C7).copy(alpha = beamAlpha), Color.Transparent),
                    h * 0.16f,
                    h * 0.95f
                )
            )
        }
    }

    // Subtle twilight indigo ambience tint so interior lanterns really pop!
    if (nightFactor > 0.2f) {
        drawRect(
            color = Color(0xFF1F1B33).copy(alpha = nightFactor * 0.20f),
            topLeft = Offset.Zero,
            size = Size(w, h)
        )
    }

    // Golden warm shimmer frame during Oven Rush or Bard Festival Glow!
    if (isRushActive) {
        val pulse = 0.12f + 0.08f * sin(animTime * 5.5f)
        drawRect(
            brush = Brush.radialGradient(
                listOf(Color.Transparent, Color(0xFFFFCA54).copy(alpha = pulse)),
                center = Offset(w / 2f, h / 2f),
                radius = maxOf(w, h) * 0.68f
            ),
            topLeft = Offset.Zero,
            size = Size(w, h)
        )
    }
}
