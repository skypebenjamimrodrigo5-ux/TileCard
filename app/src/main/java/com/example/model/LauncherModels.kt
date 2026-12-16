package com.example.model

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import com.example.ui.theme.LauncherThemeMode
import com.example.ui.theme.TilePalettes

enum class BuiltInAppId(
    val packageId: String,
    val title: String,
    val defaultPaletteId: String,
    val subtitle: String
) {
    WEATHER("builtin:weather", "Clima", "sky", "Previsão em tempo real"),
    MUSIC("builtin:music", "Música", "music", "Player e sons ao vivo"),
    CALL_LOG("builtin:call_log", "Registros de telefone", "calllog", "Histórico de ligações"),
    NOTES("builtin:notes", "Notas", "notes", "Anotações na nuvem"),
    GALLERY("builtin:gallery", "Galeria", "gallery", "Suas fotos e álbuns"),
    SETTINGS("builtin:settings", "Ajustes", "indigo", "Personalizar TileCard"),
    CLOCK("builtin:clock", "Relógio", "cyan", "Hora mundial e foco"),
    CALCULATOR("builtin:calculator", "Calculadora", "amber", "Cálculos rápidos"),
    SYSTEM("builtin:system", "Sistema", "teal", "Bateria e sensores")
}

enum class LauncherIconTheme(
    val id: String,
    val label: String,
    val subtitle: String
) {
    WHITE_METRO("white_metro", "Ícones brancos (TileCard)", "Visual minimalista estilo Windows Phone"),
    ANDROID_ORIGINAL("android_original", "Ícones originais (Android)", "Cores oficiais de cada aplicativo")
}

data class AppEntry(
    val packageName: String,
    val label: String,
    val isBuiltIn: Boolean = false,
    val builtInId: BuiltInAppId? = null,
    val iconBitmap: ImageBitmap? = null,
    val whiteIconBitmap: ImageBitmap? = null,
    val defaultPaletteId: String = "blue",
    val subtitle: String = ""
)

data class PinnedTileConfig(
    val packageName: String,
    val paletteId: String? = null,
    val isWide: Boolean = false
)

data class LiveNotification(
    val key: String,
    val packageName: String,
    val appLabel: String,
    val title: String,
    val message: String,
    val timestampMillis: Long,
    val canReply: Boolean = false,
    val replyLabel: String = "Responder",
    val pictureBitmap: Bitmap? = null,
    val hasPendingIntent: Boolean = false
)

data class LauncherSettings(
    val hasCompletedOnboarding: Boolean = false,
    val themeMode: LauncherThemeMode = LauncherThemeMode.CHARCOAL,
    val fontStyle: com.example.ui.theme.LauncherFontStyle = com.example.ui.theme.LauncherFontStyle.LAUNCHER_MONO,
    val iconTheme: LauncherIconTheme = LauncherIconTheme.WHITE_METRO,
    val gridColumns: Int = 2,
    val tileCornerRadiusDp: Float = 24f,
    val tileSpacingDp: Float = 26f,
    val edgeDockedTiles: Boolean = true,
    val showAndroidStatusBar: Boolean = true,
    val showLauncherStatusBar: Boolean = true,
    val showWatermarkCount: Boolean = true,
    val showNotificationPreview: Boolean = true,
    val use24HourClock: Boolean = true,
    val flipIntensity: Float = 1f,
    val weatherCityName: String = "Igarassu",
    val weatherLat: Double = -7.8342,
    val weatherLon: Double = -34.9061
)

data class HourlyForecast(
    val timeLabel: String,
    val tempCelsius: Int,
    val weatherCode: Int
)

data class DailyForecast(
    val dayLabel: String,
    val minTemp: Int,
    val maxTemp: Int,
    val weatherCode: Int,
    val precipitationProb: Int
)

data class WeatherData(
    val cityName: String,
    val tempCelsius: Int,
    val apparentTemp: Int,
    val conditionText: String,
    val weatherCode: Int,
    val isDay: Boolean,
    val humidityPercent: Int,
    val windSpeedKmh: Int,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val updatedMillis: Long
)

data class CitySearchResult(
    val name: String,
    val admin1: String?,
    val country: String?,
    val latitude: Double,
    val longitude: Double
)

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val data: WeatherData) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

fun resolveTileColors(paletteId: String): Pair<Color, Color> {
    val preset = TilePalettes.firstOrNull { it.id == paletteId } ?: TilePalettes.first()
    return preset.start to preset.end
}
