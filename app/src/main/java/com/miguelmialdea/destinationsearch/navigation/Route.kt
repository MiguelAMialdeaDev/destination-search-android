package com.miguelmialdea.destinationsearch.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Search : Route

    @Serializable
    data class Detail(val id: Long) : Route {
        companion object {
            const val ID_ARG = "id"
        }
    }
}
