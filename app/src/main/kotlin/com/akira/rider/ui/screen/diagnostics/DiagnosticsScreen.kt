package com.akira.rider.ui.screen.diagnostics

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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akira.rider.core.domain.usecase.BikeDiagnosticsUseCase
import com.akira.rider.core.domain.usecase.ThemingUseCase
import com.akira.rider.features.theming.theme.AkiraThemeColors
import com.akira.rider.features.theming.theme.AnimeQuote
import com.akira.rider.features.theming.theme.CyberCard
import com.akira.rider.features.theming.theme.GlowButton
import com.akira.rider.features.theming.theme.NeonProgressRing
import com.akira.rider.features.theming.theme.OutlinedGlowButton
import com.akira.rider.features.theming.theme.StatusIndicator
import com.akira.rider.features.theming.theme.neonGlow
import com.akira.rider.ui.theme.AkiraIcons
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun DiagnosticsScreen(
    diagnosticsUseCase: BikeDiagnosticsUseCase,
    connectivityUseCase: com.akira.rider.core.domain.usecase.ConnectivityUseCase,
    onNavigateBack: () -> Unit
) {
    val engineDiagnostics by diagnosticsUseCase.engineDiagnostics.collectAsStateWithLifecycle()
    val electricalDiagnostics by diagnosticsUseCase.electricalDiagnostics.collectAsStateWithLifecycle()
    val brakesDiagnostics by diagnosticsUseCase.brakesDiagnostics.collectAsStateWithLifecycle()
    val suspensionDiagnostics by diagnosticsUseCase.suspensionDiagnostics.collectAsStateWithLifecycle()
    val overallHealth by diagnosticsUseCase.overallHealth.collectAsStateWithLifecycle()
    val activeErrors by diagnosticsUseCase.activeErrors.collectAsStateWithLifecycle()

    val themeColors = androidx.compose.runtime.remember {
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            DiagnosticsHeader(
                onBackClick = onNavigateBack,
                overallHealth = overallHealth,
                themeColors = themeColors
            )

            // Overall Health Indicator
            OverallHealthCard(
                overallHealth = overallHealth,
                themeColors = themeColors
            )

            // Engine Diagnostics
            DiagnosticSectionCard(
                title = "MOTOR",
                icon = AkiraIcons.Engine,
                color = themeColors.primary,
                themeColors = themeColors
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DiagnosticRow(
                        label = "Temperatura",
                        value = String.format("%.0f°C", engineDiagnostics.temperature),
                        status = engineDiagnostics.temperatureStatus,
                        themeColors = themeColors
                    )
                    DiagnosticRow(
                        label = "RPM",
                        value = "${engineDiagnostics.rpm}",
                        status = engineDiagnostics.rpmStatus,
                        themeColors = themeColors
                    )
                    DiagnosticRow(
                        label = "Acelerador",
                        value = String.format("%.0f%%", engineDiagnostics.throttlePosition),
                        status = BikeDiagnosticsUseCase.ComponentStatus.OK,
                        themeColors = themeColors
                    )
                    DiagnosticRow(
                        label = "Marcha",
                        value = "${engineDiagnostics.gearPosition}",
                        status = BikeDiagnosticsUseCase.ComponentStatus.OK,
                        themeColors = themeColors
                    )
                }
            }

            // Electrical Diagnostics
            DiagnosticSectionCard(
                title = "ELÉCTRICO",
                icon = AkiraIcons.Battery,
                color = themeColors.warning,
                themeColors = themeColors
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DiagnosticRow(
                        label = "Batería",
                        value = String.format("%.1fV", electricalDiagnostics.batteryVoltage),
                        status = electricalDiagnostics.batteryStatus,
                        themeColors = themeColors
                    )
                    DiagnosticRow(
                        label = "Combustible",
                        value = String.format("%.0f%%", electricalDiagnostics.fuelLevel),
                        status = electricalDiagnostics.fuelStatus,
                        themeColors = themeColors
                    )
                }
            }

            // Brakes Diagnostics
            DiagnosticSectionCard(
                title = "FRENOS / ABS",
                icon = AkiraIcons.Brakes,
                color = themeColors.error,
                themeColors = themeColors
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DiagnosticRow(
                        label = "Freno Delantero",
                        value = String.format("%.0f%%", brakesDiagnostics.frontPressure),
                        status = brakesDiagnostics.frontStatus,
                        themeColors = themeColors
                    )
                    DiagnosticRow(
                        label = "Freno Trasero",
                        value = String.format("%.0f%%", brakesDiagnostics.rearPressure),
                        status = brakesDiagnostics.rearStatus,
                        themeColors = themeColors
                    )
                    DiagnosticRow(
                        label = "ABS",
                        value = if (brakesDiagnostics.absStatus) "ACTIVO" : "INACTIVO",
                        status = if (brakesDiagnostics.absStatus) BikeDiagnosticsUseCase.ComponentStatus.OK else BikeDiagnosticsUseCase.ComponentStatus.WARNING,
                        themeColors = themeColors
                    )
                    DiagnosticRow(
                        label = "Control Tracción",
                        value = if (brakesDiagnostics.tcStatus) "ACTIVO" : "INACTIVO",
                        status = if (brakesDiagnostics.tcStatus) BikeDiagnosticsUseCase.ComponentStatus.OK else BikeDiagnosticsUseCase.ComponentStatus.WARNING,
                        themeColors = themeColors
                    )
                }
            }

            // Suspension Diagnostics
            DiagnosticSectionCard(
                title = "SUSPENSIÓN",
                icon = AkiraIcons.Suspension,
                color = themeColors.info,
                themeColors = themeColors
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DiagnosticRow(
                        label = "Recorrido Delantero",
                        value = String.format("%.0f mm", suspensionDiagnostics.frontTravel),
                        status = suspensionDiagnostics.frontStatus,
                        themeColors = themeColors
                    )
                    DiagnosticRow(
                        label = "Recorrido Trasero",
                        value = String.format("%.0f mm", suspensionDiagnostics.rearTravel),
                        status = suspensionDiagnostics.rearStatus,
                        themeColors = themeColors
                    )
                }
            }

            // Active Errors
            if (activeErrors.isNotEmpty()) {
                ErrorsCard(
                    errors = activeErrors,
                    themeColors = themeColors
                )
            }

            // Action Buttons
            DiagnosticActions(
                onRequestDiagnostics = { diagnosticsUseCase.requestFullDiagnostics() },
                onClearErrors = { diagnosticsUseCase.clearErrors() },
                themeColors = themeColors
            )

            // Anime Quote
            AnimeQuote(
                quote = "La máquina no miente. Solo dice la verdad que no quieres oír.",
                author = "AKIRA"
            )
        }
    }
}

