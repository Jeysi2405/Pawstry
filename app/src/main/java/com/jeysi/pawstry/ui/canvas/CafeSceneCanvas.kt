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
 * Interactive 2D bakery scene with clear architecture, grounded furniture,
 * non-overlapping station indicators, and expressive animated animal staff & guests.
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
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(6f, 0f, 2f, android.graphics.Color.argb(175, 36, 20, 12))
        }
    }
    val badgePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            color = android.graphics.Color.rgb(47, 29, 19)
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

                    // 1. Check dropped tips first (generous tap radius)
                    val hitTip = state.droppedTips.minByOrNull { hypot((nx - it.x).toDouble(), (ny - it.y).toDouble()) }
                    if (hitTip != null && hypot((nx - hitTip.x).toDouble(), (ny - hitTip.y).toDouble()) < 0.095) {
                        onTapTip(hitTip.id)
                        return@detectTapGestures
                    }

                    // 2. Check waiting guests and their order bubbles
                    val waitingHit = state.guests
                        .filter { it.stage == GuestStage.WAITING }
                        .minByOrNull { guest ->
                            val dBody = hypot((nx - guest.x).toDouble(), (ny - guest.y).toDouble())
                            val dBubble = hypot((nx - guest.x).toDouble(), (ny - (guest.y - 0.12f)).toDouble())
                            minOf(dBody, dBubble)
                        }
                    if (waitingHit != null) {
                        val dBody = hypot((nx - waitingHit.x).toDouble(), (ny - waitingHit.y).toDouble())
                        val dBubble = hypot((nx - waitingHit.x).toDouble(), (ny - (waitingHit.y - 0.12f)).toDouble())
                        if (minOf(dBody, dBubble) < 0.14) {
                            onTapGuest(waitingHit.id)
                            return@detectTapGestures
                        }
                    }

                    // 3. Direct taps on the Oven (left) or Coffee Bar (right)
                    if (ny in 0.36f..0.72f) {
                        if (nx < 0.50f) {
                            onTapStation(StationType.OVEN)
                        } else {
                            onTapStation(StationType.ESPRESSO_BAR)
                        }
                        return@detectTapGestures
                    }

                    // 4. Tap floor fallback helps whichever station has lower stock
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

        val effectiveDay = when (state.weatherMode) {
            WeatherMode.AUTO -> state.dayTime
            WeatherMode.SUNNY -> 0.24f
            WeatherMode.RAINY -> 0.42f
            WeatherMode.TWILIGHT -> 0.84f
        }
        val isRaining = state.weatherMode == WeatherMode.RAINY ||
            (state.weatherMode == WeatherMode.AUTO && state.isRainingAuto)
        val nightFactor = computeNightFactor(effectiveDay)

        // 1. Interior warm striped plaster wall & oak wainscoting (top beam leaves clean space for HUD)
        drawInteriorWalls(w, h, nightFactor)

        // 2. Twin arched windows positioned cleanly BELOW the top HUD bar
        val winTop = h * 0.21f
        val winH = h * 0.23f
        drawArchedWindow(w * 0.08f, winTop, w * 0.31f, winH, effectiveDay, nightFactor, isRaining, animTimeSec)
        drawArchedWindow(w * 0.52f, winTop, w * 0.31f, winH, effectiveDay, nightFactor, isRaining, animTimeSec + 1.8f)

        // Center menu chalkboard & cup shelf cleanly framed between windows
        drawCenterMenuBoard(w, h, state, animTimeSec)

        // Optional potted plants & trailing ivy by windows
        if (DecorId.SUNROOM_PLANTS in state.ownedDecor) {
            drawWindowPlants(w, h, winTop, winH, animTimeSec)
        }

        // Optional brick fireplace tucked into lower-center wall behind counter
        if (DecorId.HEARTH_FIREPLACE in state.ownedDecor) {
            drawBrickFireplace(w * 0.405f, h * 0.395f, w * 0.11f, h * 0.15f, animTimeSec)
        }

        // Wooden shop entrance door on far right wall (grounded cleanly onto the floor)
        drawShopDoor(w, h, nightFactor)

        // Optional record player cabinet tucked cleanly beside the coffee bar
        if (DecorId.VINYL_PLAYER in state.ownedDecor) {
            drawRecordPlayer(w * 0.82f, h * 0.475f, w * 0.088f, animTimeSec)
        }

        // 3. Ceiling beam, pendant lamps, and optional string lights
        drawCeilingAndLights(w, h, nightFactor, DecorId.FAIRY_LIGHTS in state.ownedDecor, animTimeSec)

        // 4. Warm wood-plank bakery floor + woven center runner rug
        drawWoodFloorAndRug(w, h, nightFactor)

        // 5. Hired animal staff positioned cleanly behind the counter
        if (BakeryEconomy.helperLevel(state, HelperId.WILLOW_OWL) > 0) {
            drawHelperCritter(HelperId.WILLOW_OWL, Offset(w * 0.455f, h * 0.51f), w * 0.048f, animTimeSec)
        }
        if (BakeryEconomy.helperLevel(state, HelperId.OTIS_BEAR) > 0) {
            drawHelperCritter(HelperId.OTIS_BEAR, Offset(w * 0.80f, h * 0.515f), w * 0.052f, animTimeSec)
        }
        if (BakeryEconomy.helperLevel(state, HelperId.PIP_FOX) > 0) {
            drawHelperCritter(HelperId.PIP_FOX, Offset(w * 0.305f, h * 0.525f), w * 0.052f, animTimeSec)
        }
        if (BakeryEconomy.helperLevel(state, HelperId.MOCHI_CAT) > 0) {
            drawHelperCritter(HelperId.MOCHI_CAT, Offset(w * 0.61f, h * 0.525f), w * 0.050f, animTimeSec)
        }

        // 6. Main oak counter, detailed brick oven, angled pastry showcase, and espresso bar
        drawCounterAndStations(w, h, state, animTimeSec, badgePaint)

        // 7. Grounded cafe dining tables with chairs
        val maxSeats = BakeryEconomy.maxSeats(state)
        for (seatIdx in 0 until maxSeats) {
            val (sx, sy) = BakerySimulation.seatPositions[seatIdx]
            drawTableSet(Offset(w * sx, h * sy), w * 0.095f, isBooth = seatIdx == 3)
        }

        // 8. Bramble the Hedgehog patrolling the floor when hired
        if (BakeryEconomy.helperLevel(state, HelperId.BRAMBLE_HEDGEHOG) > 0) {
            val patrolX = 0.50f + sin(animTimeSec * 0.65f) * 0.27f
            val patrolY = 0.725f + cos(animTimeSec * 1.3f) * 0.012f
            drawHelperCritter(HelperId.BRAMBLE_HEDGEHOG, Offset(w * patrolX, h * patrolY), w * 0.044f, animTimeSec * 1.4f)
        }

        // 9. Animal guests sorted back-to-front by Y
        val sortedGuests = state.guests.sortedBy { it.y }
        for (guest in sortedGuests) {
            drawGuestAndOrder(w, h, guest, animTimeSec)
        }

        // 10. Dropped golden acorn tips resting neatly beside tables
        for (tip in state.droppedTips) {
            drawDroppedTip(w, h, tip, animTimeSec)
        }

        // 11. Natural sunlight beams, evening mood tint, and Rush glow
        drawSceneLighting(w, h, nightFactor, isRaining, state.ovenRushRemainingSec > 0f || state.specialVisitor.isBoostActive, animTimeSec)

        // 12. Floating feedback popups
        feedbackTextPaint.textSize = (w * 0.036f).coerceIn(28f, 42f)
        for (fb in state.floatingFeedbacks) {
            val alpha = (1f - (fb.age / 1.35f)).coerceIn(0f, 1f)
            val cx = w * fb.x
            val cy = h * fb.y
            if (fb.isHeart && fb.text == "\u2665") {
                drawHeartIcon(Offset(cx, cy), w * 0.025f, CozyHeartRed.copy(alpha = alpha))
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

private fun computeNightFactor(dayTime: Float): Float = when {
    dayTime < 0.12f -> 0.55f * (1f - dayTime / 0.12f)
    dayTime < 0.56f -> 0f
    dayTime < 0.74f -> ((dayTime - 0.56f) / 0.18f) * 0.45f
    dayTime < 0.92f -> 0.45f + ((dayTime - 0.74f) / 0.18f).coerceAtMost(1f) * 0.40f
    else -> 0.85f * (1f - (dayTime - 0.92f) / 0.08f)
}.coerceIn(0f, 0.88f)

private fun DrawScope.drawInteriorWalls(w: Float, h: Float, nightFactor: Float) {
    val wallTop = lerp(Color(0xFFF6EAD8), Color(0xFFC5AB90), nightFactor * 0.65f)
    val wallBot = lerp(Color(0xFFECD8BC), Color(0xFFB19070), nightFactor * 0.65f)
    val wallBottomY = h * 0.655f

    drawRect(
        brush = Brush.verticalGradient(listOf(wallTop, wallBot), 0f, wallBottomY),
        topLeft = Offset.Zero,
        size = Size(w, wallBottomY)
    )

    // Subtle vertical wallpaper stripes on upper wall
    val stripeCol = Color(0xFF9C724A).copy(alpha = 0.055f)
    val stripeW = w / 18f
    for (i in 0 until 18 step 2) {
        drawRect(stripeCol, Offset(i * stripeW, 0f), Size(stripeW, h * 0.46f))
    }

    // Honey-oak wainscoting lower wall
    val wainscotTop = h * 0.46f
    drawRect(
        color = lerp(Color(0xFFC08A5A), Color(0xFF8C5D39), nightFactor * 0.5f),
        topLeft = Offset(0f, wainscotTop),
        size = Size(w, wallBottomY - wainscotTop)
    )
    val grooveColor = StorybookInk.copy(alpha = 0.14f)
    val panelCount = 18
    for (i in 1 until panelCount) {
        val x = w * (i.toFloat() / panelCount)
        drawLine(grooveColor, Offset(x, wainscotTop), Offset(x, wallBottomY), 2f)
    }
    // Crisp chair rail trim
    drawRect(Color(0xFF9B6339), Offset(0f, wainscotTop - 4f), Size(w, 9f))
    drawLine(Color(0xFFD9A673).copy(alpha = 0.5f), Offset(0f, wainscotTop - 3f), Offset(w, wainscotTop - 3f), 2f)
    drawLine(StorybookInk.copy(alpha = 0.35f), Offset(0f, wainscotTop + 5f), Offset(w, wainscotTop + 5f), 2f)
}

private fun DrawScope.drawArchedWindow(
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
            skyTop = lerp(Color(0xFF6B8196), Color(0xFF2E3C52), nightFactor)
            skyBottom = lerp(Color(0xFFBBC9CF), Color(0xFF536278), nightFactor)
        }
        dayTime < 0.18f -> {
            skyTop = Color(0xFF7CB4D6)
            skyBottom = Color(0xFFFAD7AC)
        }
        dayTime < 0.55f -> {
            skyTop = Color(0xFF71B2DB)
            skyBottom = Color(0xFFE3F2EA)
        }
        dayTime < 0.74f -> {
            skyTop = Color(0xFF7E6A99)
            skyBottom = Color(0xFFF2A46C)
        }
        else -> {
            skyTop = Color(0xFF233050)
            skyBottom = Color(0xFF584E75)
        }
    }

    val radius = width / 2f
    val archPath = Path().apply {
        moveTo(left, top + height)
        lineTo(left, top + radius * 0.72f)
        quadraticTo(left, top, left + radius, top)
        quadraticTo(left + width, top, left + width, top + radius * 0.72f)
        lineTo(left + width, top + height)
        close()
    }

    drawPath(archPath, Brush.verticalGradient(listOf(skyTop, skyBottom), top, top + height))

    if (nightFactor > 0.35f) {
        val starAlpha = ((nightFactor - 0.35f) / 0.5f).coerceIn(0f, 1f)
        for (i in 0..5) {
            val sx = left + width * (0.18f + (i * 0.14f) % 0.66f)
            val sy = top + height * (0.18f + ((i * 37) % 28) / 100f)
            val twinkle = 0.55f + 0.45f * sin(animTime * 2.5f + i * 1.4f)
            drawCircle(Color(0xFFFFF4C2).copy(alpha = starAlpha * twinkle), 2.4f, Offset(sx, sy))
        }
        drawCircle(Color(0xFFFFF0B8).copy(alpha = starAlpha * 0.9f), width * 0.08f, Offset(left + width * 0.72f, top + height * 0.25f))
    } else if (!isRaining) {
        val drift = (animTime * 6f) % (width * 0.75f)
        val cx = left + width * 0.20f + drift * 0.55f
        val cy = top + height * 0.28f
        drawOval(Color.White.copy(alpha = 0.72f), Offset(cx - width * 0.14f, cy), Size(width * 0.28f, height * 0.11f))
        drawOval(Color.White.copy(alpha = 0.62f), Offset(cx - width * 0.03f, cy - height * 0.05f), Size(width * 0.22f, height * 0.11f))
    }

    val farHill = lerp(Color(0xFF83A87E), Color(0xFF33474A), nightFactor)
    val nearHill = lerp(Color(0xFF5F885C), Color(0xFF24383B), nightFactor)
    val hill1 = Path().apply {
        moveTo(left, top + height)
        lineTo(left, top + height * 0.66f)
        quadraticTo(left + width * 0.40f, top + height * 0.50f, left + width, top + height * 0.72f)
        lineTo(left + width, top + height)
        close()
    }
    drawPath(hill1, farHill)

    val hill2 = Path().apply {
        moveTo(left, top + height)
        lineTo(left, top + height * 0.80f)
        quadraticTo(left + width * 0.62f, top + height * 0.65f, left + width, top + height * 0.82f)
        lineTo(left + width, top + height)
        close()
    }
    drawPath(hill2, nearHill)

    val pineCol = lerp(Color(0xFF426646), Color(0xFF1A2B2E), nightFactor)
    for (p in listOf(0.24f to 0.70f, 0.76f to 0.74f, 0.86f to 0.78f)) {
        val px = left + width * p.first
        val py = top + height * p.second
        val tree = Path().apply {
            moveTo(px, py - height * 0.17f)
            lineTo(px + width * 0.07f, py)
            lineTo(px - width * 0.07f, py)
            close()
        }
        drawPath(tree, pineCol)
    }

    if (isRaining) {
        val rainColor = Color(0xFFDCEBF5).copy(alpha = 0.58f)
        for (i in 0..8) {
            val phase = (animTime * 1.4f + i * 0.23f) % 1f
            val rx = left + width * (0.14f + (i * 0.11f) % 0.76f) - phase * 10f
            val ry = top + height * 0.12f + phase * height * 0.78f
            drawLine(rainColor, Offset(rx, ry), Offset(rx - 5f, ry + 13f), 2f, StrokeCap.Round)
        }
    }

    if (nightFactor > 0.30f) {
        for (i in 0..2) {
            val fx = left + width * (0.25f + i * 0.25f) + sin(animTime * 1.4f + i * 2f) * 7f
            val fy = top + height * 0.74f + cos(animTime * 1.7f + i) * 6f
            drawCircle(Color(0xFFFFE57F).copy(alpha = 0.78f), 3.4f, Offset(fx, fy))
        }
    }

    // Subtle glass reflection diagonal
    drawLine(
        Color.White.copy(alpha = 0.16f),
        Offset(left + width * 0.16f, top + height * 0.36f),
        Offset(left + width * 0.40f, top + height * 0.14f),
        6f, StrokeCap.Round
    )

    val frameCol = Color(0xFF7B4B2A)
    drawLine(frameCol, Offset(left + radius, top), Offset(left + radius, top + height), 4.5f)
    drawLine(frameCol, Offset(left, top + height * 0.58f), Offset(left + width, top + height * 0.58f), 4.5f)
    drawPath(archPath, frameCol, style = Stroke(7f, join = StrokeJoin.Round))
    drawPath(archPath, StorybookInk, style = Stroke(2f, join = StrokeJoin.Round))

    // Sill
    drawRoundRect(Color(0xFF9E653A), Offset(left - 6f, top + height - 2f), Size(width + 12f, 10f), CornerRadius(4f, 4f))
    drawRoundRect(StorybookInk, Offset(left - 6f, top + height - 2f), Size(width + 12f, 10f), CornerRadius(4f, 4f), Stroke(1.8f))
}

