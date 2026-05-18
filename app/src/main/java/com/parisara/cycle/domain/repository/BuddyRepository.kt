package com.parisara.cycle.domain.repository

import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.model.BuddyLocation
import kotlinx.coroutines.flow.Flow

interface BuddyRepository {
    fun observeBuddies(): Flow<List<BuddyLocation>>
    suspend fun startSharing(location: LatLng, displayName: String)
    suspend fun updateLocation(location: LatLng)
    suspend fun stopSharing()
}