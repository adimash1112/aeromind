package kz.aeromind.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kz.aeromind.domain.GeoPoint
import kz.aeromind.domain.LocationSource
import kotlin.coroutines.resume

data class Fix(val point: GeoPoint, val source: LocationSource)

class Locator(private val context: Context) {
    private fun granted(p: String) = ContextCompat.checkSelfPermission(context, p) == PackageManager.PERMISSION_GRANTED

    fun hasFine() = granted(Manifest.permission.ACCESS_FINE_LOCATION)
    fun hasAny() = hasFine() || granted(Manifest.permission.ACCESS_COARSE_LOCATION)
    fun hasBackground() = Build.VERSION.SDK_INT < 29 || granted(Manifest.permission.ACCESS_BACKGROUND_LOCATION)

    /** Одна текущая точка. Возвращает null, если определить место не удалось. */
    @SuppressLint("MissingPermission")
    suspend fun current(): Fix? {
        if (!hasAny()) return null
        val manager = context.getSystemService(LocationManager::class.java) ?: return null
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.FUSED_PROVIDER)
            .filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
        var location: Location? = null
        if (Build.VERSION.SDK_INT >= 30) {
            for (provider in providers.sortedBy { if (it == LocationManager.FUSED_PROVIDER) 0 else 1 }) {
                location = withTimeoutOrNull(12_000) {
                    suspendCancellableCoroutine { cont ->
                        val signal = CancellationSignal()
                        cont.invokeOnCancellation { signal.cancel() }
                        manager.getCurrentLocation(provider, signal, context.mainExecutor) { cont.resume(it) }
                    }
                }
                if (location != null) break
            }
        }
        if (location == null) {
            // Последняя известная точка допустима, только если она свежая.
            location = providers.mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
                .filter { System.currentTimeMillis() - it.time < 10 * 60_000 }
                .maxByOrNull { it.time }
        }
        location ?: return null
        val coarse = !hasFine() || (location.hasAccuracy() && location.accuracy > 500)
        return Fix(GeoPoint(location.latitude, location.longitude), if (coarse) LocationSource.COARSE else LocationSource.PRECISE)
    }
}
