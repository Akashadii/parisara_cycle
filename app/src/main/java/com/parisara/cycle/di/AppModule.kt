package com.parisara.cycle.di

import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.PlacesClient
import com.parisara.cycle.data.remote.GeminiRepository
import com.parisara.cycle.data.remote.api.DirectionsApiService
import com.parisara.cycle.data.remote.api.PlacesApiService
import com.parisara.cycle.data.repository.BuddyRepositoryImpl
import com.parisara.cycle.data.repository.DangerPinRepositoryImpl
import com.parisara.cycle.data.repository.PitStopRepositoryImpl
import com.parisara.cycle.data.repository.RideRepositoryImpl
import com.parisara.cycle.data.repository.RouteRepositoryImpl
import com.parisara.cycle.domain.repository.BuddyRepository
import com.parisara.cycle.domain.repository.DangerPinRepository
import com.parisara.cycle.domain.repository.PitStopRepository
import com.parisara.cycle.domain.repository.RideRepository
import com.parisara.cycle.domain.repository.RouteRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideRouteRepository(
        directionsApiService: DirectionsApiService
    ): RouteRepository {
        return RouteRepositoryImpl(directionsApiService)
    }

    @Provides
    @Singleton
    fun provideRideRepository(
        rideDao: com.parisara.cycle.data.local.dao.RideDao
    ): RideRepository {
        return RideRepositoryImpl(rideDao)
    }

    @Provides
    @Singleton
    fun providePitStopRepository(
        placesApiService: PlacesApiService,
        pitStopDao: com.parisara.cycle.data.local.dao.PitStopDao
    ): PitStopRepository {
        return PitStopRepositoryImpl(placesApiService, pitStopDao)
    }

    @Provides
    @Singleton
    fun provideBuddyRepository(
        auth: com.google.firebase.auth.FirebaseAuth,
        database: com.google.firebase.database.FirebaseDatabase
    ): BuddyRepository {
        return BuddyRepositoryImpl(auth, database)
    }

    @Provides
    @Singleton
    fun provideDangerPinRepository(
        database: com.google.firebase.database.FirebaseDatabase,
        auth: com.google.firebase.auth.FirebaseAuth
    ): DangerPinRepository {
        return DangerPinRepositoryImpl(database, auth)
    }

    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(
        @ApplicationContext context: android.content.Context
    ): FusedLocationProviderClient {
        return LocationServices.getFusedLocationProviderClient(context)
    }
}