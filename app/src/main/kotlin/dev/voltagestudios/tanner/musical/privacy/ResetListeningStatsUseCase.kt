/*
 * CircleMusic (2026)
 * © Tanner Voltage
 * © Rukamori (original developer) — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.voltagestudios.tanner.musical.privacy

import javax.inject.Inject

class ResetListeningStatsUseCase @Inject constructor(
    private val repository: ListeningStatsRepository,
) {
    suspend operator fun invoke() = repository.reset()
}
