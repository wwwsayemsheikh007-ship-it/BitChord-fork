# Hi-Fi Rack — the analog stereo skin

The mockup this implements is the amber-on-charcoal faceplate:
`BITCHORD HI-FI` up top, a spinning 33⅓ on the platter, damped VU needles,
a groove seek bar with a metal knob, and a DSP strip along the bottom.

## What's here

Everything lives in one package, `com.music.bitchord.ui.theme.hifi`:

| File | What it is |
| --- | --- |
| `HifiColors.kt` | The palette, the `LocalHifiColors` composition local, the Material scheme it maps onto, and `HifiTheme` |
| `HifiType.kt` | Silkscreened type: brand, source tag, section labels, track title, timecode, DSP strip |
| `VinylDisc.kt` | The spinning platter. Grooves rotate under a fixed sheen; the label is a slot for the artwork |
| `VuMeter.kt` | Damped analog VU meters. Feed 0..1 per channel; the needle swings on a spring |
| `HifiTransport.kt` | Milled-metal prev / play-pause / next cluster |
| `HifiPlayerScreen.kt` | The assembled player: `HifiPlayerUiState` in, callbacks out |

## Wiring it to the real player

`NowPlayingScreen.kt` keeps its logic; Hi-Fi Rack is a skin over it. Map the
player state into `HifiPlayerUiState`:

```kotlin
val hifi = HifiPlayerUiState(
    title = song.title,
    artist = song.artists.joinToString(", "),
    albumYear = song.year,
    isPlaying = isPlaying,
    positionMs = positionMs,
    durationMs = durationMs,
    // optional: wire a visualizer tap here; the meters hold a calm level otherwise
    levelL = levelL,
    levelR = levelR,
    labelBrush = brushFromArtworkPalette(), // ArtworkPalette already derives colours
)

HifiTheme {
    HifiPlayerScreen(
        state = hifi,
        callbacks = HifiPlayerCallbacks(
            onPlayPause = ::togglePlayPause,
            onPrevious = ::previous,
            onNext = ::next,
            onSeek = { fraction -> scrub.release { seekTo(it) } },
        ),
    )
}
```

A natural seam is `PlayerHost.kt`, which already switches player layouts:
a `when (playerSkin)` there, with Hi-Fi Rack as one option, keeps the old
look available.

## Fonts

`HifiType` builds on default families so this compiles before any assets
land. Bundle Archivo (labels) and Orbitron (timecodes) into
`sharedUi/src/commonMain/composeResources/font` and point the `FontFamily`s
in `HifiType` at them — nothing else changes.

## What's deliberately not here yet

- Vinyl Mode's DSP (crackle, wow/flutter, RIAA) — that's audio-engine work
  in `native/`, tracked separately. The badge and the DSP strip are already
  reading the strings it will report.
- Home screen and library skins — same palette, next pass.
