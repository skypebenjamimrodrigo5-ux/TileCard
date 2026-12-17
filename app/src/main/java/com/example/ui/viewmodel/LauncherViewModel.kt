package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Geocoder
import android.location.LocationManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MusicPlayerEngine
import com.example.audio.MusicPlayerState
import com.example.data.CallLogItem
import com.example.data.CallLogRepository
import com.example.data.GalleryPhoto
import com.example.data.GalleryRepository
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.WeatherRepository
import com.example.model.AppEntry
import com.example.model.AppEntryAnimStyle
import com.example.model.BuiltInAppId
import com.example.model.CitySearchResult
import com.example.model.GamePlayStat
import com.example.model.LauncherSettings
import com.example.model.LiveNotification
import com.example.model.PinnedTileConfig
import com.example.model.TileFolder
import com.example.model.WeatherUiState
import com.example.model.folderPackageId
import com.example.service.NotificationStore
import com.example.service.TestReplyReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BatteryStatus(
    val percent: Int = 100,
    val isCharging: Boolean = false,
    val temperatureCelsius: Float = 28f,
    val healthLabel: String = "Boa"
)

data class SystemMetrics(
    val ramUsedGb: Float = 0f,
    val ramTotalGb: Float = 0f,
    val ramPercent: Int = 0,
    val storageFreeGb: Int = 0,
    val storageTotalGb: Int = 0,
    val storagePercent: Int = 0,
    val isAvailable: Boolean = false
)

enum class LaunchAnimPhase {
    IDLE,
    HIDING_OTHERS,
    HIDING_SELECTED
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appsRepo = InstalledAppsRepository(application)
    private val prefsRepo = LauncherPreferencesRepository(application)
    private val weatherRepo = WeatherRepository()
    private val galleryRepo = GalleryRepository(application)
    private val callLogRepo = CallLogRepository(application)
    private val musicEngine = MusicPlayerEngine(application, viewModelScope)

    val musicState: StateFlow<MusicPlayerState> = musicEngine.state

