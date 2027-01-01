/*
 * CircleMusic (2026)
 * © Tanner Voltage
 * © Rukamori (original developer) — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.voltagestudios.tanner.musical.lyrics

import android.content.Context
import dev.voltagestudios.tanner.musical.innertube.YouTube
import dev.voltagestudios.tanner.musical.utils.YTPlayerUtils

object YouTubeSubtitleLyricsProvider : LyricsProvider {
    override val name = "YouTube Subtitle"

    override fun isEnabled(context: Context) = true

    override suspend fun getLyrics(
        id: String,
        title: String,
        artist: String,
        album: String?,
        duration: Int,
    ): Result<String> {
        val authState = YTPlayerUtils.ensureWebPoTokensForSubtitles(id)
        return YouTube.transcript(id, authState)
    }

    override suspend fun getAllLyrics(
        id: String,
        title: String,
        artist: String,
        album: String?,
        duration: Int,
        callback: (String) -> Unit,
    ) {
        val authState = YTPlayerUtils.ensureWebPoTokensForSubtitles(id)
        YouTube.transcript(id, authState).onSuccess(callback)
    }
}
