package com.music.bitchord.ui.theme.hifi

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The scale sweeps 55° either side of vertical. */
private const val MIN_ANGLE = -55f
private const val MAX_ANGLE = 55f
private const val TICK_STEP_DEG = 22

/**
 * An analog VU meter.
 *
 * [level] is 0..1. The needle doesn't chase the level directly — it swings on
 * a loose spring, the way a damped needle does, so a full beat reads as a
 * kick and not a teleport.
 */
@Composable
fun VuMeter(
    label: String,
    level: Float,
    modifier: Modifier = Modifier,
    colors: HifiColors = LocalHifiColors.current,
) {
    val needle = remember { Animatable(MIN_ANGLE) }

    LaunchedEffect(level) {
        val target = MIN_ANGLE + (MAX_ANGLE - MIN_ANGLE) * level.coerceIn(0f, 1f)
        needle.animateTo(target, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow))
    }

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label.uppercase(), style = HifiType.DspLabel, color = colors.dim)
        Canvas(
            Modifier
                .fillMaxWidth()
                .aspectRatio(180f / 86f),
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h * 0.955f
            val radius = w * 0.344f

            // The scale arc, split at +33° into the clip zone.
            drawArc(
                color = colors.ring,
                startAngle = -90f + MIN_ANGLE,
                sweepAngle = MAX_ANGLE - MIN_ANGLE,
                useCenter = false,
                style = Stroke(width = 2.dp.toPx()),
            )
            drawArc(
                color = colors.clipRed,
                startAngle = -90f + 33f,
                sweepAngle = MAX_ANGLE - 33f,
                useCenter = false,
                style = Stroke(width = 2.5.dp.toPx()),
            )

            // Ticks, from the clip edge inward.
            for (a in -TICK_STEP_DEG * 2 downTo -MIN_ANGLE.toInt() step -TICK_STEP_DEG) {
                if (a <= 33) {
                    val rad = (a - 90f) * PI.toFloat() / 180f
                    val r0 = radius * 0.87f
                    val r1 = radius
                    drawLine(
                        colors.tick,
                        Offset(cx + r0 * cos(rad), cy + r0 * sin(rad)),
                        Offset(cx + r1 * cos(rad), cy + r1 * sin(rad)),
                        strokeWidth = 1.3.dp.toPx(),
                    )
                }
            }

            // The needle, on its hub.
            rotate(needle.value, pivot = Offset(cx, cy)) {
                drawLine(
                    colors.needle,
                    Offset(cx, cy),
                    Offset(cx, cy - radius * 0.94f),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            drawCircle(colors.metal, radius = 5.dp.toPx(), center = Offset(cx, cy))
            drawCircle(colors.knobShade, radius = 5.dp.toPx(), center = Offset(cx, cy), style = Stroke(width = 1.dp.toPx()))
        }
    }
}
