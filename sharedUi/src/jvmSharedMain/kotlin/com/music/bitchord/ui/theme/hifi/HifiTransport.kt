package com.music.bitchord.ui.theme.hifi

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The transport cluster: prev, the big play/pause, next.
 *
 * The buttons are milled metal — a radial highlight offset toward the upper
 * left, a machined edge, and a caught-light arc along the top.
 */
@Composable
fun HifiTransportRow(
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    colors: HifiColors = LocalHifiColors.current,
    enabled: Boolean = true,
) {
    val glyphTint = if (enabled) Color(0xFFB8A888) else Color(0xFF6E6250)

    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MetalButton(46.dp, onPrevious, enabled, colors) { PrevGlyph(16.dp, glyphTint) }
        MetalButton(84.dp, onPlayPause, enabled, colors) {
            if (isPlaying) PauseGlyph(24.dp, colors.cream) else PlayGlyph(24.dp, colors.cream)
        }
        MetalButton(46.dp, onNext, enabled, colors) { NextGlyph(16.dp, glyphTint) }
    }
}

@Composable
private fun MetalButton(
    size: Dp,
    onClick: () -> Unit,
    enabled: Boolean,
    colors: HifiColors,
    content: @Composable () -> Unit,
) {
    Box(
        Modifier
            .size(size)
            .clickable(enabled = enabled, onClick = onClick)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.metalLight, colors.metal, colors.metalDark),
                        center = Offset(this.size.width * 0.38f, this.size.height * 0.28f),
                        radius = this.size.minDimension * 0.85f,
                    ),
                )
                drawCircle(Color(0xFF0A0805), style = Stroke(width = 1.dp.toPx()))
                drawArc(
                    color = Color.White.copy(alpha = 0.10f),
                    startAngle = 155f,
                    sweepAngle = 115f,
                    useCenter = false,
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun PlayGlyph(side: Dp, tint: Color) = Canvas(Modifier.size(side)) {
    val w = this.size.width
    val h = this.size.height
    val p = Path().apply {
        moveTo(w * 0.14f, h * 0.06f)
        lineTo(w * 0.92f, h * 0.5f)
        lineTo(w * 0.14f, h * 0.94f)
        close()
    }
    drawPath(p, tint)
}

@Composable
private fun PauseGlyph(side: Dp, tint: Color) = Canvas(Modifier.size(side)) {
    val w = this.size.width
    val h = this.size.height
    drawRoundRect(tint, topLeft = Offset(w * 0.10f, 0f), size = Size(w * 0.28f, h))
    drawRoundRect(tint, topLeft = Offset(w * 0.62f, 0f), size = Size(w * 0.28f, h))
}

@Composable
private fun PrevGlyph(side: Dp, tint: Color) = Canvas(Modifier.size(side)) {
    val w = this.size.width
    val h = this.size.height
    drawRect(tint, topLeft = Offset(0f, h * 0.08f), size = Size(w * 0.15f, h * 0.84f))
    val p = Path().apply {
        moveTo(w * 0.95f, h * 0.08f)
        lineTo(w * 0.25f, h * 0.5f)
        lineTo(w * 0.95f, h * 0.92f)
        close()
    }
    drawPath(p, tint)
}

@Composable
private fun NextGlyph(side: Dp, tint: Color) = Canvas(Modifier.size(side)) {
    val w = this.size.width
    val h = this.size.height
    val p = Path().apply {
        moveTo(w * 0.05f, h * 0.08f)
        lineTo(w * 0.75f, h * 0.5f)
        lineTo(w * 0.05f, h * 0.92f)
        close()
    }
    drawPath(p, tint)
    drawRect(tint, topLeft = Offset(w * 0.85f, h * 0.08f), size = Size(w * 0.15f, h * 0.84f))
}
