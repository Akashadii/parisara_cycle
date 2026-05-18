package com.parisara.cycle.presentation.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.parisara.cycle.domain.model.BadgeTier
import com.parisara.cycle.domain.model.EcoStats
import com.parisara.cycle.domain.model.RideData
import com.parisara.cycle.domain.repository.RideRepository
import com.parisara.cycle.domain.usecase.GetEcoStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class EcoStatsUiState {
    object Loading : EcoStatsUiState()
    data class Success(val stats: EcoStats) : EcoStatsUiState()
    data class Error(val message: String) : EcoStatsUiState()
}

@HiltViewModel
class EcoStatsViewModel @Inject constructor(
    private val getEcoStatsUseCase: GetEcoStatsUseCase,
    private val rideRepository: RideRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<EcoStatsUiState>(EcoStatsUiState.Loading)
    val uiState: StateFlow<EcoStatsUiState> = _uiState.asStateFlow()

    private val _recentRides = MutableStateFlow<List<RideData>>(emptyList())
    val recentRides: StateFlow<List<RideData>> = _recentRides.asStateFlow()

    init {
        loadStats()
        loadRecentRides()
    }

    private fun loadStats() {
        viewModelScope.launch {
            getEcoStatsUseCase().collect { stats ->
                _uiState.value = EcoStatsUiState.Success(stats)
            }
        }
    }

    private fun loadRecentRides() {
        viewModelScope.launch {
            rideRepository.getRecentRides(20).collect { rides ->
                _recentRides.value = rides
            }
        }
    }

    fun getCurrentBadge(totalCo2Grams: Int): BadgeTier {
        return BadgeTier.fromCo2Grams(totalCo2Grams)
    }

    fun getBadgeProgress(totalCo2Grams: Int): Float {
        val badge = getCurrentBadge(totalCo2Grams)
        return BadgeTier.progressToNext(badge, totalCo2Grams)
    }

    fun getNextBadgeInfo(totalCo2Grams: Int): Pair<BadgeTier?, Double> {
        val currentBadge = getCurrentBadge(totalCo2Grams)
        val nextBadge = BadgeTier.nextBadge(currentBadge)
        val kgToNext = BadgeTier.kgToNext(currentBadge, totalCo2Grams)
        return nextBadge to kgToNext
    }
}