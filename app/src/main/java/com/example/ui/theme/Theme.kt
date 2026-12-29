package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class ExtendedColors(
    val surfaceCode: Color = SurfaceCode,
    val surfaceElevated: Color = SurfaceElevated,
    val borderSubtle: Color = BorderSubtle,
    val borderStrong: Color = BorderStrong,
    val borderLime: Color = BorderLime,
    val borderCoral: Color = BorderCoral,
    val limeSoft: Color = ElectricLimeSoft,
    val coralAccent: Color = CoralTip,
    val coralSurface: Color = CoralSurface,
    val coralSoft: Color = CoralSoft,
    val codeKeyword: Color = CyanCode,
    val codeString: Color = AmberCode,
    val codeSymbol: Color = PurpleCode,
    val success: Color = GreenSuccess,
    val successSoft: Color = GreenSuccessSoft,
    val textMuted: Color = TextMuted,
)

val LocalExtendedColors = staticCompositionLocalOf { ExtendedColors() }

private val PublicaDarkColorScheme = darkColorScheme(
    primary = ElectricLime,
    onPrimary = TextOnLime,
    primaryContainer = ElectricLimeSoft,
    onPrimaryContainer = ElectricLime,
    secondary = CyanCode,
    onSecondary = VoidBlack,
    secondaryContainer = SurfaceOverlay,
    onSecondaryContainer = TextPrimary,
    tertiary = CoralTip,
    onTertiary = VoidBlack,
    tertiaryContainer = CoralSoft,
    onTertiaryContainer = CoralTip,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = SurfaceBase,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    outlineVariant = BorderStrong,
    error = CoralTip,
    onError = VoidBlack,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

object AppTheme {
    val extended: ExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current
}

@Composable
fun PublicaCITheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    CompositionLocalProvider(LocalExtendedColors provides ExtendedColors()) {
        MaterialTheme(
            colorScheme = PublicaDarkColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
