/*
 * CircleMusic (2026)
 * © Tanner Voltage
 * © Rukamori (original developer) — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.voltagestudios.tanner.musical.updates

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import dev.voltagestudios.tanner.musical.utils.ReleaseInfo
import dev.voltagestudios.tanner.musical.utils.Updater
import javax.inject.Inject

class ChangelogRepository @Inject constructor() {
    fun observeReleases(): Flow<List<ReleaseInfo>> =
        flow {
            val cachedReleases = Updater.getCachedReleases()
            if (cachedReleases.isNotEmpty()) emit(cachedReleases)
            emit(Updater.getAllReleases(forceRefresh = true).getOrThrow())
        }.flowOn(Dispatchers.IO)
}
