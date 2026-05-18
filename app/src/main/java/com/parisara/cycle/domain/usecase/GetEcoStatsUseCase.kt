package com.parisara.cycle.domain.usecase

import com.parisara.cycle.domain.model.DayStats
import com.parisara.cycle.domain.model.EcoStats
import com.parisara.cycle.domain.repository.RideRepository
import com.parisara.cycle.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetEcoStatsUseCase @Inject constructor(
    private val rideRepository: RideRepository
) {
    operator fun invoke(): Flow<EcoStats> {
        return combine(
            rideRepository.getTodayCo2(),
            rideRepository.getWeekCo2(),
            rideRepository.getMonthCo2(),
            rideRepository.getTotalCo2(),
            rideRepository.getTotalRides(),
            rideRepository.getTotalDistance(),
            rideRepository.getAllRides()
        ) { values ->
            val todayCo2 = values[0] as Int
            val weekCo2 = values[1] as Int
            val monthCo2 = values[2] as Int
            val allTimeCo2 = values[3] as Int
            val totalRides = values[4] as Int
            val totalDistance = values[5] as Double
            @Suppress("UNCHECKED_CAST")
            val allRides = values[6] as List<com.parisara.cycle.domain.model.RideData>

            val last7Days = (0..6).map { daysAgo ->
                val dayStart = DateUtils.startOfToday() - (daysAgo * 86400000L)
                val dayEnd = dayStart + 86400000L
                val dayRides = allRides.filter { it.date in dayStart until dayEnd }
                val dayCo2 = dayRides.sumOf { it.co2SavedGrams }
                val dayDistance = dayRides.sumOf { it.distanceKm }
                DayStats(
                    dayLabel = DateUtils.getDayLabel(daysAgo),
                    co2Grams = dayCo2,
                    distanceKm = dayDistance
                )
            }.reversed()

            EcoStats(
                todayCo2Grams = todayCo2,
                weekCo2Grams = weekCo2,
                monthCo2Grams = monthCo2,
                allTimeCo2Grams = allTimeCo2,
                totalRides = totalRides,
                totalDistanceKm = totalDistance,
                last7DaysData = last7Days
            )
        }
    }
}