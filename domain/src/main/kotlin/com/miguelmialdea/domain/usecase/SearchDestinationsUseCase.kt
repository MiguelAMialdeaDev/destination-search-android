package com.miguelmialdea.domain.usecase

import com.miguelmialdea.domain.model.Destination
import com.miguelmialdea.domain.repository.DestinationRepository
import javax.inject.Inject

class SearchDestinationsUseCase @Inject constructor(private val repository: DestinationRepository) {
    suspend operator fun invoke(rawQuery: String): Result<List<Destination>> {
        val query = rawQuery.trim()
        if (query.length < MIN_QUERY_LENGTH) return Result.success(emptyList())
        return repository.search(query)
    }

    companion object {
        const val MIN_QUERY_LENGTH = 3
    }
}
