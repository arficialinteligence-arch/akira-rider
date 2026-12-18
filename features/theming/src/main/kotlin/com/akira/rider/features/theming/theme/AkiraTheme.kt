package com.akira.rider.features.theming.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.akira.rider.core.domain.usecase.ThemingUseCase

private val AkiraFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semi_bold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.orbitron_regular, FontWeight.Normal),
    Font(R.font.orbitron_bold, FontWeight.Bold)
)

@Composable
fun AkiraTheme(
    useCase: ThemingUseCase,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = useCase.getAkiraThemeColors(ThemingUseCase.AccentColor.AKIRA_RED)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.primary,
            primaryContainer = colors.primaryVariant,
            secondary = colors.secondary,
            secondaryContainer = colors.secondaryVariant,
            tertiary = colors.success,
            tertiaryContainer = colors.success.copy(alpha = 0.2f),
            error = colors.error,
            errorContainer = colors.error.copy(alpha = 0.2f),
            background = colors.background,
            surface = colors.surface,
            surfaceVariant = colors.surfaceElevated,
            outline = colors.outline,
            outlineVariant = colors.outline.copy(alpha = 0.5f),
            inverseSurface = colors.onSurface,
            inversePrimary = colors.primary,
            shadow = Color.Black,
            scrim = Color.Black,
            surfaceTint = colors.primary
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            primaryContainer = colors.primaryVariant,
            secondary = colors.secondary,
            secondaryContainer = colors.secondaryVariant,
            tertiary = colors.success,
            tertiaryContainer = colors.success.copy(alpha = 0.2f),
            error = colors.error,
            errorContainer = colors.error.copy(alpha = 0.2f),
            background = Color.White,
            surface = Color.White,
            surfaceVariant = Color(0xFFF5F5F5),
            outline = Color(0xFF757575),
            outlineVariant = Color(0xFFBDBDBD),
            inverseSurface = Color(0xFF313131),
            inversePrimary = colors.primary,
            shadow = Color.Black,
            scrim = Color.Black,
            surfaceTint = colors.primary
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AkiraTypography,
        shapes = AkiraShapes,
        content = content
    )
}

val AkiraTypography = androidx.compose.material3.Typography(
    displayLarge = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = -0.25.sp
    ),
    displayMedium = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    ),
    displaySmall = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    headlineLarge = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelLarge = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = androidx.compose.material3.TextStyle(
        fontFamily = AkiraFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)

val AkiraShapes = androidx.compose.material3.Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
)

// Neon glow modifier
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.drawPath
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px

fun Modifier.neonGlow(
    color: Color = ThemingUseCase.AKIRA_RED,
    radius: Float = 8.dp.toPx(),
    blurRadius: Float = 12.dp.toPx()
): Modifier = drawBehind {
    val paint = Paint().apply {
        this.color = color
        setShadowLayer(blurRadius, 0f, 0f, color)
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    val path = Path().apply {
        addRoundRect(
            0f, 0f, size.width, size.height,
            radius, radius,
            Path.Direction.CW
        )
    }

    drawPath(path, paint)
}

// Anime-style text with glow
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextShadow

@Composable
fun AnimeText(
    text: String,
    style: androidx.compose.material3.TextStyle = AkiraTypography.titleLarge,
    glowColor: Color = ThemingUseCase.AKIRA_RED,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.text.BasicText(
        text = AnnotatedString(text),
        style = style.copy(
            shadow = TextShadow(
                offset = Offset(0f, 0f),
                blurRadius = 8f,
                color = glowColor
            )
        ),
        modifier = modifier
    )
}

// Cyberpunk card
@Composable
fun CyberCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ThemingUseCase.AKIRA_RED,
    backgroundColor: Color = ThemingUseCase.DARK_SURFACE_ELEVATED,
    glowEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .padding(16.dp)
            .background(backgroundColor)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .border(1.5.dp, borderColor)
            .then(if (glowEnabled) Modifier.neonGlow(borderColor) else Modifier)
    ) {
        content()
    }
}

