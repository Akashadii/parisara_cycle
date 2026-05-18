package com.parisara.cycle.domain.repository

import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.model.DangerPin
import com.parisara.cycle.domain.model.HazardType
import kotlinx.coroutines.flow.Flow

interface DangerPinRepository {
    fun observeDangerPins(city: String? = null): Flow<List<DangerPin>>
    suspend fun reportDangerPin(lat: Double, lng: Double, type: HazardType, description: String): Result<Unit>
    suspend fun getDangerPinsForArea(lat: Double, lng: Double, radiusKm: Double): List<DangerPin>
}