package com.miguelmialdea.domain

import com.miguelmialdea.domain.model.Destination

fun destination(id: Long = 3117735, name: String = "Madrid") = Destination(
    id = id,
    name = name,
    country = "España",
    countryCode = "ES",
    region = "Comunidad Autónoma de Madrid",
    latitude = 40.4165,
    longitude = -3.70256,
    timezone = "Europe/Madrid",
    population = 3255944,
    elevation = 665.0
)