// Glowing button
@Composable
fun GlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primaryColor: Color = ThemingUseCase.AKIRA_RED,
    textColor: Color = ThemingUseCase.TEXT_ON_ACCENT
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .neonGlow(primaryColor),
        enabled = enabled,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = primaryColor,
            contentColor = textColor,
            disabledContainerColor = primaryColor.copy(alpha = 0.4f),
            disabledContentColor = textColor.copy(alpha = 0.4f)
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    ) {
        androidx.compose.material3.Text(
            text = text,
            style = AkiraTypography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = textColor
        )
    }
}

// Outlined glow button
@Composable
fun OutlinedGlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = ThemingUseCase.NEON_CYAN,
    textColor: Color = ThemingUseCase.NEON_CYAN
) {
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .neonGlow(borderColor),
        enabled = enabled,
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
            contentColor = textColor,
            disabledContentColor = textColor.copy(alpha = 0.4f),
            outlinedBorderColor = borderColor,
            disabledOutlinedBorderColor = borderColor.copy(alpha = 0.4f)
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, borderColor)
    ) {
        androidx.compose.material3.Text(
            text = text,
            style = AkiraTypography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = textColor
        )
    }
}

// Status indicator with pulse animation
@Composable
fun StatusIndicator(
    status: String,
    color: Color = ThemingUseCase.NEON_GREEN,
    pulse: Boolean = true,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Row(
        modifier = modifier,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        androidx.compose.animation.core.LaunchedEffect(pulse) {
            if (pulse) {
                // Pulse animation would be implemented here
            }
        }

        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .size(10.dp)
                .background(color)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .then(if (pulse) Modifier.neonGlow(color, 5.dp, 15.dp) else Modifier)
        )

        androidx.compose.material3.Text(
            text = status,
            style = AkiraTypography.bodyMedium,
            color = color
        )
    }
}

// Progress ring with neon glow
@Composable
fun NeonProgressRing(
    progress: Float, // 0-1
    modifier: Modifier = Modifier.size(80.dp),
    strokeWidth: Float = 8.dp.toPx(),
    trackColor: Color = ThemingUseCase.DARK_SURFACE_HOVER,
    progressColor: Color = ThemingUseCase.AKIRA_RED,
    glowEnabled: Boolean = true
) {
    androidx.compose.ui.graphics.Canvas(
        modifier = modifier
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = (size.width - strokeWidth) / 2f

        // Track
        val trackPaint = androidx.compose.ui.graphics.Paint().apply {
            this.color = trackColor
            style = Paint.Style.STROKE
            strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
        }
        drawCircle(center, radius, trackPaint)

        // Progress
        val progressPaint = androidx.compose.ui.graphics.Paint().apply {
            this.color = progressColor
            style = Paint.Style.STROKE
            strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
            if (glowEnabled) setShadowLayer(12f, 0f, 0f, progressColor)
        }
        val sweepAngle = 360f * progress
        drawArc(
            brush = androidx.compose.ui.graphics.SolidColor(progressColor),
            startAngle = -90f,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = androidx.compose.ui.graphics.Stroke(width = strokeWidth, cap = Paint.Cap.ROUND)
        )
    }
}

// Anime quote component
@Composable
fun AnimeQuote(
    quote: String,
    author: String = "AKIRA",
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(ThemingUseCase.DARK_SURFACE_HOVER)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .border(1.dp, ThemingUseCase.NEON_CYAN.copy(alpha = 0.5f))
    ) {
        androidx.compose.material3.Text(
            text = "「$quote」",
            style = AkiraTypography.bodyMedium.copy(
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                color = ThemingUseCase.NEON_CYAN
            )
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
        androidx.compose.material3.Text(
            text = "— $author",
            style = AkiraTypography.labelSmall,
            color = ThemingUseCase.TEXT_SECONDARY
        )
    }
}