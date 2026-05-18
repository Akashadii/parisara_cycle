package com.parisara.cycle.domain.usecase

import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.model.SafeRouteResult
import com.parisara.cycle.domain.repository.RouteRepository
import javax.inject.Inject

class GetSafeRouteUseCase @Inject constructor(
    private val routeRepository: RouteRepository
) {
    suspend operator fun invoke(origin: LatLng, destination: LatLng): Result<SafeRouteResult> {
        return routeRepository.getSafeRoute(origin, destination)
    }
}