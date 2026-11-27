package com.possaas.android.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PiloLightColorScheme = lightColorScheme(
    primary = PiloColors.Black,
    onPrimary = PiloColors.PureWhite,
    primaryContainer = PiloColors.ElectricGreen,
    onPrimaryContainer = PiloColors.Black,
    secondary = PiloColors.Charcoal,
    onSecondary = PiloColors.PureWhite,
    secondaryContainer = PiloColors.SurfaceSubtle,
    onSecondaryContainer = PiloColors.Black,
    tertiary = PiloColors.ElectricGreen,
    onTertiary = PiloColors.Black,
    background = PiloColors.CanvasLight,
    onBackground = PiloColors.TextPrimary,
    surface = PiloColors.PureWhite,
    onSurface = PiloColors.TextPrimary,
    surfaceVariant = PiloColors.SurfaceSubtle,
    onSurfaceVariant = PiloColors.TextSecondary,
    outline = PiloColors.HairlineLight,
    outlineVariant = PiloColors.HairlineLight,
    error = PiloColors.ErrorRed,
    onError = PiloColors.PureWhite,
    errorContainer = PiloColors.ErrorSoftBg,
    onErrorContainer = PiloColors.ErrorRed
)

private val PiloShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PosAndroidTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PiloLightColorScheme,
        typography = PosTypography,
        shapes = PiloShapes,
        content = content
    )
}