@Composable
fun DiagnosticsHeader(
    onBackClick: () -> Unit,
    overallHealth: BikeDiagnosticsUseCase.OverallHealth,
    themeColors: AkiraThemeColors
) {
    val healthColor = when (overallHealth) {
        BikeDiagnosticsUseCase.OverallHealth.OK -> themeColors.success
        BikeDiagnosticsUseCase.OverallHealth.CAUTION -> themeColors.warning
        BikeDiagnosticsUseCase.OverallHealth.WARNING -> themeColors.warning
        BikeDiagnosticsUseCase.OverallHealth.CRITICAL -> themeColors.error
        else -> themeColors.outline
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.IconButton(onClick = onBackClick) {
            Icon(
                imageVector = AkiraIcons.ArrowBack,
                contentDescription = "Back",
                tint = themeColors.onSurface,
                modifier = Modifier.size(28.dp)
            )
        }
        Column {
            Text(
                text = "DIAGNÓSTICOS OEM",
                style = androidx.compose.material3.MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = themeColors.primary
                )
            )
            Text(
                text = "Handshake original • UUIDs BLE preservados",
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                color = themeColors.onSurface.copy(alpha = 0.5f)
            )
        }
        StatusIndicator(
            status = overallHealth.name,
            color = healthColor,
            pulse = overallHealth != BikeDiagnosticsUseCase.OverallHealth.OK
        )
    }
}

