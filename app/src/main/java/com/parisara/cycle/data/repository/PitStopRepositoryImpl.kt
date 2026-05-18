package com.parisara.cycle.data.repository

import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.BuildConfig
import com.parisara.cycle.data.local.dao.PitStopDao
import com.parisara.cycle.data.local.entity.PitStopEntity
import com.parisara.cycle.data.remote.api.PlacesApiService
import com.parisara.cycle.domain.model.PitStop
import com.parisara.cycle.domain.model.PitStopType
import com.parisara.cycle.domain.repository.PitStopRepository
import com.parisara.cycle.util.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Singleton
class PitStopRepositoryImpl @Inject constructor(
    private val placesApiService: PlacesApiService,
    private val pitStopDao: PitStopDao
) : PitStopRepository {

    override suspend fun findPitStops(location: LatLng, type: PitStopType): List<PitStop> {
        return try {
            val keyword = when (type) {
                PitStopType.REPAIR_SHOP -> "cycle repair|bicycle shop|bike repair"
                PitStopType.WATER_POINT -> "water|drinking water"
            }

            val locationStr = "${location.latitude},${location.longitude}"
            val response = placesApiService.getNearbyPlaces(
                location = locationStr,
                radius = 5000,
                keyword = keyword,
                key = BuildConfig.MAPS_API_KEY
            )

            response.results?.map { place ->
                val placeLocation = place.geometry.location
                val distance = calculateDistance(
                    location.latitude, location.longitude,
                    placeLocation.lat, placeLocation.lng
                )

                PitStop(
                    placeId = place.placeId,
                    name = place.name,
                    lat = placeLocation.lat,
                    lng = placeLocation.lng,
                    type = type,
                    distanceMeters = distance,
                    isOpen = place.openingHours?.openNow ?: true,
                    rating = place.rating ?: 0f,
                    address = place.formattedAddress ?: place.vicinity ?: "",
                    openingHours = place.openingHours?.weekdayText?.joinToString("\n") ?: ""
                )
            }?.sortedBy { it.distanceMeters } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun getCachedPitStops(type: PitStopType): Flow<List<PitStop>> {
        return pitStopDao.getPitStopsByType(type.name).map { entities ->
            entities.map { it.toPitStop() }
        }
    }

    override suspend fun refreshPitStops(location: LatLng, type: PitStopType) {
        val pitStops = findPitStops(location, type)
        val entities = pitStops.map { PitStopEntity.fromPitStop(it) }
        pitStopDao.deleteByType(type.name)
        pitStopDao.insertPitStops(entities)
    }

    private fun calculateDistance(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Int {
        val earthRadius = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (earthRadius * c).toInt()
    }
}