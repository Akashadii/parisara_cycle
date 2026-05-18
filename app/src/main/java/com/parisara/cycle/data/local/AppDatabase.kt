package com.parisara.cycle.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.parisara.cycle.data.local.dao.PitStopDao
import com.parisara.cycle.data.local.dao.RideDao
import com.parisara.cycle.data.local.entity.PitStopEntity
import com.parisara.cycle.data.local.entity.RideEntity

@Database(
    entities = [RideEntity::class, PitStopEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rideDao(): RideDao
    abstract fun pitStopDao(): PitStopDao
}