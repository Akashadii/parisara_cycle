package com.parisara.cycle.domain.usecase

import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.model.PitStop
import com.parisara.cycle.domain.model.PitStopType
import com.parisara.cycle.domain.repository.PitStopRepository
import javax.inject.Inject

class FindPitStopsUseCase @Inject constructor(
    private val pitStopRepository: PitStopRepository
) {
    suspend operator fun invoke(location: LatLng, type: PitStopType): List<PitStop> {
        return pitStopRepository.findPitStops(location, type)
    }
}