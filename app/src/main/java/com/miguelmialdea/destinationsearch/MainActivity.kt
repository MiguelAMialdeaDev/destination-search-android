package com.miguelmialdea.destinationsearch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.miguelmialdea.destinationsearch.feature.search.SearchRoute
import com.miguelmialdea.destinationsearch.ui.theme.DestinationSearchTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DestinationSearchTheme {
                SearchRoute(onDestinationClick = {})
            }
        }
    }
}