private fun DrawScope.drawWindowPlants(w: Float, h: Float, winTop: Float, winH: Float, animTime: Float) {
    val sway = sin(animTime * 1.8f) * 3.5f
    val sillY = winTop + winH
    for (px in listOf(w * 0.11f, w * 0.80f)) {
        val pot = Path().apply {
            moveTo(px - 13f, sillY - 15f)
            lineTo(px - 9f, sillY)
            lineTo(px + 9f, sillY)
            lineTo(px + 13f, sillY - 15f)
            close()
        }
        drawPath(pot, Color(0xFFC96A42))
        drawPath(pot, StorybookInk, style = Stroke(1.8f))
        drawOval(Color(0xFF56854E), Offset(px - 20f + sway * 0.4f, sillY - 31f), Size(22f, 16f))
        drawOval(Color(0xFF74A564), Offset(px - 2f + sway * 0.5f, sillY - 35f), Size(22f, 18f))
        drawOval(Color(0xFF639156), Offset(px - 11f + sway * 0.3f, sillY - 40f), Size(20f, 20f))
    }
    for (ix in listOf(w * 0.06f, w * 0.40f, w * 0.845f)) {
        val vinePath = Path().apply {
            moveTo(ix, h * 0.16f)
            quadraticTo(ix + sway, h * 0.23f, ix - sway * 0.5f, h * 0.30f)
        }
        drawPath(vinePath, Color(0xFF4F7A48), style = Stroke(3f, cap = StrokeCap.Round))
        for (leaf in 0..3) {
            val ly = h * (0.18f + leaf * 0.032f)
            val lx = ix + (if (leaf % 2 == 0) -6f else 6f) + sway * (leaf * 0.15f)
            drawOval(Color(0xFF6F9F60), Offset(lx - 5.5f, ly - 3.5f), Size(11f, 7f))
        }
    }
}

