package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudioIndigoDarkContainer = androidx.compose.ui.graphics.Color(0xFF262963)

private val RoboBenchDarkColorScheme = darkColorScheme(
    primary = StudioIndigo,
    onPrimary = OnStudioIndigo,
    primaryContainer = StudioIndigoDarkContainer,
    onPrimaryContainer = StudioIndigoContainer,
    secondary = TraceChannelA,
    onSecondary = StudioInk,
    secondaryContainer = PhosphorCyanContainer,
    onSecondaryContainer = OnPhosphorCyanContainer,
    tertiary = SignalEmerald,
    onTertiary = OnSignalEmerald,
    tertiaryContainer = SignalEmeraldContainer,
    onTertiaryContainer = OnSignalEmeraldContainer,
    error = ProbeCrimson,
    onError = OnProbeCrimson,
    errorContainer = ProbeCrimsonContainer,
    onErrorContainer = OnProbeCrimsonContainer,
    background = DarkBackground,
    onBackground = CrispIce,
    surface = DarkSurface,
    onSurface = CrispIce,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = CoolSteel,
    surfaceContainerHigh = DarkSurfaceHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

private val RoboBenchLightColorScheme = lightColorScheme(
    primary = StudioIndigo,
    onPrimary = OnStudioIndigo,
    primaryContainer = StudioIndigoContainer,
    onPrimaryContainer = OnStudioIndigoContainer,
    secondary = LightCyan,
    onSecondary = LightOnCyan,
    secondaryContainer = LightCyanContainer,
    onSecondaryContainer = LightOnCyanContainer,
    tertiary = LightEmerald,
    onTertiary = LightOnEmerald,
    tertiaryContainer = LightEmeraldContainer,
    onTertiaryContainer = LightOnEmeraldContainer,
    error = LightCrimson,
    onError = LightOnCrimson,
    errorContainer = LightCrimsonContainer,
    onErrorContainer = LightOnCrimsonContainer,
    background = LightBackground,
    onBackground = StudioInk,
    surface = LightSurface,
    onSurface = StudioInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = StudioMuted,
    surfaceContainerHigh = LightSurfaceHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

val RoboBenchShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RoboBenchTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RoboBenchDarkColorScheme else RoboBenchLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = RoboBenchTypography,
        shapes = RoboBenchShapes,
        content = content
    )
}