@Composable
fun OverallHealthCard(
    overallHealth: BikeDiagnosticsUseCase.OverallHealth,
    themeColors: AkiraThemeColors
) {
    val healthColor = when (overallHealth) {
        BikeDiagnosticsUseCase.OverallHealth.OK -> themeColors.success
        BikeDiagnosticsUseCase.OverallHealth.CAUTION -> themeColors.warning
        BikeDiagnosticsUseCase.OverallHealth.WARNING -> themeColors.warning
        BikeDiagnosticsUseCase.OverallHealth.CRITICAL -> themeColors.error
        else -> themeColors.outline
    }

    CyberCard(
        borderColor = healthColor,
        backgroundColor = themeColors.surfaceElevated
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SALUD GENERAL",
                        style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(color = healthColor)
                    )
                    Text(
                        text = overallHealth.name,
                        style = androidx.compose.material3.MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = healthColor
                        )
                    )
                }
                NeonProgressRing(
                    progress = when (overallHealth) {
                        BikeDiagnosticsUseCase.OverallHealth.OK -> 1f
                        BikeDiagnosticsUseCase.OverallHealth.CAUTION -> 0.75f
                        BikeDiagnosticsUseCase.OverallHealth.WARNING -> 0.5f
                        BikeDiagnosticsUseCase.OverallHealth.CRITICAL -> 0.2f
                        else -> 0f
                    },
                    progressColor = healthColor,
                    modifier = Modifier.size(60.dp)
                )
            }
        }
    }
}

@Composable
fun DiagnosticSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    themeColors: AkiraThemeColors,
    content: @Composable () -> Unit
) {
    CyberCard(
        borderColor = color.copy(alpha = 0.7f),
        backgroundColor = themeColors.surfaceElevated
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "",
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(color = color)
                )
            }
            content()
        }
    }
}

@Composable
fun DiagnosticRow(
    label: String,
    value: String,
    status: BikeDiagnosticsUseCase.ComponentStatus,
    themeColors: AkiraThemeColors
) {
    val statusColor = when (status) {
        BikeDiagnosticsUseCase.ComponentStatus.OK -> themeColors.success
        BikeDiagnosticsUseCase.ComponentStatus.CAUTION -> themeColors.warning
        BikeDiagnosticsUseCase.ComponentStatus.WARNING -> themeColors.warning
        BikeDiagnosticsUseCase.ComponentStatus.CRITICAL -> themeColors.error
        BikeDiagnosticsUseCase.ComponentStatus.COLD -> themeColors.info
        else -> themeColors.outline
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = themeColors.onSurface)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text = value, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = themeColors.onSurface)
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(statusColor)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .neonGlow(statusColor, 5.dp, 10.dp)
            )
        }
    }
}

@Composable
fun ErrorsCard(
    errors: List<BikeDiagnosticsUseCase.DiagnosticError>,
    themeColors: AkiraThemeColors
) {
    CyberCard(
        borderColor = themeColors.error,
        backgroundColor = themeColors.surfaceHover
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "ERRORES ACTIVOS (${errors.size})",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(color = themeColors.error)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                errors.forEach { error ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .background(themeColors.error.copy(alpha = 0.1f))
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp)),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = error.code, style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(color = themeColors.error, fontWeight = FontWeight.Bold))
                            Text(text = error.message, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = themeColors.onSurface)
                        }
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(when (error.severity) {
                                    BikeDiagnosticsUseCase.DiagnosticSeverity.CRITICAL -> themeColors.error
                                    BikeDiagnosticsUseCase.DiagnosticSeverity.WARNING -> themeColors.warning
                                    else -> themeColors.info
                                })
                                .clip(androidx.compose.foundation.shape.CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DiagnosticActions(
    onRequestDiagnostics: () -> Unit,
    onClearErrors: () -> Unit,
    themeColors: AkiraThemeColors
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedGlowButton(
            text = "SCAN COMPLETO OEM",
            onClick = onRequestDiagnostics,
            modifier = Modifier.weight(1f),
            borderColor = themeColors.primary,
            textColor = themeColors.primary
        )
        OutlinedGlowButton(
            text = "LIMPIAR ERRORES",
            onClick = onClearErrors,
            modifier = Modifier.weight(1f),
            borderColor = themeColors.warning,
            textColor = themeColors.warning
        )
    }
}