package com.parisara.cycle.domain.repository

import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.model.PitStop
import com.parisara.cycle.domain.model.PitStopType
import kotlinx.coroutines.flow.Flow

interface PitStopRepository {
    suspend fun findPitStops(location: LatLng, type: PitStopType): List<PitStop>
    fun getCachedPitStops(type: PitStopType): Flow<List<PitStop>>
    suspend fun refreshPitStops(location: LatLng, type: PitStopType)
}