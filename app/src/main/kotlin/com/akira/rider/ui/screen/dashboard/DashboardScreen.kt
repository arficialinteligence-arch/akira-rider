package com.akira.rider.ui.screen.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacedBy
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.drawPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.akira.rider.core.data.model.ConnectionState
import com.akira.rider.core.data.model.TripTrackingUseCase
import com.akira.rider.core.domain.usecase.ConnectivityUseCase
import com.akira.rider.core.domain.usecase.ThemingUseCase
import com.akira.rider.core.domain.usecase.TripTrackingUseCase
import com.akira.rider.features.theming.theme.AkiraThemeColors
import com.akira.rider.features.theming.theme.AnimeQuote
import com.akira.rider.features.theming.theme.CyberCard
import com.akira.rider.features.theming.theme.GlowButton
import com.akira.rider.features.theming.theme.NeonProgressRing
import com.akira.rider.features.theming.theme.OutlinedGlowButton
import com.akira.rider.features.theming.theme.StatusIndicator
import com.akira.rider.features.theming.theme.neonGlow
import com.akira.rider.ui.theme.AkiraIcons
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun DashboardScreen(
    connectivityUseCase: ConnectivityUseCase,
    tripTrackingUseCase: TripTrackingUseCase,
    onNavigateToTrips: () -> Unit,
    onNavigateToNavigation: () -> Unit,
    onNavigateToDiagnostics: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val connectionState by connectivityUseCase.connectionState.collectAsStateWithLifecycle()
    val telemetry = connectivityUseCase.telemetryFlow.collectAsStateWithLifecycle(null)
    val tripStats = tripTrackingUseCase.tripStats.collectAsStateWithLifecycle(TripTrackingUseCase.TripStats())
    val isTracking = tripTrackingUseCase.isTracking.collectAsStateWithLifecycle(false)

    val themeColors = androidx.compose.runtime.remember(connectionState, telemetry) {
        AkiraThemeColors(
            primary = ThemingUseCase.AKIRA_RED,
            primaryVariant = ThemingUseCase.AKIRA_RED.copy(alpha = 0.8f),
            secondary = ThemingUseCase.NEON_CYAN,
            secondaryVariant = ThemingUseCase.NEON_CYAN.copy(alpha = 0.8f),
            background = ThemingUseCase.DARK_BACKGROUND,
            surface = ThemingUseCase.DARK_SURFACE,
            surfaceElevated = ThemingUseCase.DARK_SURFACE_ELEVATED,
            surfaceHover = ThemingUseCase.DARK_SURFACE_HOVER,
            error = Color(0xFFFF3333),
            onPrimary = ThemingUseCase.TEXT_ON_ACCENT,
            onSecondary = ThemingUseCase.TEXT_ON_ACCENT,
            onBackground = ThemingUseCase.TEXT_PRIMARY,
            onSurface = ThemingUseCase.TEXT_PRIMARY,
            onError = ThemingUseCase.TEXT_ON_ACCENT,
            outline = ThemingUseCase.BORDER_SUBTLE,
            outlineAccent = ThemingUseCase.AKIRA_RED,
            outlineCyan = ThemingUseCase.NEON_CYAN,
            success = ThemingUseCase.NEON_GREEN,
            warning = ThemingUseCase.NEON_AMBER,
            info = ThemingUseCase.NEON_CYAN
        )
    }

    val scrollState = rememberScrollState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = themeColors.background
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Akira branding
            DashboardHeader(
                connectionState = connectionState,
                themeColors = themeColors,
                onSettingsClick = onNavigateToSettings
            )

            // Bike Status Card
            BikeStatusCard(
                connectionState = connectionState,
                telemetry = telemetry.value,
                themeColors = themeColors
            )

            // Quick Stats Grid
            QuickStatsGrid(
                tripStats = tripStats.value,
                isTracking = isTracking.value,
                themeColors = themeColors
            )

            // Main Action Buttons
            MainActionButtons(
                isTracking = isTracking.value,
                connectionState = connectionState,
                onStartTrip = { /* Start trip logic */ },
                onNavigate = onNavigateToNavigation,
                themeColors = themeColors
            )

            // Connection Status Detail
            if (connectionState.isConnecting || !connectionState.isConnected) {
                ConnectionDetailCard(
                    connectionState = connectionState,
                    themeColors = themeColors
                )
            }

            // Anime Quote
            AnimeQuote(
                quote = "La moto no es solo una máquina. Es una extensión de tu alma.",
                author = "KANEDA"
            )
        }
    }
}

