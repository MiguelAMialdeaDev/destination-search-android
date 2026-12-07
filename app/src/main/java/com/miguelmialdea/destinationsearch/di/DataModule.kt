package com.miguelmialdea.destinationsearch.di

import com.miguelmialdea.data.cache.SearchCache
import com.miguelmialdea.data.repository.DestinationRepositoryImpl
import com.miguelmialdea.domain.repository.DestinationRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlin.time.TimeSource

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindDestinationRepository(impl: DestinationRepositoryImpl): DestinationRepository

    companion object {
        @Provides
        @Singleton
        fun provideSearchCache(): SearchCache = SearchCache(TimeSource.Monotonic)
    }
}