private fun DrawScope.drawCenterMenuBoard(w: Float, h: Float, state: GameState, animTime: Float) {
    val boardW = w * 0.098f
    val boardH = h * 0.125f
    val bx = w * 0.455f - boardW / 2f
    val by = h * 0.225f
    drawRoundRect(Color(0xFF7A4A29), Offset(bx - 4f, by - 4f), Size(boardW + 8f, boardH + 8f), CornerRadius(7f, 7f))
    drawRoundRect(Color(0xFF2B3530), Offset(bx, by), Size(boardW, boardH), CornerRadius(4f, 4f))
    for (line in 0..3) {
        val ly = by + boardH * (0.24f + line * 0.18f)
        drawLine(WarmCream.copy(alpha = 0.72f), Offset(bx + 7f, ly), Offset(bx + boardW - 7f - (line % 2) * 7f, ly), 2.2f, StrokeCap.Round)
    }

    // Wall shelf below menu board
    val shelfY = h * 0.382f
    drawRoundRect(Color(0xFF8C5832), Offset(w * 0.405f, shelfY), Size(w * 0.10f, 7f), CornerRadius(3f, 3f))
    drawRoundRect(WarmCream, Offset(w * 0.418f, shelfY - 16f), Size(13f, 16f), CornerRadius(3.5f, 3.5f))
    drawRoundRect(Color(0xFFC96A42), Offset(w * 0.418f, shelfY - 19f), Size(13f, 4.5f), CornerRadius(2f, 2f))
    drawCircle(Color(0xFFD67D49), 8f, Offset(w * 0.482f, shelfY - 8f))

    if (state.ovenRushRemainingSec > 0f) {
        val pulse = 0.55f + 0.45f * sin(animTime * 6f)
        drawStarSparkle(Offset(w * 0.455f, by - 10f), 9f + pulse * 3.5f, Color(0xFFFFDE6B))
    }
}

