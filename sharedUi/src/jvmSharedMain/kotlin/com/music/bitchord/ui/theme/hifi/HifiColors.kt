package com.music.bitchord.ui.theme.hifi

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Hi-Fi Rack — the analog stereo skin.
 *
 * The receiver is warm charcoal, brushed and slightly lit from above.
 * Cream labels, amber indicators, red needles that swing with the music.
 * Everything else on the unit is recessed metal.
 */
@Immutable
data class HifiColors(
    /** The receiver faceplate the whole unit is machined from. */
    val stage: Color = Color(0xFF17130D),
    /** The room behind the unit, visible only past its edges. */
    val stageDeep: Color = Color(0xFF0C0A07),
    /** A recessed panel. */
    val panel: Color = Color(0xFF211B13),
    /** The darker half of a recessed panel, as it falls away. */
    val panelDeep: Color = Color(0xFF191308),
    /** Hairlines machined between sections. */
    val edge: Color = Color(0xFF322A1E),
    /** The border of a badge or station chip. */
    val chipBorder: Color = Color(0xFF4A3A20),
    /** Primary text: silkscreened labels. */
    val cream: Color = Color(0xFFF2E8D5),
    /** Secondary text: labels worn slightly faint. */
    val dim: Color = Color(0xFF9C8F77),
    /** The active indicator colour — LEDs, seek fill, badges. */
    val amber: Color = Color(0xFFFFB347),
    /** Amber, pressed. */
    val amberDeep: Color = Color(0xFFE8962E),
    /** Amber at the start of the seek fill. */
    val amberDark: Color = Color(0xFF8A5A1D),
    /** VU needles. */
    val needle: Color = Color(0xFFFF6B4A),
    /** The VU clip zone. */
    val clipRed: Color = Color(0xFFA33B2E),
    /** The recess the seek groove is milled into. */
    val grooveDark: Color = Color(0xFF0E0B07),
    /** Metal, catching the light. */
    val metalLight: Color = Color(0xFF35301F),
    /** Metal, as machined. */
    val metal: Color = Color(0xFF1E190F),
    /** Metal, in shadow. */
    val metalDark: Color = Color(0xFF14100A),
    /** The seek knob's lit face. */
    val knobFace: Color = Color(0xFFD8C9A8),
    /** The seek knob's shading. */
    val knobShade: Color = Color(0xFF6E5A38),
    /** The VU scale arc. */
    val ring: Color = Color(0xFF3A3126),
    /** The VU scale ticks. */
    val tick: Color = Color(0xFF8D7F66),
    /** Vinyl grooves, the dark half of each ring. */
    val discDark: Color = Color(0xFF0D0D0D),
    /** Vinyl grooves, the light half of each ring. */
    val discLight: Color = Color(0xFF1A1A1A),
)

val LocalHifiColors = staticCompositionLocalOf { HifiColors() }

/** The Material scheme Hi-Fi Rack maps onto, for anything that still reads [MaterialTheme]. */
val hifiColorScheme = darkColorScheme(
    primary = Color(0xFFFFB347),
    onPrimary = Color(0xFF1A0E00),
    primaryContainer = Color(0xFF4A3A20),
    onPrimaryContainer = Color(0xFFFFB347),
    secondary = Color(0xFF9C8F77),
    onSecondary = Color(0xFF17130D),
    background = Color(0xFF17130D),
    onBackground = Color(0xFFF2E8D5),
    surface = Color(0xFF1E1810),
    onSurface = Color(0xFFF2E8D5),
    surfaceVariant = Color(0xFF211B13),
    onSurfaceVariant = Color(0xFF9C8F77),
    outline = Color(0xFF322A1E),
    outlineVariant = Color(0xFF2A2418),
    error = Color(0xFFC8553D),
)

/** Puts the whole receiver on: colors, scheme and type. */
@Composable
fun HifiTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalHifiColors provides HifiColors()) {
        MaterialTheme(colorScheme = hifiColorScheme, content = content)
    }
}
