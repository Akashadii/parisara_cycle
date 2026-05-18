package com.parisara.cycle.domain.model

import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.util.Co2Calculator

data class SafeRouteResult(
    val polylinePoints: List<LatLng>,
    val distanceKm: Double,
    val durationMinutes: Int,
    val co2SavedGrams: Int,
    val allRoutePolylines: List<List<LatLng>>
) {
    val formattedDistance: String
        get() = "%.1f km".format(distanceKm)

    val formattedDuration: String
        get() = "$durationMinutes min"

    val formattedCo2: String
        get() = Co2Calculator.format(co2SavedGrams)
}