package com.music.bitchord.ui.theme.hifi

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Everything the faceplate needs to know to put a side on the platter. */
@Immutable
data class HifiPlayerUiState(
    val title: String,
    val artist: String,
    val albumYear: String? = null,
    /** Printed at the top right: where the signal is coming from. */
    val sourceTag: String = "YT MUSIC · FLAC 24/192",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    /** 0..1 per channel. Wire to a visualizer tap if one exists; a calm level otherwise. */
    val levelL: Float = 0.42f,
    val levelR: Float = 0.35f,
    val vinylRpm: Float = 33.33f,
    /** The colour of the record's centre label. Drop the album's palette here. */
    val labelBrush: Brush = Brush.linearGradient(
        listOf(Color(0xFF1B2A4A), Color(0xFF2A6F77), Color(0xFFE8A34C)),
    ),
    /** The strip along the bottom: DSP name to its setting. */
    val dsp: List<Pair<String, String>> = listOf(
        "CRACKLE" to "0.3",
        "WOW/FLUTTER" to "±0.4%",
        "RIAA" to "ON",
        "OUT" to "USB 96K",
    ),
)

@Immutable
data class HifiPlayerCallbacks(
    val onPlayPause: () -> Unit = {},
    val onPrevious: () -> Unit = {},
    val onNext: () -> Unit = {},
    /** 0..1 through the side. Fired once, on release. */
    val onSeek: (Float) -> Unit = {},
)

/**
 * The Hi-Fi Rack player: the whole unit on one screen.
 *
 * Platter and badge up top, VU pair under it, what's playing, the groove
 * seek, the transport, and the DSP strip pinned along the bottom.
 */
@Composable
fun HifiPlayerScreen(
    state: HifiPlayerUiState,
    callbacks: HifiPlayerCallbacks = HifiPlayerCallbacks(),
    modifier: Modifier = Modifier,
    colors: HifiColors = LocalHifiColors.current,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(colors.stage)
            .drawBehind {
                // The room's light, from above.
                drawRect(
                    Brush.radialGradient(
                        0f to Color(0x30262016),
                        1f to Color.Transparent,
                        center = Offset(size.width / 2f, 0f),
                        radius = size.width * 1.5f,
                    ),
                )
                // Brushing, across the faceplate.
                var x = 0f
                while (x < size.width) {
                    drawLine(Color.White.copy(alpha = 0.012f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += 3f
                }
            },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp)
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text("BITCHORD HI-FI", style = HifiType.Brand, color = colors.cream)
            Text(state.sourceTag, style = HifiType.SourceTag, color = colors.amber, maxLines = 1)
        }
        Hairline(colors)

        Box(Modifier.fillMaxWidth().weight(1.1f), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                VinylDisc(
                    isPlaying = state.isPlaying,
                    rpm = state.vinylRpm,
                    colors = colors,
                    labelBrush = state.labelBrush,
                )
                Spacer(Modifier.height(16.dp))
                VinylBadge(state.isPlaying, colors)
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            VuMeter("LEVEL · L", state.levelL, Modifier.weight(1f), colors)
            VuMeter("LEVEL · R", state.levelR, Modifier.weight(1f), colors)
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp)
                .padding(top = 20.dp),
        ) {
            Text(state.title, style = HifiType.TrackTitle, color = colors.cream, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val subtitle = listOfNotNull(state.artist, state.albumYear).joinToString(" — ").uppercase()
            Text(
                subtitle,
                style = HifiType.TrackArtist,
                color = colors.dim,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 5.dp),
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp)
                .padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(fmt(state.positionMs), style = HifiType.Timecode, color = colors.cream)
            GrooveSeekBar(
                fraction = if (state.durationMs > 0) state.positionMs.toFloat() / state.durationMs else 0f,
                onSeek = callbacks.onSeek,
                colors = colors,
                modifier = Modifier.weight(1f),
            )
            Text(fmt(state.durationMs), style = HifiType.Timecode, color = colors.dim)
        }

        HifiTransportRow(
            isPlaying = state.isPlaying,
            onPlayPause = callbacks.onPlayPause,
            onPrevious = callbacks.onPrevious,
            onNext = callbacks.onNext,
            Modifier.fillMaxWidth().padding(top = 24.dp),
            colors,
        )

        Spacer(Modifier.weight(0.35f))

        DspStrip(state.dsp, colors)
    }
}

