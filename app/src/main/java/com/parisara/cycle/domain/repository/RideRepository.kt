package com.parisara.cycle.domain.repository

import com.parisara.cycle.domain.model.RideData
import kotlinx.coroutines.flow.Flow

interface RideRepository {
    suspend fun saveRide(rideData: RideData)
    fun getAllRides(): Flow<List<RideData>>
    fun getRecentRides(limit: Int): Flow<List<RideData>>
    fun getTotalCo2(): Flow<Int>
    fun getTodayCo2(): Flow<Int>
    fun getWeekCo2(): Flow<Int>
    fun getMonthCo2(): Flow<Int>
    fun getTotalRides(): Flow<Int>
    fun getTotalDistance(): Flow<Double>
    suspend fun clearAllRides()
}