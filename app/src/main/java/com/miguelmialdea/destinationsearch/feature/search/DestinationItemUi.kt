package com.miguelmialdea.destinationsearch.feature.search

import androidx.compose.runtime.Immutable
import com.miguelmialdea.domain.model.Destination

@Immutable
data class DestinationItemUi(val id: Long, val title: String, val subtitle: String?)

fun Destination.toItemUi(): DestinationItemUi = DestinationItemUi(
    id = id,
    title = name,
    subtitle = listOfNotNull(region, country).joinToString(", ").ifEmpty { null }
)
