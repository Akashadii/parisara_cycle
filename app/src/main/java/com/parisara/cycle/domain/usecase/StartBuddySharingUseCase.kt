package com.parisara.cycle.domain.usecase

import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.model.BuddyLocation
import com.parisara.cycle.domain.repository.BuddyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StartBuddySharingUseCase @Inject constructor(
    private val buddyRepository: BuddyRepository
) {
    suspend operator fun invoke(location: LatLng, displayName: String) {
        buddyRepository.startSharing(location, displayName)
    }
}