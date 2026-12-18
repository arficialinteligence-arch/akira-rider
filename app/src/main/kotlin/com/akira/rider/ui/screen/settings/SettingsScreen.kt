package com.akira.rider.ui.screen.settings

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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
fun SettingsScreen(
    themingUseCase: ThemingUseCase,
    connectivityUseCase: com.akira.rider.core.domain.usecase.ConnectivityUseCase,
    navigationUseCase: com.akira.rider.core.domain.usecase.NavigationUseCase,
    onNavigateBack: () -> Unit
) {
    val themeMode by themingUseCase.themeMode.collectAsStateWithLifecycle()
    val accentColor by themingUseCase.accentColor.collectAsStateWithLifecycle()
    val animationsEnabled by themingUseCase.animationsEnabled.collectAsStateWithLifecycle()
    val reducedMotion by themingUseCase.reducedMotion.collectAsStateWithLifecycle()
    val fontScale by themingUseCase.fontScale.collectAsStateWithLifecycle()

    val themeColors = androidx.compose.runtime.remember(accentColor) {
        themingUseCase.getAkiraThemeColors(accentColor)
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
            SettingsHeader(
                onBackClick = onNavigateBack,
                themeColors = themeColors
            )

            // Theme Settings
            ThemeSettingsCard(
                themeMode = themeMode,
                accentColor = accentColor,
                animationsEnabled = animationsEnabled,
                reducedMotion = reducedMotion,
                fontScale = fontScale,
                onThemeModeChanged = { themingUseCase.setThemeMode(it) },
                onAccentColorChanged = { themingUseCase.setAccentColor(it) },
                onAnimationsChanged = { themingUseCase.setAnimationsEnabled(it) },
                onReducedMotionChanged = { themingUseCase.setReducedMotion(it) },
                onFontScaleChanged = { themingUseCase.setFontScale(it) },
                themeColors = themeColors
            )

            // Connectivity Settings
            ConnectivitySettingsCard(
                connectivityUseCase = connectivityUseCase,
                themeColors = themeColors
            )

            // Navigation Settings
            NavigationSettingsCard(
                navigationUseCase = navigationUseCase,
                themeColors = themeColors
            )

            // Data & Sync
            DataSyncCard(
                themeColors = themeColors
            )

            // About
            AboutCard(
                themeColors = themeColors
            )

            // Anime Quote
            AnimeQuote(
                quote = "La configuración perfecta no existe. Solo la que te hace sentir vivo.",
                author = "AKIRA"
            )
        }
    }
}

@Composable
fun SettingsHeader(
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
            text = "CONFIGURACIÓN",
            style = androidx.compose.material3.MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Bold,
                color = themeColors.primary
            )
        )
        androidx.compose.foundation.layout.Box(modifier = Modifier.size(28.dp))
    }
}

@Composable
fun ThemeSettingsCard(
    themeMode: ThemingUseCase.ThemeMode,
    accentColor: ThemingUseCase.AccentColor,
    animationsEnabled: Boolean,
    reducedMotion: Boolean,
    fontScale: Float,
    onThemeModeChanged: (ThemingUseCase.ThemeMode) -> Unit,
    onAccentColorChanged: (ThemingUseCase.AccentColor) -> Unit,
    onAnimationsChanged: (Boolean) -> Unit,
    onReducedMotionChanged: (Boolean) -> Unit,
    onFontScaleChanged: (Float) -> Unit,
    themeColors: AkiraThemeColors
) {
    CyberCard(
        borderColor = themeColors.primary,
        backgroundColor = themeColors.surfaceElevated
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "TEMA AKIRA",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(color = themeColors.primary)
            )

            // Theme Mode
            SettingRow(
                label = "Modo de tema",
                subtitle = "Apariencia general de la app",
                themeColors = themeColors
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemingUseCase.ThemeMode.values().forEach { mode ->
                        ThemeModeChip(
                            mode = mode,
                            isSelected = mode == themeMode,
                            onClick = { onThemeModeChanged(mode) },
                            themeColors = themeColors
                        )
                    }
                }
            }

            // Accent Color
            SettingRow(
                label = "Color de acento",
                subtitle = "Color principal de la interfaz",
                themeColors = themeColors
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemingUseCase.AccentColor.values().forEach { color ->
                        AccentColorChip(
                            color = color,
                            isSelected = color == accentColor,
                            onClick = { onAccentColorChanged(color) },
                            themeColors = themeColors
                        )
                    }
                }
            }

            // Animations
            SettingRow(
                label = "Animaciones",
                subtitle = "Efectos visuales y transiciones",
                themeColors = themeColors
            ) {
                Switch(
                    checked = animationsEnabled,
                    onCheckedChange = onAnimationsChanged,
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = themeColors.primary,
                        checkedTrackColor = themeColors.primary.copy(alpha = 0.3f)
                    )
                )
            }

            // Reduced Motion
            SettingRow(
                label = "Reducir movimiento",
                subtitle = "Desactiva animaciones para accesibilidad",
                themeColors = themeColors
            ) {
                Switch(
                    checked = reducedMotion,
                    onCheckedChange = onReducedMotionChanged,
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = themeColors.warning,
                        checkedTrackColor = themeColors.warning.copy(alpha = 0.3f)
                    )
                )
            }

            // Font Scale
            SettingRow(
                label = "Tamaño de fuente",
                subtitle = "${(fontScale * 100).toInt()}%",
                themeColors = themeColors
            ) {
                Slider(
                    value = fontScale,
                    onValueChange = onFontScaleChanged,
                    valueRange = 0.8f..1.4f,
                    steps = 6,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        thumbColor = themeColors.secondary,
                        activeTrackColor = themeColors.secondary
                    )
                )
            }
        }
    }
}

