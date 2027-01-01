/*
 * CircleMusic (2026)
 * © Tanner Voltage
 * © Rukamori (original developer) — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.voltagestudios.tanner.musical.spotify

import com.google.common.collect.ImmutableList
import dev.voltagestudios.tanner.musical.spotify.models.SpotifyImage
import dev.voltagestudios.tanner.musical.spotify.models.SpotifySimpleAlbum
import dev.voltagestudios.tanner.musical.spotify.models.SpotifySimpleArtist
import dev.voltagestudios.tanner.musical.spotify.models.SpotifyTrack
import javax.inject.Inject

class GetSpotifyLikedSongsUseCase
    @Inject
    constructor(
        private val repository: SpotifyLibraryRepository,
    ) {
        suspend operator fun invoke(): List<SpotifyLikedSong> =
            repository
                .likedSongs()
                .map(SpotifyTrack::toSpotifyLikedSong)
    }

data class SpotifyLikedSong(
    val id: String,
    val title: String,
    val artistNames: ImmutableList<String>,
    val thumbnailUrl: String?,
    val durationMs: Int,
    val isExplicit: Boolean,
) {
    fun toPlaybackTrack(): SpotifyTrack =
        SpotifyTrack(
            id = id,
            name = title,
            artists = artistNames.map { artistName -> SpotifySimpleArtist(name = artistName) },
            album =
                thumbnailUrl?.let { url ->
                    SpotifySimpleAlbum(images = listOf(SpotifyImage(url = url)))
                },
            durationMs = durationMs,
            explicit = isExplicit,
        )
}

private fun SpotifyTrack.toSpotifyLikedSong(): SpotifyLikedSong =
    SpotifyLikedSong(
        id = id,
        title = name,
        artistNames = ImmutableList.copyOf(artists.map { artist -> artist.name }),
        thumbnailUrl = SpotifyMapper.getTrackThumbnail(this),
        durationMs = durationMs,
        isExplicit = explicit,
    )
