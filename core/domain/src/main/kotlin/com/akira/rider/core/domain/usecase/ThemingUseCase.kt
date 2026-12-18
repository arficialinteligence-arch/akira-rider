package com.akira.rider.core.domain.usecase

import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.mutations
import androidx.datastore.preferences.core.preferencesKey
import androidx.datastore.preferences.rx3.RxDataStore
import androidx.datastore.preferences.rx3.RxDataStoreBuilder
import com.akira.rider.core.domain.usecase.ThemingUseCase.Companion.AKIRA_RED
import com.akira.rider.core.domain.usecase.ThemingUseCase.Companion.NEON_CYAN
import com.akira.rider.core.domain.usecase.ThemingUseCase.Companion.NEON_GREEN
import com.akira.rider.core.domain.usecase.ThemingUseCase.Companion.NEON_AMBER
import com.akira.rider.core.domain.usecase.ThemingUseCase.Companion.DARK_SURFACE
import com.akira.rider.core.domain.usecase.ThemingUseCase.Companion.DARK_BACKGROUND
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemingUseCase @Inject constructor(
    private val dataStore: RxDataStore<Preferences>
) {

    private val THEME_MODE_KEY = preferencesKey<Int>("theme_mode")
    private val ACCENT_COLOR_KEY = preferencesKey<String>("accent_color")
    private val ANIMATIONS_ENABLED_KEY = preferencesKey<Boolean>("animations_enabled")
    private val REDUCED_MOTION_KEY = preferencesKey<Boolean>("reduced_motion")
    private val FONT_SCALE_KEY = preferencesKey<Float>("font_scale")

    companion object {
        // Akira Color Palette
        val AKIRA_RED = Color(0xFFFF0033)
        val NEON_CYAN = Color(0xFF00FFFF)
        val NEON_GREEN = Color(0xFF00FF88)
        val NEON_AMBER = Color(0xFFFFAA00)
        val NEON_PINK = Color(0xFFFF00AA)
        val NEON_PURPLE = Color(0xFFAA00FF)

        val DARK_BACKGROUND = Color(0xFF050508)
        val DARK_SURFACE = Color(0xFF0A0A10)
        val DARK_SURFACE_ELEVATED = Color(0xFF12121A)
        val DARK_SURFACE_HOVER = Color(0xFF1A1A24)

        val TEXT_PRIMARY = Color(0xFFFFFFFF)
        val TEXT_SECONDARY = Color(0xFF888888)
        val TEXT_MUTED = Color(0xFF555555)
        val TEXT_ON_ACCENT = Color(0xFF000000)

        val BORDER_SUBTLE = Color(0xFF333333)
        val BORDER_ACCENT = AKIRA_RED
        val BORDER_CYAN = NEON_CYAN

        enum class ThemeMode(val value: Int) {
            SYSTEM(0), DARK(1), AKIRA(2)
        }

        enum class AccentColor(val value: String, val color: Color) {
            AKIRA_RED("akira_red", AKIRA_RED),
            NEON_CYAN("neon_cyan", NEON_CYAN),
            NEON_GREEN("neon_green", NEON_GREEN),
            NEON_AMBER("neon_amber", NEON_AMBER),
            NEON_PINK("neon_pink", NEON_PINK),
            NEON_PURPLE("neon_purple", NEON_PURPLE)
        }
    }

    val themeMode: Flowable<ThemeMode> = dataStore.data
        .map { prefs -> ThemeMode.valueOf(prefs[THEME_MODE_KEY] ?: ThemeMode.AKIRA.value) }
        .distinctUntilChanged()

    val accentColor: Flowable<AccentColor> = dataStore.data
        .map { prefs ->
            val stored = prefs[ACCENT_COLOR_KEY] ?: AccentColor.AKIRA_RED.value
            AccentColor.values().firstOrNull { it.value == stored } ?: AccentColor.AKIRA_RED
        }
        .distinctUntilChanged()

    val animationsEnabled: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[ANIMATIONS_ENABLED_KEY] ?: true }
        .distinctUntilChanged()

    val reducedMotion: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[REDUCED_MOTION_KEY] ?: false }
        .distinctUntilChanged()

    val fontScale: Flowable<Float> = dataStore.data
        .map { prefs -> prefs[FONT_SCALE_KEY] ?: 1.0f }
        .distinctUntilChanged()

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.updateDataAsync { prefs ->
            prefs.mutations { it[THEME_MODE_KEY] = mode.value }
        }.await()
    }

    suspend fun setAccentColor(color: AccentColor) {
        dataStore.updateDataAsync { prefs ->
            prefs.mutations { it[ACCENT_COLOR_KEY] = color.value }
        }.await()
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.mutations { it[ANIMATIONS_ENABLED_KEY] = enabled }
        }.await()
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.mutations { it[REDUCED_MOTION_KEY] = enabled }
        }.await()
    }

    suspend fun setFontScale(scale: Float) {
        dataStore.updateDataAsync { prefs ->
            prefs.mutations { it[FONT_SCALE_KEY] = scale.coerceIn(0.8f, 1.4f) }
        }.await()
    }

    fun getAkiraThemeColors(accent: AccentColor = AccentColor.AKIRA_RED): AkiraThemeColors {
        return AkiraThemeColors(
            primary = accent.color,
            primaryVariant = accent.color.copy(alpha = 0.8f),
            secondary = NEON_CYAN,
            secondaryVariant = NEON_CYAN.copy(alpha = 0.8f),
            background = DARK_BACKGROUND,
            surface = DARK_SURFACE,
            surfaceElevated = DARK_SURFACE_ELEVATED,
            surfaceHover = DARK_SURFACE_HOVER,
            error = Color(0xFFFF3333),
            onPrimary = TEXT_ON_ACCENT,
            onSecondary = TEXT_ON_ACCENT,
            onBackground = TEXT_PRIMARY,
            onSurface = TEXT_PRIMARY,
            onError = TEXT_ON_ACCENT,
            outline = BORDER_SUBTLE,
            outlineAccent = accent.color,
            outlineCyan = NEON_CYAN,
            success = NEON_GREEN,
            warning = NEON_AMBER,
            info = NEON_CYAN
        )
    }

    data class AkiraThemeColors(
        val primary: Color,
        val primaryVariant: Color,
        val secondary: Color,
        val secondaryVariant: Color,
        val background: Color,
        val surface: Color,
        val surfaceElevated: Color,
        val surfaceHover: Color,
        val error: Color,
        val onPrimary: Color,
        val onSecondary: Color,
        val onBackground: Color,
        val onSurface: Color,
        val onError: Color,
        val outline: Color,
        val outlineAccent: Color,
        val outlineCyan: Color,
        val success: Color,
        val warning: Color,
        val info: Color
    )
}