@Composable
fun ThemeModeChip(
    mode: ThemingUseCase.ThemeMode,
    isSelected: Boolean,
    onClick: () -> Unit,
    themeColors: AkiraThemeColors
) {
    val label = when (mode) {
        ThemingUseCase.ThemeMode.SYSTEM -> "Sistema"
        ThemingUseCase.ThemeMode.DARK -> "Oscuro"
        ThemingUseCase.ThemeMode.AKIRA -> "Akira"
    }

    val borderColor = if (isSelected) themeColors.primary else themeColors.outline
    val bgColor = if (isSelected) themeColors.primary.copy(alpha = 0.1f) else themeColors.surface

    androidx.compose.material3.Surface(
        modifier = Modifier
            .weight(1f)
            .padding(12.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .border(if (isSelected) 2.dp else 1.dp, borderColor)
            .background(bgColor)
            .then(if (isSelected) Modifier.neonGlow(themeColors.primary) else Modifier),
        onClick = onClick
    ) {
        Text(
            text = label,
            style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                color = if (isSelected) themeColors.primary else themeColors.onSurface,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun AccentColorChip(
    color: ThemingUseCase.AccentColor,
    isSelected: Boolean,
    onClick: () -> Unit,
    themeColors: AkiraThemeColors
) {
    val borderColor = if (isSelected) color.color else themeColors.outline
    val bgColor = if (isSelected) color.color.copy(alpha = 0.1f) else themeColors.surface

    androidx.compose.material3.Surface(
        modifier = Modifier
            .size(48.dp)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .border(if (isSelected) 3.dp else 1.dp, borderColor)
            .background(bgColor)
            .then(if (isSelected) Modifier.neonGlow(color.color) else Modifier),
        onClick = onClick
    ) {
        if (isSelected) {
            Icon(
                imageVector = AkiraIcons.Check,
                contentDescription = "",
                tint = color.color,
                modifier = Modifier.size(20.dp).align(Alignment.Center)
            )
        }
    }
}

@Composable
fun SettingRow(
    label: String,
    subtitle: String,
    themeColors: AkiraThemeColors,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = label, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = themeColors.onSurface)
            if (subtitle.isNotBlank()) {
                Text(text = subtitle, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = themeColors.onSurface.copy(alpha = 0.5f))
            }
        }
        content()
    }
}

@Composable
fun ConnectivitySettingsCard(
    connectivityUseCase: com.akira.rider.core.domain.usecase.ConnectivityUseCase,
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
                text = "CONECTIVIDAD BLE",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(color = themeColors.secondary)
            )

            SettingRow(
                label = "Auto-reconexión exponencial",
                subtitle = "Reintenta conexión con backoff exponencial (1s, 2s, 4s, 8s...)",
                themeColors = themeColors
            ) {
                Switch(
                    checked = true,
                    onCheckedChange = { /* Always enabled */ },
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = themeColors.secondary,
                        checkedTrackColor = themeColors.secondary.copy(alpha = 0.3f)
                    )
                )
            }

            SettingRow(
                label = "Máximo intentos de reconexión",
                subtitle = "10 intentos antes de dar por perdida la conexión",
                themeColors = themeColors
            ) {
                Text(text = "10", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = themeColors.secondary))
            }

            SettingRow(
                label = "Timeout de comandos BLE",
                subtitle = "5 segundos por defecto",
                themeColors = themeColors
            ) {
                Text(text = "5s", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = themeColors.secondary))
            }

            OutlinedGlowButton(
                text = "OLVIDAR MOTO Y RECONECTAR",
                onClick = { /* Forget bike */ },
                borderColor = themeColors.error,
                textColor = themeColors.error
            )
        }
    }
}

