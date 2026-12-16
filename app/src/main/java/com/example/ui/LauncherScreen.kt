package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppEntry
import com.example.model.BuiltInAppId
import com.example.model.LauncherIconTheme
import com.example.model.PinnedTileConfig
import com.example.ui.apps.CalculatorCardApp
import com.example.ui.apps.CallLogCardApp
import com.example.ui.apps.ClockCardApp
import com.example.ui.apps.GalleryCardApp
import com.example.ui.apps.MusicCardApp
import com.example.ui.apps.NotesCardApp
import com.example.ui.apps.SettingsCardApp
import com.example.ui.apps.SystemPulseCardApp
import com.example.ui.apps.WeatherCardApp
import com.example.ui.components.AppDrawerOverlay
import com.example.ui.components.CenteredExpandedLiveCardOverlay
import com.example.ui.components.LiveTileCard
import com.example.ui.components.MetroStatusBar
import com.example.ui.components.TileCustomizationDialog
import com.example.ui.components.TopNotificationShadeOverlay
import com.example.ui.components.WelcomeCardFlow
import com.example.ui.theme.FrostedGrayBar
import com.example.ui.theme.LocalLauncherAccentFont
import com.example.ui.theme.TileCardTheme
import com.example.ui.viewmodel.LauncherViewModel

