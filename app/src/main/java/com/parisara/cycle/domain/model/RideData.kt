package com.parisara.cycle.domain.model

import com.parisara.cycle.util.Co2Calculator
import com.parisara.cycle.util.DateUtils

data class RideData(
    val id: String,
    val date: Long,
    val distanceKm: Double,
    val co2SavedGrams: Int,
    val durationMinutes: Int,
    val startLat: Double = 0.0,
    val startLng: Double = 0.0,
    val endLat: Double = 0.0,
    val endLng: Double = 0.0
) {
    val formattedDistance: String
        get() = "%.1f km".format(distanceKm)

    val formattedDuration: String
        get() = DateUtils.formatDuration(durationMinutes)

    val formattedCo2: String
        get() = Co2Calculator.format(co2SavedGrams)

    val formattedDate: String
        get() = DateUtils.formatDate(date)
}