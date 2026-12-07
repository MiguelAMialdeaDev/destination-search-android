package com.miguelmialdea.data.remote

import kotlinx.serialization.json.Json

val OpenMeteoJson: Json =
    Json {
        ignoreUnknownKeys = true
    }