@Composable
private fun Hairline(colors: HifiColors) {
    Box(
        Modifier
            .padding(horizontal = 26.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(listOf(Color.Transparent, colors.edge, colors.edge, Color.Transparent)),
            ),
    )
}

@Composable
private fun VinylBadge(isPlaying: Boolean, colors: HifiColors) {
    val pulse = rememberInfiniteTransition(label = "hifi-led")
    val ledAlpha by pulse.animateFloat(
        0.35f,
        1f,
        infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Reverse),
        label = "hifi-led-pulse",
    )
    val alpha = if (isPlaying) ledAlpha else 0.35f

    Row(
        Modifier
            .background(
                Brush.verticalGradient(listOf(Color(0xFF241D12), Color(0xFF1A1509))),
                RoundedCornerShape(50),
            )
            .border(1.dp, colors.chipBorder, RoundedCornerShape(50))
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier
                .size(6.dp)
                .drawBehind {
                    drawCircle(colors.amber.copy(alpha = alpha * 0.35f), radius = size.minDimension)
                    drawCircle(colors.amber.copy(alpha = alpha))
                },
        )
        Text("33⅓ RPM · VINYL MODE", style = HifiType.Badge, color = colors.amber)
    }
}

/** The milled groove the needle rides. Drag or tap; seeks on release. */
@Composable
private fun GrooveSeekBar(
    fraction: Float,
    onSeek: (Float) -> Unit,
    colors: HifiColors,
    modifier: Modifier = Modifier,
) {
    var drag by remember { mutableStateOf<Float?>(null) }
    val shown = (drag ?: fraction).coerceIn(0f, 1f)

    Box(
        modifier
            .height(28.dp)
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    val target = (pos.x / size.width).coerceIn(0f, 1f)
                    onSeek(target)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = { drag?.let(onSeek); drag = null },
                    onDragCancel = { drag = null },
                ) { change, _ ->
                    drag = (change.position.x / size.width).coerceIn(0f, 1f)
                    change.consume()
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Canvas(Modifier.fillMaxWidth().height(6.dp)) {
            val r = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            // The recess.
            drawRoundRect(colors.grooveDark, cornerRadius = r)
            drawLine(Color(0xFF2C251A), Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 1.dp.toPx())
            drawLine(Color.Black.copy(alpha = 0.6f), Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())
            // The fill, up to the needle.
            val w = size.width * shown
            if (w > 0f) {
                drawRoundRect(
                    Brush.horizontalGradient(listOf(colors.amberDark, colors.amber)),
                    topLeft = Offset.Zero,
                    size = Size(w, size.height),
                    cornerRadius = r,
                )
            }
            // The knob.
            val knobR = 8.dp.toPx()
            drawCircle(Color.Black.copy(alpha = 0.35f), radius = knobR, center = Offset(w, size.height / 2f + 2.dp.toPx()))
            drawCircle(
                Brush.radialGradient(
                    listOf(colors.knobFace, colors.knobShade, Color(0xFF3A2F1C)),
                    center = Offset(w, size.height / 2f),
                    radius = knobR,
                ),
                radius = knobR,
                center = Offset(w, size.height / 2f),
            )
        }
    }
}

@Composable
private fun DspStrip(items: List<Pair<String, String>>, colors: HifiColors) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 26.dp)
            .navigationBarsPadding()
            .padding(bottom = 26.dp)
            .background(
                Brush.verticalGradient(listOf(colors.metal, colors.panelDeep)),
                RoundedCornerShape(10.dp),
            )
            .border(1.dp, colors.edge, RoundedCornerShape(10.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        items.forEach { (name, value) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, style = HifiType.DspLabel, color = colors.dim)
                Spacer(Modifier.width(5.dp))
                Text(value, style = HifiType.DspLabel.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold), color = colors.amber)
            }
        }
    }
}

private fun fmt(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val total = ms / 1000
    return "${total / 60}:${(total % 60).toString().padStart(2, '0')}"
}
