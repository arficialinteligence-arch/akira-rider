package com.akira.rider.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.akira.rider.core.domain.usecase.BikeDiagnosticsUseCase
import com.akira.rider.core.domain.usecase.ConnectivityUseCase
import com.akira.rider.core.domain.usecase.NavigationUseCase
import com.akira.rider.core.domain.usecase.ThemingUseCase
import com.akira.rider.core.domain.usecase.TripTrackingUseCase
import com.akira.rider.ui.screen.dashboard.DashboardScreen
import com.akira.rider.ui.screen.diagnostics.DiagnosticsScreen
import com.akira.rider.ui.screen.navigation.NavigationScreen
import com.akira.rider.ui.screen.settings.SettingsScreen
import com.akira.rider.ui.screen.trips.TripsScreen

@Composable
fun AppNavHost(
    connectivityUseCase: ConnectivityUseCase = hiltViewModel(),
    navigationUseCase: NavigationUseCase = hiltViewModel(),
    tripTrackingUseCase: TripTrackingUseCase = hiltViewModel(),
    diagnosticsUseCase: BikeDiagnosticsUseCase = hiltViewModel(),
    themingUseCase: ThemingUseCase = hiltViewModel()
) {
    val navController = rememberNavController()
    androidx.navigation.compose.NavHost(navController, "dashboard") {
        composable("dashboard") {
            DashboardScreen(
                connectivityUseCase = connectivityUseCase,
                tripTrackingUseCase = tripTrackingUseCase,
                onNavigateToTrips = { navController.navigate("trips") },
                onNavigateToNavigation = { navController.navigate("navigation") },
                onNavigateToDiagnostics = { navController.navigate("diagnostics") },
                onNavigateToSettings = { navController.navigate("settings") }
            )
        }
        composable("trips") {
            TripsScreen(
                tripTrackingUseCase = tripTrackingUseCase,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("navigation") {
            NavigationScreen(
                navigationUseCase = navigationUseCase,
                connectivityUseCase = connectivityUseCase,
                tripTrackingUseCase = tripTrackingUseCase,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("diagnostics") {
            DiagnosticsScreen(
                diagnosticsUseCase = diagnosticsUseCase,
                connectivityUseCase = connectivityUseCase,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                themingUseCase = themingUseCase,
                connectivityUseCase = connectivityUseCase,
                navigationUseCase = navigationUseCase,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}