package com.example.model

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import com.example.ui.theme.LauncherThemeMode
import com.example.ui.theme.TilePalettes

const val FOLDER_TILE_PREFIX = "folder:"

fun isFolderPackage(packageName: String): Boolean = packageName.startsWith(FOLDER_TILE_PREFIX)

fun folderPackageId(folderId: String): String = "$FOLDER_TILE_PREFIX$folderId"

fun folderIdFromPackage(packageName: String): String = packageName.removePrefix(FOLDER_TILE_PREFIX)

enum class BuiltInAppId(
    val packageId: String,
    val title: String,
    val defaultPaletteId: String,
    val subtitle: String
) {
    WEATHER("builtin:weather", "Clima", "sky", "Previsão em tempo real"),
    MUSIC("builtin:music", "Música", "music", "Músicas do aparelho e player"),
    CALL_LOG("builtin:call_log", "Registros de telefone", "calllog", "Histórico de ligações"),
    NOTES("builtin:notes", "Notas", "notes", "Anotações offline instantâneas"),
    GALLERY("builtin:gallery", "Galeria", "gallery", "Suas fotos e pastas"),
    GAMES("builtin:games", "Jogos", "games", "Seus jogos e mais jogados"),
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

enum class LauncherBackgroundMode(
    val id: String,
    val label: String,
    val subtitle: String
) {
    THEME_DEFAULT("theme_default", "Padrão do tema", "Preto OLED / Grafite / Azul Noite / Claro"),
    DEVICE_WALLPAPER("device_wallpaper", "Papel de parede do aparelho", "Mostra seu papel de parede atual atrás dos cartões"),
    CUSTOM_COLOR("custom_color", "Cor personalizada", "Escolha qualquer cor sólida para a tela inicial")
}

enum class TileNotificationAnimStyle(
    val id: String,
    val label: String,
    val subtitle: String
) {
    HIDE_AND_REVEAL("hide_and_reveal", "Esconder e Voltar", "A ficha se esconde e volta virando com a notificação"),
    NORMAL("normal", "Normal", "Deslize vertical suave clássico"),
    CARD_DROP("card_drop", "Cartão Suspenso", "Cai suavemente do topo com efeito elástico"),
    ZOOM_PULSE("zoom_pulse", "Zoom Suave", "Recolhe no centro e reaparece com o alerta")
}

enum class AppEntryAnimStyle(
    val id: String,
    val label: String,
    val subtitle: String
) {
    TILE_SPOTLIGHT("tile_spotlight", "Destaque em Cascata", "Os outros cartões se escondem, o app fica e depois abre"),
    DOMINO_CASCADE("domino_cascade", "Cascata Dominó", "Todos os cartões viram em sequência ao abrir e voltar"),
    TURNSTILE("turnstile", "Windows Phone 3D", "Giro lateral em 3D ao entrar e voltar"),
    CARD_ZOOM("card_zoom", "Zoom do Cartão", "O app cresce suavemente a partir do centro"),
    SLIDE_HORIZONTAL("slide_horiz", "Deslize Lateral", "Entra deslizando horizontalmente da direita"),
    NORMAL("normal", "Normal", "Transição limpa e direta estilo Android")
}

enum class TileGridLoadAnimStyle(
    val id: String,
    val label: String,
    val subtitle: String
) {
    CASCADE_3D("cascade_3d", "Cascata 3D", "Os cartões aparecem girando um após o outro"),
    WAVE_SLIDE("wave_slide", "Onda Lateral", "Entram deslizando das bordas em sequência"),
    POP_SPRING("pop_spring", "Pipoca Elástica", "Surgem saltando do centro com efeito elástico"),
    CURTAIN_DROP("curtain_drop", "Cortina Suave", "Descem suavemente linha por linha ao carregar"),
    NORMAL("normal", "Normal", "Aparecem todos juntos de forma simples")
}

data class AppEntry(
    val packageName: String,
    val label: String,
    val isBuiltIn: Boolean = false,
    val builtInId: BuiltInAppId? = null,
    val iconBitmap: ImageBitmap? = null,
    val whiteIconBitmap: ImageBitmap? = null,
    val defaultPaletteId: String = "blue",
    val subtitle: String = "",
    val isGame: Boolean = false
)

data class GamePlayStat(
    val packageName: String,
    val playCount: Int = 0,
    val lastPlayedMillis: Long = 0L
)

data class TileFolder(
    val id: String,
    val name: String,
    val paletteId: String = "orange",
    val appPackages: List<String> = emptyList()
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
    val backgroundMode: LauncherBackgroundMode = LauncherBackgroundMode.THEME_DEFAULT,
    val customBackgroundColorArgb: Long = 0xFF0E0F13L,
    val wallpaperDimAlpha: Float = 0.42f,
    val fontStyle: com.example.ui.theme.LauncherFontStyle = com.example.ui.theme.LauncherFontStyle.LAUNCHER_MONO,
    val iconTheme: LauncherIconTheme = LauncherIconTheme.WHITE_METRO,
    val showTileLabels: Boolean = true,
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
    val tileNotifAnimStyle: TileNotificationAnimStyle = TileNotificationAnimStyle.HIDE_AND_REVEAL,
    val appEntryAnimStyle: AppEntryAnimStyle = AppEntryAnimStyle.TILE_SPOTLIGHT,
    val tileLoadAnimStyle: TileGridLoadAnimStyle = TileGridLoadAnimStyle.CASCADE_3D,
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
