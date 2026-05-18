package com.parisara.cycle.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PlacesResponse(
    @SerializedName("results") val results: List<PlaceDto>?,
    @SerializedName("status") val status: String,
    @SerializedName("next_page_token") val nextPageToken: String?
)

data class PlaceDto(
    @SerializedName("place_id") val placeId: String,
    @SerializedName("name") val name: String,
    @SerializedName("formatted_address") val formattedAddress: String?,
    @SerializedName("vicinity") val vicinity: String?,
    @SerializedName("geometry") val geometry: GeometryDto,
    @SerializedName("rating") val rating: Float?,
    @SerializedName("opening_hours") val openingHours: OpeningHoursDto?,
    @SerializedName("formatted_phone_number") val formattedPhoneNumber: String?,
    @SerializedName("types") val types: List<String>?
)

data class GeometryDto(
    @SerializedName("location") val location: LocationDto
)

data class OpeningHoursDto(
    @SerializedName("open_now") val openNow: Boolean?,
    @SerializedName("weekday_text") val weekdayText: List<String>?
)

data class PlaceAutocompleteResponse(
    @SerializedName("predictions") val predictions: List<PredictionDto>?,
    @SerializedName("status") val status: String
)

data class PredictionDto(
    @SerializedName("place_id") val placeId: String,
    @SerializedName("description") val description: String,
    @SerializedName("structured_formatting") val structuredFormatting: StructuredFormattingDto,
    @SerializedName("types") val types: List<String>?
)

data class StructuredFormattingDto(
    @SerializedName("main_text") val mainText: String,
    @SerializedName("secondary_text") val secondaryText: String
)