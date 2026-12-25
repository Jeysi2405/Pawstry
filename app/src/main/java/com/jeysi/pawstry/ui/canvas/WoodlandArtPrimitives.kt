package com.jeysi.pawstry.ui.canvas

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.jeysi.pawstry.model.DecorId
import com.jeysi.pawstry.model.HelperId
import com.jeysi.pawstry.model.RecipeId
import com.jeysi.pawstry.model.RegularId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val StorybookInk = Color(0xFF422819)
val WarmCream = Color(0xFFFFF6E7)
val HoneyGold = Color(0xFFE8A938)
val BlushPink = Color(0xFFE8867A)
val CozyHeartRed = Color(0xFFD95A4B)

/**
 * Handcrafted 2D stylized vector artwork for every bakery recipe, woodland staff member,
 * woodland regular guest, dÃ©cor icon, and currency emblem in Pawstry.
 */
object WoodlandArtPrimitives {

    fun DrawScope.drawAcornIcon(center: Offset, radius: Float) {
        val strokeW = (radius * 0.14f).coerceAtLeast(1.4f)
        // Acorn nut body
        val bodyPath = Path().apply {
            moveTo(center.x - radius * 0.62f, center.y - radius * 0.12f)
            cubicTo(
                center.x - radius * 0.68f, center.y + radius * 0.62f,
                center.x - radius * 0.22f, center.y + radius * 0.96f,
                center.x, center.y + radius * 1.02f
            )
            cubicTo(
                center.x + radius * 0.22f, center.y + radius * 0.96f,
                center.x + radius * 0.68f, center.y + radius * 0.62f,
                center.x + radius * 0.62f, center.y - radius * 0.12f
            )
            close()
        }
        drawPath(bodyPath, Color(0xFFE5A435))
        // Highlight sheen on nut
        drawOval(
            color = Color(0xFFFFDE8A),
            topLeft = Offset(center.x - radius * 0.36f, center.y + radius * 0.04f),
            size = Size(radius * 0.28f, radius * 0.44f)
        )
        drawPath(bodyPath, StorybookInk, style = Stroke(strokeW, join = StrokeJoin.Round))

        // Textured cap
        val capRect = Size(radius * 1.56f, radius * 0.72f)
        val capTopLeft = Offset(center.x - capRect.width / 2f, center.y - radius * 0.64f)
        drawRoundRect(
            color = Color(0xFF8C532B),
            topLeft = capTopLeft,
            size = capRect,
            cornerRadius = CornerRadius(radius * 0.38f, radius * 0.38f)
        )
        drawRoundRect(
            color = StorybookInk,
            topLeft = capTopLeft,
            size = capRect,
            cornerRadius = CornerRadius(radius * 0.38f, radius * 0.38f),
            style = Stroke(strokeW)
        )

        // Little top stem
        drawLine(
            color = StorybookInk,
            start = Offset(center.x, center.y - radius * 0.64f),
            end = Offset(center.x + radius * 0.16f, center.y - radius * 1.0f),
            strokeWidth = strokeW * 1.3f,
            cap = StrokeCap.Round
        )
    }

