package com.music.bitchord.ui.theme.hifi

import androidx.compose.material3.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Hi-Fi Rack's silkscreened type.
 *
 * Built on default families for now — bundle Archivo (labels) and Orbitron
 * (timecodes) into `composeResources/font` and override [FontFamily] here when
 * the fonts land, nothing else has to change.
 */
object HifiType {
    /** The name stamped on the faceplate. */
    val Brand = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.6.sp)

    /** Where the signal is coming from, printed under the brand line. */
    val SourceTag = TextStyle(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.3.sp)

    /** Small caps section labels. */
    val SectionLabel = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.7.sp)

    /** The side of a badge. */
    val Badge = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.2.sp)

    /** What is on the platter. */
    val TrackTitle = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.1.sp)

    /** Who put it there. */
    val TrackArtist = TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.9.sp)

    /** The counter. */
    val Timecode = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)

    /** The DSP status strip along the bottom. */
    val DspLabel = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.1.sp)
}
