package com.akira.rider.ui.screen.navigation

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
import com.akira.rider.core.data.model.LatLng
import com.akira.rider.core.data.model.NavigationProvider
import com.akira.rider.core.domain.usecase.NavigationUseCase
import com.akira.rider.core.domain.usecase.ThemingUseCase
import com.akira.rider.features.theming.theme.AkiraThemeColors
import com.akira.rider.features.theming.theme.AnimeQuote
import com.akira.rider.features.theming.theme.CyberCard
import com.akira.rider.features.theming.theme.GlowButton
import com.akira.rider.features.theming.theme.OutlinedGlowButton
import com.akira.rider.features.theming.theme.StatusIndicator
import com.akira.rider.features.theming.theme.neonGlow
import com.akira.rider.ui.theme.AkiraIcons
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun NavigationScreen(
    navigationUseCase: NavigationUseCase,
    connectivityUseCase: com.akira.rider.core.domain.usecase.ConnectivityUseCase,
    tripTrackingUseCase: com.akira.rider.core.domain.usecase.TripTrackingUseCase,
    onNavigateBack: () -> Unit
) {
    val selectedProvider by navigationUseCase.selectedProvider.collectAsStateWithLifecycle()
    val availableProviders by navigationUseCase.getAvailableProviders().collectAsStateWithLifecycle()
    val backgroundTrackingEnabled by navigationUseCase.isBackgroundTrackingEnabled.collectAsStateWithLifecycle()
    val gpsInterval by navigationUseCase.gpsUpdateIntervalMs.collectAsStateWithLifecycle()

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
            NavigationHeader(
                onBackClick = onNavigateBack,
                themeColors = themeColors
            )

            // Provider Selection
            ProviderSelectionCard(
                selectedProvider = selectedProvider,
                availableProviders = availableProviders,
                onProviderSelected = { navigationUseCase.setSelectedProvider(it) },
                themeColors = themeColors
            )

            // Background Tracking Settings
            BackgroundTrackingCard(
                backgroundTrackingEnabled = backgroundTrackingEnabled,
                gpsInterval = gpsInterval,
                onBackgroundTrackingChanged = { navigationUseCase.setBackgroundTrackingEnabled(it) },
                onGpsIntervalChanged = { navigationUseCase.setGpsUpdateInterval(it) },
                themeColors = themeColors
            )

            // Quick Navigation Actions
            QuickNavigationCard(
                connectivityUseCase = connectivityUseCase,
                tripTrackingUseCase = tripTrackingUseCase,
                themeColors = themeColors
            )

            // Anime Quote
            AnimeQuote(
                quote = "El camino no se elige, se recorre.",
                author = "AKIRA"
            )
        }
    }
}

@Composable
fun NavigationHeader(
    onBackClick: () -> Unit,
    themeColors: AkiraThemeColors
) {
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
        Text(
            text = "NAVEGACIÓN",
            style = androidx.compose.material3.MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Bold,
                color = themeColors.primary
            )
        )
        androidx.compose.foundation.layout.Box(modifier = Modifier.size(28.dp))
    }
}

@Composable
fun ProviderSelectionCard(
    selectedProvider: NavigationProvider,
    availableProviders: List<NavigationProvider>,
    onProviderSelected: (NavigationProvider) -> Unit,
    themeColors: AkiraThemeColors
) {
    CyberCard(
        borderColor = themeColors.secondary,
        backgroundColor = themeColors.surfaceElevated
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "NAVEGADOR ACTIVO",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                    color = themeColors.secondary
                )
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableProviders.forEach { provider ->
                    ProviderRow(
                        provider = provider,
                        isSelected = provider == selectedProvider,
                        onClick = { onProviderSelected(provider) },
                        themeColors = themeColors
                    )
                }
            }
        }
    }
}

