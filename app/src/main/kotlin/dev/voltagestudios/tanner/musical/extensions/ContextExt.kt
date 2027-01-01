/*
 * CircleMusic (2026)
 * © Tanner Voltage
 * © Rukamori (original developer) — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.voltagestudios.tanner.musical.extensions

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dev.voltagestudios.tanner.musical.constants.InnerTubeCookieKey
import dev.voltagestudios.tanner.musical.constants.YtmSyncKey
import dev.voltagestudios.tanner.musical.innertube.utils.hasYouTubeLoginCookie
import dev.voltagestudios.tanner.musical.utils.dataStore
import dev.voltagestudios.tanner.musical.utils.get

fun Context.isSyncEnabled(): Boolean = dataStore.get(YtmSyncKey, true) && isUserLoggedIn()

fun Context.isUserLoggedIn(): Boolean {
    val cookie = dataStore[InnerTubeCookieKey] ?: ""
    return hasYouTubeLoginCookie(cookie) && isInternetConnected()
}

fun Context.isInternetConnected(): Boolean {
    val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val networkCapabilities = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
    return networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ?: false
}
