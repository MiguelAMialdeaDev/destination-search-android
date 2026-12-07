package com.miguelmialdea.domain.usecase

import com.miguelmialdea.domain.model.DestinationDetail
import com.miguelmialdea.domain.repository.DestinationRepository
import javax.inject.Inject

class GetDestinationDetailUseCase @Inject constructor(
    private val repository: DestinationRepository
) {
    suspend operator fun invoke(id: Long): Result<DestinationDetail> = repository.detail(id)
}
