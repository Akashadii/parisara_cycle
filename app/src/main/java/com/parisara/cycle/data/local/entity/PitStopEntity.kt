package com.parisara.cycle.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.parisara.cycle.domain.model.PitStop
import com.parisara.cycle.domain.model.PitStopType

@Entity(tableName = "pitstops")
data class PitStopEntity(
    @PrimaryKey val placeId: String,
    val name: String,
    val lat: Double,
    val lng: Double,
    val type: String,
    val distanceMeters: Int,
    val isOpen: Boolean,
    val rating: Float,
    val cachedAt: Long,
    val address: String = "",
    val phone: String = "",
    val openingHours: String = ""
) {
    fun toPitStop(): PitStop {
        return PitStop(
            placeId = placeId,
            name = name,
            lat = lat,
            lng = lng,
            type = PitStopType.valueOf(type),
            distanceMeters = distanceMeters,
            isOpen = isOpen,
            rating = rating,
            address = address,
            phone = phone,
            openingHours = openingHours
        )
    }

    companion object {
        fun fromPitStop(pitStop: PitStop): PitStopEntity {
            return PitStopEntity(
                placeId = pitStop.placeId,
                name = pitStop.name,
                lat = pitStop.lat,
                lng = pitStop.lng,
                type = pitStop.type.name,
                distanceMeters = pitStop.distanceMeters,
                isOpen = pitStop.isOpen,
                rating = pitStop.rating,
                cachedAt = System.currentTimeMillis(),
                address = pitStop.address,
                phone = pitStop.phone,
                openingHours = pitStop.openingHours
            )
        }
    }
}