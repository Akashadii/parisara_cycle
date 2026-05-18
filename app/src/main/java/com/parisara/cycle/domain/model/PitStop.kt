package com.parisara.cycle.domain.model

data class PitStop(
    val placeId: String,
    val name: String,
    val lat: Double,
    val lng: Double,
    val type: PitStopType,
    val distanceMeters: Int,
    val isOpen: Boolean = true,
    val rating: Float = 0f,
    val address: String = "",
    val phone: String = "",
    val openingHours: String = ""
) {
    val formattedDistance: String
        get() = if (distanceMeters >= 1000) {
            "%.1f km away".format(distanceMeters / 1000.0)
        } else {
            "$distanceMeters m away"
        }

    val formattedRating: String
        get() = "%.1f".format(rating)
}