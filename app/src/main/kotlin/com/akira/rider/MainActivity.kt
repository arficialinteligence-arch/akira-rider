package com.akira.rider

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.akira.rider.core.domain.usecase.ConnectivityUseCase
import com.akira.rider.core.domain.usecase.NavigationUseCase
import com.akira.rider.core.domain.usecase.ThemingUseCase
import com.akira.rider.core.domain.usecase.TripTrackingUseCase
import com.akira.rider.core.domain.usecase.BikeDiagnosticsUseCase
import com.akira.rider.ui.navigation.AppNavHost
import com.akira.rider.ui.theme.AkiraTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val connectivityUseCase: ConnectivityUseCase by hiltViewModel()
    private val navigationUseCase: NavigationUseCase by hiltViewModel()
    private val tripTrackingUseCase: TripTrackingUseCase by hiltViewModel()
    private val diagnosticsUseCase: BikeDiagnosticsUseCase by hiltViewModel()
    private val themingUseCase: ThemingUseCase by hiltViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AkiraRiderTheme()
        }
    }

    private fun enableEdgeToEdge() {
        window.setStatusBarColor(android.graphics.Color.TRANSPARENT)
        window.setNavigationBarColor(android.graphics.Color.TRANSPARENT)
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }
}

@Composable
fun AkiraRiderTheme(
    connectivityUseCase: ConnectivityUseCase,
    navigationUseCase: NavigationUseCase,
    tripTrackingUseCase: TripTrackingUseCase,
    diagnosticsUseCase: BikeDiagnosticsUseCase,
    themingUseCase: ThemingUseCase
) {
    MaterialTheme {
        Surface(
            modifier = androidx.compose.ui.Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            AkiraTheme(
                useCase = themingUseCase
            ) {
                AppNavHost(
                    connectivityUseCase = connectivityUseCase,
                    navigationUseCase = navigationUseCase,
                    tripTrackingUseCase = tripTrackingUseCase,
                    diagnosticsUseCase = diagnosticsUseCase,
                    themingUseCase = themingUseCase
                )
            }
        }
    }
}