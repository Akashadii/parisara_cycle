package com.parisara.cycle.domain.model

data class BuddyLocation(
    val userId: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val displayName: String = "Cyclist Nearby"
) {
    val isStale: Boolean
        get() = System.currentTimeMillis() - timestamp > 120000L
}