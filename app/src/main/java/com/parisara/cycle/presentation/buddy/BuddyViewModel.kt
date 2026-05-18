package com.parisara.cycle.presentation.buddy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.model.BuddyLocation
import com.parisara.cycle.domain.repository.BuddyRepository
import com.parisara.cycle.domain.usecase.ObserveBuddiesUseCase
import com.parisara.cycle.domain.usecase.StartBuddySharingUseCase
import com.parisara.cycle.domain.usecase.StopBuddySharingUseCase
import com.parisara.cycle.util.Constants
import com.parisara.cycle.util.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BuddyUiState(
    val isSharing: Boolean = false,
    val buddies: List<BuddyLocation> = emptyList(),
    val currentLocation: LatLng? = null
)

@HiltViewModel
class BuddyViewModel @Inject constructor(
    private val observeBuddiesUseCase: ObserveBuddiesUseCase,
    private val startBuddySharingUseCase: StartBuddySharingUseCase,
    private val stopBuddySharingUseCase: StopBuddySharingUseCase,
    private val buddyRepository: BuddyRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(BuddyUiState())
    val uiState: StateFlow<BuddyUiState> = _uiState.asStateFlow()

    private var isSharingLocation = false

    init {
        observeBuddies()
    }

    private fun observeBuddies() {
        viewModelScope.launch {
            observeBuddiesUseCase().collect { buddies ->
                _uiState.value = _uiState.value.copy(buddies = buddies)
            }
        }
    }

    fun startSharing() {
        viewModelScope.launch {
            isSharingLocation = true
            _uiState.value = _uiState.value.copy(isSharing = true)

            val location = locationHelper.getCurrentLocation()
            _uiState.value = _uiState.value.copy(currentLocation = location)

            startBuddySharingUseCase(location, "Cyclist")

            locationHelper.startLocationUpdates(
                intervalMs = Constants.BUDDY_LOCATION_INTERVAL,
                priority = Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                callback = { newLocation ->
                    viewModelScope.launch {
                        buddyRepository.updateLocation(newLocation)
                        _uiState.value = _uiState.value.copy(currentLocation = newLocation)
                    }
                }
            )
        }
    }

    fun stopSharing() {
        viewModelScope.launch {
            isSharingLocation = false
            _uiState.value = _uiState.value.copy(isSharing = false)
            stopBuddySharingUseCase()
            locationHelper.stopLocationUpdates()
        }
    }

    override fun onCleared() {
        super.onCleared()
        if (isSharingLocation) {
            locationHelper.stopLocationUpdates()
        }
    }
}