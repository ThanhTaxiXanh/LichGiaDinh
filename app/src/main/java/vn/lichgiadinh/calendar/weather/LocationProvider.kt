package vn.lichgiadinh.calendar.weather

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

enum class LocationError {
    PERMISSION_MISSING,
    UNAVAILABLE
}

sealed interface LocationOutcome {
    data class Success(val place: Place) : LocationOutcome
    data class Failure(val error: LocationError) : LocationOutcome
}

interface LocationProvider {
    suspend fun currentPlace(): LocationOutcome
}

fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

internal class AndroidLocationProvider(context: Context) : LocationProvider {
    private val appContext = context.applicationContext

    override suspend fun currentPlace(): LocationOutcome {
        if (!hasLocationPermission(appContext)) {
            return LocationOutcome.Failure(LocationError.PERMISSION_MISSING)
        }
        return try {
            withContext(Dispatchers.IO) {
                val location = findLocation()
                if (location == null) {
                    LocationOutcome.Failure(LocationError.UNAVAILABLE)
                } else {
                    LocationOutcome.Success(Place(placeName(location), location.latitude, location.longitude))
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: SecurityException) {
            LocationOutcome.Failure(LocationError.PERMISSION_MISSING)
        } catch (_: Exception) {
            LocationOutcome.Failure(LocationError.UNAVAILABLE)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun findLocation(): Location? {
        val manager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { provider -> runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false) }
        if (providers.isEmpty()) return null
        val now = System.currentTimeMillis()
        val last = providers.mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
        if (last != null && now - last.time <= 10 * 60 * 1000L) return last
        val ordered = providers.sortedBy { if (it == LocationManager.NETWORK_PROVIDER) 0 else 1 }
        for (provider in ordered) {
            val current = try {
                currentLocation(manager, provider)
            } catch (_: SecurityException) {
                null
            }
            if (current != null) return current
        }
        return last?.takeIf { now - it.time <= 24 * 60 * 60 * 1000L }
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private suspend fun currentLocation(manager: LocationManager, provider: String): Location? =
        withTimeoutOrNull(12_000L) {
            suspendCancellableCoroutine { continuation ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val cancel = CancellationSignal()
                    continuation.invokeOnCancellation { cancel.cancel() }
                    manager.getCurrentLocation(
                        provider,
                        cancel,
                        ContextCompat.getMainExecutor(appContext)
                    ) { location ->
                        if (continuation.isActive) {
                            continuation.resumeWith(Result.success(location))
                        }
                    }
                } else {
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            manager.removeUpdates(this)
                            if (continuation.isActive) {
                                continuation.resumeWith(Result.success(location))
                            }
                        }

                        override fun onProviderDisabled(provider: String) {
                            manager.removeUpdates(this)
                            if (continuation.isActive) {
                                continuation.resumeWith(Result.success<Location?>(null))
                            }
                        }

                        override fun onProviderEnabled(provider: String) = Unit

                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                    }
                    continuation.invokeOnCancellation { manager.removeUpdates(listener) }
                    manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                }
            }
        }

    @Suppress("DEPRECATION")
    private fun placeName(location: Location): String {
        val fallback = "Vị trí của bạn (${String.format(Locale.ROOT, "%.2f", location.latitude)}, " +
            "${String.format(Locale.ROOT, "%.2f", location.longitude)})"
        if (!Geocoder.isPresent()) return fallback
        val address = try {
            val geocoder = Geocoder(appContext, Locale("vi", "VN"))
            geocoder.getFromLocation(location.latitude, location.longitude, 1)?.firstOrNull()
        } catch (_: Exception) {
            null
        }
        return addressParts(address).joinToString(", ").ifBlank { fallback }
    }

    private fun addressParts(address: Address?): List<String> {
        if (address == null) return emptyList()
        val local = listOfNotNull(address.locality, address.subAdminArea, address.adminArea)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        return (local + listOfNotNull(address.countryName?.trim()).filter { it.isNotEmpty() }).distinct()
    }
}
