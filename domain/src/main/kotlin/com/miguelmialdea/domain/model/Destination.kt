package com.miguelmialdea.domain.model

data class Destination(
    val id: Long,
    val name: String,
    val country: String?,
    val countryCode: String?,
    val region: String?,
    val latitude: Double,
    val longitude: Double,
    val timezone: String?,
    val population: Long?,
    val eleveation: Double?
)
