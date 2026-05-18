package com.parisara.cycle.domain.usecase

import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.repository.BuddyRepository
import javax.inject.Inject

class StopBuddySharingUseCase @Inject constructor(
    private val buddyRepository: BuddyRepository
) {
    suspend operator fun invoke() {
        buddyRepository.stopSharing()
    }
}