package com.example.data

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppEntry
import com.example.model.AppEntryAnimStyle
import com.example.model.BuiltInAppId
import com.example.model.GamePlayStat
import com.example.model.LauncherBackgroundMode
import com.example.model.LauncherIconTheme
import com.example.model.LauncherSettings
import com.example.model.PinnedTileConfig
import com.example.model.TileFolder
import com.example.model.TileGridLoadAnimStyle
import com.example.model.TileNotificationAnimStyle
import com.example.ui.theme.LauncherThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tilecard_launcher_prefs"
)

class LauncherPreferencesRepository(private val context: Context) {

    private val syncPrefs = context.getSharedPreferences("tilecard_sync_cache", Context.MODE_PRIVATE)

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BACKGROUND_MODE = stringPreferencesKey("background_mode")
        val CUSTOM_BG_COLOR = longPreferencesKey("custom_bg_color")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val ICON_THEME = stringPreferencesKey("icon_theme")
        val SHOW_TILE_LABELS = booleanPreferencesKey("show_tile_labels")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius")
        val TILE_SPACING = floatPreferencesKey("tile_spacing")
        val EDGE_DOCKED_TILES = booleanPreferencesKey("edge_docked_tiles")
        val SHOW_ANDROID_STATUS_BAR = booleanPreferencesKey("show_android_status_bar")
        val SHOW_LAUNCHER_STATUS_BAR = booleanPreferencesKey("show_launcher_status_bar")
        val SHOW_WATERMARK = booleanPreferencesKey("show_watermark")
        val SHOW_NOTIF_PREVIEW = booleanPreferencesKey("show_notif_preview")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val FLIP_INTENSITY = floatPreferencesKey("flip_intensity")
        val TILE_NOTIF_ANIM_STYLE = stringPreferencesKey("tile_notif_anim_style")
        val APP_ENTRY_ANIM_STYLE = stringPreferencesKey("app_entry_anim_style")
        val TILE_LOAD_ANIM_STYLE = stringPreferencesKey("tile_load_anim_style")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val WEATHER_LAT = doublePreferencesKey("weather_lat")
        val WEATHER_LON = doublePreferencesKey("weather_lon")
        val PINNED_TILES_RAW = stringPreferencesKey("pinned_tiles_raw")
        val FOLDERS_RAW = stringPreferencesKey("folders_raw")
        val RECENT_APPS_RAW = stringPreferencesKey("recent_apps_raw")
        val MUSIC_PIN_MIGRATED = booleanPreferencesKey("music_pin_migrated")
        val CALL_LOG_PIN_MIGRATED = booleanPreferencesKey("call_log_pin_migrated")
        val NOTES_GALLERY_PIN_MIGRATED = booleanPreferencesKey("notes_gallery_pin_migrated")
        val GAMES_PIN_MIGRATED = booleanPreferencesKey("games_pin_migrated")
        val SPOTLIGHT_ANIM_MIGRATED = booleanPreferencesKey("spotlight_anim_migrated")
        val MANUAL_GAMES_RAW = stringPreferencesKey("manual_games_raw")
        val EXCLUDED_GAMES_RAW = stringPreferencesKey("excluded_games_raw")
        val GAME_STATS_RAW = stringPreferencesKey("game_stats_raw")
    }

    /**
     * Synchronous snapshot used for StateFlow initialValue so WelcomeCardFlow
     * never flashes for 1-2s when returning to the launcher.
     */
    fun getCachedInitialSettings(): LauncherSettings {
        val onboardingDone = syncPrefs.getBoolean("onboarding_done", false)
        val themeId = syncPrefs.getString("theme_mode", LauncherThemeMode.CHARCOAL.id)
        val bgModeId = syncPrefs.getString("background_mode", LauncherBackgroundMode.THEME_DEFAULT.id)
        val customBg = syncPrefs.getLong("custom_bg_color", 0xFF0E0F13L)
        val wallpaperDim = syncPrefs.getFloat("wallpaper_dim", 0.42f)
        val showLabels = syncPrefs.getBoolean("show_tile_labels", true)
        val notifAnimId = syncPrefs.getString("tile_notif_anim_style", TileNotificationAnimStyle.HIDE_AND_REVEAL.id)
        val entryAnimId = syncPrefs.getString("app_entry_anim_style", AppEntryAnimStyle.TILE_SPOTLIGHT.id)
        val loadAnimId = syncPrefs.getString("tile_load_anim_style", TileGridLoadAnimStyle.CASCADE_3D.id)
        return LauncherSettings(
            hasCompletedOnboarding = onboardingDone,
            themeMode = LauncherThemeMode.entries.firstOrNull { it.id == themeId } ?: LauncherThemeMode.CHARCOAL,
            backgroundMode = LauncherBackgroundMode.entries.firstOrNull { it.id == bgModeId } ?: LauncherBackgroundMode.THEME_DEFAULT,
            customBackgroundColorArgb = customBg,
            wallpaperDimAlpha = wallpaperDim,
            showTileLabels = showLabels,
            tileNotifAnimStyle = TileNotificationAnimStyle.entries.firstOrNull { it.id == notifAnimId }
                ?: TileNotificationAnimStyle.HIDE_AND_REVEAL,
            appEntryAnimStyle = AppEntryAnimStyle.entries.firstOrNull { it.id == entryAnimId }
                ?: AppEntryAnimStyle.TILE_SPOTLIGHT,
            tileLoadAnimStyle = TileGridLoadAnimStyle.entries.firstOrNull { it.id == loadAnimId }
                ?: TileGridLoadAnimStyle.CASCADE_3D
        )
    }

    val settingsFlow: Flow<LauncherSettings> = context.launcherDataStore.data.map { prefs ->
        val mapped = mapPrefsToSettings(prefs)
        // Keep sync cache updated in case onboarding was stored before this cache existed
        if (mapped.hasCompletedOnboarding != syncPrefs.getBoolean("onboarding_done", false)) {
            syncPrefs.edit().putBoolean("onboarding_done", mapped.hasCompletedOnboarding).apply()
        }
        mapped
    }

    val pinnedTilesFlow: Flow<List<PinnedTileConfig>> = context.launcherDataStore.data.map { prefs ->
        parsePinnedTiles(prefs[Keys.PINNED_TILES_RAW].orEmpty())
    }

    val foldersFlow: Flow<List<TileFolder>> = context.launcherDataStore.data.map { prefs ->
        parseFolders(prefs[Keys.FOLDERS_RAW].orEmpty())
    }

    val recentAppsFlow: Flow<List<String>> = context.launcherDataStore.data.map { prefs ->
        prefs[Keys.RECENT_APPS_RAW]
            ?.split("|")
            ?.filter { it.isNotBlank() }
            ?: emptyList()
    }

    val manualGamePackagesFlow: Flow<Set<String>> = context.launcherDataStore.data.map { prefs ->
        prefs[Keys.MANUAL_GAMES_RAW]
            ?.split("|")
            ?.filter { it.isNotBlank() }
            ?.toSet()
            ?: emptySet()
    }

    val excludedGamePackagesFlow: Flow<Set<String>> = context.launcherDataStore.data.map { prefs ->
        prefs[Keys.EXCLUDED_GAMES_RAW]
            ?.split("|")
            ?.filter { it.isNotBlank() }
            ?.toSet()
            ?: emptySet()
    }

    val appLaunchStatsFlow: Flow<Map<String, GamePlayStat>> = context.launcherDataStore.data.map { prefs ->
        parseLaunchStats(prefs[Keys.GAME_STATS_RAW].orEmpty())
    }

    suspend fun ensureDefaultPinnedTilesIfEmpty(availableApps: List<AppEntry>) {
        val prefs = context.launcherDataStore.data.first()
        val current = prefs[Keys.PINNED_TILES_RAW]
        if (!current.isNullOrBlank()) {
            val musicMigrated = prefs[Keys.MUSIC_PIN_MIGRATED] ?: false
            val callLogMigrated = prefs[Keys.CALL_LOG_PIN_MIGRATED] ?: false
            val notesGalleryMigrated = prefs[Keys.NOTES_GALLERY_PIN_MIGRATED] ?: false
            val gamesMigrated = prefs[Keys.GAMES_PIN_MIGRATED] ?: false
            val spotlightMigrated = prefs[Keys.SPOTLIGHT_ANIM_MIGRATED] ?: false
            if (!musicMigrated || !callLogMigrated || !notesGalleryMigrated || !gamesMigrated || !spotlightMigrated) {
                val parsed = parsePinnedTiles(current).toMutableList()
                if (!musicMigrated && parsed.none { it.packageName == BuiltInAppId.MUSIC.packageId }) {
                    parsed.add(
                        (parsed.size - 1).coerceAtLeast(0),
                        PinnedTileConfig(BuiltInAppId.MUSIC.packageId, BuiltInAppId.MUSIC.defaultPaletteId, false)
                    )
                }
                if (!callLogMigrated && parsed.none { it.packageName == BuiltInAppId.CALL_LOG.packageId }) {
                    parsed.add(
                        (parsed.size - 1).coerceAtLeast(0),
                        PinnedTileConfig(BuiltInAppId.CALL_LOG.packageId, BuiltInAppId.CALL_LOG.defaultPaletteId, false)
                    )
                }
                if (!notesGalleryMigrated) {
                    if (parsed.none { it.packageName == BuiltInAppId.NOTES.packageId }) {
                        parsed.add(
                            (parsed.size - 1).coerceAtLeast(0),
                            PinnedTileConfig(BuiltInAppId.NOTES.packageId, BuiltInAppId.NOTES.defaultPaletteId, false)
                        )
                    }
                    if (parsed.none { it.packageName == BuiltInAppId.GALLERY.packageId }) {
                        parsed.add(
                            (parsed.size - 1).coerceAtLeast(0),
                            PinnedTileConfig(BuiltInAppId.GALLERY.packageId, BuiltInAppId.GALLERY.defaultPaletteId, false)
                        )
                    }
                }
                if (!gamesMigrated && parsed.none { it.packageName == BuiltInAppId.GAMES.packageId }) {
                    parsed.add(
                        (parsed.size - 1).coerceAtLeast(0),
                        PinnedTileConfig(BuiltInAppId.GAMES.packageId, BuiltInAppId.GAMES.defaultPaletteId, false)
                    )
                }
                savePinnedTiles(parsed)
                context.launcherDataStore.edit {
                    it[Keys.MUSIC_PIN_MIGRATED] = true
                    it[Keys.CALL_LOG_PIN_MIGRATED] = true
                    it[Keys.NOTES_GALLERY_PIN_MIGRATED] = true
                    it[Keys.GAMES_PIN_MIGRATED] = true
                    if (!spotlightMigrated) {
                        val existingEntry = it[Keys.APP_ENTRY_ANIM_STYLE]
                        if (existingEntry == null || existingEntry == AppEntryAnimStyle.TURNSTILE.id) {
                            it[Keys.APP_ENTRY_ANIM_STYLE] = AppEntryAnimStyle.TILE_SPOTLIGHT.id
                            syncPrefs.edit().putString("app_entry_anim_style", AppEntryAnimStyle.TILE_SPOTLIGHT.id).apply()
                        }
                        it[Keys.SPOTLIGHT_ANIM_MIGRATED] = true
                    }
                }
            }
            return
        }

        val defaults = mutableListOf<PinnedTileConfig>()
        val installedPriorityKeywords = listOf(
            "instagram", "whatsapp", "messaging", "dialer", "chrome", "youtube", "camera", "contacts", "maps", "settings"
        )
        val pickedPackages = HashSet<String>()

        installedPriorityKeywords.forEach { keyword ->
            if (defaults.size < 4) {
                val match = availableApps.firstOrNull {
                    !it.isBuiltIn &&
                        it.packageName.lowercase().contains(keyword) &&
                        !pickedPackages.contains(it.packageName)
                }
                if (match != null) {
                    pickedPackages.add(match.packageName)
                    defaults.add(PinnedTileConfig(match.packageName, match.defaultPaletteId, false))
                }
            }
        }

        availableApps.filter { !it.isBuiltIn && !pickedPackages.contains(it.packageName) }
            .take((3 - defaults.size).coerceAtLeast(0))
            .forEach { app ->
                pickedPackages.add(app.packageName)
                defaults.add(PinnedTileConfig(app.packageName, app.defaultPaletteId, false))
            }

        listOf(
            BuiltInAppId.WEATHER,
            BuiltInAppId.MUSIC,
            BuiltInAppId.CALL_LOG,
            BuiltInAppId.NOTES,
            BuiltInAppId.GALLERY,
            BuiltInAppId.GAMES,
            BuiltInAppId.CLOCK,
            BuiltInAppId.CALCULATOR,
            BuiltInAppId.SYSTEM,
            BuiltInAppId.SETTINGS
        ).forEach { builtIn ->
            defaults.add(PinnedTileConfig(builtIn.packageId, builtIn.defaultPaletteId, false))
        }

        savePinnedTiles(defaults)
        context.launcherDataStore.edit {
            it[Keys.MUSIC_PIN_MIGRATED] = true
            it[Keys.CALL_LOG_PIN_MIGRATED] = true
            it[Keys.NOTES_GALLERY_PIN_MIGRATED] = true
            it[Keys.GAMES_PIN_MIGRATED] = true
            it[Keys.SPOTLIGHT_ANIM_MIGRATED] = true
        }
    }

    suspend fun savePinnedTiles(tiles: List<PinnedTileConfig>) {
        val encoded = tiles.joinToString(";") { tile ->
            "${tile.packageName},${tile.paletteId.orEmpty()},${tile.isWide}"
        }
        context.launcherDataStore.edit { it[Keys.PINNED_TILES_RAW] = encoded }
    }

    suspend fun saveFolders(folders: List<TileFolder>) {
        val encoded = folders.joinToString("\n") { folder ->
            val nameB64 = Base64.encodeToString(folder.name.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            val pkgs = folder.appPackages.joinToString(",")
            "${folder.id}|$nameB64|${folder.paletteId}|$pkgs"
        }
        context.launcherDataStore.edit { it[Keys.FOLDERS_RAW] = encoded }
    }

    suspend fun recordRecentApp(packageName: String) {
        val now = System.currentTimeMillis()
        context.launcherDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_APPS_RAW]
                ?.split("|")
                ?.filter { it.isNotBlank() && it != packageName }
                ?: emptyList()
            val updated = (listOf(packageName) + current).take(6)
            prefs[Keys.RECENT_APPS_RAW] = updated.joinToString("|")

            val statsMap = parseLaunchStats(prefs[Keys.GAME_STATS_RAW].orEmpty()).toMutableMap()
            val existing = statsMap[packageName]
            statsMap[packageName] = GamePlayStat(
                packageName = packageName,
                playCount = (existing?.playCount ?: 0) + 1,
                lastPlayedMillis = now
            )
            prefs[Keys.GAME_STATS_RAW] = encodeLaunchStats(statsMap)
        }
    }

    suspend fun addManualGame(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val manual = prefs[Keys.MANUAL_GAMES_RAW]?.split("|")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
            manual.add(packageName)
            prefs[Keys.MANUAL_GAMES_RAW] = manual.joinToString("|")

            val excluded = prefs[Keys.EXCLUDED_GAMES_RAW]?.split("|")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
            excluded.remove(packageName)
            prefs[Keys.EXCLUDED_GAMES_RAW] = excluded.joinToString("|")
        }
    }

    suspend fun removeGamePackage(packageName: String, isSystemDetectedGame: Boolean) {
        context.launcherDataStore.edit { prefs ->
            val manual = prefs[Keys.MANUAL_GAMES_RAW]?.split("|")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
            manual.remove(packageName)
            prefs[Keys.MANUAL_GAMES_RAW] = manual.joinToString("|")

            if (isSystemDetectedGame) {
                val excluded = prefs[Keys.EXCLUDED_GAMES_RAW]?.split("|")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
                excluded.add(packageName)
                prefs[Keys.EXCLUDED_GAMES_RAW] = excluded.joinToString("|")
            }
        }
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.launcherDataStore.edit { prefs ->
            val next = transform(mapPrefsToSettings(prefs))
            prefs[Keys.ONBOARDING_DONE] = next.hasCompletedOnboarding
            prefs[Keys.THEME_MODE] = next.themeMode.id
            prefs[Keys.BACKGROUND_MODE] = next.backgroundMode.id
            prefs[Keys.CUSTOM_BG_COLOR] = next.customBackgroundColorArgb
            prefs[Keys.WALLPAPER_DIM] = next.wallpaperDimAlpha
            prefs[Keys.FONT_STYLE] = next.fontStyle.id
            prefs[Keys.ICON_THEME] = next.iconTheme.id
            prefs[Keys.SHOW_TILE_LABELS] = next.showTileLabels
            prefs[Keys.GRID_COLUMNS] = next.gridColumns
            prefs[Keys.CORNER_RADIUS] = next.tileCornerRadiusDp
            prefs[Keys.TILE_SPACING] = next.tileSpacingDp
            prefs[Keys.EDGE_DOCKED_TILES] = next.edgeDockedTiles
            prefs[Keys.SHOW_ANDROID_STATUS_BAR] = next.showAndroidStatusBar
            prefs[Keys.SHOW_LAUNCHER_STATUS_BAR] = next.showLauncherStatusBar
            prefs[Keys.SHOW_WATERMARK] = next.showWatermarkCount
            prefs[Keys.SHOW_NOTIF_PREVIEW] = next.showNotificationPreview
            prefs[Keys.USE_24H_CLOCK] = next.use24HourClock
            prefs[Keys.FLIP_INTENSITY] = next.flipIntensity
            prefs[Keys.TILE_NOTIF_ANIM_STYLE] = next.tileNotifAnimStyle.id
            prefs[Keys.APP_ENTRY_ANIM_STYLE] = next.appEntryAnimStyle.id
            prefs[Keys.TILE_LOAD_ANIM_STYLE] = next.tileLoadAnimStyle.id
            prefs[Keys.WEATHER_CITY] = next.weatherCityName
            prefs[Keys.WEATHER_LAT] = next.weatherLat
            prefs[Keys.WEATHER_LON] = next.weatherLon

            syncPrefs.edit()
                .putBoolean("onboarding_done", next.hasCompletedOnboarding)
                .putString("theme_mode", next.themeMode.id)
                .putString("background_mode", next.backgroundMode.id)
                .putLong("custom_bg_color", next.customBackgroundColorArgb)
                .putFloat("wallpaper_dim", next.wallpaperDimAlpha)
                .putBoolean("show_tile_labels", next.showTileLabels)
                .putString("tile_notif_anim_style", next.tileNotifAnimStyle.id)
                .putString("app_entry_anim_style", next.appEntryAnimStyle.id)
                .putString("tile_load_anim_style", next.tileLoadAnimStyle.id)
                .apply()
        }
    }

    private fun mapPrefsToSettings(prefs: Preferences): LauncherSettings = LauncherSettings(
        hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
        themeMode = LauncherThemeMode.entries.firstOrNull { it.id == prefs[Keys.THEME_MODE] }
            ?: LauncherThemeMode.CHARCOAL,
        backgroundMode = LauncherBackgroundMode.entries.firstOrNull { it.id == prefs[Keys.BACKGROUND_MODE] }
            ?: LauncherBackgroundMode.THEME_DEFAULT,
        customBackgroundColorArgb = prefs[Keys.CUSTOM_BG_COLOR] ?: 0xFF0E0F13L,
        wallpaperDimAlpha = prefs[Keys.WALLPAPER_DIM] ?: 0.42f,
        fontStyle = com.example.ui.theme.LauncherFontStyle.entries.firstOrNull { it.id == prefs[Keys.FONT_STYLE] }
            ?: com.example.ui.theme.LauncherFontStyle.LAUNCHER_MONO,
        iconTheme = LauncherIconTheme.entries.firstOrNull { it.id == prefs[Keys.ICON_THEME] }
            ?: LauncherIconTheme.WHITE_METRO,
        showTileLabels = prefs[Keys.SHOW_TILE_LABELS] ?: true,
        gridColumns = prefs[Keys.GRID_COLUMNS] ?: 2,
        tileCornerRadiusDp = prefs[Keys.CORNER_RADIUS] ?: 24f,
        tileSpacingDp = prefs[Keys.TILE_SPACING] ?: 26f,
        edgeDockedTiles = prefs[Keys.EDGE_DOCKED_TILES] ?: true,
        showAndroidStatusBar = prefs[Keys.SHOW_ANDROID_STATUS_BAR] ?: true,
        showLauncherStatusBar = prefs[Keys.SHOW_LAUNCHER_STATUS_BAR] ?: true,
        showWatermarkCount = prefs[Keys.SHOW_WATERMARK] ?: true,
        showNotificationPreview = prefs[Keys.SHOW_NOTIF_PREVIEW] ?: true,
        use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: true,
        flipIntensity = prefs[Keys.FLIP_INTENSITY] ?: 1f,
        tileNotifAnimStyle = TileNotificationAnimStyle.entries.firstOrNull { it.id == prefs[Keys.TILE_NOTIF_ANIM_STYLE] }
            ?: TileNotificationAnimStyle.HIDE_AND_REVEAL,
        appEntryAnimStyle = AppEntryAnimStyle.entries.firstOrNull { it.id == prefs[Keys.APP_ENTRY_ANIM_STYLE] }
            ?: AppEntryAnimStyle.TILE_SPOTLIGHT,
        tileLoadAnimStyle = TileGridLoadAnimStyle.entries.firstOrNull { it.id == prefs[Keys.TILE_LOAD_ANIM_STYLE] }
            ?: TileGridLoadAnimStyle.CASCADE_3D,
        weatherCityName = prefs[Keys.WEATHER_CITY] ?: "Igarassu",
        weatherLat = prefs[Keys.WEATHER_LAT] ?: -7.8342,
        weatherLon = prefs[Keys.WEATHER_LON] ?: -34.9061
    )

    private fun parsePinnedTiles(raw: String): List<PinnedTileConfig> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(",")
            val pkg = parts.getOrNull(0)?.trim().orEmpty()
            if (pkg.isBlank()) return@mapNotNull null
            val palette = parts.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
            val isWide = parts.getOrNull(2)?.toBooleanStrictOrNull() ?: false
            PinnedTileConfig(pkg, palette, isWide)
        }
    }

    private fun parseFolders(raw: String): List<TileFolder> {
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 4) return@mapNotNull null
            val id = parts[0].trim()
            if (id.isBlank()) return@mapNotNull null
            val name = runCatching {
                String(Base64.decode(parts[1], Base64.NO_WRAP), Charsets.UTF_8)
            }.getOrDefault("Pasta").ifBlank { "Pasta" }
            val paletteId = parts[2].trim().ifBlank { "orange" }
            val apps = parts[3].split(",").map { it.trim() }.filter { it.isNotBlank() }
            TileFolder(id = id, name = name, paletteId = paletteId, appPackages = apps)
        }
    }

    private fun parseLaunchStats(raw: String): Map<String, GamePlayStat> {
        if (raw.isBlank()) return emptyMap()
        val result = mutableMapOf<String, GamePlayStat>()
        raw.lines().forEach { line ->
            val parts = line.split("|")
            val pkg = parts.getOrNull(0)?.trim().orEmpty()
            if (pkg.isNotBlank()) {
                val count = parts.getOrNull(1)?.toIntOrNull() ?: 0
                val lastMs = parts.getOrNull(2)?.toLongOrNull() ?: 0L
                result[pkg] = GamePlayStat(pkg, count, lastMs)
            }
        }
        return result
    }

    private fun encodeLaunchStats(stats: Map<String, GamePlayStat>): String {
        return stats.values.joinToString("\n") { s ->
            "${s.packageName}|${s.playCount}|${s.lastPlayedMillis}"
        }
    }
}