private fun DrawScope.drawBrickFireplace(left: Float, top: Float, width: Float, height: Float, animTime: Float) {
    drawRoundRect(Color(0xFFA9553B), Offset(left, top), Size(width, height), CornerRadius(7f, 7f))
    drawRoundRect(StorybookInk, Offset(left, top), Size(width, height), CornerRadius(7f, 7f), Stroke(2f))
    drawRoundRect(Color(0xFF7B4B2A), Offset(left - 5f, top - 5f), Size(width + 10f, 9f), CornerRadius(3.5f, 3.5f))
    val boxLeft = left + width * 0.18f
    val boxW = width * 0.64f
    val boxH = height * 0.66f
    val boxTop = top + height - boxH
    drawArc(Color(0xFF2B1810), 180f, 180f, true, Offset(boxLeft, boxTop), Size(boxW, boxH * 1.35f))
    drawRect(Color(0xFF2B1810), Offset(boxLeft, boxTop + boxH * 0.52f), Size(boxW, boxH * 0.48f))

    val flicker = sin(animTime * 11f) * 3f
    val cx = left + width / 2f
    val fireBaseY = top + height - 5f
    drawCircle(Color(0xFFFF9638).copy(alpha = 0.28f), width * 0.45f, Offset(cx, fireBaseY - 9f))
    val outerFlame = Path().apply {
        moveTo(cx - boxW * 0.28f, fireBaseY)
        quadraticTo(cx - boxW * 0.22f, fireBaseY - 19f, cx + flicker * 0.4f, fireBaseY - 26f - abs(flicker))
        quadraticTo(cx + boxW * 0.22f, fireBaseY - 19f, cx + boxW * 0.28f, fireBaseY)
        close()
    }
    drawPath(outerFlame, Color(0xFFEB7B2D))
    val innerFlame = Path().apply {
        moveTo(cx - boxW * 0.15f, fireBaseY)
        quadraticTo(cx, fireBaseY - 19f + flicker * 0.5f, cx + boxW * 0.15f, fireBaseY)
        close()
    }
    drawPath(innerFlame, Color(0xFFFFDF73))
}

private fun DrawScope.drawRecordPlayer(cx: Float, cy: Float, width: Float, animTime: Float) {
    val h = width * 0.72f
    drawRoundRect(Color(0xFF7B4B2A), Offset(cx - width / 2f, cy - h / 2f), Size(width, h), CornerRadius(6f, 6f))
    drawRoundRect(StorybookInk, Offset(cx - width / 2f, cy - h / 2f), Size(width, h), CornerRadius(6f, 6f), Stroke(1.8f))
    val discR = width * 0.31f
    val discC = Offset(cx - width * 0.08f, cy)
    drawCircle(Color(0xFF241D1B), discR, discC)
    drawCircle(Color(0xFFD96A42), discR * 0.36f, discC)
    val angle = animTime * 3.2f
    drawLine(
        Color.White.copy(alpha = 0.45f),
        Offset(discC.x + cos(angle) * discR * 0.45f, discC.y + sin(angle) * discR * 0.45f),
        Offset(discC.x + cos(angle) * discR * 0.85f, discC.y + sin(angle) * discR * 0.85f),
        2f, StrokeCap.Round
    )
    val notePhase = (animTime * 0.55f) % 1f
    val ny = cy - h * 0.6f - notePhase * 24f
    val nx = cx + sin(notePhase * PI.toFloat() * 2f) * 7f
    drawCircle(Color(0xFFFFE599).copy(alpha = 1f - notePhase), 4f, Offset(nx, ny))
}

private fun DrawScope.drawShopDoor(w: Float, h: Float, nightFactor: Float) {
    val doorW = w * 0.118f
    val doorH = h * 0.295f
    val left = w * 0.865f
    val top = h * 0.365f
    // Outer door frame trim
    drawRoundRect(Color(0xFF633A1F), Offset(left - 5f, top - 5f), Size(doorW + 10f, doorH + 5f), CornerRadius(10f, 10f))
    // Door panel
    drawRoundRect(Color(0xFF8B542F), Offset(left, top), Size(doorW, doorH), CornerRadius(7f, 7f))
    // Paned upper window glass
    val glassColor = lerp(Color(0xFFCDE3EC), Color(0xFF455372), nightFactor)
    drawRoundRect(glassColor, Offset(left + 7f, top + 10f), Size(doorW - 14f, doorH * 0.42f), CornerRadius(4f, 4f))
    drawLine(Color(0xFF8B542F), Offset(left + doorW / 2f, top + 10f), Offset(left + doorW / 2f, top + 10f + doorH * 0.42f), 3f)
    drawLine(Color(0xFF8B542F), Offset(left + 7f, top + 10f + doorH * 0.21f), Offset(left + doorW - 7f, top + 10f + doorH * 0.21f), 3f)
    // Lower inset door panel
    drawRoundRect(Color(0xFF764525), Offset(left + 8f, top + doorH * 0.58f), Size(doorW - 16f, doorH * 0.34f), CornerRadius(4f, 4f))
    drawRoundRect(StorybookInk, Offset(left, top), Size(doorW, doorH), CornerRadius(7f, 7f), Stroke(2f))
    // Brass handle & welcome bell
    drawCircle(HoneyGold, 4.2f, Offset(left + 9f, top + doorH * 0.55f))
    drawCircle(HoneyGold, 4.5f, Offset(left + doorW * 0.5f, top - 9f))
    // Small floor doormat right inside doorway
    drawRoundRect(Color(0xFFB58654), Offset(left - 6f, top + doorH + 4f), Size(doorW + 10f, 11f), CornerRadius(4f, 4f))
}

