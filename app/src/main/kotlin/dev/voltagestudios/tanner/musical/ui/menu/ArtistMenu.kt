/*
 * CircleMusic (2026)
 * © Tanner Voltage
 * © Rukamori (original developer) — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.voltagestudios.tanner.musical.ui.menu

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import dev.voltagestudios.tanner.musical.LocalDatabase
import dev.voltagestudios.tanner.musical.LocalPlayerConnection
import dev.voltagestudios.tanner.musical.R
import dev.voltagestudios.tanner.musical.constants.ArtistSongSortType
import dev.voltagestudios.tanner.musical.constants.SpeedDialSongIdsKey
import dev.voltagestudios.tanner.musical.db.entities.Artist
import dev.voltagestudios.tanner.musical.extensions.toMediaItem
import dev.voltagestudios.tanner.musical.playback.queues.ListQueue
import dev.voltagestudios.tanner.musical.ui.component.MenuAction
import dev.voltagestudios.tanner.musical.ui.component.MenuArtworkStyle
import dev.voltagestudios.tanner.musical.ui.component.MenuHero
import dev.voltagestudios.tanner.musical.ui.component.MenuHeroToggleButton
import dev.voltagestudios.tanner.musical.ui.component.MenuPrimaryActions
import dev.voltagestudios.tanner.musical.ui.component.MenuRowTone
import dev.voltagestudios.tanner.musical.ui.component.MenuSection
import dev.voltagestudios.tanner.musical.ui.component.MenuSheetLayout
import dev.voltagestudios.tanner.musical.utils.SpeedDialPin
import dev.voltagestudios.tanner.musical.utils.SpeedDialPinType
import dev.voltagestudios.tanner.musical.utils.parseSpeedDialPins
import dev.voltagestudios.tanner.musical.utils.rememberPreference
import dev.voltagestudios.tanner.musical.utils.serializeSpeedDialPins
import dev.voltagestudios.tanner.musical.utils.toggleSpeedDialPin

@Composable
fun ArtistMenu(
    originalArtist: Artist,
    coroutineScope: CoroutineScope,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val database = LocalDatabase.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val artistState = database.artist(originalArtist.id).collectAsStateWithLifecycle(initialValue = originalArtist)
    val artist = artistState.value ?: originalArtist
    val (speedDialSongIds, onSpeedDialSongIdsChange) = rememberPreference(SpeedDialSongIdsKey, "")
    val speedDialPins = remember(speedDialSongIds) { parseSpeedDialPins(speedDialSongIds) }
    val artistPin = remember(artist.id) { SpeedDialPin(type = SpeedDialPinType.ARTIST, id = artist.id) }
    val isInSpeedDial =
        remember(speedDialPins, artistPin) {
            speedDialPins.any { it.type == artistPin.type && it.id == artistPin.id }
        }

    val artistThumbnails = remember(artist.artist.thumbnailUrl) { listOfNotNull(artist.artist.thumbnailUrl) }
    val isBookmarked = artist.artist.bookmarkedAt != null
    val isLocalArtist = artist.artist.isLocal
    val heroSubtitle =
        artist.songCount.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.n_song, it, it) }

    val primaryActions =
        buildList {
            if (artist.songCount > 0) {
                add(
                    MenuAction(
                        label = stringResource(R.string.play),
                        icon = R.drawable.play,
                        onClick = {
                            coroutineScope.launch {
                                val songs =
                                    withContext(Dispatchers.IO) {
                                        database
                                            .artistSongs(artist.id, ArtistSongSortType.CREATE_DATE, true)
                                            .first()
                                            .map { it.toMediaItem() }
                                    }
                                playerConnection.playQueue(
                                    ListQueue(
                                        title = artist.artist.name,
                                        items = songs,
                                    ),
                                )
                            }
                            onDismiss()
                        },
                    ),
                )
                add(
                    MenuAction(
                        label = stringResource(R.string.shuffle),
                        icon = R.drawable.shuffle,
                        onClick = {
                            coroutineScope.launch {
                                val songs =
                                    withContext(Dispatchers.IO) {
                                        database
                                            .artistSongs(artist.id, ArtistSongSortType.CREATE_DATE, true)
                                            .first()
                                            .map { it.toMediaItem() }
                                            .shuffled()
                                    }
                                playerConnection.playQueue(
                                    ListQueue(
                                        title = artist.artist.name,
                                        items = songs,
                                    ),
                                )
                            }
                            onDismiss()
                        },
                    ),
                )
            }
            if (!isLocalArtist && artist.artist.isYouTubeArtist) {
                add(
                    MenuAction(
                        label = stringResource(R.string.share),
                        icon = R.drawable.share,
                        onClick = {
                            onDismiss()
                            val intent =
                                Intent().apply {
                                    action = Intent.ACTION_SEND
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "https://music.youtube.com/channel/${artist.id}",
                                    )
                                }
                            context.startActivity(Intent.createChooser(intent, null))
                        },
                    ),
                )
            }
        }

    MenuSheetLayout(
        hero = {
            MenuHero(
                title = artist.artist.name,
                style = MenuArtworkStyle.Artist,
                thumbnails = artistThumbnails,
                placeholderIcon = R.drawable.artist,
                overline = stringResource(R.string.menu_type_artist),
                subtitle = heroSubtitle,
                bottom = {
                    MenuHeroToggleButton(
                        checked = isBookmarked,
                        onCheckedChange = {
                            database.transaction {
                                update(artist.artist.toggleLike())
                            }
                        },
                        label =
                            stringResource(
                                when {
                                    isLocalArtist && isBookmarked -> R.string.remove_from_library
                                    isLocalArtist -> R.string.add_to_library
                                    isBookmarked -> R.string.subscribed
                                    else -> R.string.subscribe
                                },
                            ),
                        icon = R.drawable.subscribe,
                        checkedIcon = R.drawable.subscribed,
                    )
                },
            )
        },
        leadingContent = {
            MenuPrimaryActions(actions = primaryActions)
        },
    ) {
        MenuSection(title = stringResource(R.string.menu_section_library)) {
            action(
                title = stringResource(if (isInSpeedDial) R.string.remove_from_speed_dial else R.string.pin_to_speed_dial),
                icon = if (isInSpeedDial) R.drawable.bookmark_filled else R.drawable.bookmark,
                tone = if (isInSpeedDial) MenuRowTone.Active else MenuRowTone.Neutral,
                onClick = {
                    val updatedPins = toggleSpeedDialPin(speedDialPins, artistPin)
                    onSpeedDialSongIdsChange(serializeSpeedDialPins(updatedPins))
                    onDismiss()
                },
            )
        }
    }
}
