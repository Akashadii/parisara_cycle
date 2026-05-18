package com.parisara.cycle.domain.model

data class EcoStats(
    val todayCo2Grams: Int,
    val weekCo2Grams: Int,
    val monthCo2Grams: Int,
    val allTimeCo2Grams: Int,
    val totalRides: Int,
    val totalDistanceKm: Double,
    val last7DaysData: List<DayStats>
)

data class DayStats(
    val dayLabel: String,
    val co2Grams: Int,
    val distanceKm: Double
)