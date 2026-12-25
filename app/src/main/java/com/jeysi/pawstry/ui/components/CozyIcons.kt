package com.jeysi.pawstry.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jeysi.pawstry.model.WeatherMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CozyIconKind {
    MENU_CROISSANT,
    STAFF_PAW,
    DECOR_LAMP,
    JOURNAL_BOOK,
    SETTINGS_GEAR,
    WEATHER_SUN,
    WEATHER_RAIN,
    WEATHER_MOON,
    SPARKLE
}

@Composable
fun CozyVectorIcon(
    kind: CozyIconKind,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val c = Offset(w / 2f, h / 2f)
        val r = minOf(w, h) * 0.42f
        val sw = (w * 0.095f).coerceAtLeast(1.8f)

        when (kind) {
            CozyIconKind.MENU_CROISSANT -> {
                val p = Path().apply {
                    moveTo(c.x - r, c.y + r * 0.35f)
                    cubicTo(c.x - r * 0.85f, c.y - r * 0.72f, c.x + r * 0.85f, c.y - r * 0.72f, c.x + r, c.y + r * 0.35f)
                    cubicTo(c.x + r * 0.6f, c.y + r * 0.65f, c.x + r * 0.25f, c.y + r * 0.25f, c.x, c.y + r * 0.25f)
                    cubicTo(c.x - r * 0.25f, c.y + r * 0.25f, c.x - r * 0.6f, c.y + r * 0.65f, c.x - r, c.y + r * 0.35f)
                    close()
                }
                drawPath(p, tint, style = Stroke(sw, join = StrokeJoin.Round))
                drawLine(tint, Offset(c.x - r * 0.35f, c.y - r * 0.38f), Offset(c.x - r * 0.42f, c.y + r * 0.22f), sw * 0.85f, StrokeCap.Round)
                drawLine(tint, Offset(c.x + r * 0.35f, c.y - r * 0.38f), Offset(c.x + r * 0.42f, c.y + r * 0.22f), sw * 0.85f, StrokeCap.Round)
            }

            CozyIconKind.STAFF_PAW -> {
                // Cute woodland paw print
                drawOval(tint, Offset(c.x - r * 0.56f, c.y - r * 0.05f), Size(r * 1.12f, r * 0.86f))
                val toes = listOf(
                    Offset(-0.62f, -0.34f),
                    Offset(-0.22f, -0.66f),
                    Offset(0.22f, -0.66f),
                    Offset(0.62f, -0.34f)
                )
                for (t in toes) {
                    drawCircle(tint, r * 0.22f, Offset(c.x + t.x * r, c.y + t.y * r))
                }
            }

            CozyIconKind.DECOR_LAMP -> {
                drawLine(tint, Offset(c.x, c.y - r), Offset(c.x, c.y - r * 0.35f), sw, StrokeCap.Round)
                drawArc(tint, 180f, 180f, true, Offset(c.x - r * 0.85f, c.y - r * 0.45f), Size(r * 1.70f, r * 1.30f), style = Stroke(sw, join = StrokeJoin.Round))
                drawLine(tint, Offset(c.x - r * 0.85f, c.y + r * 0.20f), Offset(c.x + r * 0.85f, c.y + r * 0.20f), sw, StrokeCap.Round)
                drawCircle(tint, r * 0.24f, Offset(c.x, c.y + r * 0.44f))
            }

            CozyIconKind.JOURNAL_BOOK -> {
                drawRoundRect(tint, Offset(c.x - r * 0.78f, c.y - r * 0.88f), Size(r * 1.56f, r * 1.76f), CornerRadius(r * 0.24f, r * 0.24f), style = Stroke(sw))
                drawLine(tint, Offset(c.x - r * 0.32f, c.y - r * 0.88f), Offset(c.x - r * 0.32f, c.y + r * 0.88f), sw)
                drawLine(tint, Offset(c.x - r * 0.02f, c.y - r * 0.24f), Offset(c.x + r * 0.48f, c.y - r * 0.24f), sw * 0.9f, StrokeCap.Round)
                drawLine(tint, Offset(c.x - r * 0.02f, c.y + r * 0.20f), Offset(c.x + r * 0.38f, c.y + r * 0.20f), sw * 0.9f, StrokeCap.Round)
            }

            CozyIconKind.SETTINGS_GEAR -> {
                drawCircle(tint, r * 0.52f, c, style = Stroke(sw))
                drawCircle(tint, r * 0.16f, c)
                for (i in 0 until 8) {
                    val a = i * (PI / 4.0)
                    val s = Offset(c.x + (cos(a) * r * 0.56f).toFloat(), c.y + (sin(a) * r * 0.56f).toFloat())
                    val e = Offset(c.x + (cos(a) * r * 0.92f).toFloat(), c.y + (sin(a) * r * 0.92f).toFloat())
                    drawLine(tint, s, e, sw * 1.05f, StrokeCap.Round)
                }
            }

            CozyIconKind.WEATHER_SUN -> {
                drawCircle(tint, r * 0.46f, c)
                for (i in 0 until 8) {
                    val a = i * (PI / 4.0)
                    val s = Offset(c.x + (cos(a) * r * 0.68f).toFloat(), c.y + (sin(a) * r * 0.68f).toFloat())
                    val e = Offset(c.x + (cos(a) * r * 0.96f).toFloat(), c.y + (sin(a) * r * 0.96f).toFloat())
                    drawLine(tint, s, e, sw * 0.95f, StrokeCap.Round)
                }
            }

            CozyIconKind.WEATHER_RAIN -> {
                drawCircle(tint, r * 0.42f, Offset(c.x - r * 0.22f, c.y - r * 0.14f))
                drawCircle(tint, r * 0.48f, Offset(c.x + r * 0.18f, c.y - r * 0.22f))
                drawRoundRect(tint, Offset(c.x - r * 0.66f, c.y - r * 0.16f), Size(r * 1.36f, r * 0.44f), CornerRadius(r * 0.22f, r * 0.22f))
                drawLine(tint, Offset(c.x - r * 0.34f, c.y + r * 0.52f), Offset(c.x - r * 0.46f, c.y + r * 0.88f), sw * 0.9f, StrokeCap.Round)
                drawLine(tint, Offset(c.x + r * 0.04f, c.y + r * 0.52f), Offset(c.x - r * 0.08f, c.y + r * 0.88f), sw * 0.9f, StrokeCap.Round)
                drawLine(tint, Offset(c.x + r * 0.42f, c.y + r * 0.52f), Offset(c.x + r * 0.30f, c.y + r * 0.88f), sw * 0.9f, StrokeCap.Round)
            }

            CozyIconKind.WEATHER_MOON -> {
                val p = Path().apply {
                    moveTo(c.x + r * 0.22f, c.y - r * 0.86f)
                    cubicTo(c.x - r * 0.95f, c.y - r * 0.65f, c.x - r * 0.85f, c.y + r * 0.95f, c.x + r * 0.52f, c.y + r * 0.72f)
                    cubicTo(c.x - r * 0.18f, c.y + r * 0.52f, c.x - r * 0.24f, c.y - r * 0.40f, c.x + r * 0.22f, c.y - r * 0.86f)
                    close()
                }
                drawPath(p, tint)
            }

            CozyIconKind.SPARKLE -> {
                val p = Path().apply {
                    moveTo(c.x, c.y - r)
                    quadraticTo(c.x, c.y, c.x + r, c.y)
                    quadraticTo(c.x, c.y, c.x, c.y + r)
                    quadraticTo(c.x, c.y, c.x - r, c.y)
                    quadraticTo(c.x, c.y, c.x, c.y - r)
                    close()
                }
                drawPath(p, tint)
            }
        }
    }
}

fun weatherIconKind(mode: WeatherMode): CozyIconKind = when (mode) {
    WeatherMode.AUTO, WeatherMode.SUNNY -> CozyIconKind.WEATHER_SUN
    WeatherMode.RAINY -> CozyIconKind.WEATHER_RAIN
    WeatherMode.TWILIGHT -> CozyIconKind.WEATHER_MOON
}
