package com.miguelmialdea.domain.repository

import com.miguelmialdea.domain.model.Destination
import com.miguelmialdea.domain.model.DestinationDetail

interface DestinationRepository {
    suspend fun search(query: String): Result<List<Destination>>

    suspend fun detail(id: Long): Result<DestinationDetail>
}
