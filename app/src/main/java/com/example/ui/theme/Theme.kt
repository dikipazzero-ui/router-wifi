package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class MrSemanticColors(
    val cardSurface: Color = MrCard,
    val cardElevated: Color = MrCardHover,
    val border: Color = MrBorder,
    val purplePrimary: Color = MrPurple,
    val purpleMid: Color = MrPurpleMid,
    val purpleDeep: Color = MrPurpleDeep,
    val purpleLight: Color = MrPurpleLight,
    val magentaAccent: Color = MrMagenta,
    val emerald: Color = MrEmerald,
    val emeraldSurface: Color = MrEmeraldSurface,
    val amber: Color = MrAmber,
    val amberSurface: Color = MrAmberSurface,
    val rose: Color = MrRose,
    val roseSurface: Color = MrRoseSurface,
    val textMuted: Color = MrTextMuted,
)

val LocalMrColors = staticCompositionLocalOf { MrSemanticColors() }

private val MrDarkColorScheme = darkColorScheme(
    primary = MrPurple,
    onPrimary = Color.White,
    primaryContainer = MrPurpleDeep,
    onPrimaryContainer = MrMagenta,
    secondary = MrPurpleLight,
    onSecondary = Color.White,
    secondaryContainer = MrCardHover,
    onSecondaryContainer = MrMagenta,
    tertiary = MrEmerald,
    onTertiary = MrDark,
    background = MrDark,
    onBackground = MrTextPrimary,
    surface = MrCard,
    onSurface = MrTextPrimary,
    surfaceVariant = MrCardHover,
    onSurfaceVariant = MrTextSecondary,
    outline = MrBorder,
    outlineVariant = MrBorder.copy(alpha = 0.6f),
    error = MrRose,
    onError = Color.White,
    errorContainer = MrRoseSurface,
    onErrorContainer = MrRose,
)

private val MrShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun OntControlTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalMrColors provides MrSemanticColors()) {
        MaterialTheme(
            colorScheme = MrDarkColorScheme,
            typography = AppTypography,
            shapes = MrShapes,
            content = content,
        )
    }
}
