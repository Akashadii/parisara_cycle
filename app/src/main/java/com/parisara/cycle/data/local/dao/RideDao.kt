package com.parisara.cycle.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.parisara.cycle.data.local.entity.RideEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RideDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRide(ride: RideEntity)

    @Query("SELECT * FROM rides ORDER BY date DESC")
    fun getAllRides(): Flow<List<RideEntity>>

    @Query("SELECT * FROM rides WHERE date >= :startDate ORDER BY date DESC")
    fun getRidesSince(startDate: Long): Flow<List<RideEntity>>

    @Query("SELECT COALESCE(SUM(co2SavedGrams), 0) FROM rides")
    fun getTotalCo2(): Flow<Int>

    @Query("SELECT COALESCE(SUM(co2SavedGrams), 0) FROM rides WHERE date >= :startOfDay")
    fun getTodayCo2(startOfDay: Long): Flow<Int>

    @Query("SELECT COALESCE(SUM(co2SavedGrams), 0) FROM rides WHERE date >= :startOfWeek")
    fun getWeekCo2(startOfWeek: Long): Flow<Int>

    @Query("SELECT COALESCE(SUM(co2SavedGrams), 0) FROM rides WHERE date >= :startOfMonth")
    fun getMonthCo2(startOfMonth: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM rides")
    fun getTotalRideCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(distanceKm), 0.0) FROM rides")
    fun getTotalDistance(): Flow<Double>

    @Query("SELECT * FROM rides ORDER BY date DESC LIMIT :limit OFFSET :offset")
    fun getRidesPaginated(limit: Int, offset: Int): Flow<List<RideEntity>>

    @Query("DELETE FROM rides")
    suspend fun deleteAllRides()
}