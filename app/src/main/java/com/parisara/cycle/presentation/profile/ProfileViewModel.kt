package com.parisara.cycle.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.parisara.cycle.domain.model.BadgeTier
import com.parisara.cycle.domain.repository.RideRepository
import com.parisara.cycle.util.Co2Calculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val displayName: String = "Cyclist",
    val totalRides: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val totalCo2Grams: Int = 0,
    val currentBadge: BadgeTier = BadgeTier.SEEDLING,
    val notificationsEnabled: Boolean = true,
    val distanceUnit: String = "km"
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val rideRepository: RideRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            combine(
                rideRepository.getTotalRides(),
                rideRepository.getTotalDistance(),
                rideRepository.getTotalCo2()
            ) { rides, distance, co2 ->
                Triple(rides, distance, co2)
            }.collect { (rides, distance, co2) ->
                _uiState.value = _uiState.value.copy(
                    totalRides = rides,
                    totalDistanceKm = distance,
                    totalCo2Grams = co2,
                    currentBadge = BadgeTier.fromCo2Grams(co2)
                )
            }
        }
    }

    fun updateDisplayName(name: String) {
        _uiState.value = _uiState.value.copy(displayName = name)
    }

    fun toggleNotifications(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(notificationsEnabled = enabled)
    }

    fun setDistanceUnit(unit: String) {
        _uiState.value = _uiState.value.copy(distanceUnit = unit)
    }
}