package com.parisara.cycle.domain.usecase

import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.model.BuddyLocation
import com.parisara.cycle.domain.repository.BuddyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveBuddiesUseCase @Inject constructor(
    private val buddyRepository: BuddyRepository
) {
    operator fun invoke(): Flow<List<BuddyLocation>> {
        return buddyRepository.observeBuddies()
    }
}