package com.parisara.cycle.domain.usecase

import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.model.RideData
import com.parisara.cycle.domain.repository.RideRepository
import com.parisara.cycle.util.Co2Calculator
import java.util.UUID
import javax.inject.Inject

class LogRideUseCase @Inject constructor(
    private val rideRepository: RideRepository
) {
    suspend operator fun invoke(
        distanceKm: Double,
        durationMinutes: Int,
        startLocation: LatLng,
        endLocation: LatLng
    ): RideData {
        val co2Saved = Co2Calculator.calculate(distanceKm)
        val rideData = RideData(
            id = UUID.randomUUID().toString(),
            date = System.currentTimeMillis(),
            distanceKm = distanceKm,
            co2SavedGrams = co2Saved,
            durationMinutes = durationMinutes,
            startLat = startLocation.latitude,
            startLng = startLocation.longitude,
            endLat = endLocation.latitude,
            endLng = endLocation.longitude
        )
        rideRepository.saveRide(rideData)
        return rideData
    }
}