package com.parisara.cycle.data.repository

import com.parisara.cycle.data.local.dao.RideDao
import com.parisara.cycle.data.local.entity.RideEntity
import com.parisara.cycle.domain.model.RideData
import com.parisara.cycle.domain.repository.RideRepository
import com.parisara.cycle.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RideRepositoryImpl @Inject constructor(
    private val rideDao: RideDao
) : RideRepository {

    override suspend fun saveRide(rideData: RideData) {
        rideDao.insertRide(RideEntity.fromRideData(rideData))
    }

    override fun getAllRides(): Flow<List<RideData>> {
        return rideDao.getAllRides().map { entities ->
            entities.map { it.toRideData() }
        }
    }

    override fun getRecentRides(limit: Int): Flow<List<RideData>> {
        return rideDao.getRidesPaginated(limit, 0).map { entities ->
            entities.map { it.toRideData() }
        }
    }

    override fun getTotalCo2(): Flow<Int> {
        return rideDao.getTotalCo2()
    }

    override fun getTodayCo2(): Flow<Int> {
        return rideDao.getTodayCo2(DateUtils.startOfToday())
    }

    override fun getWeekCo2(): Flow<Int> {
        return rideDao.getWeekCo2(DateUtils.startOfThisWeek())
    }

    override fun getMonthCo2(): Flow<Int> {
        return rideDao.getMonthCo2(DateUtils.startOfThisMonth())
    }

    override fun getTotalRides(): Flow<Int> {
        return rideDao.getTotalRideCount()
    }

    override fun getTotalDistance(): Flow<Double> {
        return rideDao.getTotalDistance()
    }

    override suspend fun clearAllRides() {
        rideDao.deleteAllRides()
    }
}