@Composable
fun DashboardHeader(
    connectionState: ConnectionState,
    themeColors: AkiraThemeColors,
    onSettingsClick: () -> Unit
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        androidx.compose.foundation.layout.Column {
            Text(
                text = "AKIRA RIDER",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = themeColors.primary
                )
            )
            Text(
                text = connectionState.isConnected ? "Kaneda's Bike // CONNECTED" : "Kaneda's Bike // DISCONNECTED",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (connectionState.isConnected) themeColors.success else themeColors.error
                )
            )
        }

        IconButton(onClick = onSettingsClick) {
            Icon(
                imageVector = AkiraIcons.Settings,
                contentDescription = "Settings",
                tint = themeColors.onSurface,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun BikeStatusCard(
    connectionState: ConnectionState,
    telemetry: com.akira.rider.core.data.model.BikeTelemetry?,
    themeColors: AkiraThemeColors
) {
    CyberCard(
        borderColor = if (connectionState.isConnected) themeColors.success else themeColors.error,
        backgroundColor = themeColors.surfaceElevated
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Connection status row
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusIndicator(
                    status = if (connectionState.isConnected) "● CONECTADA" else "○ DESCONECTADA",
                    color = if (connectionState.isConnected) themeColors.success else themeColors.error,
                    pulse = connectionState.isConnected
                )

                // Signal strength
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SEÑAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = themeColors.onSurface.copy(alpha = 0.6f)
                    )
                    SignalBars(
                        strength = connectionState.signalStrength,
                        color = if (connectionState.isConnected) themeColors.success else themeColors.error
                    )
                }
            }

            // Bike info
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                androidx.compose.foundation.layout.Column {
                    Text(
                        text = "Royal Enfield Himalayan 450",
                        style = MaterialTheme.typography.titleMedium,
                        color = themeColors.onSurface
                    )
                    Text(
                        text = "2024 • VIN: REH450XXXXXXXX",
                        style = MaterialTheme.typography.bodySmall,
                        color = themeColors.onSurface.copy(alpha = 0.6f)
                    )
                }

                // Battery indicator
                androidx.compose.foundation.layout.Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "${telemetry?.batteryVoltage?.let { String.format("%.1f", it) } ?: "12.8"}V",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = themeColors.primary
                        )
                    )
                    Text(
                        text = "Batería: ${telemetry?.fuelLevel?.let { it.toInt() } ?: 87}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = themeColors.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            // Telemetry grid
            if (telemetry != null) {
                TelemetryGrid(telemetry = telemetry, themeColors = themeColors)
            }

            // RPM Gauge
            RpmGauge(
                rpm = telemetry?.rpm ?: 1200,
                maxRpm = 10000,
                redline = 8500,
                themeColors = themeColors
            )
        }
    }
}

@Composable
fun TelemetryGrid(
    telemetry: com.akira.rider.core.data.model.BikeTelemetry,
    themeColors: AkiraThemeColors
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TelemetryItem(
            label = "TEMP",
            value = "${telemetry.engineTemp.toInt()}°C",
            color = if (telemetry.engineTemp > 105) themeColors.error else themeColors.success,
            themeColors = themeColors
        )
        TelemetryItem(
            label = "MARCHA",
            value = "${telemetry.gearPosition}",
            color = themeColors.info,
            themeColors = themeColors
        )
        TelemetryItem(
            label = "ACEITE",
            value = "OK",
            color = themeColors.success,
            themeColors = themeColors
        )
        TelemetryItem(
            label = "ABS",
            value = if (telemetry.absStatus == 1) "ON" else "OFF",
            color = if (telemetry.absStatus == 1) themeColors.success else themeColors.warning,
            themeColors = themeColors
        )
    }
}

@Composable
fun TelemetryItem(
    label: String,
    value: String,
    color: Color,
    themeColors: AkiraThemeColors
) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier
            .weight(1f)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = themeColors.onSurface.copy(alpha = 0.5f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                color = color,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun SignalBars(
    strength: Int,
    color: Color
) {
    androidx.compose.foundation.layout.Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        repeat(5) { index ->
            val isActive = (index + 1) * 20 <= strength
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((index + 1) * 6 .dp)
                    .background(if (isActive) color else color.copy(alpha = 0.2f))
                    .clip(RectangleShape)
            )
        }
    }
}