    fun DrawScope.drawHeartIcon(center: Offset, radius: Float, color: Color = CozyHeartRed) {
        val path = Path().apply {
            moveTo(center.x, center.y + radius * 0.85f)
            cubicTo(
                center.x - radius * 1.15f, center.y + radius * 0.15f,
                center.x - radius * 1.05f, center.y - radius * 0.85f,
                center.x, center.y - radius * 0.25f
            )
            cubicTo(
                center.x + radius * 1.05f, center.y - radius * 0.85f,
                center.x + radius * 1.15f, center.y + radius * 0.15f,
                center.x, center.y + radius * 0.85f
            )
            close()
        }
        drawPath(path, color)
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = radius * 0.18f,
            center = Offset(center.x - radius * 0.36f, center.y - radius * 0.25f)
        )
    }

    fun DrawScope.drawRecipeArt(recipe: RecipeId, center: Offset, radius: Float, animPhase: Float = 0f) {
        val strokeW = (radius * 0.11f).coerceAtLeast(1.3f)
        val main = Color(recipe.accentHex)
        val sub = Color(recipe.secondaryHex)

        // Subtle warm plate shadow beneath every treat
        drawOval(
            color = StorybookInk.copy(alpha = 0.14f),
            topLeft = Offset(center.x - radius * 0.82f, center.y + radius * 0.48f),
            size = Size(radius * 1.64f, radius * 0.36f)
        )

        when (recipe) {
            RecipeId.BUTTER_CROISSANT -> {
                val path = Path().apply {
                    moveTo(center.x - radius * 0.88f, center.y + radius * 0.34f)
                    cubicTo(
                        center.x - radius * 0.82f, center.y - radius * 0.48f,
                        center.x - radius * 0.28f, center.y - radius * 0.64f,
                        center.x, center.y - radius * 0.62f
                    )
                    cubicTo(
                        center.x + radius * 0.28f, center.y - radius * 0.64f,
                        center.x + radius * 0.82f, center.y - radius * 0.48f,
                        center.x + radius * 0.88f, center.y + radius * 0.34f
                    )
                    cubicTo(
                        center.x + radius * 0.62f, center.y + radius * 0.56f,
                        center.x + radius * 0.34f, center.y + radius * 0.22f,
                        center.x, center.y + radius * 0.22f
                    )
                    cubicTo(
                        center.x - radius * 0.34f, center.y + radius * 0.22f,
                        center.x - radius * 0.62f, center.y + radius * 0.56f,
                        center.x - radius * 0.88f, center.y + radius * 0.34f
                    )
                    close()
                }
                drawPath(path, main)
                drawOval(
                    color = sub,
                    topLeft = Offset(center.x - radius * 0.32f, center.y - radius * 0.48f),
                    size = Size(radius * 0.64f, radius * 0.36f)
                )
                drawPath(path, StorybookInk, style = Stroke(strokeW, join = StrokeJoin.Round))
                // Flaky crease lines
                drawLine(StorybookInk, Offset(center.x - radius * 0.36f, center.y - radius * 0.46f), Offset(center.x - radius * 0.42f, center.y + radius * 0.24f), strokeW, StrokeCap.Round)
                drawLine(StorybookInk, Offset(center.x + radius * 0.36f, center.y - radius * 0.46f), Offset(center.x + radius * 0.42f, center.y + radius * 0.24f), strokeW, StrokeCap.Round)
            }

            RecipeId.WOODLAND_DRIP, RecipeId.MAPLE_OAT_LATTE, RecipeId.SPICED_CHAI_STEAM -> {
                // Mug handle
                drawArc(
                    color = StorybookInk,
                    startAngle = -75f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(center.x + radius * 0.30f, center.y - radius * 0.14f),
                    size = Size(radius * 0.52f, radius * 0.54f),
                    style = Stroke(strokeW * 1.6f, cap = StrokeCap.Round)
                )
                // Mug body
                val mugBody = Size(radius * 1.12f, radius * 0.96f)
                val mugTop = Offset(center.x - radius * 0.62f, center.y - radius * 0.32f)
                val cupColor = when (recipe) {
                    RecipeId.WOODLAND_DRIP -> Color(0xFFC9734B)
                    RecipeId.MAPLE_OAT_LATTE -> WarmCream
                    else -> Color(0xFF8C5335)
                }
                drawRoundRect(cupColor, mugTop, mugBody, CornerRadius(radius * 0.22f, radius * 0.22f))
                drawRoundRect(StorybookInk, mugTop, mugBody, CornerRadius(radius * 0.22f, radius * 0.22f), Stroke(strokeW))
                // Liquid top surface
                drawOval(
                    color = main,
                    topLeft = Offset(mugTop.x + radius * 0.08f, mugTop.y - radius * 0.12f),
                    size = Size(mugBody.width - radius * 0.16f, radius * 0.28f)
                )
                // Foam latte heart / cinnamon swirl
                if (recipe == RecipeId.MAPLE_OAT_LATTE) {
                    drawHeartIcon(Offset(center.x - radius * 0.06f, mugTop.y + radius * 0.02f), radius * 0.13f, sub)
                } else if (recipe == RecipeId.SPICED_CHAI_STEAM) {
                    drawOval(
                        color = sub,
                        topLeft = Offset(mugTop.x + radius * 0.14f, mugTop.y - radius * 0.18f),
                        size = Size(mugBody.width - radius * 0.28f, radius * 0.24f)
                    )
                    drawCircle(Color(0xFF9C4E2B), radius * 0.07f, Offset(center.x - radius * 0.06f, mugTop.y - radius * 0.07f))
                }
                // Animated curling steam
                val sway = sin(animPhase * 2.5f) * radius * 0.08f
                for (i in -1..1) {
                    val sx = center.x - radius * 0.06f + i * radius * 0.24f
                    val steamPath = Path().apply {
                        moveTo(sx, center.y - radius * 0.44f)
                        quadraticTo(sx + sway, center.y - radius * 0.66f, sx - sway * 0.6f, center.y - radius * 0.88f)
                    }
                    drawPath(steamPath, WarmCream.copy(alpha = 0.85f), style = Stroke(strokeW * 0.9f, cap = StrokeCap.Round))
                }
            }

            RecipeId.HONEY_CINNAMON_ROLL -> {
                drawCircle(main, radius * 0.68f, Offset(center.x, center.y + radius * 0.02f))
                drawCircle(StorybookInk, radius * 0.68f, Offset(center.x, center.y + radius * 0.02f), style = Stroke(strokeW))
                // Cinnamon spiral
                drawArc(StorybookInk, 20f, 270f, false, Offset(center.x - radius * 0.42f, center.y - radius * 0.40f), Size(radius * 0.84f, radius * 0.84f), style = Stroke(strokeW * 0.95f, cap = StrokeCap.Round))
                drawArc(StorybookInk, 120f, 240f, false, Offset(center.x - radius * 0.22f, center.y - radius * 0.20f), Size(radius * 0.44f, radius * 0.44f), style = Stroke(strokeW * 0.85f, cap = StrokeCap.Round))
                // Creamy honey glaze drizzle
                val glaze = Path().apply {
                    moveTo(center.x - radius * 0.44f, center.y - radius * 0.34f)
                    quadraticTo(center.x - radius * 0.1f, center.y - radius * 0.56f, center.x + radius * 0.32f, center.y - radius * 0.26f)
                    quadraticTo(center.x + radius * 0.14f, center.y + radius * 0.08f, center.x - radius * 0.28f, center.y - radius * 0.06f)
                    close()
                }
                drawPath(glaze, sub.copy(alpha = 0.92f))
            }

            RecipeId.WILD_BERRY_TART -> {
                // Scalloped golden tart shell
                val shell = Path().apply {
                    moveTo(center.x - radius * 0.78f, center.y - radius * 0.06f)
                    lineTo(center.x - radius * 0.62f, center.y + radius * 0.52f)
                    lineTo(center.x + radius * 0.62f, center.y + radius * 0.52f)
                    lineTo(center.x + radius * 0.78f, center.y - radius * 0.06f)
                    close()
                }
                drawPath(shell, sub)
                drawPath(shell, StorybookInk, style = Stroke(strokeW, join = StrokeJoin.Round))
                // Berry filling & glossy woodland berries
                drawOval(main, Offset(center.x - radius * 0.72f, center.y - radius * 0.30f), Size(radius * 1.44f, radius * 0.46f))
                val berries = listOf(
                    Offset(-0.34f, -0.14f) to Color(0xFF7D274D),
                    Offset(0.0f, -0.24f) to Color(0xFFD63B59),
                    Offset(0.34f, -0.12f) to Color(0xFF563B7A),
                    Offset(-0.16f, -0.02f) to Color(0xFFD63B59),
                    Offset(0.18f, -0.03f) to Color(0xFF7D274D)
                )
                for ((off, col) in berries) {
                    val bc = Offset(center.x + off.x * radius, center.y + off.y * radius)
                    drawCircle(col, radius * 0.21f, bc)
                    drawCircle(StorybookInk, radius * 0.21f, bc, style = Stroke(strokeW * 0.7f))
                    drawCircle(Color.White.copy(alpha = 0.6f), radius * 0.055f, Offset(bc.x - radius * 0.06f, bc.y - radius * 0.06f))
                }
                // Tiny mint leaf
                drawOval(Color(0xFF5F9153), Offset(center.x + radius * 0.08f, center.y - radius * 0.50f), Size(radius * 0.36f, radius * 0.18f))
            }

            RecipeId.MATCHA_CREAM_ROLL -> {
                // Swiss roll green tea sponge
                drawCircle(main, radius * 0.66f, Offset(center.x, center.y + radius * 0.02f))
                drawCircle(sub, radius * 0.48f, Offset(center.x, center.y + radius * 0.02f))
                drawArc(main, 0f, 300f, false, Offset(center.x - radius * 0.30f, center.y - radius * 0.28f), Size(radius * 0.60f, radius * 0.60f), style = Stroke(radius * 0.16f, cap = StrokeCap.Round))
                drawCircle(StorybookInk, radius * 0.66f, Offset(center.x, center.y + radius * 0.02f), style = Stroke(strokeW))
                // Whipped cream rosette on top
                drawCircle(WarmCream, radius * 0.22f, Offset(center.x, center.y - radius * 0.62f))
                drawCircle(StorybookInk, radius * 0.22f, Offset(center.x, center.y - radius * 0.62f), style = Stroke(strokeW * 0.8f))
            }

            RecipeId.CHESTNUT_SCONE -> {
                val scone = Path().apply {
                    moveTo(center.x, center.y - radius * 0.64f)
                    lineTo(center.x + radius * 0.78f, center.y + radius * 0.44f)
                    lineTo(center.x - radius * 0.78f, center.y + radius * 0.44f)
                    close()
                }
                drawPath(scone, sub)
                drawPath(scone, StorybookInk, style = Stroke(strokeW, join = StrokeJoin.Round))
                // Roasted chestnut chunks & butter pat
                drawCircle(main, radius * 0.13f, Offset(center.x - radius * 0.22f, center.y + radius * 0.16f))
                drawCircle(main, radius * 0.12f, Offset(center.x + radius * 0.24f, center.y + radius * 0.18f))
                drawCircle(main, radius * 0.11f, Offset(center.x + radius * 0.02f, center.y - radius * 0.16f))
                drawRoundRect(
                    color = Color(0xFFFFE58A),
                    topLeft = Offset(center.x - radius * 0.22f, center.y - radius * 0.06f),
                    size = Size(radius * 0.44f, radius * 0.24f),
                    cornerRadius = CornerRadius(radius * 0.08f, radius * 0.08f)
                )
            }

            RecipeId.GOLDEN_BRIOCHE -> {
                // Braided golden dome loaf
                drawOval(main, Offset(center.x - radius * 0.82f, center.y - radius * 0.36f), Size(radius * 1.64f, radius * 0.90f))
                drawOval(sub, Offset(center.x - radius * 0.56f, center.y - radius * 0.24f), Size(radius * 1.12f, radius * 0.42f))
                drawOval(StorybookInk, Offset(center.x - radius * 0.82f, center.y - radius * 0.36f), Size(radius * 1.64f, radius * 0.90f), style = Stroke(strokeW))
                // Braid score marks
                for (i in -1..1) {
                    val sx = center.x + i * radius * 0.36f
                    drawLine(StorybookInk, Offset(sx - radius * 0.12f, center.y - radius * 0.22f), Offset(sx + radius * 0.12f, center.y + radius * 0.16f), strokeW, StrokeCap.Round)
                }
            }

            RecipeId.STARLIGHT_MILLE_FEUILLE -> {
                // Triple layered puff pastry & vanilla bean custard
                val w = radius * 1.48f
                val layerH = radius * 0.24f
                val left = center.x - w / 2f
                val colors = listOf(main, WarmCream, main, WarmCream, Color(0xFF7B5799))
                for (idx in colors.indices) {
                    val topY = center.y + radius * 0.34f - idx * (layerH * 0.82f)
                    drawRoundRect(
                        color = colors[idx],
                        topLeft = Offset(left, topY),
                        size = Size(w, layerH),
                        cornerRadius = CornerRadius(radius * 0.09f, radius * 0.09f)
                    )
                    drawRoundRect(
                        color = StorybookInk,
                        topLeft = Offset(left, topY),
                        size = Size(w, layerH),
                        cornerRadius = CornerRadius(radius * 0.09f, radius * 0.09f),
                        style = Stroke(strokeW * 0.85f)
                    )
                }
                // Tiny golden starlight sugar sparkle on top
                drawStarSparkle(Offset(center.x, center.y - radius * 0.62f), radius * 0.24f, Color(0xFFFFE57F))
            }
        }
    }

    fun DrawScope.drawStarSparkle(center: Offset, radius: Float, color: Color) {
        val path = Path().apply {
            moveTo(center.x, center.y - radius)
            quadraticTo(center.x, center.y, center.x + radius, center.y)
            quadraticTo(center.x, center.y, center.x, center.y + radius)
            quadraticTo(center.x, center.y, center.x - radius, center.y)
            quadraticTo(center.x, center.y, center.x, center.y - radius)
            close()
        }
        drawPath(path, color)
    }

    /**
     * Draws one of the 5 adorable animated woodland cafÃ© staff members (Pip, Mochi, Bramble, Willow, Otis).
     */
    fun DrawScope.drawHelperCritter(
        helper: HelperId,
        center: Offset,
        scale: Float,
        animTime: Float,
        portraitMode: Boolean = false
    ) {
        val bob = if (portraitMode) 0f else sin(animTime * 3.6f + helper.ordinal * 1.3f) * scale * 0.06f
        val cy = center.y + bob
        val r = scale
        val strokeW = (r * 0.09f).coerceAtLeast(1.4f)
        val coat = Color(helper.primaryColorHex)
        val accent = Color(helper.accentColorHex)

        // Torso / cozy apron
        drawRoundRect(
            color = coat,
            topLeft = Offset(center.x - r * 0.56f, cy + r * 0.16f),
            size = Size(r * 1.12f, r * 0.82f),
            cornerRadius = CornerRadius(r * 0.42f, r * 0.42f)
        )
        drawRoundRect(
            color = accent,
            topLeft = Offset(center.x - r * 0.38f, cy + r * 0.34f),
            size = Size(r * 0.76f, r * 0.62f),
            cornerRadius = CornerRadius(r * 0.22f, r * 0.22f)
        )
        drawRoundRect(
            color = StorybookInk,
            topLeft = Offset(center.x - r * 0.56f, cy + r * 0.16f),
            size = Size(r * 1.12f, r * 0.82f),
            cornerRadius = CornerRadius(r * 0.42f, r * 0.42f),
            style = Stroke(strokeW)
        )

        // Species ears
        when (helper) {
            HelperId.PIP_FOX, HelperId.MOCHI_CAT -> {
                // Pointed fox/cat ears
                for (dir in listOf(-1f, 1f)) {
                    val ear = Path().apply {
                        moveTo(center.x + dir * r * 0.14f, cy - r * 0.48f)
                        lineTo(center.x + dir * r * 0.58f, cy - r * 0.94f)
                        lineTo(center.x + dir * r * 0.64f, cy - r * 0.24f)
                        close()
                    }
                    drawPath(ear, coat)
                    drawPath(ear, StorybookInk, style = Stroke(strokeW, join = StrokeJoin.Round))
                    drawCircle(BlushPink.copy(alpha = 0.65f), r * 0.11f, Offset(center.x + dir * r * 0.44f, cy - r * 0.56f))
                }
            }
            HelperId.OTIS_BEAR, HelperId.BRAMBLE_HEDGEHOG -> {
                // Round woodland ears
                for (dir in listOf(-1f, 1f)) {
                    val ec = Offset(center.x + dir * r * 0.48f, cy - r * 0.54f)
                    drawCircle(coat, r * 0.24f, ec)
                    drawCircle(accent, r * 0.12f, ec)
                    drawCircle(StorybookInk, r * 0.24f, ec, style = Stroke(strokeW))
                }
                if (helper == HelperId.BRAMBLE_HEDGEHOG) {
                    // Spiky soft quills halo behind head
                    for (angleDeg in -145..(-35) step 22) {
                        val rad = angleDeg * PI / 180.0
                        val qx = center.x + (cos(rad) * r * 0.72f).toFloat()
                        val qy = cy - r * 0.14f + (sin(rad) * r * 0.68f).toFloat()
                        drawCircle(Color(0xFF5F402B), r * 0.17f, Offset(qx, qy))
                    }
                }
            }
            HelperId.WILLOW_OWL -> {
                // Soft feathered ear tufts
                for (dir in listOf(-1f, 1f)) {
                    val tuft = Path().apply {
                        moveTo(center.x + dir * r * 0.24f, cy - r * 0.56f)
                        lineTo(center.x + dir * r * 0.56f, cy - r * 0.82f)
                        lineTo(center.x + dir * r * 0.58f, cy - r * 0.42f)
                        close()
                    }
                    drawPath(tuft, accent)
                    drawPath(tuft, StorybookInk, style = Stroke(strokeW, join = StrokeJoin.Round))
                }
            }
        }

        // Round storybook head
        val headCenter = Offset(center.x, cy - r * 0.18f)
        drawOval(coat, Offset(headCenter.x - r * 0.64f, headCenter.y - r * 0.54f), Size(r * 1.28f, r * 1.06f))

        // Species facial markings
        when (helper) {
            HelperId.PIP_FOX -> {
                // White fox cheeks
                drawOval(WarmCream, Offset(headCenter.x - r * 0.58f, headCenter.y - r * 0.04f), Size(r * 1.16f, r * 0.54f))
                // Puffy white chef toque hat!
                drawCircle(WarmCream, r * 0.26f, Offset(headCenter.x, headCenter.y - r * 0.78f))
                drawCircle(WarmCream, r * 0.20f, Offset(headCenter.x - r * 0.22f, headCenter.y - r * 0.70f))
                drawCircle(WarmCream, r * 0.20f, Offset(headCenter.x + r * 0.22f, headCenter.y - r * 0.70f))
                drawRoundRect(WarmCream, Offset(headCenter.x - r * 0.30f, headCenter.y - r * 0.64f), Size(r * 0.60f, r * 0.22f), CornerRadius(r * 0.08f, r * 0.08f))
                drawRoundRect(StorybookInk, Offset(headCenter.x - r * 0.30f, headCenter.y - r * 0.64f), Size(r * 0.60f, r * 0.22f), CornerRadius(r * 0.08f, r * 0.08f), Stroke(strokeW * 0.85f))
            }
            HelperId.MOCHI_CAT -> {
                // Ginger calico patch on ear/forehead
                drawOval(Color(0xFFD97D42), Offset(headCenter.x + r * 0.06f, headCenter.y - r * 0.52f), Size(r * 0.46f, r * 0.36f))
            }
            HelperId.WILLOW_OWL -> {
                // Heart-shaped pale barn-owl facial disc
                drawOval(WarmCream, Offset(headCenter.x - r * 0.48f, headCenter.y - r * 0.34f), Size(r * 0.96f, r * 0.74f))
            }
            HelperId.OTIS_BEAR, HelperId.BRAMBLE_HEDGEHOG -> {
                // Soft snout oval
                drawOval(accent, Offset(headCenter.x - r * 0.26f, headCenter.y - r * 0.04f), Size(r * 0.52f, r * 0.38f))
            }
        }

        drawOval(StorybookInk, Offset(headCenter.x - r * 0.64f, headCenter.y - r * 0.54f), Size(r * 1.28f, r * 1.06f), style = Stroke(strokeW))

        // Expressive eyes (periodic blink!)
        val blink = !portraitMode && ((animTime + helper.ordinal * 1.7f) % 4.2f) > 4.05f
        for (dir in listOf(-1f, 1f)) {
            val ex = headCenter.x + dir * r * 0.24f
            val ey = headCenter.y - r * 0.04f
            if (blink) {
                drawLine(StorybookInk, Offset(ex - r * 0.09f, ey), Offset(ex + r * 0.09f, ey), strokeW, StrokeCap.Round)
            } else {
                drawCircle(StorybookInk, r * 0.085f, Offset(ex, ey))
                drawCircle(Color.White, r * 0.03f, Offset(ex - r * 0.025f, ey - r * 0.03f))
            }
            // Rosy cheeks
            drawOval(BlushPink.copy(alpha = 0.55f), Offset(ex + dir * r * 0.06f - r * 0.12f, ey + r * 0.10f), Size(r * 0.22f, r * 0.12f))
        }

        // Cute nose / beak
        if (helper == HelperId.WILLOW_OWL) {
            val beak = Path().apply {
                moveTo(headCenter.x - r * 0.10f, headCenter.y + r * 0.05f)
                lineTo(headCenter.x + r * 0.10f, headCenter.y + r * 0.05f)
                lineTo(headCenter.x, headCenter.y + r * 0.22f)
                close()
            }
            drawPath(beak, HoneyGold)
            drawPath(beak, StorybookInk, style = Stroke(strokeW * 0.7f, join = StrokeJoin.Round))
        } else {
            drawOval(StorybookInk, Offset(headCenter.x - r * 0.09f, headCenter.y + r * 0.04f), Size(r * 0.18f, r * 0.12f))
        }
    }

    /**
     * Draws one of the 8 adorable woodland cafÃ© regulars (Fern, Barnaby, Hazel, Clover, Maple, Toby, Luna, Biscuit).
     */
    fun DrawScope.drawRegularCritter(
        regular: RegularId,
        center: Offset,
        scale: Float,
        animTime: Float,
        happyEating: Boolean = false,
        walking: Boolean = false
    ) {
        val walkBounce = if (walking) kotlin.math.abs(sin(animTime * 9.5f)) * scale * 0.16f else sin(animTime * 2.8f + regular.ordinal) * scale * 0.04f
        val cy = center.y - walkBounce
        val r = scale
        val strokeW = (r * 0.09f).coerceAtLeast(1.3f)
        val coat = Color(regular.coatHex)
        val belly = Color(regular.bellyHex)
        val scarf = Color(regular.scarfHex)

        // Drop shadow under guest
        drawOval(
            color = StorybookInk.copy(alpha = 0.16f),
            topLeft = Offset(center.x - r * 0.62f, center.y + r * 0.72f),
            size = Size(r * 1.24f, r * 0.28f)
        )

        // Torso
        drawRoundRect(
            color = coat,
            topLeft = Offset(center.x - r * 0.52f, cy + r * 0.16f),
            size = Size(r * 1.04f, r * 0.70f),
            cornerRadius = CornerRadius(r * 0.36f, r * 0.36f)
        )
        drawOval(belly, Offset(center.x - r * 0.30f, cy + r * 0.30f), Size(r * 0.60f, r * 0.46f))
        drawRoundRect(
            color = StorybookInk,
            topLeft = Offset(center.x - r * 0.52f, cy + r * 0.16f),
            size = Size(r * 1.04f, r * 0.70f),
            cornerRadius = CornerRadius(r * 0.36f, r * 0.36f),
            style = Stroke(strokeW)
        )

        // Cozy knitted scarf around neck
        drawRoundRect(
            color = scarf,
            topLeft = Offset(center.x - r * 0.50f, cy + r * 0.16f),
            size = Size(r * 1.0f, r * 0.22f),
            cornerRadius = CornerRadius(r * 0.11f, r * 0.11f)
        )
        drawRoundRect(
            color = scarf,
            topLeft = Offset(center.x + r * 0.14f, cy + r * 0.28f),
            size = Size(r * 0.20f, r * 0.34f),
            cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
        )
        drawRoundRect(
            color = StorybookInk,
            topLeft = Offset(center.x - r * 0.50f, cy + r * 0.16f),
            size = Size(r * 1.0f, r * 0.22f),
            cornerRadius = CornerRadius(r * 0.11f, r * 0.11f),
            style = Stroke(strokeW * 0.85f)
        )

        val headCenter = Offset(center.x, cy - r * 0.18f)

        // Species ears / antlers
        when (regular) {
            RegularId.FERN_BUNNY -> {
                for (dir in listOf(-1f, 1f)) {
                    drawOval(coat, Offset(headCenter.x + dir * r * 0.26f - r * 0.16f, headCenter.y - r * 1.04f), Size(r * 0.32f, r * 0.74f))
                    drawOval(BlushPink.copy(alpha = 0.6f), Offset(headCenter.x + dir * r * 0.26f - r * 0.08f, headCenter.y - r * 0.92f), Size(r * 0.16f, r * 0.48f))
                    drawOval(StorybookInk, Offset(headCenter.x + dir * r * 0.26f - r * 0.16f, headCenter.y - r * 1.04f), Size(r * 0.32f, r * 0.74f), style = Stroke(strokeW))
                }
            }
            RegularId.CLOVER_DEER -> {
                for (dir in listOf(-1f, 1f)) {
                    // Little antlers
                    drawLine(Color(0xFF7B5032), Offset(headCenter.x + dir * r * 0.18f, headCenter.y - r * 0.46f), Offset(headCenter.x + dir * r * 0.32f, headCenter.y - r * 0.92f), strokeW * 1.2f, StrokeCap.Round)
                    drawLine(Color(0xFF7B5032), Offset(headCenter.x + dir * r * 0.26f, headCenter.y - r * 0.70f), Offset(headCenter.x + dir * r * 0.42f, headCenter.y - r * 0.78f), strokeW, StrokeCap.Round)
                    // Soft ears
                    drawOval(coat, Offset(headCenter.x + dir * r * 0.56f - r * 0.18f, headCenter.y - r * 0.52f), Size(r * 0.36f, r * 0.22f))
                }
            }
            RegularId.TOBY_FROG -> {
                // Big cheerful frog eye bumps on top
                for (dir in listOf(-1f, 1f)) {
                    val bc = Offset(headCenter.x + dir * r * 0.34f, headCenter.y - r * 0.46f)
                    drawCircle(coat, r * 0.24f, bc)
                    drawCircle(StorybookInk, r * 0.24f, bc, style = Stroke(strokeW))
                }
            }
            RegularId.HAZEL_SQUIRREL, RegularId.BISCUIT_SHIBA, RegularId.MAPLE_RACCOON, RegularId.LUNA_OWL -> {
                for (dir in listOf(-1f, 1f)) {
                    val ear = Path().apply {
                        moveTo(headCenter.x + dir * r * 0.16f, headCenter.y - r * 0.44f)
                        lineTo(headCenter.x + dir * r * 0.54f, headCenter.y - r * 0.84f)
                        lineTo(headCenter.x + dir * r * 0.58f, headCenter.y - r * 0.22f)
                        close()
                    }
                    drawPath(ear, coat)
                    drawPath(ear, StorybookInk, style = Stroke(strokeW, join = StrokeJoin.Round))
                }
            }
            RegularId.BARNABY_BEAR -> {
                for (dir in listOf(-1f, 1f)) {
                    val ec = Offset(headCenter.x + dir * r * 0.46f, headCenter.y - r * 0.48f)
                    drawCircle(coat, r * 0.22f, ec)
                    drawCircle(belly, r * 0.11f, ec)
                    drawCircle(StorybookInk, r * 0.22f, ec, style = Stroke(strokeW))
                }
            }
        }

        // Head
        drawOval(coat, Offset(headCenter.x - r * 0.60f, headCenter.y - r * 0.50f), Size(r * 1.20f, r * 0.98f))

        // Special face mask / markings
        if (regular == RegularId.MAPLE_RACCOON) {
            drawRoundRect(Color(0xFF474240), Offset(headCenter.x - r * 0.48f, headCenter.y - r * 0.16f), Size(r * 0.96f, r * 0.28f), CornerRadius(r * 0.14f, r * 0.14f))
        } else if (regular == RegularId.BISCUIT_SHIBA || regular == RegularId.LUNA_OWL) {
            drawOval(belly, Offset(headCenter.x - r * 0.48f, headCenter.y - r * 0.10f), Size(r * 0.96f, r * 0.52f))
        } else {
            drawOval(belly, Offset(headCenter.x - r * 0.24f, headCenter.y - r * 0.02f), Size(r * 0.48f, r * 0.34f))
        }

        drawOval(StorybookInk, Offset(headCenter.x - r * 0.60f, headCenter.y - r * 0.50f), Size(r * 1.20f, r * 0.98f), style = Stroke(strokeW))

        // Eyes & happy eating expression!
        val eyeY = if (regular == RegularId.TOBY_FROG) headCenter.y - r * 0.46f else headCenter.y - r * 0.04f
        val eyeSpread = if (regular == RegularId.TOBY_FROG) 0.34f else 0.23f
        for (dir in listOf(-1f, 1f)) {
            val ex = headCenter.x + dir * r * eyeSpread
            if (happyEating) {
                // Happy upturned '^ ^' closed smile eyes!
                drawArc(
                    color = StorybookInk,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(ex - r * 0.12f, eyeY - r * 0.08f),
                    size = Size(r * 0.24f, r * 0.18f),
                    style = Stroke(strokeW * 1.05f, cap = StrokeCap.Round)
                )
            } else {
                drawCircle(StorybookInk, r * 0.08f, Offset(ex, eyeY))
                drawCircle(Color.White, r * 0.028f, Offset(ex - r * 0.025f, eyeY - r * 0.028f))
            }
            // Rosy cheeks
            drawOval(BlushPink.copy(alpha = if (happyEating) 0.78f else 0.45f), Offset(headCenter.x + dir * r * 0.32f - r * 0.11f, headCenter.y + r * 0.08f), Size(r * 0.22f, r * 0.11f))
        }

        // Tiny nose & warm smile
        if (regular != RegularId.TOBY_FROG) {
            drawOval(StorybookInk, Offset(headCenter.x - r * 0.08f, headCenter.y + r * 0.05f), Size(r * 0.16f, r * 0.11f))
        }
        drawArc(
            color = StorybookInk,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(headCenter.x - r * 0.16f, headCenter.y + r * 0.10f),
            size = Size(r * 0.32f, r * 0.18f),
            style = Stroke(strokeW * 0.85f, cap = StrokeCap.Round)
        )
    }

    fun DrawScope.drawDecorIcon(decor: DecorId, center: Offset, r: Float) {
        val strokeW = (r * 0.10f).coerceAtLeast(1.3f)
        when (decor) {
            DecorId.SECOND_TABLE, DecorId.THIRD_TABLE, DecorId.FOURTH_TABLE -> {
                val topColor = if (decor == DecorId.FOURTH_TABLE) Color(0xFFB85C43) else Color(0xFFC08149)
                drawLine(StorybookInk, Offset(center.x, center.y), Offset(center.x, center.y + r * 0.65f), strokeW * 1.8f, StrokeCap.Round)
                drawLine(StorybookInk, Offset(center.x - r * 0.35f, center.y + r * 0.65f), Offset(center.x + r * 0.35f, center.y + r * 0.65f), strokeW * 1.5f, StrokeCap.Round)
                drawOval(topColor, Offset(center.x - r * 0.76f, center.y - r * 0.28f), Size(r * 1.52f, r * 0.56f))
                drawOval(StorybookInk, Offset(center.x - r * 0.76f, center.y - r * 0.28f), Size(r * 1.52f, r * 0.56f), style = Stroke(strokeW))
            }
            DecorId.FAIRY_LIGHTS -> {
                val cord = Path().apply {
                    moveTo(center.x - r * 0.82f, center.y - r * 0.35f)
                    quadraticTo(center.x, center.y + r * 0.22f, center.x + r * 0.82f, center.y - r * 0.35f)
                }
                drawPath(cord, StorybookInk, style = Stroke(strokeW))
                for (i in -2..2) {
                    val bx = center.x + i * r * 0.34f
                    val by = center.y - r * 0.14f + (2 - kotlin.math.abs(i)) * r * 0.12f
                    drawCircle(Color(0xFFFFD86B).copy(alpha = 0.45f), r * 0.24f, Offset(bx, by))
                    drawCircle(Color(0xFFFFE58A), r * 0.14f, Offset(bx, by))
                }
            }
            DecorId.SUNROOM_PLANTS -> {
                // Terracotta pot + leafy fronds
                val pot = Path().apply {
                    moveTo(center.x - r * 0.44f, center.y + r * 0.08f)
                    lineTo(center.x - r * 0.32f, center.y + r * 0.66f)
                    lineTo(center.x + r * 0.32f, center.y + r * 0.66f)
                    lineTo(center.x + r * 0.44f, center.y + r * 0.08f)
                    close()
                }
                drawPath(pot, Color(0xFFC96A42))
                drawPath(pot, StorybookInk, style = Stroke(strokeW))
                drawOval(Color(0xFF5D8A52), Offset(center.x - r * 0.58f, center.y - r * 0.44f), Size(r * 0.56f, r * 0.42f))
                drawOval(Color(0xFF77A866), Offset(center.x + r * 0.02f, center.y - r * 0.44f), Size(r * 0.56f, r * 0.42f))
                drawOval(Color(0xFF6A995C), Offset(center.x - r * 0.26f, center.y - r * 0.72f), Size(r * 0.52f, r * 0.56f))
            }
            DecorId.HEARTH_FIREPLACE -> {
                drawRoundRect(Color(0xFF9C4E37), Offset(center.x - r * 0.72f, center.y - r * 0.56f), Size(r * 1.44f, r * 1.24f), CornerRadius(r * 0.14f, r * 0.14f))
                drawRoundRect(StorybookInk, Offset(center.x - r * 0.72f, center.y - r * 0.56f), Size(r * 1.44f, r * 1.24f), CornerRadius(r * 0.14f, r * 0.14f), Stroke(strokeW))
                drawArc(Color(0xFF2B1810), 180f, 180f, true, Offset(center.x - r * 0.46f, center.y - r * 0.12f), Size(r * 0.92f, r * 1.12f))
                drawCircle(Color(0xFFF28530), r * 0.26f, Offset(center.x, center.y + r * 0.34f))
                drawCircle(Color(0xFFFFDC73), r * 0.14f, Offset(center.x, center.y + r * 0.38f))
            }
            DecorId.VINYL_PLAYER -> {
                drawRoundRect(Color(0xFF8C5A37), Offset(center.x - r * 0.72f, center.y - r * 0.44f), Size(r * 1.44f, r * 0.96f), CornerRadius(r * 0.16f, r * 0.16f))
                drawCircle(Color(0xFF29211F), r * 0.38f, Offset(center.x - r * 0.12f, center.y + r * 0.04f))
                drawCircle(Color(0xFFD96941), r * 0.14f, Offset(center.x - r * 0.12f, center.y + r * 0.04f))
                drawLine(WarmCream, Offset(center.x + r * 0.44f, center.y - r * 0.24f), Offset(center.x + r * 0.16f, center.y + r * 0.18f), strokeW * 1.1f, StrokeCap.Round)
            }
            DecorId.COPPER_OVEN_HOOD -> {
                val hood = Path().apply {
                    moveTo(center.x - r * 0.36f, center.y - r * 0.62f)
                    lineTo(center.x + r * 0.36f, center.y - r * 0.62f)
                    lineTo(center.x + r * 0.78f, center.y + r * 0.42f)
                    lineTo(center.x - r * 0.78f, center.y + r * 0.42f)
                    close()
                }
                drawPath(hood, Color(0xFFD47B46))
                drawPath(hood, StorybookInk, style = Stroke(strokeW, join = StrokeJoin.Round))
                drawLine(Color(0xFFFFD3A1), Offset(center.x - r * 0.18f, center.y - r * 0.44f), Offset(center.x - r * 0.42f, center.y + r * 0.26f), strokeW * 1.4f, StrokeCap.Round)
            }
        }
    }
}