@Composable
fun TileCardLauncherRoot(
    viewModel: LauncherViewModel,
    onOpenNotificationSettings: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allApps by viewModel.allApps.collectAsStateWithLifecycle()
    val pinnedTiles by viewModel.pinnedTiles.collectAsStateWithLifecycle()
    val recentPackages by viewModel.recentPackages.collectAsStateWithLifecycle()
    val notificationsByPkg by viewModel.notificationsByPackage.collectAsStateWithLifecycle()
    val allNotifications by viewModel.notifications.collectAsStateWithLifecycle()
    val hasNotifAccess by viewModel.hasNotificationAccess.collectAsStateWithLifecycle()
    val battery by viewModel.batteryStatus.collectAsStateWithLifecycle()
    val systemMetrics by viewModel.systemMetrics.collectAsStateWithLifecycle()
    val recentCalls by viewModel.recentCalls.collectAsStateWithLifecycle()
    val hasCallLogPermission by viewModel.hasCallLogPermission.collectAsStateWithLifecycle()
    val galleryPhotos by viewModel.galleryPhotos.collectAsStateWithLifecycle()
    val clockText by viewModel.clockText.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val musicState by viewModel.musicState.collectAsStateWithLifecycle()
    val cityResults by viewModel.citySearchResults.collectAsStateWithLifecycle()
    val isSearchingCity by viewModel.isSearchingCity.collectAsStateWithLifecycle()
    val activeBuiltIn by viewModel.activeBuiltInApp.collectAsStateWithLifecycle()
    val launchingPackage by viewModel.launchingPackage.collectAsStateWithLifecycle()
    val returnTransitionPulse by viewModel.returnTransitionPulse.collectAsStateWithLifecycle()
    val expandedPackage by viewModel.expandedTilePackage.collectAsStateWithLifecycle()
    val isDrawerOpen by viewModel.isAppDrawerOpen.collectAsStateWithLifecycle()
    val isTopShadeOpen by viewModel.isTopShadeOpen.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeToast()
        }
    }

    TileCardTheme(
        themeMode = settings.themeMode,
        fontStyle = settings.fontStyle
    ) {
        if (!settings.hasCompletedOnboarding) {
            WelcomeCardFlow(
                hasNotificationAccess = hasNotifAccess,
                onOpenNotificationSettings = onOpenNotificationSettings,
                onOpenDefaultHomeSettings = onOpenDefaultHomeSettings,
                onFinish = { viewModel.completeOnboarding() }
            )
            return@TileCardTheme
        }

        val appsByPkg = remember(allApps) { allApps.associateBy { it.packageName } }
        val pinnedSet = remember(pinnedTiles) { pinnedTiles.map { it.packageName }.toSet() }
        val useWhiteIcons = settings.iconTheme == LauncherIconTheme.WHITE_METRO
        val isMusicActive = musicState.isPlaying || (musicState.externalMedia?.isPlaying == true)
        var lastSwipeDir by remember { mutableFloatStateOf(1f) }
        var customizingTile by remember { mutableStateOf<Pair<AppEntry, PinnedTileConfig>?>(null) }

        val density = LocalDensity.current
        val isHomeTurnstileAway = activeBuiltIn != null || launchingPackage != null
        val homeTurnstileProgress = remember { Animatable(0f) }

        LaunchedEffect(isHomeTurnstileAway) {
            if (isHomeTurnstileAway) {
                homeTurnstileProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(220, easing = FastOutSlowInEasing)
                )
            } else {
                homeTurnstileProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                )
            }
        }

        LaunchedEffect(returnTransitionPulse) {
            if (returnTransitionPulse > 0) {
                homeTurnstileProgress.snapTo(0.88f)
                homeTurnstileProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(320, easing = FastOutSlowInEasing)
                )
            }
        }

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                // Main Live Tiles Home Surface with Windows Phone 3D Turnstile Enter/Return
                val turnstileVal = homeTurnstileProgress.value
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .graphicsLayer {
                            if (turnstileVal > 0.001f) {
                                transformOrigin = TransformOrigin(0f, 0.5f)
                                rotationY = -62f * turnstileVal
                                translationX = -44f * turnstileVal * density.density
                                scaleX = 1f - 0.06f * turnstileVal
                                scaleY = 1f - 0.06f * turnstileVal
                                alpha = (1f - turnstileVal * 0.92f).coerceIn(0f, 1f)
                                cameraDistance = 16f * density.density
                            }
                        }
                        .then(if (isDrawerOpen) Modifier.blur(10.dp) else Modifier)
                ) {
                    val effectiveColumns = if (maxWidth >= 700.dp) {
                        maxOf(settings.gridColumns, 3)
                    } else {
                        settings.gridColumns
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (settings.showLauncherStatusBar) {
                            MetroStatusBar(
                                battery = battery,
                                clockText = clockText,
                                notifications = allNotifications,
                                appsByPackage = appsByPkg,
                                useWhiteIcons = useWhiteIcons,
                                isMusicActive = isMusicActive,
                                onOpenShade = { viewModel.setTopShadeOpen(true) },
                                onOpenSettings = { viewModel.openBuiltInApp(BuiltInAppId.SETTINGS) },
                                modifier = Modifier.widthIn(max = 680.dp)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        val resolvedTiles = remember(pinnedTiles, appsByPkg) {
                            pinnedTiles.mapNotNull { cfg ->
                                appsByPkg[cfg.packageName]?.let { app -> app to cfg }
                            }
                        }

                        val tileColumnMap = remember(resolvedTiles, effectiveColumns) {
                            var col = 0
                            resolvedTiles.associate { (app, cfg) ->
                                val assigned = if (cfg.isWide) {
                                    col = 0
                                    0
                                } else {
                                    val c = col
                                    col = (col + 1) % effectiveColumns
                                    c
                                }
                                app.packageName to assigned
                            }
                        }

                        val sidePadding = if (settings.edgeDockedTiles) 0.dp else 18.dp

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(effectiveColumns),
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 680.dp)
                                .testTag("live_tiles_grid"),
                            contentPadding = PaddingValues(
                                start = sidePadding,
                                end = sidePadding,
                                top = 8.dp,
                                bottom = 20.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(settings.tileSpacingDp.dp),
                            verticalArrangement = Arrangement.spacedBy(settings.tileSpacingDp.dp)
                        ) {
                            itemsIndexed(
                                items = resolvedTiles,
                                key = { _, pair -> pair.first.packageName },
                                span = { _, pair ->
                                    if (pair.second.isWide) GridItemSpan(maxLineSpan) else GridItemSpan(1)
                                }
                            ) { _, (app, cfg) ->
                                val appNotifs = notificationsByPkg[app.packageName].orEmpty()
                                val visualCol = tileColumnMap[app.packageName] ?: 0

                                LiveTileCard(
                                    app = app,
                                    config = cfg,
                                    notifications = appNotifs,
                                    weatherState = weatherState,
                                    musicState = musicState,
                                    settings = settings,
                                    clockText = clockText,
                                    batteryPercent = battery.percent,
                                    recentCalls = recentCalls,
                                    galleryPhotos = galleryPhotos,
                                    columnIndex = visualCol,
                                    totalColumns = effectiveColumns,
                                    onTapOpenApp = { viewModel.openApp(app) },
                                    onSwipeExpandCard = { dir ->
                                        lastSwipeDir = dir
                                        viewModel.expandTileCard(app.packageName)
                                    },
                                    onLongPressCustomize = { customizingTile = app to cfg },
                                    isLaunching = launchingPackage == app.packageName,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        placementSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                )
                            }
                        }

                        BottomAppsHandleBar(
                            onOpenDrawer = { viewModel.setAppDrawerOpen(true) }
                        )
                    }
                }

                // Centered Floating Expanded Live Card with Dimmed Backdrop & Smooth Return Animation
                val expandedAppAndCfg = remember(expandedPackage, pinnedTiles, appsByPkg) {
                    expandedPackage?.let { pkg ->
                        val app = appsByPkg[pkg]
                        val cfg = pinnedTiles.firstOrNull { it.packageName == pkg }
                        if (app != null && cfg != null) app to cfg else null
                    }
                }
                if (expandedAppAndCfg != null) {
                    val (app, cfg) = expandedAppAndCfg
                    val appNotifs = notificationsByPkg[app.packageName].orEmpty()
                    CenteredExpandedLiveCardOverlay(
                        app = app,
                        config = cfg,
                        notifications = appNotifs,
                        weatherState = weatherState,
                        musicState = musicState,
                        settings = settings,
                        clockText = clockText,
                        battery = battery,
                        systemMetrics = systemMetrics,
                        recentCalls = recentCalls,
                        hasCallLogPermission = hasCallLogPermission,
                        galleryPhotos = galleryPhotos,
                        hasNotificationAccess = hasNotifAccess,
                        initialDirection = lastSwipeDir,
                        flipIntensity = settings.flipIntensity,
                        edgeDocked = settings.edgeDockedTiles,
                        onDismissFinished = { viewModel.expandTileCard(null) },
                        onDoubleTapOpenApp = { viewModel.openApp(app) },
                        onOpenNotificationSettings = onOpenNotificationSettings,
                        onSendReply = { key, txt -> viewModel.sendQuickReply(key, txt) },
                        onOpenNotification = { notif -> viewModel.openNotification(notif) },
                        onMusicPlayPause = { viewModel.toggleMusicPlayPause() },
                        onMusicNext = { viewModel.nextMusicTrack() },
                        onMusicPrevious = { viewModel.prevMusicTrack() },
                        onSelectMusicTrack = { viewModel.selectMusicTrack(it) },
                        onToggleExternalMediaPlayPause = { viewModel.toggleExternalMediaPlayPause() },
                        onExternalMediaNext = { viewModel.externalMediaNext() },
                        onExternalMediaPrevious = { viewModel.externalMediaPrevious() }
                    )
                }

                // Frosted Glass App Drawer Overlay
                AppDrawerOverlay(
                    visible = isDrawerOpen,
                    allApps = allApps,
                    recentPackages = recentPackages,
                    pinnedPackages = pinnedSet,
                    useWhiteIcons = useWhiteIcons,
                    onClose = { viewModel.setAppDrawerOpen(false) },
                    onOpenApp = { viewModel.openApp(it) },
                    onTogglePin = { viewModel.togglePinApp(it) }
                )

                // Pull-down Top Notification & Music Shade Overlay
                if (isTopShadeOpen) {
                    TopNotificationShadeOverlay(
                        battery = battery,
                        clockText = clockText,
                        notifications = allNotifications,
                        appsByPackage = appsByPkg,
                        musicState = musicState,
                        hasNotificationAccess = hasNotifAccess,
                        useWhiteIcons = useWhiteIcons,
                        flipIntensity = settings.flipIntensity,
                        onDismissFinished = { viewModel.setTopShadeOpen(false) },
                        onOpenSettings = { viewModel.openBuiltInApp(BuiltInAppId.SETTINGS) },
                        onOpenNotificationSettings = onOpenNotificationSettings,
                        onOpenMusicApp = { viewModel.openBuiltInApp(BuiltInAppId.MUSIC) },
                        onSelectMusicTrack = { viewModel.selectMusicTrack(it) },
                        onToggleMusicPlayPause = { viewModel.toggleMusicPlayPause() },
                        onNextMusicTrack = { viewModel.nextMusicTrack() },
                        onPrevMusicTrack = { viewModel.prevMusicTrack() },
                        onToggleExternalPlayPause = { viewModel.toggleExternalMediaPlayPause() },
                        onExternalNext = { viewModel.externalMediaNext() },
                        onExternalPrev = { viewModel.externalMediaPrevious() },
                        onSendReply = { key, txt -> viewModel.sendQuickReply(key, txt) },
                        onOpenNotification = { notif -> viewModel.openNotification(notif) }
                    )
                }

                // Built-in Native Gradient Card Mini-Apps with Windows Phone 3D Turnstile Enter/Return
                AnimatedContent(
                    targetState = activeBuiltIn,
                    transitionSpec = {
                        fadeIn(tween(280, delayMillis = 40, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(240, easing = FastOutSlowInEasing))
                    },
                    label = "builtin_mini_app"
                ) { currentApp ->
                    if (currentApp != null) {
                        val turnstileRotation by transition.animateFloat(
                            transitionSpec = { tween(280, easing = FastOutSlowInEasing) },
                            label = "app_turnstile_rot"
                        ) { state ->
                            when (state) {
                                EnterExitState.PreEnter -> 54f
                                EnterExitState.Visible -> 0f
                                EnterExitState.PostExit -> 54f
                            }
                        }
                        val turnstileSlideX by transition.animateFloat(
                            transitionSpec = { tween(280, easing = FastOutSlowInEasing) },
                            label = "app_turnstile_slide"
                        ) { state ->
                            when (state) {
                                EnterExitState.PreEnter -> 110f * density.density
                                EnterExitState.Visible -> 0f
                                EnterExitState.PostExit -> 110f * density.density
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                    rotationY = turnstileRotation
                                    translationX = turnstileSlideX
                                    cameraDistance = 16f * density.density
                                }
                        ) {
                            when (currentApp) {
                                BuiltInAppId.WEATHER -> WeatherCardApp(
                                    weatherState = weatherState,
                                    citySearchResults = cityResults,
                                    isSearchingCity = isSearchingCity,
                                    onRefresh = { viewModel.refreshWeather() },
                                    onSearchCity = { viewModel.searchCities(it) },
                                    onSelectCity = { viewModel.selectWeatherCity(it) },
                                    onDetectLocation = { viewModel.detectWeatherByLocation() },
                                    onBack = { viewModel.closeBuiltInApp() }
                                )
                                BuiltInAppId.MUSIC -> MusicCardApp(
                                    musicState = musicState,
                                    hasNotificationAccess = hasNotifAccess,
                                    onTogglePlayPause = { viewModel.toggleMusicPlayPause() },
                                    onNext = { viewModel.nextMusicTrack() },
                                    onPrevious = { viewModel.prevMusicTrack() },
                                    onSelectTrack = { viewModel.selectMusicTrack(it) },
                                    onSeek = { viewModel.seekMusic(it) },
                                    onAddLocalAudio = { viewModel.addLocalMusicUris(it) },
                                    onExternalPlayPause = { viewModel.toggleExternalMediaPlayPause() },
                                    onExternalNext = { viewModel.externalMediaNext() },
                                    onExternalPrevious = { viewModel.externalMediaPrevious() },
                                    onOpenNotificationSettings = onOpenNotificationSettings,
                                    onBack = { viewModel.closeBuiltInApp() }
                                )
                                BuiltInAppId.CALL_LOG -> CallLogCardApp(
                                    onBack = { viewModel.closeBuiltInApp() }
                                )
                                BuiltInAppId.NOTES -> NotesCardApp(
                                    onBack = { viewModel.closeBuiltInApp() }
                                )
                                BuiltInAppId.GALLERY -> GalleryCardApp(
                                    photos = galleryPhotos,
                                    onImportUris = { viewModel.importGalleryUris(it) },
                                    onToggleFavorite = { viewModel.toggleGalleryFavorite(it) },
                                    onDeletePhoto = { viewModel.deleteGalleryPhoto(it) },
                                    onBack = { viewModel.closeBuiltInApp() }
                                )
                                BuiltInAppId.SETTINGS -> SettingsCardApp(
                                    settings = settings,
                                    hasNotificationAccess = hasNotifAccess,
                                    onUpdateSettings = { viewModel.updateSettings(it) },
                                    onOpenNotificationSettings = onOpenNotificationSettings,
                                    onOpenDefaultHomeSettings = onOpenDefaultHomeSettings,
                                    onTriggerTestNotification = { viewModel.triggerTestNotification() },
                                    onReopenWelcome = { viewModel.reopenOnboarding() },
                                    onBack = { viewModel.closeBuiltInApp() }
                                )
                                BuiltInAppId.CLOCK -> ClockCardApp(
                                    onBack = { viewModel.closeBuiltInApp() }
                                )
                                BuiltInAppId.CALCULATOR -> CalculatorCardApp(
                                    onBack = { viewModel.closeBuiltInApp() }
                                )
                                BuiltInAppId.SYSTEM -> SystemPulseCardApp(
                                    battery = battery,
                                    onBack = { viewModel.closeBuiltInApp() }
                                )
                            }
                        }
                    }
                }

                // Long-press Tile Customization Dialog
                customizingTile?.let { (app, _) ->
                    val latestCfg = pinnedTiles.firstOrNull { it.packageName == app.packageName }
                    if (latestCfg != null) {
                        TileCustomizationDialog(
                            app = app,
                            config = latestCfg,
                            onDismiss = { customizingTile = null },
                            onSelectPalette = { paletteId -> viewModel.updateTilePalette(app.packageName, paletteId) },
                            onToggleWide = { viewModel.toggleTileWide(app.packageName) },
                            onMoveEarlier = { viewModel.moveTile(app.packageName, -1) },
                            onMoveLater = { viewModel.moveTile(app.packageName, 1) },
                            onUnpin = { viewModel.togglePinApp(app) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomAppsHandleBar(onOpenDrawer: () -> Unit) {
    var dragDy by remember { mutableFloatStateOf(0f) }
    val accentFont = LocalLauncherAccentFont.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        FrostedGrayBar.copy(alpha = 0.88f),
                        FrostedGrayBar.copy(alpha = 0.72f)
                    )
                )
            )
            .navigationBarsPadding()
            .clickable(onClick = onOpenDrawer)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragDy < -30f) onOpenDrawer()
                        dragDy = 0f
                    },
                    onDragCancel = { dragDy = 0f },
                    onVerticalDrag = { _, dragAmount -> dragDy += dragAmount }
                )
            }
            .padding(top = 10.dp, bottom = 12.dp)
            .testTag("bottom_apps_drawer_bar"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.55f))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "apps",
                    fontFamily = accentFont,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.82f)
                )
            }
        }
    }
}