    val galleryPhotos: StateFlow<List<GalleryPhoto>> = galleryRepo.photosFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val linkedGalleryFolders: StateFlow<List<String>> = galleryRepo.linkedFoldersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _allApps = MutableStateFlow<List<AppEntry>>(emptyList())
    val allApps: StateFlow<List<AppEntry>> = _allApps.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(true)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    val settings: StateFlow<LauncherSettings> = prefsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = prefsRepo.getCachedInitialSettings()
    )

    val pinnedTiles: StateFlow<List<PinnedTileConfig>> = prefsRepo.pinnedTilesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    val folders: StateFlow<List<TileFolder>> = prefsRepo.foldersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    val recentPackages: StateFlow<List<String>> = prefsRepo.recentAppsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val appLaunchStats: StateFlow<Map<String, GamePlayStat>> = prefsRepo.appLaunchStatsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    val manualGamePackages: StateFlow<Set<String>> = prefsRepo.manualGamePackagesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val gameApps: StateFlow<List<AppEntry>> = combine(
        _allApps,
        prefsRepo.manualGamePackagesFlow,
        prefsRepo.excludedGamePackagesFlow
    ) { apps, manual, excluded ->
        apps.filter { app ->
            !app.isBuiltIn && ((app.isGame && !excluded.contains(app.packageName)) || manual.contains(app.packageName))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val notifications: StateFlow<List<LiveNotification>> = NotificationStore.notifications

    private val _hasNotificationAccess = MutableStateFlow(
        NotificationStore.isNotificationAccessEnabled(application)
    )
    val hasNotificationAccess: StateFlow<Boolean> = _hasNotificationAccess.asStateFlow()

    private val _batteryStatus = MutableStateFlow(BatteryStatus())
    val batteryStatus: StateFlow<BatteryStatus> = _batteryStatus.asStateFlow()

    private val _clockText = MutableStateFlow("16:45")
    val clockText: StateFlow<String> = _clockText.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _citySearchResults = MutableStateFlow<List<CitySearchResult>>(emptyList())
    val citySearchResults: StateFlow<List<CitySearchResult>> = _citySearchResults.asStateFlow()

    private val _isSearchingCity = MutableStateFlow(false)
    val isSearchingCity: StateFlow<Boolean> = _isSearchingCity.asStateFlow()

    private val _activeBuiltInApp = MutableStateFlow<BuiltInAppId?>(null)
    val activeBuiltInApp: StateFlow<BuiltInAppId?> = _activeBuiltInApp.asStateFlow()

    private val _launchingPackage = MutableStateFlow<String?>(null)
    val launchingPackage: StateFlow<String?> = _launchingPackage.asStateFlow()

    private val _launchPhase = MutableStateFlow(LaunchAnimPhase.IDLE)
    val launchPhase: StateFlow<LaunchAnimPhase> = _launchPhase.asStateFlow()

    private val _returnTransitionPulse = MutableStateFlow(0)
    val returnTransitionPulse: StateFlow<Int> = _returnTransitionPulse.asStateFlow()

    private var awaitingExternalReturn = false
    private var isHostResumed = true
    private var pendingLaunchResetJob: Job? = null

    private val _expandedTilePackage = MutableStateFlow<String?>(null)
    val expandedTilePackage: StateFlow<String?> = _expandedTilePackage.asStateFlow()

    private val _openFolderId = MutableStateFlow<String?>(null)
    val openFolderId: StateFlow<String?> = _openFolderId.asStateFlow()

    private val _isAppDrawerOpen = MutableStateFlow(false)
    val isAppDrawerOpen: StateFlow<Boolean> = _isAppDrawerOpen.asStateFlow()

    private val _isTopShadeOpen = MutableStateFlow(false)
    val isTopShadeOpen: StateFlow<Boolean> = _isTopShadeOpen.asStateFlow()

    private val _recentCalls = MutableStateFlow<List<CallLogItem>>(emptyList())
    val recentCalls: StateFlow<List<CallLogItem>> = _recentCalls.asStateFlow()

    private val _hasCallLogPermission = MutableStateFlow(callLogRepo.hasCallLogPermission())
    val hasCallLogPermission: StateFlow<Boolean> = _hasCallLogPermission.asStateFlow()

    private val _systemMetrics = MutableStateFlow(SystemMetrics())
    val systemMetrics: StateFlow<SystemMetrics> = _systemMetrics.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val notificationsByPackage: StateFlow<Map<String, List<LiveNotification>>> =
        notifications.combine(_allApps) { list, _ ->
            val selfPkg = getApplication<Application>().packageName
            val grouped = list.groupBy { it.packageName }.toMutableMap()
            val selfNotifs = grouped[selfPkg]
            if (!selfNotifs.isNullOrEmpty()) {
                val settingsId = BuiltInAppId.SETTINGS.packageId
                grouped[settingsId] = (grouped[settingsId].orEmpty() + selfNotifs)
                    .distinctBy { it.key }
            }
            grouped
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.let { updateBatteryFromIntent(it) }
        }
    }

    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshInstalledApps()
        }
    }

    init {
        loadAppsAndDefaults()
        registerBatteryMonitor()
        registerPackageMonitor()
        startClockTicker()
        observeWeatherLocation()
        refreshCallLogs()
        refreshSystemMetrics()
        refreshGalleryFolders()
    }

    private fun loadAppsAndDefaults() {
        viewModelScope.launch {
            _isLoadingApps.value = true
            val apps = appsRepo.loadAllApps()
            _allApps.value = apps
            prefsRepo.ensureDefaultPinnedTilesIfEmpty(apps)
            _isLoadingApps.value = false
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _allApps.value = appsRepo.loadAllApps()
            _isLoadingApps.value = false
            _hasNotificationAccess.value =
                NotificationStore.isNotificationAccessEnabled(getApplication())
        }
    }

    fun refreshNotificationPermissionState() {
        _hasNotificationAccess.value =
            NotificationStore.isNotificationAccessEnabled(getApplication())
    }

    fun refreshCallLogs() {
        val granted = callLogRepo.hasCallLogPermission()
        _hasCallLogPermission.value = granted
        if (!granted) {
            _recentCalls.value = emptyList()
            return
        }
        viewModelScope.launch {
            _recentCalls.value = callLogRepo.loadRecentCalls(limit = 10)
        }
    }

    fun refreshSystemMetrics() {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val metrics = runCatching {
                val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                val memInfo = ActivityManager.MemoryInfo()
                am?.getMemoryInfo(memInfo)
                val totalMem = memInfo.totalMem.coerceAtLeast(1L)
                val availMem = memInfo.availMem.coerceIn(0L, totalMem)
                val usedMem = (totalMem - availMem).coerceAtLeast(0L)
                val ramTotalGb = totalMem / (1024f * 1024f * 1024f)
                val ramUsedGb = usedMem / (1024f * 1024f * 1024f)
                val ramPct = ((usedMem * 100L) / totalMem).toInt().coerceIn(0, 100)

                val stat = StatFs(Environment.getDataDirectory().path)
                val totalStorage = (stat.blockCountLong * stat.blockSizeLong).coerceAtLeast(1L)
                val freeStorage = (stat.availableBlocksLong * stat.blockSizeLong).coerceIn(0L, totalStorage)
                val storageTotalGb = (totalStorage / (1024f * 1024f * 1024f)).toInt()
                val storageFreeGb = (freeStorage / (1024f * 1024f * 1024f)).toInt()
                val storagePct = (((totalStorage - freeStorage) * 100L) / totalStorage).toInt().coerceIn(0, 100)

                SystemMetrics(
                    ramUsedGb = ramUsedGb,
                    ramTotalGb = ramTotalGb,
                    ramPercent = ramPct,
                    storageFreeGb = storageFreeGb,
                    storageTotalGb = storageTotalGb,
                    storagePercent = storagePct,
                    isAvailable = am != null
                )
            }.getOrDefault(SystemMetrics())
            _systemMetrics.value = metrics
        }
    }

    fun onHostPaused() {
        isHostResumed = false
    }

    fun onHostResumed() {
        isHostResumed = true
        refreshInstalledApps()
        refreshNotificationPermissionState()
        refreshCallLogs()
        refreshSystemMetrics()
        refreshGalleryFolders()
        musicEngine.loadSavedMusicLibrary()
        if (awaitingExternalReturn) {
            pendingLaunchResetJob?.cancel()
            pendingLaunchResetJob = null
            awaitingExternalReturn = false
            _launchingPackage.value = null
            _launchPhase.value = LaunchAnimPhase.IDLE
            _returnTransitionPulse.value += 1
        }
    }

    private fun scheduleExternalLaunchTimeout() {
        pendingLaunchResetJob?.cancel()
        pendingLaunchResetJob = viewModelScope.launch {
            delay(3000L)
            if (isHostResumed && awaitingExternalReturn) {
                awaitingExternalReturn = false
                _launchingPackage.value = null
                _launchPhase.value = LaunchAnimPhase.IDLE
                _returnTransitionPulse.value += 1
            }
        }
    }

    private fun registerBatteryMonitor() {
        val ctx = getApplication<Application>()
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val initial = ctx.registerReceiver(batteryReceiver, filter)
        if (initial != null) updateBatteryFromIntent(initial)
    }

    private fun registerPackageMonitor() {
        val ctx = getApplication<Application>()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        runCatching { ctx.registerReceiver(packageChangeReceiver, filter) }
    }

    private fun updateBatteryFromIntent(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 280)
        val healthCode = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
        val healthLabel = when (healthCode) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Boa"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Aquecida"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Crítica"
            else -> "Normal"
        }
        _batteryStatus.value = BatteryStatus(
            percent = pct.coerceIn(0, 100),
            isCharging = charging,
            temperatureCelsius = tempTenths / 10f,
            healthLabel = healthLabel
        )
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                val use24 = settings.value.use24HourClock
                val pattern = if (use24) "HH:mm" else "hh:mma"
                val formatted = SimpleDateFormat(pattern, Locale.US)
                    .format(Date())
                    .uppercase(Locale.US)
                _clockText.value = formatted
                delay(15_000L)
            }
        }
    }

    private fun observeWeatherLocation() {
        viewModelScope.launch {
            var lastCity = ""
            var lastLat = 0.0
            var lastLon = 0.0
            prefsRepo.settingsFlow.collect { s ->
                if (s.weatherCityName != lastCity || s.weatherLat != lastLat || s.weatherLon != lastLon) {
                    lastCity = s.weatherCityName
                    lastLat = s.weatherLat
                    lastLon = s.weatherLon
                    refreshWeather(s.weatherCityName, s.weatherLat, s.weatherLon)
                }
            }
        }
    }

    fun refreshWeather(
        city: String = settings.value.weatherCityName,
        lat: Double = settings.value.weatherLat,
        lon: Double = settings.value.weatherLon
    ) {
        viewModelScope.launch {
            if (_weatherState.value !is WeatherUiState.Success) {
                _weatherState.value = WeatherUiState.Loading
            }
            val result = weatherRepo.fetchWeather(city, lat, lon)
            _weatherState.value = result.fold(
                onSuccess = { WeatherUiState.Success(it) },
                onFailure = { WeatherUiState.Error(it.localizedMessage ?: "Sem conexão para atualizar o clima") }
            )
        }
    }

    fun searchCities(query: String) {
        viewModelScope.launch {
            _isSearchingCity.value = true
            val res = weatherRepo.searchCities(query)
            _citySearchResults.value = res.getOrDefault(emptyList())
            _isSearchingCity.value = false
        }
    }

    fun selectWeatherCity(city: CitySearchResult) {
        viewModelScope.launch {
            prefsRepo.updateSettings {
                it.copy(
                    weatherCityName = city.name,
                    weatherLat = city.latitude,
                    weatherLon = city.longitude
                )
            }
            _citySearchResults.value = emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    fun detectWeatherByLocation() {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val loc = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
                .firstNotNullOfOrNull { provider ->
                    runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
                }
            if (loc == null) {
                showToast("Não foi possível obter sua localização agora. Busque sua cidade pelo nome.")
                return@launch
            }
            val resolvedName = withContext(Dispatchers.IO) {
                runCatching {
                    @Suppress("DEPRECATION")
                    val list = Geocoder(ctx, Locale("pt", "BR"))
                        .getFromLocation(loc.latitude, loc.longitude, 1)
                    list?.firstOrNull()?.locality
                        ?: list?.firstOrNull()?.subAdminArea
                        ?: "Minha Região"
                }.getOrDefault("Minha Região")
            }
            prefsRepo.updateSettings {
                it.copy(
                    weatherCityName = resolvedName,
                    weatherLat = loc.latitude,
                    weatherLon = loc.longitude
                )
            }
            showToast("Clima atualizado para $resolvedName")
        }
    }

    fun openApp(app: AppEntry, fromHomeTile: Boolean = false) {
        if (_launchingPackage.value != null) return
        _expandedTilePackage.value = null
        _openFolderId.value = null
        _isAppDrawerOpen.value = false
        viewModelScope.launch {
            prefsRepo.recordRecentApp(app.packageName)
        }
        val animStyle = settings.value.appEntryAnimStyle
        if (fromHomeTile && animStyle == AppEntryAnimStyle.TILE_SPOTLIGHT) {
            viewModelScope.launch {
                _launchingPackage.value = app.packageName
                _launchPhase.value = LaunchAnimPhase.HIDING_OTHERS
                delay(240L)
                _launchPhase.value = LaunchAnimPhase.HIDING_SELECTED
                delay(225L)
                if (app.isBuiltIn && app.builtInId != null) {
                    _activeBuiltInApp.value = app.builtInId
                    _launchingPackage.value = null
                    _launchPhase.value = LaunchAnimPhase.IDLE
                } else {
                    val launched = appsRepo.launchInstalledApp(app.packageName, animStyle)
                    if (launched) {
                        awaitingExternalReturn = true
                        scheduleExternalLaunchTimeout()
                    } else {
                        _launchingPackage.value = null
                        _launchPhase.value = LaunchAnimPhase.IDLE
                        _returnTransitionPulse.value += 1
                        showToast("Não foi possível abrir ${app.label}")
                    }
                }
            }
        } else if (fromHomeTile && animStyle == AppEntryAnimStyle.DOMINO_CASCADE) {
            viewModelScope.launch {
                _launchingPackage.value = app.packageName
                _launchPhase.value = LaunchAnimPhase.HIDING_SELECTED
                delay(240L)
                if (app.isBuiltIn && app.builtInId != null) {
                    _activeBuiltInApp.value = app.builtInId
                    _launchingPackage.value = null
                    _launchPhase.value = LaunchAnimPhase.IDLE
                } else {
                    val launched = appsRepo.launchInstalledApp(app.packageName, animStyle)
                    if (launched) {
                        awaitingExternalReturn = true
                        scheduleExternalLaunchTimeout()
                    } else {
                        _launchingPackage.value = null
                        _launchPhase.value = LaunchAnimPhase.IDLE
                        _returnTransitionPulse.value += 1
                        showToast("Não foi possível abrir ${app.label}")
                    }
                }
            }
        } else if (app.isBuiltIn && app.builtInId != null) {
            _activeBuiltInApp.value = app.builtInId
        } else {
            viewModelScope.launch {
                _launchingPackage.value = app.packageName
                if (animStyle != AppEntryAnimStyle.NORMAL) {
                    delay(185L)
                }
                val launched = appsRepo.launchInstalledApp(app.packageName, animStyle)
                if (launched) {
                    awaitingExternalReturn = true
                    scheduleExternalLaunchTimeout()
                } else {
                    _launchingPackage.value = null
                    showToast("Não foi possível abrir ${app.label}")
                }
            }
        }
    }

    fun openBuiltInApp(id: BuiltInAppId) {
        _expandedTilePackage.value = null
        _openFolderId.value = null
        _isAppDrawerOpen.value = false
        _activeBuiltInApp.value = id
        viewModelScope.launch { prefsRepo.recordRecentApp(id.packageId) }
    }

    fun closeBuiltInApp() {
        _activeBuiltInApp.value = null
        _returnTransitionPulse.value += 1
    }

    fun openFolder(folderId: String?) {
        _openFolderId.value = folderId
        if (folderId != null) {
            _expandedTilePackage.value = null
            _isAppDrawerOpen.value = false
            _isTopShadeOpen.value = false
        }
    }

    fun createFolder(name: String, paletteId: String, appPackages: List<String>) {
        if (appPackages.size < 3) {
            showToast("Escolha pelo menos 3 apps para criar uma pasta")
            return
        }
        viewModelScope.launch {
            val id = "f_${System.currentTimeMillis()}"
            val cleanName = name.trim().ifBlank { "Pasta" }
            val folder = TileFolder(
                id = id,
                name = cleanName,
                paletteId = paletteId.ifBlank { "orange" },
                appPackages = appPackages.distinct()
            )
            val currentFolders = prefsRepo.foldersFlow.first()
            prefsRepo.saveFolders(currentFolders + folder)

            val currentTiles = prefsRepo.pinnedTilesFlow.first()
            val pkgId = folderPackageId(id)
            prefsRepo.savePinnedTiles(currentTiles + PinnedTileConfig(pkgId, folder.paletteId, false))
            showToast("Pasta \"$cleanName\" criada!")
        }
    }

    fun updateFolder(folderId: String, name: String, paletteId: String, appPackages: List<String>) {
        if (appPackages.size < 3) {
            showToast("A pasta precisa ter pelo menos 3 apps")
            return
        }
        viewModelScope.launch {
            val cleanName = name.trim().ifBlank { "Pasta" }
            val currentFolders = prefsRepo.foldersFlow.first()
            val updatedFolders = currentFolders.map { f ->
                if (f.id == folderId) f.copy(name = cleanName, paletteId = paletteId, appPackages = appPackages.distinct()) else f
            }
            prefsRepo.saveFolders(updatedFolders)

            val pkgId = folderPackageId(folderId)
            val updatedTiles = prefsRepo.pinnedTilesFlow.first().map { tile ->
                if (tile.packageName == pkgId) tile.copy(paletteId = paletteId) else tile
            }
            prefsRepo.savePinnedTiles(updatedTiles)
            showToast("Pasta atualizada")
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            val pkgId = folderPackageId(folderId)
            val currentFolders = prefsRepo.foldersFlow.first().filterNot { it.id == folderId }
            prefsRepo.saveFolders(currentFolders)
            val currentTiles = prefsRepo.pinnedTilesFlow.first().filterNot { it.packageName == pkgId }
            prefsRepo.savePinnedTiles(currentTiles)
            if (_openFolderId.value == folderId) _openFolderId.value = null
            showToast("Pasta removida")
        }
    }

    fun setAppDrawerOpen(open: Boolean) {
        _isAppDrawerOpen.value = open
        if (open) {
            _expandedTilePackage.value = null
            _openFolderId.value = null
            _isTopShadeOpen.value = false
        }
    }

    fun setTopShadeOpen(open: Boolean) {
        _isTopShadeOpen.value = open
        if (open) {
            _isAppDrawerOpen.value = false
            _expandedTilePackage.value = null
            _openFolderId.value = null
        }
    }

    fun clearAllNotifications() {
        val count = NotificationStore.clearAllNotifications()
        if (count > 0) {
            showToast("Notificações limpas")
        } else {
            showToast("Notificações removíveis limpas")
        }
    }

    fun expandTileCard(packageName: String?) {
        _expandedTilePackage.value = packageName
        if (packageName == BuiltInAppId.SYSTEM.packageId) {
            refreshSystemMetrics()
        } else if (packageName == BuiltInAppId.CALL_LOG.packageId) {
            refreshCallLogs()
        }
    }

    fun sendQuickReply(notificationKey: String, replyText: String) {
        val ok = NotificationStore.sendQuickReply(getApplication(), notificationKey, replyText)
        if (ok) {
            showToast("Resposta enviada!")
        } else {
            showToast("Esse app não aceitou resposta direta.")
        }
    }

    fun openNotification(notification: LiveNotification) {
        val ok = NotificationStore.openNotification(notification.key)
        if (!ok) {
            val app = _allApps.value.firstOrNull { it.packageName == notification.packageName }
            if (app != null) openApp(app) else showToast("Notificação sem atalho direto.")
        }
    }

    fun triggerTestNotification() {
        TestReplyReceiver.postTestNotification(getApplication())
        if (_hasNotificationAccess.value) {
            showToast("Notificação enviada! Veja o tile Ajustes alternando a cada 4,5s.")
        } else {
            showToast("Notificação enviada! Ative o acesso às notificações acima para vê-la nos tiles.")
        }
    }

    fun togglePinApp(app: AppEntry) {
        viewModelScope.launch {
            val current = pinnedTiles.first().toMutableList()
            val idx = current.indexOfFirst { it.packageName == app.packageName }
            if (idx >= 0) {
                current.removeAt(idx)
                showToast("${app.label} desafixado da tela inicial")
            } else {
                current.add(PinnedTileConfig(app.packageName, app.defaultPaletteId, false))
                showToast("${app.label} fixado na tela inicial!")
            }
            prefsRepo.savePinnedTiles(current)
        }
    }

    fun updateTilePalette(packageName: String, paletteId: String) {
        viewModelScope.launch {
            val updated = pinnedTiles.first().map {
                if (it.packageName == packageName) it.copy(paletteId = paletteId) else it
            }
            prefsRepo.savePinnedTiles(updated)
            if (com.example.model.isFolderPackage(packageName)) {
                val fid = com.example.model.folderIdFromPackage(packageName)
                val updatedFolders = folders.first().map {
                    if (it.id == fid) it.copy(paletteId = paletteId) else it
                }
                prefsRepo.saveFolders(updatedFolders)
            }
        }
    }

    fun toggleTileWide(packageName: String) {
        viewModelScope.launch {
            val updated = pinnedTiles.first().map {
                if (it.packageName == packageName) it.copy(isWide = !it.isWide) else it
            }
            prefsRepo.savePinnedTiles(updated)
        }
    }

    fun moveTile(packageName: String, delta: Int) {
        viewModelScope.launch {
            val list = pinnedTiles.first().toMutableList()
            val idx = list.indexOfFirst { it.packageName == packageName }
            if (idx < 0) return@launch
            val target = (idx + delta).coerceIn(0, list.lastIndex)
            if (target != idx) {
                val item = list.removeAt(idx)
                list.add(target, item)
                prefsRepo.savePinnedTiles(list)
            }
        }
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            prefsRepo.updateSettings(transform)
            val use24 = settings.value.use24HourClock
            val pattern = if (use24) "HH:mm" else "hh:mma"
            _clockText.value = SimpleDateFormat(pattern, Locale.US).format(Date()).uppercase(Locale.US)
        }
    }

    fun completeOnboarding() {
        updateSettings { it.copy(hasCompletedOnboarding = true) }
    }

    fun reopenOnboarding() {
        _activeBuiltInApp.value = null
        updateSettings { it.copy(hasCompletedOnboarding = false) }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun toggleMusicPlayPause() = musicEngine.togglePlayPause()
    fun nextMusicTrack() = musicEngine.next()
    fun prevMusicTrack() = musicEngine.previous()
    fun selectMusicTrack(index: Int) = musicEngine.playTrackAt(index)
    fun seekMusic(ms: Long) = musicEngine.seekTo(ms)
    fun addLocalMusicUris(uris: List<Uri>) = musicEngine.addLocalUris(uris)
    fun connectMusicFolder(treeUri: Uri) {
        musicEngine.connectMusicFolder(treeUri)
        showToast("Pasta de músicas conectada!")
    }
    fun disconnectMusicFolder(treeUriStr: String) = musicEngine.disconnectMusicFolder(treeUriStr)
    fun refreshMusicLibrary() = musicEngine.loadSavedMusicLibrary()
    fun toggleExternalMediaPlayPause() = musicEngine.toggleExternalPlayPause()
    fun externalMediaNext() = musicEngine.externalNext()
    fun externalMediaPrevious() = musicEngine.externalPrevious()

    fun connectGalleryFolder(treeUri: Uri) {
        viewModelScope.launch {
            val count = galleryRepo.connectPhotoFolder(treeUri)
            showToast("Pasta conectada ($count fotos encontradas)")
        }
    }

    fun disconnectGalleryFolder(treeUriStr: String) {
        viewModelScope.launch {
            galleryRepo.disconnectPhotoFolder(treeUriStr)
        }
    }

    fun refreshGalleryFolders() {
        viewModelScope.launch {
            galleryRepo.refreshLinkedFolders()
        }
    }

    fun importGalleryUris(uris: List<Uri>) {
        viewModelScope.launch {
            val count = galleryRepo.importPhotos(uris)
            if (count > 0) {
                showToast("$count ${if (count == 1) "foto adicionada" else "fotos adicionadas"} à Galeria")
            }
        }
    }

    fun toggleGalleryFavorite(photoId: String) {
        viewModelScope.launch {
            galleryRepo.toggleFavorite(photoId)
        }
    }

    fun deleteGalleryPhoto(photoId: String) {
        viewModelScope.launch {
            galleryRepo.deletePhoto(photoId)
        }
    }

    fun addManualGame(packageName: String) {
        viewModelScope.launch {
            prefsRepo.addManualGame(packageName)
            showToast("Adicionado à biblioteca de Jogos!")
        }
    }

    fun removeGame(app: AppEntry) {
        viewModelScope.launch {
            prefsRepo.removeGamePackage(app.packageName, isSystemDetectedGame = app.isGame)
            showToast("${app.label} removido de Jogos")
        }
    }

    fun openAppInfo(packageName: String) {
        if (!appsRepo.openAppInfo(packageName)) {
            showToast("Não foi possível abrir informações do app")
        }
    }

    fun uninstallApp(packageName: String) {
        if (!appsRepo.uninstallApp(packageName)) {
            showToast("Não foi possível iniciar a desinstalação")
        }
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        musicEngine.release()
        runCatching { getApplication<Application>().unregisterReceiver(batteryReceiver) }
        runCatching { getApplication<Application>().unregisterReceiver(packageChangeReceiver) }
    }
}
