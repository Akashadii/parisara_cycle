package com.parisara.cycle.presentation.ride

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.usecase.LogRideUseCase
import com.parisara.cycle.util.Co2Calculator
import com.parisara.cycle.util.Constants
import com.parisara.cycle.util.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.*

data class ActiveRideUiState(
    val distanceKm: Double = 0.0,
    val co2Saved: Int = 0,
    val currentSpeed: Double = 0.0,
    val isTracking: Boolean = false,
    val startLocation: LatLng? = null,
    val lastLocation: LatLng? = null
)

@HiltViewModel
class ActiveRideViewModel @Inject constructor(
    private val logRideUseCase: LogRideUseCase,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActiveRideUiState())
    val uiState: StateFlow<ActiveRideUiState> = _uiState.asStateFlow()

    private var startTime: Long = System.currentTimeMillis()
    private var lastUpdateTime: Long = 0L

    init {
        startTracking()
    }

    private fun startTracking() {
        viewModelScope.launch {
            _uiState.update { it.copy(isTracking = true) }
            startTime = System.currentTimeMillis()

            locationHelper.startLocationUpdates(
                intervalMs = Constants.RIDE_LOCATION_INTERVAL,
                callback = { location ->
                    val now = System.currentTimeMillis()
                    val lastLoc = _uiState.value.lastLocation

                    if (lastLoc != null) {
                        val distance = calculateDistance(
                            lastLoc.latitude, lastLoc.longitude,
                            location.latitude, location.longitude
                        )
                        val timeDiff = (now - lastUpdateTime) / 1000.0
                        val speed = if (timeDiff > 0) (distance / timeDiff) * 3.6 else 0.0

                        val newDistance = _uiState.value.distanceKm + distance
                        val newCo2 = Co2Calculator.calculate(newDistance)

                        _uiState.update {
                            it.copy(
                                distanceKm = newDistance,
                                co2Saved = newCo2,
                                currentSpeed = speed,
                                lastLocation = location
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                startLocation = location,
                                lastLocation = location
                            )
                        }
                    }

                    lastUpdateTime = now
                }
            )
        }
    }

    fun endRide(distanceKm: Double, durationMinutes: Int) {
        viewModelScope.launch {
            locationHelper.stopLocationUpdates()

            val startLoc = _uiState.value.startLocation ?: LatLng(0.0, 0.0)
            val endLoc = _uiState.value.lastLocation ?: LatLng(0.0, 0.0)

            logRideUseCase(
                distanceKm = distanceKm,
                durationMinutes = durationMinutes,
                startLocation = startLoc,
                endLocation = endLoc
            )
        }
    }

    private fun calculateDistance(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val earthRadius = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLng / 2) * sin(dLng / 2)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        return earthRadius * c
    }

    override fun onCleared() {
        super.onCleared()
        locationHelper.stopLocationUpdates()
    }
}