private fun DrawScope.drawCeilingAndLights(
    w: Float,
    h: Float,
    nightFactor: Float,
    hasFairyLights: Boolean,
    animTime: Float
) {
    // Timber top header soffit (frames the floating top HUD cleanly!)
    val soffitH = h * 0.155f
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF56321B), Color(0xFF6B3E21)), 0f, soffitH),
        topLeft = Offset.Zero,
        size = Size(w, soffitH)
    )
    drawRect(Color(0xFF8C5630), Offset(0f, soffitH - 6f), Size(w, 6f))
    drawLine(StorybookInk, Offset(0f, soffitH), Offset(w, soffitH), 2.2f)

    // Two warm brass pendant lamps hanging down cleanly between windows & rafters
    val glowAlpha = 0.14f + nightFactor * 0.30f
    for (lx in listOf(w * 0.235f, w * 0.675f)) {
        drawLine(StorybookInk, Offset(lx, soffitH), Offset(lx, soffitH + h * 0.032f), 2.2f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFDF8E).copy(alpha = glowAlpha), Color.Transparent),
                center = Offset(lx, soffitH + h * 0.055f),
                radius = w * 0.16f
            ),
            radius = w * 0.16f,
            center = Offset(lx, soffitH + h * 0.055f)
        )
        drawArc(Color(0xFFC85D37), 180f, 180f, true, Offset(lx - 15f, soffitH + h * 0.025f), Size(30f, 20f))
        drawArc(StorybookInk, 180f, 180f, true, Offset(lx - 15f, soffitH + h * 0.025f), Size(30f, 20f), style = Stroke(1.8f))
        drawCircle(Color(0xFFFFF0B8), 4.2f, Offset(lx, soffitH + h * 0.048f))
    }

    if (hasFairyLights) {
        val swag = Path().apply {
            moveTo(0f, soffitH + 2f)
            quadraticTo(w * 0.25f, soffitH + h * 0.058f, w * 0.50f, soffitH + 4f)
            quadraticTo(w * 0.75f, soffitH + h * 0.058f, w, soffitH + 2f)
        }
        drawPath(swag, StorybookInk.copy(alpha = 0.55f), style = Stroke(1.8f))
        val bulbCount = 11
        for (i in 1 until bulbCount) {
            val t = i.toFloat() / bulbCount
            val bx = w * t
            val localT = if (t <= 0.5f) t * 2f else (t - 0.5f) * 2f
            val sag = 4f * localT * (1f - localT)
            val by = soffitH + 4f + sag * h * 0.028f
            val shimmer = 0.72f + 0.28f * sin(animTime * 2.8f + i * 0.9f)
            drawCircle(Color(0xFFFFD86B).copy(alpha = (0.30f + nightFactor * 0.35f) * shimmer), 13f, Offset(bx, by))
            drawCircle(Color(0xFFFFF2B8), 4f, Offset(bx, by))
        }
    }
}

private fun DrawScope.drawWoodFloorAndRug(w: Float, h: Float, nightFactor: Float) {
    val floorTop = h * 0.655f
    val floorH = h - floorTop
    val plankLight = lerp(Color(0xFFE7CEAD), Color(0xFFBA9772), nightFactor * 0.55f)
    val plankDark = lerp(Color(0xFFDCBE96), Color(0xFFAE8862), nightFactor * 0.55f)

    drawRect(plankLight, Offset(0f, floorTop), Size(w, floorH))

    // Horizontal warm oak floorboards
    val plankRows = 7
    val rowH = floorH / plankRows
    for (r in 0 until plankRows) {
        val y = floorTop + r * rowH
        if (r % 2 == 1) {
            drawRect(plankDark.copy(alpha = 0.5f), Offset(0f, y), Size(w, rowH))
        }
        drawLine(StorybookInk.copy(alpha = 0.10f), Offset(0f, y), Offset(w, y), 1.5f)
        // Staggered vertical plank seams
        val offset = if (r % 2 == 0) w * 0.14f else w * 0.04f
        for (s in 0..3) {
            val sx = offset + s * (w * 0.28f)
            if (sx < w) drawLine(StorybookInk.copy(alpha = 0.09f), Offset(sx, y), Offset(sx, y + rowH), 1.4f)
        }
    }

    // Woven center runner rug grounding the dining area
    val rugW = w * 0.68f
    val rugH = floorH * 0.56f
    val rugLeft = (w - rugW) / 2f
    val rugTop = floorTop + floorH * 0.24f
    drawRoundRect(
        color = lerp(Color(0xFFD69F72), Color(0xFFA6734D), nightFactor * 0.5f).copy(alpha = 0.62f),
        topLeft = Offset(rugLeft, rugTop),
        size = Size(rugW, rugH),
        cornerRadius = CornerRadius(24f, 24f)
    )
    drawRoundRect(
        color = WarmCream.copy(alpha = 0.42f),
        topLeft = Offset(rugLeft + 10f, rugTop + 8f),
        size = Size(rugW - 20f, rugH - 16f),
        cornerRadius = CornerRadius(18f, 18f),
        style = Stroke(2.2f)
    )

    // Soft baseboard & counter ambient floor shadow
    drawRect(
        brush = Brush.verticalGradient(listOf(StorybookInk.copy(alpha = 0.22f), Color.Transparent), floorTop, floorTop + 22f),
        topLeft = Offset(0f, floorTop),
        size = Size(w, 22f)
    )
}

