package com.parisara.cycle.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.parisara.cycle.data.local.entity.PitStopEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PitStopDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPitStops(pitStops: List<PitStopEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPitStop(pitStop: PitStopEntity)

    @Query("SELECT * FROM pitstops WHERE type = :type ORDER BY distanceMeters ASC")
    fun getPitStopsByType(type: String): Flow<List<PitStopEntity>>

    @Query("SELECT * FROM pitstops WHERE cachedAt > :minCacheTime ORDER BY distanceMeters ASC")
    fun getValidPitStops(minCacheTime: Long): Flow<List<PitStopEntity>>

    @Query("DELETE FROM pitstops WHERE cachedAt < :maxCacheAge")
    suspend fun deleteOldCache(maxCacheAge: Long)

    @Query("DELETE FROM pitstops WHERE type = :type")
    suspend fun deleteByType(type: String)
}