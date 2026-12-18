package com.akira.rider.ui.screen.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacedBy
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.akira.rider.core.data.model.Trip
import com.akira.rider.core.domain.usecase.ThemingUseCase
import com.akira.rider.core.domain.usecase.TripTrackingUseCase
import com.akira.rider.features.theming.theme.AkiraThemeColors
import com.akira.rider.features.theming.theme.AnimeQuote
import com.akira.rider.features.theming.theme.CyberCard
import com.akira.rider.features.theming.theme.GlowButton
import com.akira.rider.features.theming.theme.NeonProgressRing
import com.akira.rider.features.theming.theme.OutlinedGlowButton
import com.akira.rider.ui.theme.AkiraIcons
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun TripsScreen(
    tripTrackingUseCase: TripTrackingUseCase,
    onNavigateBack: () -> Unit
) {
    val trips by tripTrackingUseCase.getTripHistory("primary_bike").collectAsStateWithLifecycle(emptyList())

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
            TripsHeader(
                onBackClick = onNavigateBack,
                tripCount = trips.size,
                themeColors = themeColors
            )

            // Summary Stats
            if (trips.isNotEmpty()) {
                TripsSummaryCard(
                    trips = trips,
                    themeColors = themeColors
                )
            }

            // Trip List
            TripListCard(
                trips = trips,
                themeColors = themeColors
            )

            // Empty State
            if (trips.isEmpty()) {
                EmptyTripsCard(themeColors = themeColors)
            }

            // Anime Quote
            AnimeQuote(
                quote = "Cada kilómetro es una historia que la moto guarda en su memoria.",
                author = "KANEDA"
            )
        }
    }
}

@Composable
fun TripsHeader(
    onBackClick: () -> Unit,
    tripCount: Int,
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
        Column {
            Text(
                text = "REGISTRO DE VIAJES",
                style = androidx.compose.material3.MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = themeColors.primary
                )
            )
            Text(
                text = "$tripCount viajes registrados",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = themeColors.onSurface.copy(alpha = 0.6f)
            )
        }
        androidx.compose.foundation.layout.Box(modifier = Modifier.size(28.dp))
    }
}

@Composable
fun TripsSummaryCard(
    trips: List<Trip>,
    themeColors: AkiraThemeColors
) {
    val totalDistance = trips.sumOf { it.distanceMeters } / 1000f
    val totalTime = trips.sumOf { it.durationSeconds } / 3600
    val maxSpeed = trips.maxOfOrNull { it.maxSpeedKmh } ?: 0f
    val avgSpeed = if (totalTime > 0) totalDistance / totalTime else 0f

    CyberCard(
        borderColor = themeColors.primary,
        backgroundColor = themeColors.surfaceElevated
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "ESTADÍSTICAS TOTALES",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                    color = themeColors.primary
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryStat("DISTANCIA", String.format("%.1f km", totalDistance), themeColors.primary)
                SummaryStat("TIEMPO", String.format("%.1f h", totalTime), themeColors.secondary)
                SummaryStat("VEL. MÁXIMA", String.format("%.0f km/h", maxSpeed), themeColors.warning)
                SummaryStat("VEL. MEDIA", String.format("%.0f km/h", avgSpeed), themeColors.success)
            }
        }
    }
}

@Composable
fun SummaryStat(label: String, value: String, color: Color, themeColors: AkiraThemeColors) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = themeColors.onSurface.copy(alpha = 0.5f))
        Text(text = value, style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = color))
    }
}

@Composable
fun TripListCard(
    trips: List<Trip>,
    themeColors: AkiraThemeColors
) {
    CyberCard(
        borderColor = themeColors.outline,
        backgroundColor = themeColors.surface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Horizontal scrolling trip cards
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                androidx.compose.foundation.lazy.LazyRow(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
                ) {
                    items(trips.take(10)) { trip ->
                        TripCard(trip = trip, themeColors = themeColors)
                    }
                }
            }
        }
    }
}

@Composable
fun TripCard(
    trip: Trip,
    themeColors: AkiraThemeColors
) {
    val providerColor = when (trip.navigationProvider) {
        com.akira.rider.core.data.model.NavigationProvider.MAPS -> themeColors.primary
        com.akira.rider.core.data.model.NavigationProvider.WAZE -> themeColors.warning
        com.akira.rider.core.data.model.NavigationProvider.OSMAND -> themeColors.success
        com.akira.rider.core.data.model.NavigationProvider.OFFLINE -> themeColors.info
        null -> themeColors.outline
    }

    val formattedDate = android.text.format.DateFormat.format("dd MMM • HH:mm", trip.startTime).toString()

    CyberCard(
        modifier = Modifier.width(200.dp),
        borderColor = providerColor.copy(alpha = 0.7f),
        backgroundColor = themeColors.surfaceElevated
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "#${trip.id.take(6).uppercase()}",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = providerColor
                    )
                )
                Text(
                    text = formattedDate,
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = themeColors.onSurface.copy(alpha = 0.5f)
                )
            }

            Text(
                text = trip.name,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = themeColors.onSurface,
                maxLines = 1,
                overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "DISTANCIA", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = themeColors.onSurface.copy(alpha = 0.4f))
                    Text(text = String.format("%.1f km", trip.distanceMeters / 1000f), style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = themeColors.onSurface))
                }
                Column {
                    Text(text = "TIEMPO", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = themeColors.onSurface.copy(alpha = 0.4f))
                    Text(text = formatDuration(trip.durationSeconds), style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = themeColors.onSurface))
                }
                Column {
                    Text(text = "VEL. MEDIA", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = themeColors.onSurface.copy(alpha = 0.4f))
                    Text(text = String.format("%.0f km/h", trip.averageSpeedKmh), style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = themeColors.warning))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "MÁXIMA", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = themeColors.onSurface.copy(alpha = 0.4f))
                Text(text = String.format("%.0f km/h", trip.maxSpeedKmh), style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = themeColors.error))
            }

            if (trip.navigationProvider != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                            .background(providerColor.copy(alpha = 0.2f))
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
                    ) {
                        Text(
                            text = trip.navigationProvider?.name ?: "",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(color = providerColor, fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}

fun formatDuration(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}

@Composable
fun EmptyTripsCard(themeColors: AkiraThemeColors) {
    CyberCard(
        borderColor = themeColors.outline.copy(alpha = 0.5f),
        backgroundColor = themeColors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = AkiraIcons.Route,
                contentDescription = "",
                tint = themeColors.onSurface.copy(alpha = 0.3f),
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = "NINGÚN VIAJE REGISTRADO",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(color = themeColors.onSurface.copy(alpha = 0.5f))
            )
            Text(
                text = "Presiona 'INICIAR RUTA' en el dashboard para comenzar tu primera aventura",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(color = themeColors.onSurface.copy(alpha = 0.4f)),
                textAlign = androidx.compose.ui.text.TextAlign.Center
            )
        }
    }
}