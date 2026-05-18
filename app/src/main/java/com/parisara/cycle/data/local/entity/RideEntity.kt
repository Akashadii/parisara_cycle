package com.parisara.cycle.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.parisara.cycle.domain.model.RideData

@Entity(tableName = "rides")
data class RideEntity(
    @PrimaryKey val id: String,
    val date: Long,
    val distanceKm: Double,
    val co2SavedGrams: Int,
    val durationMinutes: Int,
    val startLat: Double,
    val startLng: Double,
    val endLat: Double,
    val endLng: Double
) {
    fun toRideData(): RideData {
        return RideData(
            id = id,
            date = date,
            distanceKm = distanceKm,
            co2SavedGrams = co2SavedGrams,
            durationMinutes = durationMinutes,
            startLat = startLat,
            startLng = startLng,
            endLat = endLat,
            endLng = endLng
        )
    }

    companion object {
        fun fromRideData(rideData: RideData): RideEntity {
            return RideEntity(
                id = rideData.id,
                date = rideData.date,
                distanceKm = rideData.distanceKm,
                co2SavedGrams = rideData.co2SavedGrams,
                durationMinutes = rideData.durationMinutes,
                startLat = rideData.startLat,
                startLng = rideData.startLng,
                endLat = rideData.endLat,
                endLng = rideData.endLng
            )
        }
    }
}