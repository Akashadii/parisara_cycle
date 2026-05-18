package com.parisara.cycle.domain.usecase

import com.parisara.cycle.domain.model.DangerPin
import com.parisara.cycle.domain.repository.DangerPinRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDangerPinsUseCase @Inject constructor(
    private val dangerPinRepository: DangerPinRepository
) {
    operator fun invoke(): Flow<List<DangerPin>> {
        return dangerPinRepository.observeDangerPins()
    }
}