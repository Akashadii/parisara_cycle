package com.parisara.cycle.domain.repository

import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.model.SafeRouteResult

interface RouteRepository {
    suspend fun getSafeRoute(
        origin: LatLng,
        destination: LatLng
    ): Result<SafeRouteResult>
}