package com.parisara.cycle.data.repository

import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.parisara.cycle.BuildConfig
import com.parisara.cycle.data.remote.api.DirectionsApiService
import com.parisara.cycle.data.remote.dto.RouteDto
import com.parisara.cycle.domain.model.SafeRouteResult
import com.parisara.cycle.domain.repository.RouteRepository
import com.parisara.cycle.util.Co2Calculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RouteRepositoryImpl @Inject constructor(
    private val directionsApiService: DirectionsApiService
) : RouteRepository {

    override suspend fun getSafeRoute(
        origin: LatLng,
        destination: LatLng
    ): Result<SafeRouteResult> = withContext(Dispatchers.IO) {
        try {
            val originStr = "${origin.latitude},${origin.longitude}"
            val destStr = "${destination.latitude},${destination.longitude}"

            val response = directionsApiService.getDirections(
                origin = originStr,
                destination = destStr,
                key = BuildConfig.MAPS_API_KEY
            )

            if (response.routes.isNullOrEmpty()) {
                return@withContext Result.failure(Exception("No routes found"))
            }

            val safeRoute = selectSafestRoute(response.routes)
            val allPolylines = response.routes.map { route ->
                decodePolyline(route.overviewPolyline.points)
            }

            val totalDistanceKm = safeRoute.legs.sumOf { it.distance.value } / 1000.0
            val totalDurationSeconds = safeRoute.legs.sumOf { it.duration.value }
            val durationMinutes = totalDurationSeconds / 60
            val co2Saved = Co2Calculator.calculate(totalDistanceKm)

            val result = SafeRouteResult(
                polylinePoints = decodePolyline(safeRoute.overviewPolyline.points),
                distanceKm = totalDistanceKm,
                durationMinutes = durationMinutes,
                co2SavedGrams = co2Saved,
                allRoutePolylines = allPolylines
            )

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun selectSafestRoute(routes: List<RouteDto>): RouteDto {
        return routes.minByOrNull { route ->
            val distance = route.legs.sumOf { it.distance.value }
            val warningPenalty = (route.warnings?.size ?: 0) * 500
            val highwayPenalty = route.legs
                .flatMap { it.steps }
                .count { step ->
                    val inst = step.htmlInstructions.lowercase()
                    inst.contains("nh") || inst.contains("sh") ||
                    inst.contains("highway") || inst.contains("expressway") ||
                    inst.contains("bypass") || inst.contains("national")
                } * 1000
            distance + warningPenalty + highwayPenalty
        } ?: routes.first()
    }

    private fun decodePolyline(encoded: String): List<LatLng> {
        val poly = mutableListOf<LatLng>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlat = if ((result and 1) != 0) (result shr 1).inv() else result shr 1
            lat += dlat

            shift = 0
            result = 0
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlng = if ((result and 1) != 0) (result shr 1).inv() else result shr 1
            lng += dlng

            poly.add(LatLng(lat / 1E5, lng / 1E5))
        }
        return poly
    }
}