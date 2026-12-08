package com.miguelmialdea.destinationsearch.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.miguelmialdea.destinationsearch.feature.detail.DetailRoute
import com.miguelmialdea.destinationsearch.feature.search.SearchRoute

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Route.Search,
        modifier = modifier
    ) {
        composable<Route.Search> {
            SearchRoute(
                onDestinationClick = { id ->
                    navController.navigate(Route.Detail(id)) {
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<Route.Detail> {
            DetailRoute(onBack = { navController.navigateUp() })
        }
    }
}
