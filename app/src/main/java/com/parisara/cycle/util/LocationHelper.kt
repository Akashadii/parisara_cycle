package com.parisara.cycle.util

import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private var locationCallback: LocationCallback? = null
    private var isUpdating = false

    // Default fallback: Center of India
    private val defaultLocation = LatLng(20.5937, 78.9629)

    suspend fun getCurrentLocation(): LatLng {
        return try {
            // Try to get the most accurate current location
            val location = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).await()
            
            if (location != null) {
                LatLng(location.latitude, location.longitude)
            } else {
                // Fallback to last known if current is null
                val lastLoc = fusedLocationClient.lastLocation.await()
                lastLoc?.let { LatLng(it.latitude, it.longitude) } ?: defaultLocation
            }
        } catch (e: SecurityException) {
            defaultLocation
        } catch (e: Exception) {
            defaultLocation
        }
    }

    fun startLocationUpdates(
        intervalMs: Long,
        priority: Int = Priority.PRIORITY_HIGH_ACCURACY,
        callback: (LatLng) -> Unit
    ) {
        if (isUpdating) return

        try {
            val locationRequest = LocationRequest.Builder(intervalMs)
                .setPriority(priority)
                .setMinUpdateIntervalMillis(intervalMs / 2)
                .build()

            locationCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    result.lastLocation?.let { location ->
                        callback(LatLng(location.latitude, location.longitude))
                    }
                }
            }

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback!!,
                context.mainLooper
            )
            isUpdating = true
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun stopLocationUpdates() {
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
        locationCallback = null
        isUpdating = false
    }
}