package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppEntry
import com.example.model.AppEntryAnimStyle
import com.example.model.BuiltInAppId
import com.example.model.LauncherBackgroundMode
import com.example.model.LauncherIconTheme
import com.example.model.PinnedTileConfig
import com.example.model.TileFolder
import com.example.model.TileGridLoadAnimStyle
import com.example.model.folderIdFromPackage
import com.example.model.isFolderPackage
import com.example.ui.apps.CalculatorCardApp
import com.example.ui.apps.CallLogCardApp
import com.example.ui.apps.ClockCardApp
import com.example.ui.apps.GalleryCardApp
import com.example.ui.apps.GamesCardApp
import com.example.ui.apps.MusicCardApp
import com.example.ui.apps.NotesCardApp
import com.example.ui.apps.SettingsCardApp
import com.example.ui.apps.SystemPulseCardApp
import com.example.ui.apps.WeatherCardApp
import com.example.ui.components.AppDrawerOverlay
import com.example.ui.components.CenteredExpandedLiveCardOverlay
import com.example.ui.components.CreateFolderPromptDialog
import com.example.ui.components.ExpandedFolderOverlay
import com.example.ui.components.FolderEditorDialog
import com.example.ui.components.FolderLiveTileCard
import com.example.ui.components.LiveTileCard
import com.example.ui.components.MetroStatusBar
import com.example.ui.components.TileCustomizationDialog
import com.example.ui.components.TopNotificationShadeOverlay
import com.example.ui.components.WelcomeCardFlow
import com.example.ui.theme.LocalLauncherAccentFont
import com.example.ui.theme.RoyalBlueEnd
import com.example.ui.theme.RoyalBlueStart
import com.example.ui.theme.TileCardTheme
import com.example.ui.viewmodel.LaunchAnimPhase
import com.example.ui.viewmodel.LauncherViewModel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private sealed interface HomeGridItem {
    val config: PinnedTileConfig

    data class AppTile(
        val app: AppEntry,
        override val config: PinnedTileConfig
    ) : HomeGridItem

    data class FolderTile(
        val folder: TileFolder,
        val folderApps: List<AppEntry>,
        override val config: PinnedTileConfig
    ) : HomeGridItem
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TileCardLauncherRoot(
    viewModel: LauncherViewModel,
    onOpenNotificationSettings: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allApps by viewModel.allApps.collectAsStateWithLifecycle()
    val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()
    val pinnedTiles by viewModel.pinnedTiles.collectAsStateWithLifecycle()
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val openFolderId by viewModel.openFolderId.collectAsStateWithLifecycle()
    val recentPackages by viewModel.recentPackages.collectAsStateWithLifecycle()
    val gameApps by viewModel.gameApps.collectAsStateWithLifecycle()
    val appLaunchStats by viewModel.appLaunchStats.collectAsStateWithLifecycle()
    val notificationsByPkg by viewModel.notificationsByPackage.collectAsStateWithLifecycle()
    val allNotifications by viewModel.notifications.collectAsStateWithLifecycle()
    val hasNotifAccess by viewModel.hasNotificationAccess.collectAsStateWithLifecycle()
    val battery by viewModel.batteryStatus.collectAsStateWithLifecycle()
    val systemMetrics by viewModel.systemMetrics.collectAsStateWithLifecycle()
    val recentCalls by viewModel.recentCalls.collectAsStateWithLifecycle()
    val hasCallLogPermission by viewModel.hasCallLogPermission.collectAsStateWithLifecycle()
    val galleryPhotos by viewModel.galleryPhotos.collectAsStateWithLifecycle()
    val linkedGalleryFolders by viewModel.linkedGalleryFolders.collectAsStateWithLifecycle()
    val clockText by viewModel.clockText.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val musicState by viewModel.musicState.collectAsStateWithLifecycle()
    val cityResults by viewModel.citySearchResults.collectAsStateWithLifecycle()
    val isSearchingCity by viewModel.isSearchingCity.collectAsStateWithLifecycle()
    val activeBuiltIn by viewModel.activeBuiltInApp.collectAsStateWithLifecycle()
    val launchingPackage by viewModel.launchingPackage.collectAsStateWithLifecycle()
    val launchPhase by viewModel.launchPhase.collectAsStateWithLifecycle()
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
                showTileLabels = settings.showTileLabels,
                onToggleShowTileLabels = { show ->
                    viewModel.updateSettings { it.copy(showTileLabels = show) }
                },
                onOpenNotificationSettings = onOpenNotificationSettings,
                onOpenDefaultHomeSettings = onOpenDefaultHomeSettings,
                onFinish = { viewModel.completeOnboarding() }
            )
            return@TileCardTheme
        }

        val appsByPkg = remember(allApps) { allApps.associateBy { it.packageName } }
        val foldersById = remember(folders) { folders.associateBy { it.id } }
        val pinnedSet = remember(pinnedTiles) { pinnedTiles.map { it.packageName }.toSet() }
        val topPlayedGame = remember(gameApps, appLaunchStats) {
            gameApps.maxByOrNull { appLaunchStats[it.packageName]?.playCount ?: 0 }
        }
        val topPlayedGameCount = topPlayedGame?.let { appLaunchStats[it.packageName]?.playCount ?: 0 } ?: 0
        val useWhiteIcons = settings.iconTheme == LauncherIconTheme.WHITE_METRO
        val isMusicActive = musicState.isPlaying || (musicState.externalMedia?.isPlaying == true)
        var lastSwipeDir by remember { mutableFloatStateOf(1f) }
        var customizingPackage by remember { mutableStateOf<String?>(null) }
        var showCreateFolderPrompt by remember { mutableStateOf(false) }
        var folderEditorTarget by remember { mutableStateOf<TileFolder?>(null) }
        var folderInitialSelectedPackages by remember { mutableStateOf<List<String>>(emptyList()) }
        var isFolderEditorVisible by remember { mutableStateOf(false) }

        val density = LocalDensity.current
        val entryAnimStyle = settings.appEntryAnimStyle
        val usesWholeHomeExit = entryAnimStyle != AppEntryAnimStyle.TILE_SPOTLIGHT &&
            entryAnimStyle != AppEntryAnimStyle.DOMINO_CASCADE
        val isHomeTurnstileAway = activeBuiltIn != null || (usesWholeHomeExit && launchingPackage != null)
        val homeTurnstileProgress = remember { Animatable(0f) }
        var revealWaveKey by remember { mutableIntStateOf(0) }
        var hasPlayedInitialReveal by remember { mutableStateOf(false) }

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
                if (!usesWholeHomeExit) {
                    homeTurnstileProgress.snapTo(0f)
                    revealWaveKey += 1
                } else {
                    homeTurnstileProgress.snapTo(0.88f)
                    homeTurnstileProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
                }
            }
        }

        val rootScaffoldBg = when (settings.backgroundMode) {
            LauncherBackgroundMode.DEVICE_WALLPAPER -> Color.Transparent
            LauncherBackgroundMode.CUSTOM_COLOR -> Color(settings.customBackgroundColorArgb)
            LauncherBackgroundMode.THEME_DEFAULT -> MaterialTheme.colorScheme.background
        }
        val homeSurfaceBg = when (settings.backgroundMode) {
            LauncherBackgroundMode.DEVICE_WALLPAPER -> Color.Black.copy(alpha = settings.wallpaperDimAlpha)
            LauncherBackgroundMode.CUSTOM_COLOR -> Color(settings.customBackgroundColorArgb)
            LauncherBackgroundMode.THEME_DEFAULT -> MaterialTheme.colorScheme.background
        }

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = rootScaffoldBg
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                // Main Live Tiles Home Surface with selectable Enter/Return animations
                val turnstileVal = homeTurnstileProgress.value
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(homeSurfaceBg)
                        .graphicsLayer {
                            if (turnstileVal > 0.001f) {
                                when (entryAnimStyle) {
                                    AppEntryAnimStyle.NORMAL,
                                    AppEntryAnimStyle.TILE_SPOTLIGHT,
                                    AppEntryAnimStyle.DOMINO_CASCADE -> {
                                        scaleX = 1f - 0.03f * turnstileVal
                                        scaleY = 1f - 0.03f * turnstileVal
                                        alpha = (1f - turnstileVal * 0.92f).coerceIn(0f, 1f)
                                    }
                                    AppEntryAnimStyle.TURNSTILE -> {
                                        transformOrigin = TransformOrigin(0f, 0.5f)
                                        rotationY = -62f * turnstileVal
                                        translationX = -44f * turnstileVal * density.density
                                        scaleX = 1f - 0.06f * turnstileVal
                                        scaleY = 1f - 0.06f * turnstileVal
                                        alpha = (1f - turnstileVal * 0.92f).coerceIn(0f, 1f)
                                        cameraDistance = 16f * density.density
                                    }
                                    AppEntryAnimStyle.CARD_ZOOM -> {
                                        scaleX = 1f - 0.12f * turnstileVal
                                        scaleY = 1f - 0.12f * turnstileVal
                                        alpha = (1f - turnstileVal * 0.95f).coerceIn(0f, 1f)
                                    }
                                    AppEntryAnimStyle.SLIDE_HORIZONTAL -> {
                                        translationX = -96f * turnstileVal * density.density
                                        alpha = (1f - turnstileVal * 0.72f).coerceIn(0f, 1f)
                                    }
                                }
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

                        val resolvedHomeItems = remember(pinnedTiles, appsByPkg, foldersById) {
                            pinnedTiles.mapNotNull { cfg ->
                                if (isFolderPackage(cfg.packageName)) {
                                    val fid = folderIdFromPackage(cfg.packageName)
                                    val folder = foldersById[fid]
                                    if (folder != null) {
                                        val fApps = folder.appPackages.mapNotNull { appsByPkg[it] }
                                        HomeGridItem.FolderTile(folder, fApps, cfg)
                                    } else null
                                } else {
                                    appsByPkg[cfg.packageName]?.let { app ->
                                        HomeGridItem.AppTile(app, cfg)
                                    }
                                }
                            }
                        }

                        val tileColumnMap = remember(resolvedHomeItems, effectiveColumns) {
                            var col = 0
                            resolvedHomeItems.associate { item ->
                                val assigned = if (item.config.isWide) {
                                    col = 0
                                    0
                                } else {
                                    val c = col
                                    col = (col + 1) % effectiveColumns
                                    c
                                }
                                item.config.packageName to assigned
                            }
                        }

                        val hasHomeItems = resolvedHomeItems.isNotEmpty()
                        LaunchedEffect(isLoadingApps, hasHomeItems) {
                            if (!isLoadingApps && hasHomeItems && !hasPlayedInitialReveal) {
                                hasPlayedInitialReveal = true
                                revealWaveKey += 1
                            }
                        }

                        val sidePadding = if (settings.edgeDockedTiles) 0.dp else 18.dp

                        if (isLoadingApps && resolvedHomeItems.isEmpty()) {
                            LauncherLoadingMiniCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                        } else {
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
                                    items = resolvedHomeItems,
                                    key = { _, item -> item.config.packageName },
                                    span = { _, item ->
                                        if (item.config.isWide) GridItemSpan(maxLineSpan) else GridItemSpan(1)
                                    }
                                ) { index, item ->
                                    val visualCol = tileColumnMap[item.config.packageName] ?: 0
                                    AnimatedHomeTileSlot(
                                        tileIndex = index,
                                        columnIndex = visualCol,
                                        totalColumns = effectiveColumns,
                                        isWide = item.config.isWide,
                                        packageName = item.config.packageName,
                                        launchingPackage = launchingPackage,
                                        launchPhase = launchPhase,
                                        appEntryAnimStyle = entryAnimStyle,
                                        tileLoadAnimStyle = settings.tileLoadAnimStyle,
                                        revealWaveKey = revealWaveKey,
                                        flipIntensity = settings.flipIntensity,
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                            placementSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    ) {
                                        when (item) {
                                            is HomeGridItem.AppTile -> {
                                                val app = item.app
                                                val cfg = item.config
                                                val appNotifs = notificationsByPkg[app.packageName].orEmpty()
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
                                                    topGame = topPlayedGame,
                                                    topGamePlays = topPlayedGameCount,
                                                    totalGamesCount = gameApps.size,
                                                    columnIndex = visualCol,
                                                    totalColumns = effectiveColumns,
                                                    onTapOpenApp = { viewModel.openApp(app, fromHomeTile = true) },
                                                    onSwipeExpandCard = { dir ->
                                                        lastSwipeDir = dir
                                                        viewModel.expandTileCard(app.packageName)
                                                    },
                                                    onLongPressCustomize = { customizingPackage = app.packageName },
                                                    isLaunching = launchingPackage == app.packageName
                                                )
                                            }
                                            is HomeGridItem.FolderTile -> {
                                                FolderLiveTileCard(
                                                    folder = item.folder,
                                                    folderApps = item.folderApps,
                                                    config = item.config,
                                                    settings = settings,
                                                    columnIndex = visualCol,
                                                    totalColumns = effectiveColumns,
                                                    onTapOpenFolder = { viewModel.openFolder(item.folder.id) },
                                                    onLongPressCustomize = { customizingPackage = item.config.packageName }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Empty space below tiles: long-press to create a new Folder!
                                item(
                                    key = "empty_folder_drop_zone",
                                    span = { GridItemSpan(maxLineSpan) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(170.dp)
                                            .combinedClickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClick = {},
                                                onLongClick = { showCreateFolderPrompt = true }
                                            )
                                            .testTag("empty_home_space_zone")
                                    )
                                }
                            }
                        }

                        BottomAppsHandleBar(
                            onOpenDrawer = { viewModel.setAppDrawerOpen(true) }
                        )
                    }
                }

                // Shield Home tiles from stray taps whenever any overlay or built-in app is active
                val isOverlayBlockingHome = isDrawerOpen ||
                    isTopShadeOpen ||
                    activeBuiltIn != null ||
                    expandedPackage != null ||
                    openFolderId != null ||
                    isFolderEditorVisible ||
                    showCreateFolderPrompt ||
                    customizingPackage != null
                if (isOverlayBlockingHome) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { /* absorb touches while overlay is active */ }
                    )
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
                        gameApps = gameApps,
                        appLaunchStats = appLaunchStats,
                        onLaunchGameApp = { viewModel.openApp(it) },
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

                // Expanded Folder Overlay
                val activeFolder = remember(openFolderId, foldersById) {
                    openFolderId?.let { foldersById[it] }
                }
                if (activeFolder != null) {
                    val activeFolderApps = remember(activeFolder, appsByPkg) {
                        activeFolder.appPackages.mapNotNull { appsByPkg[it] }
                    }
                    ExpandedFolderOverlay(
                        folder = activeFolder,
                        folderApps = activeFolderApps,
                        useWhiteIcons = useWhiteIcons,
                        flipIntensity = settings.flipIntensity,
                        edgeDocked = settings.edgeDockedTiles,
                        onDismissFinished = { viewModel.openFolder(null) },
                        onOpenApp = { viewModel.openApp(it) },
                        onEditFolder = {
                            viewModel.openFolder(null)
                            folderEditorTarget = activeFolder
                            folderInitialSelectedPackages = emptyList()
                            isFolderEditorVisible = true
                        }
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
                    onTogglePin = { viewModel.togglePinApp(it) },
                    onCreateFolderWithApps = { chosenPackages ->
                        viewModel.setAppDrawerOpen(false)
                        folderEditorTarget = null
                        folderInitialSelectedPackages = chosenPackages
                        isFolderEditorVisible = true
                    }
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
                        onClearAllNotifications = { viewModel.clearAllNotifications() },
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

                // Built-in Native Gradient Card Mini-Apps with selectable Enter/Return animations
                AnimatedContent(
                    targetState = activeBuiltIn,
                    transitionSpec = {
                        when (entryAnimStyle) {
                            AppEntryAnimStyle.NORMAL -> {
                                (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                                    slideInVertically(tween(240, easing = FastOutSlowInEasing)) { it / 16 }) togetherWith
                                    fadeOut(tween(180, easing = FastOutSlowInEasing))
                            }
                            AppEntryAnimStyle.TURNSTILE -> {
                                fadeIn(tween(280, delayMillis = 40, easing = FastOutSlowInEasing)) togetherWith
                                    fadeOut(tween(240, easing = FastOutSlowInEasing))
                            }
                            AppEntryAnimStyle.CARD_ZOOM,
                            AppEntryAnimStyle.TILE_SPOTLIGHT,
                            AppEntryAnimStyle.DOMINO_CASCADE -> {
                                (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                                    scaleIn(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        ),
                                        initialScale = 0.86f
                                    )) togetherWith
                                    (fadeOut(tween(190, easing = FastOutSlowInEasing)) +
                                        scaleOut(tween(190), targetScale = 0.90f))
                            }
                            AppEntryAnimStyle.SLIDE_HORIZONTAL -> {
                                (slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it } +
                                    fadeIn(tween(220))) togetherWith
                                    (slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { it } +
                                        fadeOut(tween(180)))
                            }
                        }
                    },
                    label = "builtin_mini_app"
                ) { currentApp ->
                    if (currentApp != null) {
                        val turnstileRotation by transition.animateFloat(
                            transitionSpec = { tween(280, easing = FastOutSlowInEasing) },
                            label = "app_turnstile_rot"
                        ) { state ->
                            if (entryAnimStyle != AppEntryAnimStyle.TURNSTILE) 0f
                            else when (state) {
                                EnterExitState.PreEnter -> 54f
                                EnterExitState.Visible -> 0f
                                EnterExitState.PostExit -> 54f
                            }
                        }
                        val turnstileSlideX by transition.animateFloat(
                            transitionSpec = { tween(280, easing = FastOutSlowInEasing) },
                            label = "app_turnstile_slide"
                        ) { state ->
                            if (entryAnimStyle != AppEntryAnimStyle.TURNSTILE) 0f
                            else when (state) {
                                EnterExitState.PreEnter -> 110f * density.density
                                EnterExitState.Visible -> 0f
                                EnterExitState.PostExit -> 110f * density.density
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { /* consume background taps inside built-in app */ }
                                .graphicsLayer {
                                    if (entryAnimStyle == AppEntryAnimStyle.TURNSTILE) {
                                        transformOrigin = TransformOrigin(0f, 0.5f)
                                        rotationY = turnstileRotation
                                        translationX = turnstileSlideX
                                        cameraDistance = 16f * density.density
                                    }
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
                                    onConnectMusicFolder = { viewModel.connectMusicFolder(it) },
                                    onDisconnectMusicFolder = { viewModel.disconnectMusicFolder(it) },
                                    onRefreshLibrary = { viewModel.refreshMusicLibrary() },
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
                                    linkedFolders = linkedGalleryFolders,
                                    onConnectPhotoFolder = { viewModel.connectGalleryFolder(it) },
                                    onDisconnectPhotoFolder = { viewModel.disconnectGalleryFolder(it) },
                                    onRefreshFolders = { viewModel.refreshGalleryFolders() },
                                    onImportUris = { viewModel.importGalleryUris(it) },
                                    onToggleFavorite = { viewModel.toggleGalleryFavorite(it) },
                                    onDeletePhoto = { viewModel.deleteGalleryPhoto(it) },
                                    onBack = { viewModel.closeBuiltInApp() }
                                )
                                BuiltInAppId.GAMES -> GamesCardApp(
                                    games = gameApps,
                                    allApps = allApps,
                                    launchStats = appLaunchStats,
                                    pinnedPackages = pinnedSet,
                                    useWhiteIcons = useWhiteIcons,
                                    onLaunchGame = { viewModel.openApp(it) },
                                    onAddGame = { viewModel.addManualGame(it) },
                                    onRemoveGame = { viewModel.removeGame(it) },
                                    onTogglePin = { viewModel.togglePinApp(it) },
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

                // Long-press Tile or Folder Customization Dialog
                customizingPackage?.let { pkg ->
                    val latestCfg = pinnedTiles.firstOrNull { it.packageName == pkg }
                    if (latestCfg != null) {
                        if (isFolderPackage(pkg)) {
                            val fid = folderIdFromPackage(pkg)
                            val folder = foldersById[fid]
                            if (folder != null) {
                                val syntheticApp = AppEntry(
                                    packageName = pkg,
                                    label = folder.name,
                                    defaultPaletteId = folder.paletteId
                                )
                                TileCustomizationDialog(
                                    app = syntheticApp,
                                    config = latestCfg,
                                    isFolder = true,
                                    onDismiss = { customizingPackage = null },
                                    onSelectPalette = { paletteId -> viewModel.updateTilePalette(pkg, paletteId) },
                                    onToggleWide = { viewModel.toggleTileWide(pkg) },
                                    onMoveEarlier = { viewModel.moveTile(pkg, -1) },
                                    onMoveLater = { viewModel.moveTile(pkg, 1) },
                                    onUnpin = { viewModel.deleteFolder(folder.id) },
                                    onEditFolderApps = {
                                        customizingPackage = null
                                        folderEditorTarget = folder
                                        folderInitialSelectedPackages = emptyList()
                                        isFolderEditorVisible = true
                                    }
                                )
                            }
                        } else {
                            val app = appsByPkg[pkg]
                            if (app != null) {
                                TileCustomizationDialog(
                                    app = app,
                                    config = latestCfg,
                                    isFolder = false,
                                    onDismiss = { customizingPackage = null },
                                    onSelectPalette = { paletteId -> viewModel.updateTilePalette(pkg, paletteId) },
                                    onToggleWide = { viewModel.toggleTileWide(pkg) },
                                    onMoveEarlier = { viewModel.moveTile(pkg, -1) },
                                    onMoveLater = { viewModel.moveTile(pkg, 1) },
                                    onUnpin = { viewModel.togglePinApp(app) },
                                    onCreateFolderFromHere = {
                                        customizingPackage = null
                                        folderEditorTarget = null
                                        folderInitialSelectedPackages = listOf(app.packageName)
                                        isFolderEditorVisible = true
                                    },
                                    onOpenAppInfo = if (!app.isBuiltIn) {
                                        { viewModel.openAppInfo(app.packageName) }
                                    } else null,
                                    onUninstallApp = if (!app.isBuiltIn) {
                                        { viewModel.uninstallApp(app.packageName) }
                                    } else null
                                )
                            }
                        }
                    }
                }

                if (showCreateFolderPrompt) {
                    CreateFolderPromptDialog(
                        onDismiss = { showCreateFolderPrompt = false },
                        onConfirmCreate = {
                            showCreateFolderPrompt = false
                            folderEditorTarget = null
                            folderInitialSelectedPackages = emptyList()
                            isFolderEditorVisible = true
                        }
                    )
                }

                if (isFolderEditorVisible) {
                    val editing = folderEditorTarget
                    FolderEditorDialog(
                        initialFolder = editing,
                        initialSelectedPackages = folderInitialSelectedPackages,
                        allApps = allApps,
                        onDismiss = {
                            isFolderEditorVisible = false
                            folderInitialSelectedPackages = emptyList()
                        },
                        onSave = { name, paletteId, appPackages ->
                            if (editing == null) {
                                viewModel.createFolder(name, paletteId, appPackages)
                            } else {
                                viewModel.updateFolder(editing.id, name, paletteId, appPackages)
                            }
                        },
                        onDelete = editing?.let { target ->
                            { viewModel.deleteFolder(target.id) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedHomeTileSlot(
    tileIndex: Int,
    columnIndex: Int,
    totalColumns: Int,
    isWide: Boolean,
    packageName: String,
    launchingPackage: String?,
    launchPhase: LaunchAnimPhase,
    appEntryAnimStyle: AppEntryAnimStyle,
    tileLoadAnimStyle: TileGridLoadAnimStyle,
    revealWaveKey: Int,
    flipIntensity: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val revealProgress = remember {
        Animatable(if (revealWaveKey > 0 && tileLoadAnimStyle != TileGridLoadAnimStyle.NORMAL) 0f else 1f)
    }
    val hideProgress = remember { Animatable(0f) }

    LaunchedEffect(revealWaveKey, tileLoadAnimStyle) {
        if (revealWaveKey <= 0) {
            revealProgress.snapTo(1f)
            return@LaunchedEffect
        }
        if (tileLoadAnimStyle == TileGridLoadAnimStyle.NORMAL) {
            revealProgress.snapTo(0.88f)
            revealProgress.animateTo(1f, tween(180, easing = FastOutSlowInEasing))
            return@LaunchedEffect
        }
        revealProgress.snapTo(0f)
        val staggerMs = if (tileIndex < 10) tileIndex * 38L else 0L
        if (staggerMs > 0L) delay(staggerMs)
        revealProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val isTargetHidden = when (appEntryAnimStyle) {
        AppEntryAnimStyle.TILE_SPOTLIGHT -> when (launchPhase) {
            LaunchAnimPhase.IDLE -> false
            LaunchAnimPhase.HIDING_OTHERS -> packageName != launchingPackage
            LaunchAnimPhase.HIDING_SELECTED -> true
        }
        AppEntryAnimStyle.DOMINO_CASCADE -> launchPhase != LaunchAnimPhase.IDLE
        else -> false
    }
    val isSpotlighted = appEntryAnimStyle == AppEntryAnimStyle.TILE_SPOTLIGHT &&
        launchPhase != LaunchAnimPhase.IDLE &&
        packageName == launchingPackage

    var animateOutAsSelected by remember { mutableStateOf(false) }

    val spotlightScale by animateFloatAsState(
        targetValue = if (isSpotlighted) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "tile_spotlight_scale"
    )

    LaunchedEffect(isTargetHidden, launchPhase, revealWaveKey, launchingPackage) {
        if (appEntryAnimStyle == AppEntryAnimStyle.TILE_SPOTLIGHT &&
            launchPhase == LaunchAnimPhase.HIDING_SELECTED &&
            packageName == launchingPackage
        ) {
            animateOutAsSelected = true
        }
        if (isTargetHidden) {
            val isSelectedExit = appEntryAnimStyle == AppEntryAnimStyle.TILE_SPOTLIGHT &&
                launchPhase == LaunchAnimPhase.HIDING_SELECTED &&
                packageName == launchingPackage
            val hideDelay = if (isSelectedExit) {
                0L
            } else {
                (tileIndex.coerceAtMost(8) * 16L)
            }
            if (hideDelay > 0L) delay(hideDelay)
            hideProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (isSelectedExit) 215 else 175,
                    easing = if (isSelectedExit) CubicBezierEasing(0.32f, 0f, 0.9f, 0.85f) else FastOutSlowInEasing
                )
            )
        } else if (revealWaveKey > 0) {
            hideProgress.snapTo(0f)
            animateOutAsSelected = false
        } else {
            hideProgress.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
            animateOutAsSelected = false
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            val r = revealProgress.value
            val enter = (1f - r).coerceIn(0f, 1f)
            val h = hideProgress.value.coerceIn(0f, 1f)

            var scale = spotlightScale
            var tx = 0f
            var ty = 0f
            var rx = 0f
            var ry = 0f
            var a = r.coerceIn(0f, 1f)

            when (tileLoadAnimStyle) {
                TileGridLoadAnimStyle.CASCADE_3D -> {
                    rx += 52f * enter * flipIntensity
                    ty += 42f * enter * density.density
                    scale *= (1f - 0.18f * enter)
                }
                TileGridLoadAnimStyle.WAVE_SLIDE -> {
                    val dir = if (columnIndex % 2 == 0) -1f else 1f
                    tx += dir * 82f * enter * density.density
                    ry += dir * -22f * enter * flipIntensity
                    scale *= (1f - 0.08f * enter)
                }
                TileGridLoadAnimStyle.POP_SPRING -> {
                    scale *= (1f - 0.38f * enter).coerceAtLeast(0.55f)
                    a = (r * 1.15f).coerceIn(0f, 1f)
                }
                TileGridLoadAnimStyle.CURTAIN_DROP -> {
                    ty += -54f * enter * density.density
                    scale *= (1f - 0.10f * enter)
                }
                TileGridLoadAnimStyle.NORMAL -> Unit
            }

            if (h > 0.001f) {
                if (animateOutAsSelected && appEntryAnimStyle == AppEntryAnimStyle.TILE_SPOTLIGHT) {
                    val isCenterColumn = !isWide && totalColumns % 2 == 1 && columnIndex == totalColumns / 2
                    val dirX = when {
                        isWide -> -1f
                        isCenterColumn -> 0f
                        columnIndex < totalColumns / 2f -> -1f
                        else -> 1f
                    }
                    val dirY = if (isCenterColumn) -1f else 0f
                    val slideDistanceDp = if (isWide) 380f else 270f
                    tx += dirX * slideDistanceDp * h * density.density
                    ty += dirY * 260f * h * density.density
                    ry += dirX * 18f * h * flipIntensity
                    rx += -dirY * 18f * h * flipIntensity
                    scale *= (1f - 0.06f * h)
                    a *= (1f - ((h - 0.25f) / 0.75f).coerceIn(0f, 1f))
                } else {
                    if (appEntryAnimStyle == AppEntryAnimStyle.DOMINO_CASCADE) {
                        ry += -74f * h * flipIntensity
                        rx += 24f * h * flipIntensity
                    } else {
                        rx += -68f * h * flipIntensity
                    }
                    scale *= (1f - 0.26f * h)
                    a *= (1f - h * 1.15f).coerceIn(0f, 1f)
                }
            }

            translationX = tx
            translationY = ty
            rotationX = rx
            rotationY = ry
            scaleX = scale
            scaleY = scale
            alpha = a
            cameraDistance = 14f * density.density
        }
    ) {
        content()
    }
}

@Composable
private fun LauncherLoadingMiniCard(modifier: Modifier = Modifier) {
    val accentFont = LocalLauncherAccentFont.current
    val infiniteTransition = rememberInfiniteTransition(label = "launcher_loading_track")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loading_mini_card_pos"
    )
    val density = LocalDensity.current

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .width(128.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.12f)),
                contentAlignment = Alignment.CenterStart
            ) {
                val trackPx = with(density) { maxWidth.toPx() }
                val cardPx = with(density) { 42.dp.toPx() }
                val xOffset = (-cardPx + (trackPx + cardPx) * progress).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(xOffset, 0) }
                        .size(width = 42.dp, height = 16.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Brush.linearGradient(listOf(RoyalBlueStart, RoyalBlueEnd)))
                )
            }
            Text(
                text = "Carregando...",
                fontFamily = accentFont,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.88f)
            )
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
                        Color(0x528E939E),
                        Color(0x3D6E737D)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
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
                    .background(Color.White.copy(alpha = 0.58f))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "apps",
                    fontFamily = accentFont,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }
    }
}
