package com.parisara.cycle.domain.usecase

import com.parisara.cycle.domain.model.DayStats
import com.parisara.cycle.domain.model.RideData
import com.parisara.cycle.domain.repository.RideRepository
import com.parisara.cycle.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetMonthlyStatsUseCase @Inject constructor(
    private val rideRepository: RideRepository
) {
    operator fun invoke(): Flow<List<DayStats>> {
        return rideRepository.getAllRides().map { rides ->
            (0..29).map { daysAgo ->
                val dayStart = DateUtils.startOfThisMonth() - (daysAgo * 86400000L)
                val dayEnd = dayStart + 86400000L
                val dayRides = rides.filter { it.date in dayStart until dayEnd }
                val dayCo2 = dayRides.sumOf { it.co2SavedGrams }
                val dayDistance = dayRides.sumOf { it.distanceKm }
                DayStats(
                    dayLabel = DateUtils.getDayLabel(daysAgo),
                    co2Grams = dayCo2,
                    distanceKm = dayDistance
                )
            }.reversed()
        }
    }
}