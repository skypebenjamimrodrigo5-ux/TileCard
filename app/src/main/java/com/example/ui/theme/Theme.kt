package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val OledScheme = darkColorScheme(
    primary = PinkMagentaStart,
    onPrimary = Color.White,
    secondary = WeatherSkyStart,
    onSecondary = Color.White,
    tertiary = WhatsAppGreenStart,
    background = VoidBlack,
    onBackground = Color.White,
    surface = CharcoalSurface,
    onSurface = Color.White,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = Color(0xFFC4C6CE)
)

private val CharcoalScheme = darkColorScheme(
    primary = WeatherSkyStart,
    onPrimary = Color.White,
    secondary = PinkMagentaStart,
    onSecondary = Color.White,
    tertiary = WhatsAppGreenStart,
    background = CharcoalSurface,
    onBackground = Color.White,
    surface = CharcoalElevated,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF323540),
    onSurfaceVariant = Color(0xFFD0D2DA)
)

private val MidnightScheme = darkColorScheme(
    primary = ClockCyanStart,
    onPrimary = Color.White,
    secondary = PinkMagentaStart,
    onSecondary = Color.White,
    tertiary = PulseTealStart,
    background = MidnightNavy,
    onBackground = Color.White,
    surface = MidnightElevated,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF253056),
    onSurfaceVariant = Color(0xFFC8D0EA)
)

private val LightScheme = lightColorScheme(
    primary = RoyalBlueStart,
    onPrimary = Color.White,
    secondary = PinkMagentaStart,
    onSecondary = Color.White,
    tertiary = WhatsAppGreenStart,
    background = LightMetroBg,
    onBackground = Color(0xFF14151A),
    surface = LightMetroSurface,
    onSurface = Color(0xFF14151A),
    surfaceVariant = Color(0xFFE4E7F0),
    onSurfaceVariant = Color(0xFF474B57)
)

val TileCardShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun TileCardTheme(
    themeMode: LauncherThemeMode = LauncherThemeMode.CHARCOAL,
    fontStyle: LauncherFontStyle = LauncherFontStyle.LAUNCHER_MONO,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        LauncherThemeMode.OLED -> OledScheme
        LauncherThemeMode.CHARCOAL -> CharcoalScheme
        LauncherThemeMode.MIDNIGHT -> MidnightScheme
        LauncherThemeMode.LIGHT -> LightScheme
    }

    val (accentFont, displayFont) = resolveFontPair(fontStyle)
    val dynamicTypography = buildTypographyFor(fontStyle)

    androidx.compose.runtime.CompositionLocalProvider(
        LocalLauncherAccentFont provides accentFont,
        LocalLauncherDisplayFont provides displayFont
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = dynamicTypography,
            shapes = TileCardShapes,
            content = content
        )
    }
}
