package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Metro / Card Surface Tokens
val VoidBlack = Color(0xFF0E0F13)
val CharcoalSurface = Color(0xFF1A1B20)
val CharcoalElevated = Color(0xFF262830)
val MidnightNavy = Color(0xFF0E1324)
val MidnightElevated = Color(0xFF1B2340)
val LightMetroBg = Color(0xFFF3F4F8)
val LightMetroSurface = Color(0xFFFFFFFF)

// Signature Vibrant Tile Gradients (inspired directly by user's Metro mockups)
val PinkMagentaStart = Color(0xFFFF2E93)
val PinkMagentaEnd = Color(0xFFFF006E)

val WhatsAppGreenStart = Color(0xFF2BE06E)
val WhatsAppGreenEnd = Color(0xFF14B44F)

val CarbonStart = Color(0xFF2B2D33)
val CarbonEnd = Color(0xFF0E0F12)

val CrimsonStart = Color(0xFFE92820)
val CrimsonEnd = Color(0xFF9F1111)

val RoyalBlueStart = Color(0xFF1C7BFF)
val RoyalBlueEnd = Color(0xFF0C52BA)

val WeatherSkyStart = Color(0xFF477BFF)
val WeatherSkyMid = Color(0xFF938BFF)
val WeatherSkyEnd = Color(0xFFF39AF4)

val WeatherSunLime = Color(0xFFD5E816)

val SettingsIndigoStart = Color(0xFF5D5FEF)
val SettingsIndigoEnd = Color(0xFF3A2DB8)

val ClockCyanStart = Color(0xFF00C2FF)
val ClockCyanEnd = Color(0xFF2855F7)

val CalcAmberStart = Color(0xFFFF8A00)
val CalcAmberEnd = Color(0xFFFF3D54)

val PulseTealStart = Color(0xFF00D2A8)
val PulseTealEnd = Color(0xFF007A78)

val MusicVioletStart = Color(0xFF8E2DE2)
val MusicVioletEnd = Color(0xFFFF416C)

val CallLogStart = Color(0xFF0EA5E9)
val CallLogEnd = Color(0xFF1D4ED8)

val NotesAmberStart = Color(0xFFF59E0B)
val NotesAmberEnd = Color(0xFFD97706)

val GalleryRoseStart = Color(0xFFEC4899)
val GalleryRoseEnd = Color(0xFF8B5CF6)

val FolderOrangeStart = Color(0xFFFF7A00)
val FolderOrangeEnd = Color(0xFFEA580C)

val GamesArcadeStart = Color(0xFF7C3AED)
val GamesArcadeEnd = Color(0xFF06B6D4)

val BatteryGreenPill = Color(0xFF1EA33F)
val FrostedGrayBar = Color(0xFFB5B8BE)

enum class LauncherThemeMode(val id: String, val label: String) {
    OLED("oled", "Preto OLED"),
    CHARCOAL("charcoal", "Grafite Metro"),
    MIDNIGHT("midnight", "Azul Noite"),
    LIGHT("light", "Claro Suave")
}

data class TilePalettePreset(
    val id: String,
    val name: String,
    val start: Color,
    val end: Color
)

val TilePalettes = listOf(
    TilePalettePreset("pink", "Rosa Neon", PinkMagentaStart, PinkMagentaEnd),
    TilePalettePreset("green", "Verde Vivo", WhatsAppGreenStart, WhatsAppGreenEnd),
    TilePalettePreset("blue", "Azul Real", RoyalBlueStart, RoyalBlueEnd),
    TilePalettePreset("orange", "Laranja Pasta", FolderOrangeStart, FolderOrangeEnd),
    TilePalettePreset("crimson", "Vermelho", CrimsonStart, CrimsonEnd),
    TilePalettePreset("carbon", "Carbono", CarbonStart, CarbonEnd),
    TilePalettePreset("indigo", "Índigo", SettingsIndigoStart, SettingsIndigoEnd),
    TilePalettePreset("cyan", "Ciano", ClockCyanStart, ClockCyanEnd),
    TilePalettePreset("amber", "Âmbar", CalcAmberStart, CalcAmberEnd),
    TilePalettePreset("teal", "Esmeralda", PulseTealStart, PulseTealEnd),
    TilePalettePreset("music", "Violeta Som", MusicVioletStart, MusicVioletEnd),
    TilePalettePreset("calllog", "Oceano Chamadas", CallLogStart, CallLogEnd),
    TilePalettePreset("notes", "Notas Douradas", NotesAmberStart, NotesAmberEnd),
    TilePalettePreset("gallery", "Galeria Prisma", GalleryRoseStart, GalleryRoseEnd),
    TilePalettePreset("games", "Arcade Neon", GamesArcadeStart, GamesArcadeEnd),
    TilePalettePreset("sky", "Céu Lavanda", WeatherSkyStart, WeatherSkyEnd)
)
