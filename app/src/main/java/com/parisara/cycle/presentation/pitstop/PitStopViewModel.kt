package com.parisara.cycle.presentation.pitstop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.domain.model.PitStop
import com.parisara.cycle.domain.model.PitStopType
import com.parisara.cycle.domain.repository.PitStopRepository
import com.parisara.cycle.domain.usecase.FindPitStopsUseCase
import com.parisara.cycle.util.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class PitStopUiState {
    object Loading : PitStopUiState()
    data class Success(val stops: List<PitStop>) : PitStopUiState()
    object Empty : PitStopUiState()
    data class Error(val message: String) : PitStopUiState()
}

@HiltViewModel
class PitStopViewModel @Inject constructor(
    private val findPitStopsUseCase: FindPitStopsUseCase,
    private val pitStopRepository: PitStopRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow<PitStopUiState>(PitStopUiState.Loading)
    val uiState: StateFlow<PitStopUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow(PitStopType.REPAIR_SHOP)
    val selectedTab: StateFlow<PitStopType> = _selectedTab.asStateFlow()

    private val _pitStops = MutableStateFlow<List<PitStop>>(emptyList())
    val pitStops: StateFlow<List<PitStop>> = _pitStops.asStateFlow()

    init {
        loadPitStops()
    }

    fun selectTab(type: PitStopType) {
        _selectedTab.value = type
        loadPitStops()
    }

    private fun loadPitStops() {
        viewModelScope.launch {
            _uiState.value = PitStopUiState.Loading
            try {
                val location = locationHelper.getCurrentLocation()
                val type = _selectedTab.value
                val stops = findPitStopsUseCase(location, type)

                if (stops.isEmpty()) {
                    _uiState.value = PitStopUiState.Empty
                    pitStopRepository.getCachedPitStops(type).collect { cached ->
                        _pitStops.value = cached
                    }
                } else {
                    _uiState.value = PitStopUiState.Success(stops)
                    _pitStops.value = stops
                    pitStopRepository.refreshPitStops(location, type)
                }
            } catch (e: Exception) {
                _uiState.value = PitStopUiState.Error(e.message ?: "Failed to load pit stops")
            }
        }
    }

    fun refresh() {
        loadPitStops()
    }
}