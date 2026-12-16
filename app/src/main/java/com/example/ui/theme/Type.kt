package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

val SpaceGroteskFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val PlusJakartaFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

enum class LauncherFontStyle(val id: String, val label: String, val subtitle: String) {
    LAUNCHER_MONO("launcher", "Padrão Launcher", "Estilo técnico e retrô inspirado no Windows Phone"),
    SIMPLE_CLEAN("simple", "Simples Moderna", "Leitura limpa e suave para o dia a dia"),
    GEOMETRIC("geometric", "Geométrica Bold", "Traços modernos de alto impacto")
}

val LocalLauncherAccentFont = staticCompositionLocalOf { JetBrainsMonoFamily }
val LocalLauncherDisplayFont = staticCompositionLocalOf { SpaceGroteskFamily }

fun resolveFontPair(style: LauncherFontStyle): Pair<FontFamily, FontFamily> = when (style) {
    LauncherFontStyle.LAUNCHER_MONO -> JetBrainsMonoFamily to SpaceGroteskFamily
    LauncherFontStyle.SIMPLE_CLEAN -> PlusJakartaFamily to PlusJakartaFamily
    LauncherFontStyle.GEOMETRIC -> SpaceGroteskFamily to SpaceGroteskFamily
}

fun buildTypographyFor(style: LauncherFontStyle): Typography {
    val (accent, display) = resolveFontPair(style)
    val body = if (style == LauncherFontStyle.LAUNCHER_MONO) PlusJakartaFamily else accent
    return Typography(
        displayLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Bold,
            fontSize = 52.sp,
            lineHeight = 56.sp,
            letterSpacing = (-1.5).sp
        ),
        displayMedium = TextStyle(
            fontFamily = accent,
            fontWeight = FontWeight.Normal,
            fontSize = 36.sp,
            lineHeight = 42.sp,
            letterSpacing = (-0.5).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = accent,
            fontWeight = FontWeight.Medium,
            fontSize = 28.sp,
            lineHeight = 34.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 28.sp
        ),
        titleLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp
        ),
        titleMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 20.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = accent,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 17.sp
        ),
        labelLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 18.sp
        ),
        labelSmall = TextStyle(
            fontFamily = accent,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp
        )
    )
}

val Typography = buildTypographyFor(LauncherFontStyle.LAUNCHER_MONO)
