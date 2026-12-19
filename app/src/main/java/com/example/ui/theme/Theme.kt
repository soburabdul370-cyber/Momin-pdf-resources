package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = PureWhite,
    primaryContainer = IceTint,
    onPrimaryContainer = NavyDeep,
    secondary = RoyalBlue,
    onSecondary = PureWhite,
    secondaryContainer = IceTintStrong,
    onSecondaryContainer = NavySidebar,
    tertiary = VividAzure,
    onTertiary = PureWhite,
    background = SnowBackground,
    onBackground = SlateText,
    surface = PureWhite,
    onSurface = SlateText,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    outline = BorderBlueGray,
    outlineVariant = ColorOutlineSoft,
    error = AccentDanger,
    onError = PureWhite,
    errorContainer = AccentDangerBg,
    onErrorContainer = AccentDanger,
)

private val ColorOutlineSoft get() = BorderBlueGray.copy(alpha = 0.6f)

private val DarkColorScheme = darkColorScheme(
    primary = VividAzure,
    onPrimary = PureWhite,
    primaryContainer = NavyElevated,
    onPrimaryContainer = IceTint,
    secondary = SkyHighlight,
    onSecondary = NavyDeep,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = IceTintStrong,
    tertiary = SkyHighlight,
    onTertiary = NavyDeep,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder.copy(alpha = 0.6f),
    error = AccentDanger,
    onError = PureWhite,
    errorContainer = AccentDanger.copy(alpha = 0.2f),
    onErrorContainer = AccentDangerBg,
)

@Composable
fun MominPdfTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MominTypography,
        shapes = MominShapes,
        content = content,
    )
}
