package com.parisara.cycle.domain.usecase

import com.parisara.cycle.domain.model.DangerPin
import com.parisara.cycle.domain.model.HazardType
import com.parisara.cycle.domain.repository.DangerPinRepository
import javax.inject.Inject

class ReportDangerPinUseCase @Inject constructor(
    private val dangerPinRepository: DangerPinRepository
) {
    suspend operator fun invoke(
        lat: Double,
        lng: Double,
        type: HazardType,
        description: String
    ): Result<Unit> {
        return dangerPinRepository.reportDangerPin(lat, lng, type, description)
    }
}