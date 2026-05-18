package com.parisara.cycle.data.remote.api

import com.parisara.cycle.data.remote.dto.PlaceAutocompleteResponse
import com.parisara.cycle.data.remote.dto.PlacesResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface PlacesApiService {
    @GET("place/nearbysearch/json")
    suspend fun getNearbyPlaces(
        @Query("location") location: String,
        @Query("radius") radius: Int = 5000,
        @Query("keyword") keyword: String,
        @Query("type") type: String? = null,
        @Query("key") key: String
    ): PlacesResponse

    @GET("place/autocomplete/json")
    suspend fun getAutocomplete(
        @Query("input") input: String,
        @Query("location") location: String? = null,
        @Query("radius") radius: Int = 50000,
        @Query("types") types: String = "establishment|geocode",
        @Query("key") key: String
    ): PlaceAutocompleteResponse

    @GET("place/details/json")
    suspend fun getPlaceDetails(
        @Query("place_id") placeId: String,
        @Query("fields") fields: String = "name,formatted_address,geometry,opening_hours,rating,formatted_phone_number",
        @Query("key") key: String
    ): PlacesResponse
}