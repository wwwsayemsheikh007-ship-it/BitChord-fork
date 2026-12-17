package com.music.bitchord.ui.theme.hifi

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.DrawScope
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The centre label takes about 38.7% of the platter, like a real 12". */
private const val LABEL_FRACTION = 0.387f

/**
 * A spinning record.
 *
 * The grooves turn under a sheen that stays put, because the sheen is the
 * room's light, not the record's. The label is a slot: drop the artwork in
 * through [labelContent], or leave the default gradient on.
 *
 * Stopping the music doesn't snap the platter still — it coasts to wherever
 * it was, which is what a record does.
 */
@Composable
fun VinylDisc(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 248.dp,
    rpm: Float = 33.33f,
    colors: HifiColors = LocalHifiColors.current,
    labelBrush: Brush = Brush.linearGradient(
        listOf(Color(0xFF1B2A4A), Color(0xFF2A6F77), Color(0xFFE8A34C)),
    ),
    labelContent: @Composable () -> Unit = {},
) {
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(isPlaying, rpm) {
        if (!isPlaying) return@LaunchedEffect
        while (true) {
            val from = rotation.value % 360f
            rotation.animateTo(
                from + 360f,
                tween(durationMillis = (60_000f / rpm).toInt().coerceAtLeast(60), easing = LinearEasing),
            )
        }
    }

    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        // The platter: grooves and rim, rotating.
        Canvas(
            Modifier
                .size(size)
                .graphicsLayer { rotationZ = rotation.value },
        ) {
            drawGrooves(colors)
        }

        // The room's light, fixed while the grooves turn under it.
        Canvas(Modifier.size(size)) { drawSheen() }

        // The label, dead centre, with its spindle hole.
        Box(
            Modifier
                .size(size * LABEL_FRACTION)
                .drawBehind {
                    drawCircle(labelBrush)
                    drawCircle(Color(0xFF0C0C0C), style = Stroke(width = this.size.minDimension * 0.03f))
                },
            contentAlignment = Alignment.Center,
        ) {
            labelContent()
            Canvas(Modifier.size(9.dp)) { drawCircle(colors.stage) }
        }
    }
}

private fun DrawScope.drawGrooves(colors: HifiColors) {
    val radius = size.minDimension / 2f
    val labelRadius = radius * LABEL_FRACTION
    val outer = radius - radius * 0.03f
    val rings = 64
    val step = (outer - labelRadius) / rings

    for (i in 0 until rings) {
        val r = labelRadius + i * step + step / 2f
        drawCircle(
            color = if (i % 2 == 0) colors.discDark else colors.discLight,
            radius = r,
            style = Stroke(width = step.coerceAtLeast(0.6f)),
        )
    }

    // The lead-out groove and the rim.
    drawCircle(Color(0xFF050505), radius = radius, style = Stroke(width = radius * 0.02f))
    drawCircle(Color(0xFF262626), radius = radius - radius * 0.02f, style = Stroke(width = radius * 0.012f))
}

private fun DrawScope.drawSheen() {
    val sheen = Brush.sweepGradient(
        0.00f to Color.Transparent,
        0.06f to Color.White.copy(alpha = 0.10f),
        0.12f to Color.Transparent,
        0.44f to Color.Transparent,
        0.50f to Color.White.copy(alpha = 0.06f),
        0.56f to Color.Transparent,
        1.00f to Color.Transparent,
    )
    drawCircle(brush = sheen)
    drawCircle(Color.Transparent, style = Stroke(width = 0.5f, cap = StrokeCap.Butt))
}