@Composable
fun NavigationSettingsCard(
    navigationUseCase: com.akira.rider.core.domain.usecase.NavigationUseCase,
    themeColors: AkiraThemeColors
) {
    CyberCard(
        borderColor = themeColors.info,
        backgroundColor = themeColors.surfaceElevated
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "NAVEGACIÓN",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(color = themeColors.info)
            )

            SettingRow(
                label = "Navegador por defecto",
                subtitle = "Se usará al iniciar navegación desde el dashboard",
                themeColors = themeColors
            ) {
                // Would show current selection
                Text(text = "Maps", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(color = themeColors.info))
            }

            SettingRow(
                label = "Evitar peajes",
                subtitle = "Preferir rutas sin peajes cuando sea posible",
                themeColors = themeColors
            ) {
                Switch(
                    checked = false,
                    onCheckedChange = { },
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = themeColors.info,
                        checkedTrackColor = themeColors.info.copy(alpha = 0.3f)
                    )
                )
            }

            SettingRow(
                label = "Evitar autopistas",
                subtitle = "Preferir carreteras secundarias",
                themeColors = themeColors
            ) {
                Switch(
                    checked = false,
                    onCheckedChange = { },
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = themeColors.info,
                        checkedTrackColor = themeColors.info.copy(alpha = 0.3f)
                    )
                )
            )

            SettingRow(
                label = "Preferir mapas offline",
                subtitle = "Usar OsmAnd/offline cuando esté disponible",
                themeColors = themeColors
            ) {
                Switch(
                    checked = true,
                    onCheckedChange = { },
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = themeColors.success,
                        checkedTrackColor = themeColors.success.copy(alpha = 0.3f)
                    )
                )
            }
        }
    }
}

@Composable
fun DataSyncCard(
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
                text = "DATOS Y SINCRONIZACIÓN",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(color = themeColors.warning)
            )

            SettingRow(
                label = "Sync automático en WiFi",
                subtitle = "Sube viajes automáticamente al detectar WiFi",
                themeColors = themeColors
            ) {
                Switch(
                    checked = true,
                    onCheckedChange = { },
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = themeColors.warning,
                        checkedTrackColor = themeColors.warning.copy(alpha = 0.3f)
                    )
                )
            }

            SettingRow(
                label = "Conservar datos offline",
                subtitle = "Mantener últimos 100 viajes en el dispositivo",
                themeColors = themeColors
            ) {
                Switch(
                    checked = true,
                    onCheckedChange = { },
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = themeColors.warning,
                        checkedTrackColor = themeColors.warning.copy(alpha = 0.3f)
                    )
                )
            }

            OutlinedGlowButton(
                text = "EXPORTAR TODOS LOS VIAJES (JSON)",
                onClick = { /* Export */ },
                borderColor = themeColors.secondary,
                textColor = themeColors.secondary
            )

            OutlinedGlowButton(
                text = "LIMPIAR CACHÉ DE MAPAS",
                onClick = { /* Clear cache */ },
                borderColor = themeColors.outline,
                textColor = themeColors.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun AboutCard(
    themeColors: AkiraThemeColors
) {
    CyberCard(
        borderColor = themeColors.outline.copy(alpha = 0.5f),
        backgroundColor = themeColors.surface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "ACERCA DE",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(color = themeColors.outline)
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                InfoRow("Versión", "1.0.0", themeColors)
                InfoRow("Compilación", "AKIRA-RIDER-20241217", themeColors)
                InfoRow("Arquitectura", "Clean Architecture + Hilt + Compose", themeColors)
                InfoRow("BLE", "Compatible OEM Royal Enfield", themeColors)
                InfoRow("Licencia", "MIT - Open Source", themeColors)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedGlowButton(
                    text = "GITHUB",
                    onClick = { /* Open GitHub */ },
                    modifier = Modifier.weight(1f),
                    borderColor = themeColors.secondary,
                    textColor = themeColors.secondary
                )
                OutlinedGlowButton(
                    text = "REPORTAR BUG",
                    onClick = { /* Open issues */ },
                    modifier = Modifier.weight(1f),
                    borderColor = themeColors.error,
                    textColor = themeColors.error
                )
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, themeColors: AkiraThemeColors) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = themeColors.onSurface.copy(alpha = 0.5f))
        Text(text = value, style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = themeColors.onSurface)
    }
}