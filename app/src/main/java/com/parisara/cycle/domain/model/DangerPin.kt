package com.parisara.cycle.domain.model

data class DangerPin(
    val id: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val type: HazardType = HazardType.POTHOLE,
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val reportedBy: String = ""
) {
    val isStale: Boolean
        get() = System.currentTimeMillis() - timestamp > 86400000L
}