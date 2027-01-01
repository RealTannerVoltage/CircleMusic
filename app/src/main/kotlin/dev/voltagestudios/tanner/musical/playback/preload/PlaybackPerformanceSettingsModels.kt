/*
 * CircleMusic (2026)
 * © Tanner Voltage
 * © Rukamori (original developer) — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.voltagestudios.tanner.musical.playback.preload

import dev.voltagestudios.tanner.musical.constants.AudioQuality
import dev.voltagestudios.tanner.musical.innertube.PlaybackAuthState

data class PlaybackPerformanceSettings(
    val lowDataModeEnabled: Boolean,
    val preloadNextSongEnabled: Boolean,
    val hasPersistedValue: Boolean,
)

data class PlaybackPreloadConfiguration(
    val enabled: Boolean,
    val quality: AudioQuality,
    val authState: PlaybackAuthState,
)
