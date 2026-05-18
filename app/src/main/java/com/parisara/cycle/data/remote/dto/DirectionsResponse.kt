package com.parisara.cycle.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DirectionsResponse(
    @SerializedName("status") val status: String,
    @SerializedName("routes") val routes: List<RouteDto>?,
    @SerializedName("geocoded_waypoints") val geocodedWaypoints: List<GeocodedWaypointDto>? = null
)

data class RouteDto(
    @SerializedName("summary") val summary: String?,
    @SerializedName("legs") val legs: List<LegDto>,
    @SerializedName("overview_polyline") val overviewPolyline: PolylineDto,
    @SerializedName("warnings") val warnings: List<String>?,
    @SerializedName("waypoint_order") val waypointOrder: List<Int>?
)

data class LegDto(
    @SerializedName("start_address") val startAddress: String?,
    @SerializedName("end_address") val endAddress: String?,
    @SerializedName("distance") val distance: DistanceDto,
    @SerializedName("duration") val duration: DurationDto,
    @SerializedName("steps") val steps: List<StepDto>
)

data class DistanceDto(
    @SerializedName("value") val value: Int,
    @SerializedName("text") val text: String?
)

data class DurationDto(
    @SerializedName("value") val value: Int,
    @SerializedName("text") val text: String?
)

data class StepDto(
    @SerializedName("html_instructions") val htmlInstructions: String,
    @SerializedName("distance") val distance: DistanceDto,
    @SerializedName("duration") val duration: DurationDto,
    @SerializedName("start_location") val StartLocationDto: LocationDto,
    @SerializedName("end_location") val endLocation: LocationDto,
    @SerializedName("polyline") val polyline: PolylineDto
)

data class LocationDto(
    @SerializedName("lat") val lat: Double,
    @SerializedName("lng") val lng: Double
)

data class PolylineDto(
    @SerializedName("points") val points: String
)

data class GeocodedWaypointDto(
    @SerializedName("geocoder_status") val geocoderStatus: String?,
    @SerializedName("place_id") val placeId: String?,
    @SerializedName("types") val types: List<String>?
)