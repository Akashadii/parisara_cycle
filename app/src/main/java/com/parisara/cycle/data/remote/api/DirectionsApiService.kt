package com.parisara.cycle.data.remote.api

import com.parisara.cycle.data.remote.dto.DirectionsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface DirectionsApiService {
    @GET("directions/json")
    suspend fun getDirections(
        @Query("origin") origin: String,
        @Query("destination") destination: String,
        @Query("mode") mode: String = "bicycling",
        @Query("alternatives") alternatives: Boolean = true,
        @Query("avoid") avoid: String = "highways|tolls|ferries",
        @Query("key") key: String
    ): DirectionsResponse
}