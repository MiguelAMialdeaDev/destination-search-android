package com.miguelmialdea.destinationsearch.di

import com.miguelmialdea.data.remote.OpenMeteoJson
import com.miguelmialdea.data.remote.api.ForecastApi
import com.miguelmialdea.data.remote.api.GeocodingApi
import com.miguelmialdea.destinationsearch.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(
                HttpLoggingInterceptor().apply {
                    level =
                        HttpLoggingInterceptor.Level.BASIC
                }
            )
        }
        return builder.build()
    }

    @Provides
    @Singleton
    fun provideGeocodingApi(client: OkHttpClient): GeocodingApi =
        retrofit(GeocodingApi.BASE_URL, client).create()

    @Provides
    @Singleton
    fun provideForecastApi(client: OkHttpClient): ForecastApi =
        retrofit(ForecastApi.BASE_URL, client).create()

    private fun retrofit(baseUrl: String, client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(OpenMeteoJson.asConverterFactory("application/json".toMediaType()))
        .build()

    private const val TIMEOUT_SECONDS = 10L
}
