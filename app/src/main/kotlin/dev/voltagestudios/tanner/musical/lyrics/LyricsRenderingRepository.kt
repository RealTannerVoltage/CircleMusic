/*
 * CircleMusic (2026)
 * © Tanner Voltage
 * © Rukamori (original developer) — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.voltagestudios.tanner.musical.lyrics

import android.content.Context
import androidx.datastore.preferences.core.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import dev.voltagestudios.tanner.musical.constants.LyricsClickKey
import dev.voltagestudios.tanner.musical.constants.LyricsLineBlurKey
import dev.voltagestudios.tanner.musical.constants.LyricsLineSpacingKey
import dev.voltagestudios.tanner.musical.constants.LyricsRomanizeChineseKey
import dev.voltagestudios.tanner.musical.constants.LyricsRomanizeHindiKey
import dev.voltagestudios.tanner.musical.constants.LyricsRomanizeJapaneseKey
import dev.voltagestudios.tanner.musical.constants.LyricsRomanizeKoreanKey
import dev.voltagestudios.tanner.musical.constants.LyricsRomanizeOtherLanguagesKey
import dev.voltagestudios.tanner.musical.constants.LyricsScrollKey
import dev.voltagestudios.tanner.musical.constants.LyricsTextSizeKey
import dev.voltagestudios.tanner.musical.constants.LyricsV2BounceFactorKey
import dev.voltagestudios.tanner.musical.constants.LyricsV2FillTransitionWidthKey
import dev.voltagestudios.tanner.musical.constants.LyricsV2GlowFactorKey
import dev.voltagestudios.tanner.musical.constants.LyricsV2LrcBounceEnabledKey
import dev.voltagestudios.tanner.musical.constants.TranslateLyricsKey
import dev.voltagestudios.tanner.musical.db.MusicDatabase
import dev.voltagestudios.tanner.musical.utils.dataStore
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LyricsRenderingRepository
    @Inject
    constructor(
        private val database: MusicDatabase,
        @ApplicationContext context: Context,
    ) {
        private val dataStore = context.dataStore
        private val preferences = dataStore.data

        suspend fun setShowTranslations(show: Boolean) {
            dataStore.edit { values -> values[TranslateLyricsKey] = show }
        }

        fun observeLyrics(mediaId: String): Flow<String?> =
            database
                .lyrics(mediaId)
                .map { entity -> entity?.lyrics }
                .distinctUntilChanged()

        fun observePreferences(): Flow<LyricsRenderingPreferences> =
            preferences
                .map { values ->
                    LyricsRenderingPreferences(
                        clickEnabled = values[LyricsClickKey] ?: true,
                        showTranslations = values[TranslateLyricsKey] ?: true,
                        scrollEnabled = values[LyricsScrollKey] ?: true,
                        textSizeSp = values[LyricsTextSizeKey] ?: 26f,
                        lineSpacing = values[LyricsLineSpacingKey] ?: 1.3f,
                        lineBlurEnabled = values[LyricsLineBlurKey] ?: true,
                        v2BounceFactor = values[LyricsV2BounceFactorKey] ?: 1f,
                        v2GlowFactor = values[LyricsV2GlowFactorKey] ?: 1f,
                        v2FillTransitionWidthDp = values[LyricsV2FillTransitionWidthKey] ?: 8f,
                        v2LrcBounceEnabled = values[LyricsV2LrcBounceEnabledKey] ?: true,
                        romanization =
                            LyricsRomanizationPreferences(
                                romanizeJapanese = values[LyricsRomanizeJapaneseKey] ?: true,
                                romanizeKorean = values[LyricsRomanizeKoreanKey] ?: true,
                                romanizeChinese = values[LyricsRomanizeChineseKey] ?: true,
                                romanizeHindi = values[LyricsRomanizeHindiKey] ?: true,
                                romanizeOther = values[LyricsRomanizeOtherLanguagesKey] ?: true,
                            ),
                    )
                }.distinctUntilChanged()
    }
