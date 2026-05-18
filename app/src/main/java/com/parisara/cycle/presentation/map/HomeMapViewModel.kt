package com.parisara.cycle.presentation.map

import android.content.Context
import android.location.Geocoder
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.model.DangerPin
import com.parisara.cycle.domain.model.SafeRouteResult
import com.parisara.cycle.domain.usecase.GetDangerPinsUseCase
import com.parisara.cycle.domain.usecase.GetSafeRouteUseCase
import com.parisara.cycle.util.Co2Calculator
import com.parisara.cycle.util.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject

sealed class RouteUiState {
    object Idle : RouteUiState()
    object Loading : RouteUiState()
    data class Success(val result: SafeRouteResult) : RouteUiState()
    data class Error(val message: String) : RouteUiState()
}

@HiltViewModel
class HomeMapViewModel @Inject constructor(
    private val getSafeRouteUseCase: GetSafeRouteUseCase,
    private val getDangerPinsUseCase: GetDangerPinsUseCase,
    private val locationHelper: LocationHelper,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _routeState = MutableStateFlow<RouteUiState>(RouteUiState.Idle)
    val routeState: StateFlow<RouteUiState> = _routeState.asStateFlow()

    private val _dangerPins = MutableStateFlow<List<DangerPin>>(emptyList())
    val dangerPins: StateFlow<List<DangerPin>> = _dangerPins.asStateFlow()

    private val _currentLocation = MutableStateFlow<LatLng?>(null)
    val currentLocation: StateFlow<LatLng?> = _currentLocation.asStateFlow()

    private val _isLoadingLocation = MutableStateFlow(false)
    val isLoadingLocation: StateFlow<Boolean> = _isLoadingLocation.asStateFlow()

    private val _destination = MutableStateFlow<LatLng?>(null)
    val destination: StateFlow<LatLng?> = _destination.asStateFlow()

    init {
        observeDangerPins()
        fetchCurrentLocation()
    }

    private fun observeDangerPins() {
        viewModelScope.launch {
            getDangerPinsUseCase()
                .catch { e ->
                    _dangerPins.value = emptyList()
                }
                .collect { pins ->
                    _dangerPins.value = pins
                }
        }
    }

    fun fetchCurrentLocation() {
        viewModelScope.launch {
            _isLoadingLocation.value = true
            try {
                val location = locationHelper.getCurrentLocation()
                _currentLocation.value = location
            } catch (e: Exception) {
                _currentLocation.value = LatLng(20.5937, 78.9629)
            } finally {
                _isLoadingLocation.value = false
            }
        }
    }

    fun searchAndFindRoute(query: String) {
        if (query.isBlank()) return
        
        viewModelScope.launch {
            _routeState.value = RouteUiState.Loading
            
            val latLng = withContext(Dispatchers.IO) {
                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val addresses = geocoder.getFromLocationName(query, 1)
                    if (!addresses.isNullOrEmpty()) {
                        LatLng(addresses[0].latitude, addresses[0].longitude)
                    } else null
                } catch (e: Exception) {
                    null
                }
            }
            
            if (latLng != null) {
                findRoute(latLng)
            } else {
                _routeState.value = RouteUiState.Error("Location not found. Try a more specific name.")
            }
        }
    }

    private fun findRoute(destination: LatLng) {
        val origin = _currentLocation.value ?: return

        viewModelScope.launch {
            _routeState.value = RouteUiState.Loading
            _destination.value = destination

            val result = getSafeRouteUseCase(origin, destination)

            result.fold(
                onSuccess = { routeResult ->
                    _routeState.value = RouteUiState.Success(routeResult)
                },
                onFailure = { error ->
                    _routeState.value = RouteUiState.Error(
                        error.message ?: "Failed to find route"
                    )
                }
            )
        }
    }

    fun clearRoute() {
        _routeState.value = RouteUiState.Idle
        _destination.value = null
    }

    fun calculateCo2Saved(distanceKm: Double): Int {
        return Co2Calculator.calculate(distanceKm)
    }
}