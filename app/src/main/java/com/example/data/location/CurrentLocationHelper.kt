package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

sealed interface DetectedLocationResult {
    data class Success(
        val addressLine: String,
        val landmark: String,
        val pincode: String,
        val latitude: Double,
        val longitude: Double
    ) : DetectedLocationResult

    data object PermissionRequired : DetectedLocationResult
    data object LocationDisabled : DetectedLocationResult
    data class Unavailable(val message: String) : DetectedLocationResult
}

object CurrentLocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentAddress(context: Context): DetectedLocationResult {
        if (!hasLocationPermission(context)) {
            return DetectedLocationResult.PermissionRequired
        }

        val locationManager = context.getSystemService(LocationManager::class.java)
            ?: return DetectedLocationResult.Unavailable("Location service is unavailable on this device.")

        if (!LocationManagerCompat.isLocationEnabled(locationManager)) {
            return DetectedLocationResult.LocationDisabled
        }

        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val candidateProviders = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            if (hasFine) {
                add(LocationManager.GPS_PROVIDER)
            }
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }.filter { provider ->
            runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)
        }

        val location = withTimeoutOrNull(8000L) {
            // Try active single location request on primary enabled provider first
            val activeProvider = candidateProviders.firstOrNull()
            val fresh = if (activeProvider != null) {
                requestSingleLocation(context, locationManager, activeProvider)
            } else null

            fresh ?: bestLastKnownLocation(locationManager, candidateProviders)
        } ?: bestLastKnownLocation(locationManager, candidateProviders)

        if (location == null) {
            return DetectedLocationResult.Unavailable(
                "Could not lock GPS signal right now. Please move near an open area or enter address manually."
            )
        }

        val geocoded = reverseGeocode(context, location.latitude, location.longitude)
        if (geocoded != null) {
            val streetParts = listOfNotNull(
                geocoded.featureName?.takeIf { it.isNotBlank() && !it.equals(geocoded.postalCode, true) },
                geocoded.thoroughfare?.takeIf { it.isNotBlank() },
                geocoded.subLocality?.takeIf { it.isNotBlank() },
                geocoded.locality?.takeIf { it.isNotBlank() },
                geocoded.adminArea?.takeIf { it.isNotBlank() }
            ).distinct()

            val formattedLine = streetParts.joinToString(", ")
                .ifBlank { geocoded.getAddressLine(0).orEmpty() }
                .ifBlank {
                    String.format(
                        Locale.US,
                        "GPS Location (%.5f, %.5f)",
                        location.latitude,
                        location.longitude
                    )
                }

            val landmarkText = listOfNotNull(
                geocoded.subLocality?.takeIf { it.isNotBlank() },
                geocoded.locality?.takeIf { it.isNotBlank() }
            ).distinct().joinToString(", ").ifBlank { "Near Current GPS Pin" }

            val pin = geocoded.postalCode.orEmpty().filter { it.isDigit() }.take(6)

            return DetectedLocationResult.Success(
                addressLine = formattedLine.take(200),
                landmark = landmarkText.take(100),
                pincode = pin,
                latitude = location.latitude,
                longitude = location.longitude
            )
        }

        return DetectedLocationResult.Success(
            addressLine = String.format(
                Locale.US,
                "GPS Pin (%.5f, %.5f) — add house/street name",
                location.latitude,
                location.longitude
            ),
            landmark = "Near Current GPS Pin",
            pincode = "",
            latitude = location.latitude,
            longitude = location.longitude
        )
    }

    @SuppressLint("MissingPermission")
    private fun bestLastKnownLocation(
        locationManager: LocationManager,
        providers: List<String>
    ): Location? {
        return providers.mapNotNull { provider ->
            runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocation(
        context: Context,
        locationManager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        val cancellationSignal = CancellationSignal()
        cont.invokeOnCancellation { cancellationSignal.cancel() }

        runCatching {
            LocationManagerCompat.getCurrentLocation(
                locationManager,
                provider,
                cancellationSignal,
                ContextCompat.getMainExecutor(context)
            ) { loc ->
                if (cont.isActive) cont.resume(loc)
            }
        }.onFailure {
            if (cont.isActive) cont.resume(null)
        }
    }

    private suspend fun reverseGeocode(
        context: Context,
        latitude: Double,
        longitude: Double
    ): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(4000L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                }.getOrNull()
            }
        }
    }
}