private fun DrawScope.drawCounterAndStations(
    w: Float,
    h: Float,
    state: GameState,
    animTime: Float,
    badgePaint: Paint
) {
    val counterLeft = w * 0.055f
    val counterRight = w * 0.83f
    val counterTop = h * 0.555f
    val counterH = h * 0.128f
    val counterW = counterRight - counterLeft

    // Floor contact shadow under counter
    drawRoundRect(
        color = StorybookInk.copy(alpha = 0.16f),
        topLeft = Offset(counterLeft + 4f, counterTop + counterH - 6f),
        size = Size(counterW - 4f, 14f),
        cornerRadius = CornerRadius(8f, 8f)
    )

    // Main oak counter cabinet
    drawRoundRect(Color(0xFF9C6238), Offset(counterLeft, counterTop), Size(counterW, counterH), CornerRadius(11f, 11f))
    for (p in 0..2) {
        val px = counterLeft + 12f + p * ((counterW - 24f) / 3f)
        val pw = ((counterW - 24f) / 3f) - 8f
        drawRoundRect(Color(0xFF87512C), Offset(px, counterTop + 16f), Size(pw, counterH - 26f), CornerRadius(6f, 6f))
        drawRoundRect(Color(0xFFB37648).copy(alpha = 0.35f), Offset(px + 3f, counterTop + 19f), Size(pw - 6f, counterH - 32f), CornerRadius(4f, 4f), Stroke(1.4f))
    }
    // Marble & cream countertop slab with subtle overhang lip
    drawRoundRect(WarmCream, Offset(counterLeft - 6f, counterTop - 5f), Size(counterW + 12f, 14f), CornerRadius(6f, 6f))
    drawLine(Color(0xFFDDCBB2), Offset(counterLeft - 4f, counterTop + 5f), Offset(counterRight + 4f, counterTop + 5f), 2.5f)
    drawRoundRect(StorybookInk, Offset(counterLeft, counterTop), Size(counterW, counterH), CornerRadius(11f, 11f), Stroke(2.2f))
    drawRoundRect(StorybookInk, Offset(counterLeft - 6f, counterTop - 5f), Size(counterW + 12f, 14f), CornerRadius(6f, 6f), Stroke(2f))

    // --- LEFT STATION: ARTISAN BRICK OVEN ---
    val ovenBounce = 1f + sin(state.ovenStation.tapBounce * PI.toFloat()) * 0.08f
    val ovenCx = w * 0.19f
    val ovenBaseY = counterTop - 4f
    val ovenW = w * 0.215f * ovenBounce
    val ovenH = h * 0.125f * ovenBounce
    val hasCopperHood = DecorId.COPPER_OVEN_HOOD in state.ownedDecor

    // Chimney / Copper Hood
    if (hasCopperHood) {
        val hood = Path().apply {
            moveTo(ovenCx - ovenW * 0.22f, ovenBaseY - ovenH * 1.30f)
            lineTo(ovenCx + ovenW * 0.22f, ovenBaseY - ovenH * 1.30f)
            lineTo(ovenCx + ovenW * 0.44f, ovenBaseY - ovenH * 0.84f)
            lineTo(ovenCx - ovenW * 0.44f, ovenBaseY - ovenH * 0.84f)
            close()
        }
        drawPath(hood, Color(0xFFD47642))
        drawLine(Color(0xFFFFCFA0).copy(alpha = 0.55f), Offset(ovenCx - ovenW * 0.12f, ovenBaseY - ovenH * 1.24f), Offset(ovenCx - ovenW * 0.24f, ovenBaseY - ovenH * 0.90f), 4f, StrokeCap.Round)
        drawPath(hood, StorybookInk, style = Stroke(2f, join = StrokeJoin.Round))
    } else {
        drawRoundRect(Color(0xFFB38E6B), Offset(ovenCx - ovenW * 0.14f, ovenBaseY - ovenH * 1.18f), Size(ovenW * 0.28f, ovenH * 0.28f), CornerRadius(3f, 3f))
        drawRoundRect(StorybookInk, Offset(ovenCx - ovenW * 0.14f, ovenBaseY - ovenH * 1.18f), Size(ovenW * 0.28f, ovenH * 0.28f), CornerRadius(3f, 3f), Stroke(1.8f))
    }

    // Brick dome body with subtle stone arch rim
    val domeColor = if (hasCopperHood) Color(0xFFCC7848) else Color(0xFFCFA984)
    drawArc(domeColor, 180f, 180f, true, Offset(ovenCx - ovenW / 2f, ovenBaseY - ovenH), Size(ovenW, ovenH * 2f))
    // Decorative stone bricks along arch rim
    drawArc(Color(0xFFB4855D), 180f, 180f, false, Offset(ovenCx - ovenW * 0.36f, ovenBaseY - ovenH * 0.72f), Size(ovenW * 0.72f, ovenH * 1.44f), style = Stroke(7f))
    drawArc(StorybookInk, 180f, 180f, true, Offset(ovenCx - ovenW / 2f, ovenBaseY - ovenH), Size(ovenW, ovenH * 2f), style = Stroke(2.2f))

    // Warm firebox opening + dancing embers
    val emberGlow = 0.80f + 0.20f * sin(animTime * 7f)
    drawArc(Color(0xFF3A1D12), 180f, 180f, true, Offset(ovenCx - ovenW * 0.30f, ovenBaseY - ovenH * 0.56f), Size(ovenW * 0.60f, ovenH * 1.12f))
    drawArc(Color(0xFFF28E36).copy(alpha = emberGlow), 180f, 180f, true, Offset(ovenCx - ovenW * 0.22f, ovenBaseY - ovenH * 0.38f), Size(ovenW * 0.44f, ovenH * 0.76f))
    drawArc(Color(0xFFFFDE73), 180f, 180f, true, Offset(ovenCx - ovenW * 0.12f, ovenBaseY - ovenH * 0.20f), Size(ovenW * 0.24f, ovenH * 0.40f))

    // Oven station badge placed cleanly ON THE COUNTER FRONT (zero overlap with windows!)
    drawStationBadge(
        center = Offset(ovenCx, counterTop + counterH * 0.52f),
        radius = (w * 0.044f).coerceIn(22f, 34f),
        recipe = state.ovenStation.activeRecipe,
        progress = state.ovenStation.progress,
        stock = state.ovenStation.readyStock,
        maxStock = BakeryEconomy.maxTrayStock(state),
        animTime = animTime,
        badgePaint = badgePaint
    )

    // --- CENTER: ANGLED GLASS PASTRY SHOWCASE ---
    val caseCx = w * 0.455f
    val caseW = w * 0.23f
    val caseH = h * 0.092f
    // Wooden tray base
    drawRoundRect(Color(0xFF8C552E), Offset(caseCx - caseW / 2f, counterTop - 12f), Size(caseW, 9f), CornerRadius(4f, 4f))
    // Glass display case with soft sheen
    drawRoundRect(Color(0xFFEAF5F7).copy(alpha = 0.48f), Offset(caseCx - caseW / 2f, counterTop - caseH - 4f), Size(caseW, caseH), CornerRadius(12f, 12f))
    drawLine(Color.White.copy(alpha = 0.50f), Offset(caseCx - caseW * 0.38f, counterTop - caseH + 5f), Offset(caseCx - caseW * 0.18f, counterTop - 16f), 4f, StrokeCap.Round)
    drawRoundRect(StorybookInk.copy(alpha = 0.58f), Offset(caseCx - caseW / 2f, counterTop - caseH - 4f), Size(caseW, caseH), CornerRadius(12f, 12f), Stroke(1.9f))
    // Showcase unlocked pastries inside the display
    val showcase = BakeryEconomy.unlockedRecipes(state).takeLast(3)
    showcase.forEachIndexed { idx, rec ->
        val slotX = caseCx - caseW * 0.30f + idx * (caseW * 0.30f)
        drawRecipeArt(rec, Offset(slotX, counterTop - caseH * 0.38f), w * 0.026f, animTime)
    }

    // --- RIGHT STATION: ARTISAN ESPRESSO MACHINE ---
    val espBounce = 1f + sin(state.espressoStation.tapBounce * PI.toFloat()) * 0.08f
    val espCx = w * 0.70f
    val espW = w * 0.175f * espBounce
    val espH = h * 0.105f * espBounce
    val espLeft = espCx - espW / 2f
    val espTop = counterTop - espH - 4f

    // Bean hopper on top-left
    val hopper = Path().apply {
        moveTo(espLeft + espW * 0.10f, espTop - 14f)
        lineTo(espLeft + espW * 0.36f, espTop - 14f)
        lineTo(espLeft + espW * 0.30f, espTop)
        lineTo(espLeft + espW * 0.16f, espTop)
        close()
    }
    drawPath(hopper, Color(0xFF5D3A24))
    drawPath(hopper, StorybookInk, style = Stroke(1.6f, join = StrokeJoin.Round))

    // Stacked ceramic mugs on top-right cup warmer
    drawRoundRect(WarmCream, Offset(espLeft + espW * 0.58f, espTop - 11f), Size(espW * 0.16f, 11f), CornerRadius(3f, 3f))
    drawRoundRect(StorybookInk, Offset(espLeft + espW * 0.58f, espTop - 11f), Size(espW * 0.16f, 11f), CornerRadius(3f, 3f), Stroke(1.5f))
    drawRoundRect(Color(0xFFD9A673), Offset(espLeft + espW * 0.76f, espTop - 10f), Size(espW * 0.14f, 10f), CornerRadius(3f, 3f))
    drawRoundRect(StorybookInk, Offset(espLeft + espW * 0.76f, espTop - 10f), Size(espW * 0.14f, 10f), CornerRadius(3f, 3f), Stroke(1.5f))

    // Main sage-enamel & brass body
    drawRoundRect(Color(0xFF557A5E), Offset(espLeft, espTop), Size(espW, espH), CornerRadius(10f, 10f))
    // Brass crown header & pressure gauge dial
    drawRoundRect(Color(0xFFD89A4E), Offset(espLeft + 3f, espTop + 2f), Size(espW - 6f, espH * 0.30f), CornerRadius(7f, 7f))
    drawCircle(WarmCream, espH * 0.10f, Offset(espLeft + espW * 0.22f, espTop + espH * 0.17f))
    drawCircle(StorybookInk, espH * 0.10f, Offset(espLeft + espW * 0.22f, espTop + espH * 0.17f), style = Stroke(1.4f))

    // Brew alcove + chrome drip grate
    drawRoundRect(Color(0xFF352218), Offset(espLeft + espW * 0.14f, espTop + espH * 0.36f), Size(espW * 0.72f, espH * 0.50f), CornerRadius(5f, 5f))
    // Portafilter handle + spout
    drawRect(Color(0xFFC4C8C6), Offset(espCx - espW * 0.14f, espTop + espH * 0.36f), Size(espW * 0.28f, espH * 0.10f))
    drawLine(StorybookInk, Offset(espCx + espW * 0.10f, espTop + espH * 0.42f), Offset(espCx + espW * 0.34f, espTop + espH * 0.50f), 4f, StrokeCap.Round)
    // Steaming ceramic cup under spout
    drawRoundRect(WarmCream, Offset(espCx - espW * 0.12f, espTop + espH * 0.58f), Size(espW * 0.24f, espH * 0.26f), CornerRadius(4f, 4f))
    // Steam wand curl
    val sway = sin(animTime * 3.2f) * 4f
    drawLine(WarmCream.copy(alpha = 0.75f), Offset(espLeft + espW * 0.84f, espTop - 12f), Offset(espLeft + espW * 0.84f + sway, espTop - 28f), 2.8f, StrokeCap.Round)
    // Chrome base tray
    drawRoundRect(Color(0xFFD0C5B4), Offset(espLeft + 4f, espTop + espH - 7f), Size(espW - 8f, 7f), CornerRadius(3f, 3f))
    drawRoundRect(StorybookInk, Offset(espLeft, espTop), Size(espW, espH), CornerRadius(10f, 10f), Stroke(2.2f))

    // Espresso station badge cleanly on counter front
    drawStationBadge(
        center = Offset(espCx, counterTop + counterH * 0.52f),
        radius = (w * 0.044f).coerceIn(22f, 34f),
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
    drawCircle(StorybookInk.copy(alpha = 0.18f), radius + 2f, Offset(center.x, center.y + 3f))
    drawCircle(WarmCream, radius, center)
    drawCircle(Color(0xFFE5D4BC), radius, center, style = Stroke(5f))
    val arcColor = if (stock >= maxStock) Color(0xFF4F7E4D) else HoneyGold
    drawArc(
        color = arcColor,
        startAngle = -90f,
        sweepAngle = if (stock >= maxStock) 360f else progress.coerceIn(0f, 1f) * 360f,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(5f, cap = StrokeCap.Round)
    )
    drawRecipeArt(recipe, center, radius * 0.62f, animTime)

    val pillCenter = Offset(center.x + radius * 0.74f, center.y + radius * 0.68f)
    drawCircle(if (stock > 0) HoneyGold else Color(0xFFD7C6AF), radius * 0.40f, pillCenter)
    drawCircle(StorybookInk, radius * 0.40f, pillCenter, style = Stroke(1.7f))
    badgePaint.textSize = radius * 0.56f
    drawContext.canvas.nativeCanvas.drawText("$stock", pillCenter.x, pillCenter.y + radius * 0.20f, badgePaint)
}

private fun DrawScope.drawTableSet(seatCenter: Offset, radius: Float, isBooth: Boolean) {
    // Cozy curved wooden chair behind the guest
    val chairTop = seatCenter.y - radius * 0.36f
    drawRoundRect(
        color = if (isBooth) Color(0xFFAA4E39) else Color(0xFF8B542F),
        topLeft = Offset(seatCenter.x - radius * 0.54f, chairTop),
        size = Size(radius * 1.08f, radius * 0.72f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = StorybookInk,
        topLeft = Offset(seatCenter.x - radius * 0.54f, chairTop),
        size = Size(radius * 1.08f, radius * 0.72f),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(1.8f)
    )

    // Table positioned slightly in front of guest's lap
    val tableCenter = Offset(seatCenter.x, seatCenter.y + radius * 0.56f)
    drawOval(StorybookInk.copy(alpha = 0.16f), Offset(tableCenter.x - radius * 0.96f, tableCenter.y + radius * 0.40f), Size(radius * 1.92f, radius * 0.38f))
    // Pedestal base
    drawRoundRect(Color(0xFF6B3E21), Offset(tableCenter.x - radius * 0.11f, tableCenter.y + radius * 0.04f), Size(radius * 0.22f, radius * 0.54f), CornerRadius(4f, 4f))
    drawOval(Color(0xFF6B3E21), Offset(tableCenter.x - radius * 0.40f, tableCenter.y + radius * 0.46f), Size(radius * 0.80f, radius * 0.20f))

    // Table surface
    val woodTop = if (isBooth) Color(0xFFC26444) else Color(0xFFBE7F49)
    drawOval(woodTop, Offset(tableCenter.x - radius, tableCenter.y - radius * 0.34f), Size(radius * 2f, radius * 0.68f))
    drawOval(WarmCream.copy(alpha = 0.88f), Offset(tableCenter.x - radius * 0.44f, tableCenter.y - radius * 0.15f), Size(radius * 0.88f, radius * 0.30f))
    drawOval(StorybookInk, Offset(tableCenter.x - radius, tableCenter.y - radius * 0.34f), Size(radius * 2f, radius * 0.68f), style = Stroke(2f))
}

private fun DrawScope.drawGuestAndOrder(w: Float, h: Float, guest: CafeGuest, animTime: Float) {
    val gx = w * guest.x
    val gy = h * guest.y
    val critterScale = (w * 0.068f).coerceIn(30f, 48f)

    drawRegularCritter(
        regular = guest.regularId,
        center = Offset(gx, gy),
        scale = critterScale,
        animTime = animTime,
        happyEating = guest.stage == GuestStage.EATING,
        walking = guest.stage == GuestStage.ENTERING || guest.stage == GuestStage.LEAVING
    )

    if (guest.stage == GuestStage.EATING) {
        drawRecipeArt(guest.wantedRecipe, Offset(gx, gy + critterScale * 0.78f), critterScale * 0.42f, animTime)
        val heartFloat = sin(animTime * 4f + guest.id) * 4f
        drawHeartIcon(Offset(gx + critterScale * 0.58f, gy - critterScale * 0.82f + heartFloat), critterScale * 0.22f)
    }

    if (guest.stage == GuestStage.WAITING) {
        val bob = sin(animTime * 4f + guest.id) * 3.5f
        val bubbleR = (w * 0.056f).coerceIn(26f, 40f)
        val bc = Offset(gx, gy - critterScale * 1.65f + bob)

        drawCircle(WarmCream, 4.5f, Offset(gx, bc.y + bubbleR + 8f))
        drawCircle(StorybookInk, 4.5f, Offset(gx, bc.y + bubbleR + 8f), style = Stroke(1.5f))

        drawCircle(StorybookInk.copy(alpha = 0.14f), bubbleR + 1f, Offset(bc.x, bc.y + 3f))
        drawCircle(WarmCream, bubbleR, bc)
        val patienceFrac = (guest.patienceRemaining / guest.maxPatience).coerceIn(0f, 1f)
        val ringColor = if (patienceFrac > 0.35f) Color(0xFF4F7E4D) else HoneyGold
        drawArc(
            color = ringColor,
            startAngle = -90f,
            sweepAngle = patienceFrac * 360f,
            useCenter = false,
            topLeft = Offset(bc.x - bubbleR, bc.y - bubbleR),
            size = Size(bubbleR * 2f, bubbleR * 2f),
            style = Stroke(4f, cap = StrokeCap.Round)
        )
        drawCircle(StorybookInk, bubbleR, bc, style = Stroke(1.7f))

        drawRecipeArt(guest.wantedRecipe, bc, bubbleR * 0.62f, animTime)

        if (guest.isFavoriteOrder) {
            drawStarSparkle(Offset(bc.x + bubbleR * 0.72f, bc.y - bubbleR * 0.68f), bubbleR * 0.32f, Color(0xFFFFD54F))
        }
    }
}

private fun DrawScope.drawDroppedTip(w: Float, h: Float, tip: DroppedTip, animTime: Float) {
    val tx = w * tip.x
    val ty = h * tip.y + sin(animTime * 4.5f + tip.id) * 3f
    val r = (w * 0.032f).coerceIn(14f, 22f)
    val pulse = 0.65f + 0.35f * sin(animTime * 5.2f + tip.id)
    drawCircle(Color(0xFFFFDF73).copy(alpha = 0.35f * pulse), r * 1.50f, Offset(tx, ty))
    drawAcornIcon(Offset(tx, ty), r)
    drawStarSparkle(Offset(tx + r * 0.74f, ty - r * 0.74f), r * 0.42f * pulse, Color(0xFFFFF8D6))
}

private fun DrawScope.drawSceneLighting(
    w: Float,
    h: Float,
    nightFactor: Float,
    isRaining: Boolean,
    isRushActive: Boolean,
    animTime: Float
) {
    if (nightFactor < 0.45f && !isRaining) {
        val beamAlpha = (0.12f * (1f - nightFactor * 2f)).coerceAtLeast(0f)
        for (startX in listOf(w * 0.12f, w * 0.56f)) {
            val beam = Path().apply {
                moveTo(startX, h * 0.22f)
                lineTo(startX + w * 0.22f, h * 0.22f)
                lineTo(startX + w * 0.36f, h * 0.96f)
                lineTo(startX + w * 0.04f, h * 0.96f)
                close()
            }
            drawPath(
                beam,
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF1C7).copy(alpha = beamAlpha), Color.Transparent),
                    h * 0.22f,
                    h * 0.96f
                )
            )
        }
    }

    if (nightFactor > 0.2f) {
        drawRect(
            color = Color(0xFF1F1B33).copy(alpha = nightFactor * 0.20f),
            topLeft = Offset.Zero,
            size = Size(w, h)
        )
    }

    if (isRushActive) {
        val pulse = 0.10f + 0.07f * sin(animTime * 5.5f)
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