@Composable
fun ProviderRow(
    provider: NavigationProvider,
    isSelected: Boolean,
    onClick: () -> Unit,
    themeColors: AkiraThemeColors
) {
    val (icon, label, subtitle, isOffline) = when (provider) {
        NavigationProvider.MAPS -> AkiraIcons.Map to "Google Maps" to "Online + Offline maps" to false
        NavigationProvider.WAZE -> AkiraIcons.Navigation to "Waze" to "Community alerts, traffic" to false
        NavigationProvider.OSMAND -> AkiraIcons.MapOffline to "OsmAnd" to "Fully offline, OpenStreetMap" to true
        NavigationProvider.OFFLINE -> AkiraIcons.Database to "Offline Only" to "Cached maps, no internet needed" to true
    }

    val borderColor = if (isSelected) themeColors.secondary else themeColors.outline
    val bgColor = if (isSelected) themeColors.secondary.copy(alpha = 0.1f) else themeColors.surface

    androidx.compose.material3.Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .fillMaxWidth()
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .border(if (isSelected) 2.dp else 1.dp, borderColor)
            .background(bgColor)
            .then(if (isSelected) Modifier.neonGlow(themeColors.secondary) else Modifier),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "",
                    tint = if (isSelected) themeColors.secondary else themeColors.onSurface,
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = label,
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                            color = if (isSelected) themeColors.secondary else themeColors.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = subtitle,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = themeColors.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            if (isOffline) {
                StatusIndicator(
                    status = "OFFLINE",
                    color = themeColors.success,
                    pulse = false
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = AkiraIcons.CheckCircle,
                    contentDescription = "",
                    tint = themeColors.secondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun BackgroundTrackingCard(
    backgroundTrackingEnabled: Boolean,
    gpsInterval: Long,
    onBackgroundTrackingChanged: (Boolean) -> Unit,
    onGpsIntervalChanged: (Long) -> Unit,
    themeColors: AkiraThemeColors
) {
    CyberCard(
        borderColor = themeColors.success,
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
                Text(
                    text = "BACKGROUND TRACKING",
                    style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                        color = themeColors.success
                    )
                )
                androidx.compose.material3.Switch(
                    checked = backgroundTrackingEnabled,
                    onCheckedChange = onBackgroundTrackingChanged,
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = themeColors.success,
                        checkedTrackColor = themeColors.success.copy(alpha = 0.3f),
                        uncheckedThumbColor = themeColors.onSurface.copy(alpha = 0.4f),
                        uncheckedTrackColor = themeColors.outline
                    )
                )
            }

            if (backgroundTrackingEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Intervalo GPS: ${gpsInterval / 1000}s",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            color = themeColors.onSurface
                        )
                    }
                    androidx.compose.material3.Slider(
                        value = (gpsInterval / 1000).toFloat(),
                        onValueChange = { onGpsIntervalChanged((it * 1000).toLong()) },
                        valueRange = 1f..30f,
                        steps = 29,
                        colors = androidx.compose.material3.SliderDefaults.colors(
                            thumbColor = themeColors.success,
                            activeTrackColor = themeColors.success,
                            inactiveTrackColor = themeColors.outline
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "1s", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = themeColors.onSurface.copy(alpha = 0.4f))
                        Text(text = "30s", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = themeColors.onSurface.copy(alpha = 0.4f))
                    }
                }
            }

            // Features list
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FeatureRow("☑ GPS con pantalla apagada", themeColors)
                FeatureRow("☑ Foreground Service persistente", themeColors)
                FeatureRow("☑ Auto-reconexión BLE exponencial", themeColors)
                FeatureRow("☑ Sync diferido sin conexión", themeColors)
            }
        }
    }
}

@Composable
fun FeatureRow(text: String, themeColors: AkiraThemeColors) {
    Text(
        text = text,
        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
        color = themeColors.success
    )
}

@Composable
fun QuickNavigationCard(
    connectivityUseCase: com.akira.rider.core.domain.usecase.ConnectivityUseCase,
    tripTrackingUseCase: com.akira.rider.core.domain.usecase.TripTrackingUseCase,
    themeColors: AkiraThemeColors
) {
    CyberCard(
        borderColor = themeColors.warning,
        backgroundColor = themeColors.surfaceElevated
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "NAVEGAR A",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                    color = themeColors.warning
                )
            )

            // Predefined destinations
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DestinationRow(
                    name = "Casa",
                    icon = AkiraIcons.Home,
                    color = themeColors.primary,
                    onClick = { navigateToPreset("home") }
                )
                DestinationRow(
                    name = "Taller",
                    icon = AkiraIcons.Wrench,
                    color = themeColors.secondary,
                    onClick = { navigateToPreset("workshop") }
                )
                DestinationRow(
                    name = "Gasolinera",
                    icon = AkiraIcons.GasStation,
                    color = themeColors.success,
                    onClick = { navigateToPreset("gas") }
                )
                DestinationRow(
                    name = "Punto de encuentro",
                    icon = AkiraIcons.Location,
                    color = themeColors.warning,
                    onClick = { navigateToPreset("meetup") }
                )
            }

            OutlinedGlowButton(
                text = "BUSCAR DESTINO PERSONALIZADO",
                onClick = { /* Open search */ },
                borderColor = themeColors.info,
                textColor = themeColors.info
            )
        }
    }
}

@Composable
fun DestinationRow(
    name: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit,
    themeColors: AkiraThemeColors
) {
    androidx.compose.material3.Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .background(themeColors.surfaceHover),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(color.copy(alpha = 0.2f))
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "",
                        tint = color,
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.Center)
                    )
                }
                Text(
                    text = name,
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = themeColors.onSurface
                )
            }
            Icon(
                imageVector = AkiraIcons.ArrowForward,
                contentDescription = "",
                tint = themeColors.onSurface.copy(alpha = 0.4f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

fun navigateToPreset(preset: String) {
    // Implementation would navigate to saved locations
}