@Composable
fun RpmGauge(
    rpm: Int,
    maxRpm: Int,
    redline: Int,
    themeColors: AkiraThemeColors
) {
    val progress = (rpm.toFloat() / maxRpm).coerceIn(0f, 1f)
    val isRedline = rpm >= redline

    CyberCard(
        borderColor = if (isRedline) themeColors.error else themeColors.outlineAccent,
        backgroundColor = themeColors.surface
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "RPM",
                    style = MaterialTheme.typography.labelLarge.copy(color = themeColors.onSurface.copy(alpha = 0.6f))
                )
                Text(
                    text = rpm.toString(),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isRedline) themeColors.error else themeColors.primary
                    )
                )
            }

            // Progress bar
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(themeColors.surfaceHover)
                    .clip(RectangleShape)
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .width(progress)
                        .fillMaxHeight()
                        .background(if (isRedline) themeColors.error else themeColors.primary)
                        .clip(RectangleShape)
                        .animateContentSize()
                )
            }

            // Redline marker
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "0",
                    style = MaterialTheme.typography.labelSmall,
                    color = themeColors.onSurface.copy(alpha = 0.4f)
                )
                Text(
                    text = "REDLINE ${redline}",
                    style = MaterialTheme.typography.labelSmall.copy(color = themeColors.error)
                )
                Text(
                    text = "$maxRpm",
                    style = MaterialTheme.typography.labelSmall,
                    color = themeColors.onSurface.copy(alpha = 0.4f)
                )
            }
        }
    }
}

@Composable
fun QuickStatsGrid(
    tripStats: TripTrackingUseCase.TripStats,
    isTracking: Boolean,
    themeColors: AkiraThemeColors
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            title = "KM TOTALES",
            value = String.format("%.1f", tripStats.distanceKm),
            unit = "km",
            icon = AkiraIcons.Speedometer,
            color = themeColors.primary,
            themeColors = themeColors
        )
        StatCard(
            title = "VIAJES",
            value = tripStats.durationMinutes.toString(), // Would come from repository
            unit = "trips",
            icon = AkiraIcons.Route,
            color = themeColors.secondary,
            themeColors = themeColors
        )
        StatCard(
            title = "TIEMPO",
            value = "${tripStats.durationMinutes}h",
            unit = "min",
            icon = AkiraIcons.Clock,
            color = themeColors.warning,
            themeColors = themeColors
        )
        StatCard(
            title = "VELOCIDAD",
            value = String.format("%.0f", tripStats.maxSpeedKmh),
            unit = "km/h",
            icon = AkiraIcons.Gauge,
            color = themeColors.success,
            themeColors = themeColors
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    unit: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    themeColors: AkiraThemeColors
) {
    CyberCard(
        modifier = Modifier.weight(1f),
        borderColor = color.copy(alpha = 0.5f),
        backgroundColor = themeColors.surfaceElevated
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "",
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = themeColors.onSurface.copy(alpha = 0.5f)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = themeColors.onSurface.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
fun MainActionButtons(
    isTracking: Boolean,
    connectionState: ConnectionState,
    onStartTrip: () -> Unit,
    onNavigate: () -> Unit,
    themeColors: AkiraThemeColors
) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!isTracking) {
            GlowButton(
                text = "INICIAR RUTA",
                onClick = onStartTrip,
                primaryColor = themeColors.primary
            )
        } else {
            GlowButton(
                text = "FINALIZAR RUTA",
                onClick = onStartTrip, // Would call endTrip
                primaryColor = themeColors.error
            )
        }

        OutlinedGlowButton(
            text = "NAVEGAR (Maps/Waze/Offline)",
            onClick = onNavigate,
            borderColor = themeColors.secondary,
            textColor = themeColors.secondary
        )

        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedGlowButton(
                text = "DIAGNÓSTICOS",
                onClick = { /* Navigate to diagnostics */ },
                modifier = Modifier.weight(1f),
                borderColor = themeColors.info,
                textColor = themeColors.info
            )
            OutlinedGlowButton(
                text = "HISTORIAL",
                onClick = { /* Navigate to trips */ },
                modifier = Modifier.weight(1f),
                borderColor = themeColors.warning,
                textColor = themeColors.warning
            )
        }
    }
}

@Composable
fun ConnectionDetailCard(
    connectionState: ConnectionState,
    themeColors: AkiraThemeColors
) {
    CyberCard(
        borderColor = themeColors.warning,
        backgroundColor = themeColors.surfaceHover
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = connectionState.isConnecting ? "🔄 RECONECTANDO..." : "⚠ SIN CONEXIÓN",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = themeColors.warning,
                        fontWeight = FontWeight.Bold
                    )
                )
                if (connectionState.isConnecting) {
                    Text(
                        text = "Intento ${connectionState.reconnectAttempt}/10",
                        style = MaterialTheme.typography.bodyMedium,
                        color = themeColors.warning
                    )
                }
            }

            if (connectionState.lastError != null) {
                Text(
                    text = "Error: ${connectionState.lastError}",
                    style = MaterialTheme.typography.bodySmall,
                    color = themeColors.error
                )
            }

            if (connectionState.nextReconnectIn > 0) {
                Text(
                    text = "Próximo intento en ${connectionState.nextReconnectIn / 1000}s",
                    style = MaterialTheme.typography.bodySmall,
                    color = themeColors.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}