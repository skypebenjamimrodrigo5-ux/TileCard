package com.example.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.audio.MusicPlayerState
import com.example.data.CallDirection
import com.example.data.CallLogItem
import com.example.data.GalleryPhoto
import com.example.model.AppEntry
import com.example.model.AppEntryAnimStyle
import com.example.model.BuiltInAppId
import com.example.model.GamePlayStat
import com.example.model.LauncherIconTheme
import com.example.model.LauncherSettings
import com.example.model.LiveNotification
import com.example.model.PinnedTileConfig
import com.example.model.TileNotificationAnimStyle
import com.example.model.WeatherData
import com.example.model.WeatherUiState
import com.example.model.resolveTileColors
import com.example.ui.apps.rememberGalleryImageBitmap
import com.example.ui.theme.LocalLauncherAccentFont
import com.example.ui.theme.LocalLauncherDisplayFont
import com.example.ui.theme.PinkMagentaStart
import com.example.ui.theme.RoyalBlueStart
import com.example.ui.theme.SettingsIndigoStart
import com.example.ui.theme.TilePalettes
import com.example.ui.theme.WeatherSkyEnd
import com.example.ui.theme.WeatherSkyMid
import com.example.ui.theme.WeatherSkyStart
import com.example.ui.theme.WeatherSunLime
import com.example.ui.theme.WhatsAppGreenEnd
import com.example.ui.theme.WhatsAppGreenStart
import com.example.ui.viewmodel.BatteryStatus
import com.example.ui.viewmodel.SystemMetrics
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun builtInIconFor(id: BuiltInAppId?): ImageVector = when (id) {
    BuiltInAppId.WEATHER -> Icons.Rounded.WbSunny
    BuiltInAppId.MUSIC -> Icons.Rounded.MusicNote
    BuiltInAppId.CALL_LOG -> Icons.Rounded.Call
    BuiltInAppId.NOTES -> Icons.Rounded.EditNote
    BuiltInAppId.GALLERY -> Icons.Rounded.PhotoLibrary
    BuiltInAppId.GAMES -> Icons.Rounded.SportsEsports
    BuiltInAppId.SETTINGS -> Icons.Rounded.Settings
    BuiltInAppId.CLOCK -> Icons.Rounded.AccessTime
    BuiltInAppId.CALCULATOR -> Icons.Rounded.Calculate
    BuiltInAppId.SYSTEM -> Icons.Rounded.Memory
    null -> Icons.Rounded.Apps
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LiveTileCard(
    app: AppEntry,
    config: PinnedTileConfig,
    notifications: List<LiveNotification>,
    weatherState: WeatherUiState,
    musicState: MusicPlayerState,
    settings: LauncherSettings,
    clockText: String,
    batteryPercent: Int,
    recentCalls: List<CallLogItem> = emptyList(),
    galleryPhotos: List<GalleryPhoto> = emptyList(),
    topGame: AppEntry? = null,
    topGamePlays: Int = 0,
    totalGamesCount: Int = 0,
    columnIndex: Int,
    totalColumns: Int,
    onTapOpenApp: () -> Unit,
    onSwipeExpandCard: (swipeDirection: Float) -> Unit,
    onLongPressCustomize: () -> Unit,
    isLaunching: Boolean = false,
    modifier: Modifier = Modifier
) {
    val paletteId = config.paletteId ?: app.defaultPaletteId
    val (startColor, endColor) = resolveTileColors(paletteId)
    val density = LocalDensity.current

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    var dragOffset by remember { mutableFloatStateOf(0f) }

    val pressScale by animateFloatAsState(
        targetValue = when {
            isLaunching && settings.appEntryAnimStyle == AppEntryAnimStyle.CARD_ZOOM -> 1.08f
            isLaunching && settings.appEntryAnimStyle == AppEntryAnimStyle.NORMAL -> 1f
            isLaunching -> 1.04f
            isPressed -> 0.96f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "press_scale"
    )
    val animatedTilt by animateFloatAsState(
        targetValue = if (isLaunching && settings.appEntryAnimStyle == AppEntryAnimStyle.TURNSTILE) {
            -16f * settings.flipIntensity
        } else {
            (dragOffset / 6f).coerceIn(-36f, 36f) * settings.flipIntensity
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tile_tilt"
    )
    val animatedShift by animateFloatAsState(
        targetValue = dragOffset * 0.25f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tile_shift"
    )

    val cornerRadius = settings.tileCornerRadiusDp.dp
    val tileShape = when {
        !settings.edgeDockedTiles -> RoundedCornerShape(cornerRadius)
        config.isWide -> RoundedCornerShape(0.dp)
        columnIndex == 0 -> RoundedCornerShape(
            topStart = 0.dp,
            bottomStart = 0.dp,
            topEnd = cornerRadius,
            bottomEnd = cornerRadius
        )
        columnIndex == totalColumns - 1 -> RoundedCornerShape(
            topStart = cornerRadius,
            bottomStart = cornerRadius,
            topEnd = 0.dp,
            bottomEnd = 0.dp
        )
        else -> RoundedCornerShape(cornerRadius)
    }

    Box(
        modifier = modifier
            .then(
                if (config.isWide) Modifier.fillMaxWidth().height(166.dp)
                else Modifier.fillMaxWidth().aspectRatio(1f)
            )
            .graphicsLayer {
                rotationY = animatedTilt
                translationX = animatedShift
                scaleX = pressScale
                scaleY = pressScale
                cameraDistance = 14f * density.density
            }
            .clip(tileShape)
            .background(
                if (app.builtInId == BuiltInAppId.WEATHER && paletteId == "sky") {
                    Brush.linearGradient(listOf(WeatherSkyStart, WeatherSkyMid, WeatherSkyEnd))
                } else {
                    Brush.linearGradient(listOf(startColor, endColor))
                }
            )
            .pointerInput(app.packageName) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        val finalOffset = dragOffset
                        dragOffset = 0f
                        if (abs(finalOffset) > 65f) {
                            onSwipeExpandCard(finalOffset)
                        }
                    },
                    onDragCancel = {
                        dragOffset = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        dragOffset = (dragOffset + dragAmount).coerceIn(-220f, 220f)
                    }
                )
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onTapOpenApp,
                onLongClick = onLongPressCustomize
            )
            .testTag("live_tile_${app.packageName}")
    ) {
        when (app.builtInId) {
            BuiltInAppId.WEATHER -> WeatherLiveTileContent(
                weatherState = weatherState,
                animStyle = settings.tileNotifAnimStyle,
                flipIntensity = settings.flipIntensity,
                staggerDelayMs = columnIndex * 650L
            )
            BuiltInAppId.MUSIC -> MusicLiveTileContent(
                musicState = musicState,
                showLabels = settings.showTileLabels,
                animStyle = settings.tileNotifAnimStyle,
                flipIntensity = settings.flipIntensity,
                staggerDelayMs = columnIndex * 650L
            )
            else -> DefaultLiveTileContent(
                app = app,
                notifications = notifications,
                showWatermark = settings.showWatermarkCount,
                showPreview = settings.showNotificationPreview,
                useWhiteIcons = settings.iconTheme == LauncherIconTheme.WHITE_METRO,
                showLabels = settings.showTileLabels,
                watermarkOnLeft = columnIndex % 2 == 0,
                staggerDelayMs = columnIndex * 650L,
                animStyle = settings.tileNotifAnimStyle,
                flipIntensity = settings.flipIntensity,
                clockText = clockText,
                batteryPercent = batteryPercent,
                latestCall = recentCalls.firstOrNull(),
                latestPhoto = galleryPhotos.firstOrNull(),
                topGame = topGame,
                topGamePlays = topGamePlays,
                totalGamesCount = totalGamesCount
            )
        }
    }
}

@Composable
private fun MusicLiveTileContent(
    musicState: MusicPlayerState,
    showLabels: Boolean,
    animStyle: TileNotificationAnimStyle,
    flipIntensity: Float,
    staggerDelayMs: Long = 0L
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val activeTitle = musicState.externalMedia?.takeIf { it.isPlaying }?.title
        ?: musicState.currentTrack?.title
        ?: "Música"
    val activeArtist = musicState.externalMedia?.takeIf { it.isPlaying }?.artist
        ?: musicState.currentTrack?.artist
        ?: "Player"
    val playing = musicState.isPlaying || (musicState.externalMedia?.isPlaying == true)

    var showInfoFace by remember { mutableStateOf(true) }
    LaunchedEffect(playing, activeTitle) {
        showInfoFace = true
        delay(4500L + staggerDelayMs)
        while (true) {
            showInfoFace = !showInfoFace
            delay(4500L)
        }
    }

    TileFaceFlipTransition(
        targetState = showInfoFace,
        animStyle = animStyle,
        flipIntensity = flipIntensity,
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) { infoFace ->
        Box(modifier = Modifier.fillMaxSize()) {
            if (infoFace) {
                Icon(
                    imageVector = if (playing) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                    contentDescription = "Música",
                    tint = Color.White.copy(alpha = 0.22f),
                    modifier = Modifier
                        .size(104.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-6).dp)
                )

                Icon(
                    imageVector = if (playing) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                    contentDescription = "Música",
                    tint = Color.White,
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.TopStart)
                )

                Column(modifier = Modifier.align(Alignment.BottomStart)) {
                    Text(
                        text = if (playing) "tocando agora" else "música",
                        fontFamily = accentFont,
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = activeTitle,
                        fontFamily = displayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = activeArtist,
                        fontFamily = accentFont,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.86f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Icon(
                    imageVector = if (playing) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                    contentDescription = "Música",
                    tint = Color.White,
                    modifier = Modifier
                        .size(if (showLabels) 60.dp else 68.dp)
                        .align(Alignment.Center)
                )
                if (showLabels) {
                    Text(
                        text = "música",
                        fontFamily = accentFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.94f),
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                }
            }
        }
    }
}

@Composable
private fun DefaultLiveTileContent(
    app: AppEntry,
    notifications: List<LiveNotification>,
    showWatermark: Boolean,
    showPreview: Boolean,
    useWhiteIcons: Boolean,
    showLabels: Boolean,
    watermarkOnLeft: Boolean,
    staggerDelayMs: Long,
    animStyle: TileNotificationAnimStyle,
    flipIntensity: Float,
    clockText: String,
    batteryPercent: Int,
    latestCall: CallLogItem? = null,
    latestPhoto: GalleryPhoto? = null,
    topGame: AppEntry? = null,
    topGamePlays: Int = 0,
    totalGamesCount: Int = 0
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val notifCount = notifications.size

    val isLiveBuiltInTicker = notifications.isEmpty() && (
        app.builtInId == BuiltInAppId.CLOCK ||
            app.builtInId == BuiltInAppId.SYSTEM ||
            (app.builtInId == BuiltInAppId.CALL_LOG && latestCall != null) ||
            (app.builtInId == BuiltInAppId.GALLERY && latestPhoto != null) ||
            (app.builtInId == BuiltInAppId.GAMES && topGame != null)
        )

    // Windows Phone Live Tile cycle: show live info / notification for ~4.5s, flip to normal icon for ~4.5s, repeat!
    var showNotifFace by remember(app.packageName, notifications, showPreview, isLiveBuiltInTicker) {
        mutableStateOf((notifications.isNotEmpty() && showPreview) || isLiveBuiltInTicker)
    }
    var notifCycleIndex by remember(app.packageName, notifications) {
        mutableStateOf(0)
    }

    LaunchedEffect(app.packageName, notifications, showPreview, isLiveBuiltInTicker) {
        if ((notifications.isEmpty() || !showPreview) && !isLiveBuiltInTicker) {
            showNotifFace = false
            return@LaunchedEffect
        }
        showNotifFace = true
        notifCycleIndex = 0
        kotlinx.coroutines.delay(4500L + staggerDelayMs)
        while (true) {
            showNotifFace = false
            kotlinx.coroutines.delay(4500L)
            if (notifications.isNotEmpty()) {
                notifCycleIndex = (notifCycleIndex + 1) % notifications.size
            }
            showNotifFace = true
            kotlinx.coroutines.delay(4500L)
        }
    }

    val activeNotif = if (showNotifFace && showPreview && notifications.isNotEmpty()) {
        notifications[notifCycleIndex % notifications.size]
    } else {
        null
    }
    val liveFaceKey: Any = activeNotif ?: if (showNotifFace && isLiveBuiltInTicker) "live_builtin" else "icon_face"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (liveFaceKey == "live_builtin" && app.builtInId == BuiltInAppId.GALLERY && latestPhoto != null) 0.dp else 14.dp)
    ) {
        TileFaceFlipTransition(
            targetState = liveFaceKey,
            animStyle = animStyle,
            flipIntensity = flipIntensity,
            modifier = Modifier.fillMaxSize()
        ) { faceState ->
            Box(modifier = Modifier.fillMaxSize()) {
                if (faceState is LiveNotification) {
                    Box(modifier = Modifier.align(Alignment.TopEnd)) {
                        TileAppVisual(app = app, sizeDp = 42, useWhiteIcons = useWhiteIcons)
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = faceState.title,
                            fontFamily = accentFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = faceState.message,
                            fontFamily = accentFont,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                    }
                } else if (faceState == "live_builtin") {
                    if (app.builtInId == BuiltInAppId.GALLERY && latestPhoto != null) {
                        val photoBmp = rememberGalleryImageBitmap(latestPhoto, 420)
                        if (photoBmp != null) {
                            Image(
                                bitmap = photoBmp,
                                contentDescription = latestPhoto.caption,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.58f))
                                        )
                                    )
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "galeria",
                                    fontFamily = accentFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    modifier = Modifier.align(Alignment.BottomStart)
                                )
                            }
                        } else {
                            Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                                Box(modifier = Modifier.align(Alignment.Center)) {
                                    TileAppVisual(app = app, sizeDp = 64, useWhiteIcons = useWhiteIcons)
                                }
                            }
                        }
                    } else if (app.builtInId == BuiltInAppId.CALL_LOG && latestCall != null) {
                        Box(modifier = Modifier.align(Alignment.TopEnd)) {
                            TileAppVisual(app = app, sizeDp = 34, useWhiteIcons = useWhiteIcons)
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = latestCall.direction.label.lowercase(),
                                fontFamily = accentFont,
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = latestCall.displayName,
                                fontFamily = displayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = latestCall.formattedDate,
                                fontFamily = accentFont,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    } else if (app.builtInId == BuiltInAppId.GAMES && topGame != null) {
                        Box(modifier = Modifier.align(Alignment.TopEnd)) {
                            TileAppVisual(app = topGame, sizeDp = 36, useWhiteIcons = useWhiteIcons)
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = if (topGamePlays > 0) "mais jogado • ${topGamePlays}x" else "$totalGamesCount jogos",
                                fontFamily = accentFont,
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                            Text(
                                text = topGame.label,
                                fontFamily = displayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Box(modifier = Modifier.align(Alignment.TopEnd)) {
                            TileAppVisual(app = app, sizeDp = 34, useWhiteIcons = useWhiteIcons)
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = if (app.builtInId == BuiltInAppId.CLOCK) clockText else "$batteryPercent%",
                                fontFamily = displayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp,
                                lineHeight = 34.sp,
                                color = Color.White
                            )
                            Text(
                                text = if (app.builtInId == BuiltInAppId.CLOCK) {
                                    SimpleDateFormat("EEE, dd MMM", Locale("pt", "BR"))
                                        .format(Date())
                                } else {
                                    "bateria do sistema"
                                },
                                fontFamily = accentFont,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    // Normal centered icon + clean corner counter badge that never overlaps the icon
                    Box(modifier = Modifier.align(Alignment.Center)) {
                        TileAppVisual(
                            app = app,
                            sizeDp = if (showLabels) 60 else 68,
                            useWhiteIcons = useWhiteIcons
                        )
                    }

                    if (showWatermark && notifCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.24f))
                                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = notifCount.toString(),
                                fontFamily = accentFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }

                    if (showLabels) {
                        val bottomInfo = when (app.builtInId) {
                            BuiltInAppId.CLOCK -> "relógio"
                            BuiltInAppId.SYSTEM -> "sistema"
                            BuiltInAppId.SETTINGS -> "personalizar"
                            BuiltInAppId.CALCULATOR -> "cálculo rápido"
                            BuiltInAppId.CALL_LOG -> "ligações"
                            BuiltInAppId.NOTES -> "notas"
                            BuiltInAppId.GALLERY -> "galeria"
                            BuiltInAppId.GAMES -> "jogos"
                            else -> app.label
                        }

                        Text(
                            text = bottomInfo,
                            fontFamily = accentFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            lineHeight = 16.sp,
                            color = Color.White.copy(alpha = 0.96f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.align(Alignment.BottomStart)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TileAppVisual(
    app: AppEntry,
    sizeDp: Int,
    useWhiteIcons: Boolean = true
) {
    val activeBitmap = if (useWhiteIcons) {
        app.whiteIconBitmap ?: app.iconBitmap
    } else {
        app.iconBitmap
    }
    if (activeBitmap != null) {
        Image(
            bitmap = activeBitmap,
            contentDescription = "Ícone do app ${app.label}",
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape((sizeDp * 0.24f).dp)),
            contentScale = if (useWhiteIcons) ContentScale.Fit else ContentScale.Crop
        )
    } else {
        Icon(
            imageVector = builtInIconFor(app.builtInId),
            contentDescription = "Ícone do app ${app.label}",
            tint = Color.White,
            modifier = Modifier.size(sizeDp.dp)
        )
    }
}

@Composable
private fun WeatherLiveTileContent(
    weatherState: WeatherUiState,
    animStyle: TileNotificationAnimStyle,
    flipIntensity: Float,
    staggerDelayMs: Long = 0L
) {
    val displayFont = LocalLauncherDisplayFont.current
    val accentFont = LocalLauncherAccentFont.current
    val data = (weatherState as? WeatherUiState.Success)?.data
    val tempStr = data?.let { "${it.tempCelsius}°" } ?: "--°"
    val condStr = data?.conditionText ?: when (weatherState) {
        is WeatherUiState.Loading -> "Atualizando clima..."
        is WeatherUiState.Error -> "Toque para ver clima"
        else -> "Sol parcialmente nublado"
    }

    var showDetailsFace by remember(data) { mutableStateOf(false) }
    LaunchedEffect(data) {
        if (data == null) {
            showDetailsFace = false
            return@LaunchedEffect
        }
        showDetailsFace = false
        delay(4500L + staggerDelayMs)
        while (true) {
            showDetailsFace = !showDetailsFace
            delay(4500L)
        }
    }

    TileFaceFlipTransition(
        targetState = showDetailsFace && data != null,
        animStyle = animStyle,
        flipIntensity = flipIntensity,
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) { details ->
        Box(modifier = Modifier.fillMaxSize()) {
            if (!details || data == null) {
                Text(
                    text = tempStr,
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 54.sp,
                    color = Color.White.copy(alpha = 0.45f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-8).dp)
                )

                SunAndCloudArt(
                    modifier = Modifier
                        .size(width = 110.dp, height = 76.dp)
                        .align(Alignment.CenterStart)
                        .offset(y = (-8).dp)
                )

                Column(modifier = Modifier.align(Alignment.BottomStart)) {
                    Text(
                        text = condStr,
                        fontFamily = displayFont,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        color = Color.White.copy(alpha = 0.94f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Text(
                    text = "${data.tempCelsius}°",
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.TopStart)
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomStart),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = data.cityName,
                        fontFamily = displayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "sensação de ${data.apparentTemp}° • vento ${data.windSpeedKmh} km/h",
                        fontFamily = accentFont,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun <T> TileFaceFlipTransition(
    targetState: T,
    animStyle: TileNotificationAnimStyle,
    flipIntensity: Float,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    when (animStyle) {
        TileNotificationAnimStyle.NORMAL -> {
            AnimatedContent(
                targetState = targetState,
                transitionSpec = {
                    (slideInVertically(tween(420, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(320))) togetherWith
                        (slideOutVertically(tween(420, easing = FastOutSlowInEasing)) { -it } + fadeOut(tween(260)))
                },
                modifier = modifier,
                label = "tile_face_normal"
            ) { state ->
                content(state)
            }
        }
        TileNotificationAnimStyle.CARD_DROP -> {
            AnimatedContent(
                targetState = targetState,
                transitionSpec = {
                    (slideInVertically(
                        spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
                    ) { -it } + fadeIn(tween(280))) togetherWith
                        (slideOutVertically(tween(300, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(220)))
                },
                modifier = modifier,
                label = "tile_face_drop"
            ) { state ->
                content(state)
            }
        }
        TileNotificationAnimStyle.HIDE_AND_REVEAL -> {
            var displayedState by remember { mutableStateOf(targetState) }
            var isEntering by remember { mutableStateOf(false) }
            val phaseProgress = remember { Animatable(0f) }
            val density = LocalDensity.current

            LaunchedEffect(targetState) {
                if (displayedState == targetState && phaseProgress.value == 0f) return@LaunchedEffect
                // 1) Ficha se esconde completamente
                isEntering = false
                phaseProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                )
                // 2) Breve pausa escondida e troca o conteúdo para a notificação/ícone
                delay(85L)
                displayedState = targetState
                // 3) Ficha volta revelando a notificação
                isEntering = true
                phaseProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                )
            }

            val p = phaseProgress.value
            val rotAngle = if (isEntering) -88f * p * flipIntensity else 88f * p * flipIntensity
            Box(
                modifier = modifier.graphicsLayer {
                    rotationX = rotAngle
                    scaleX = 1f - 0.14f * p
                    scaleY = 1f - 0.22f * p
                    alpha = (1f - p * 1.15f).coerceIn(0f, 1f)
                    cameraDistance = 14f * density.density
                }
            ) {
                content(displayedState)
            }
        }
        TileNotificationAnimStyle.ZOOM_PULSE -> {
            var displayedState by remember { mutableStateOf(targetState) }
            val phaseProgress = remember { Animatable(0f) }

            LaunchedEffect(targetState) {
                if (displayedState == targetState && phaseProgress.value == 0f) return@LaunchedEffect
                phaseProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
                )
                delay(65L)
                displayedState = targetState
                phaseProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }

            val p = phaseProgress.value
            Box(
                modifier = modifier.graphicsLayer {
                    val s = (1f - 0.44f * p).coerceIn(0.45f, 1.05f)
                    scaleX = s
                    scaleY = s
                    alpha = (1f - p * 1.15f).coerceIn(0f, 1f)
                }
            ) {
                content(displayedState)
            }
        }
    }
}

@Composable
fun SunAndCloudArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(
            color = WeatherSunLime,
            radius = h * 0.42f,
            center = Offset(w * 0.44f, h * 0.42f)
        )
        drawCircle(
            color = Color(0xFFE6E8EF),
            radius = h * 0.30f,
            center = Offset(w * 0.56f, h * 0.72f)
        )
        drawCircle(
            color = Color(0xFFFDFEFF),
            radius = h * 0.26f,
            center = Offset(w * 0.74f, h * 0.78f)
        )
        drawRoundRect(
            color = Color(0xFFFDFEFF),
            topLeft = Offset(w * 0.34f, h * 0.66f),
            size = androidx.compose.ui.geometry.Size(w * 0.58f, h * 0.28f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(h * 0.2f, h * 0.2f)
        )
    }
}

/**
 * Centered floating Expanded Live Card with dimmed background scrim (matching Screenshot 2)
 * AND silky-smooth bidirectional 3D flip-in & flip-back return animation!
 */
@Composable
fun CenteredExpandedLiveCardOverlay(
    app: AppEntry,
    config: PinnedTileConfig,
    notifications: List<LiveNotification>,
    weatherState: WeatherUiState,
    musicState: MusicPlayerState,
    settings: LauncherSettings,
    clockText: String,
    battery: BatteryStatus,
    systemMetrics: SystemMetrics,
    recentCalls: List<CallLogItem>,
    hasCallLogPermission: Boolean,
    galleryPhotos: List<GalleryPhoto>,
    gameApps: List<AppEntry> = emptyList(),
    appLaunchStats: Map<String, GamePlayStat> = emptyMap(),
    onLaunchGameApp: (AppEntry) -> Unit = {},
    hasNotificationAccess: Boolean,
    initialDirection: Float,
    flipIntensity: Float,
    edgeDocked: Boolean,
    onDismissFinished: () -> Unit,
    onDoubleTapOpenApp: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onSendReply: (notificationKey: String, replyText: String) -> Unit,
    onOpenNotification: (LiveNotification) -> Unit,
    onMusicPlayPause: () -> Unit,
    onMusicNext: () -> Unit,
    onMusicPrevious: () -> Unit,
    onSelectMusicTrack: (Int) -> Unit,
    onToggleExternalMediaPlayPause: () -> Unit,
    onExternalMediaNext: () -> Unit,
    onExternalMediaPrevious: () -> Unit
) {
    val paletteId = config.paletteId ?: app.defaultPaletteId
    val (startColor, endColor) = resolveTileColors(paletteId)
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val accentFont = LocalLauncherAccentFont.current
    val useWhiteIcons = settings.iconTheme == LauncherIconTheme.WHITE_METRO

    val enterDir = if (initialDirection >= 0f) -84f else 84f
    val flipRotation = remember(app.packageName) { Animatable(enterDir) }
    val cardScale = remember(app.packageName) { Animatable(0.76f) }
    val cardAlpha = remember(app.packageName) { Animatable(0f) }
    val scrimAlpha = remember(app.packageName) { Animatable(0f) }
    var isClosing by remember(app.packageName) { mutableStateOf(false) }

    LaunchedEffect(app.packageName) {
        launch { scrimAlpha.animateTo(0.66f, tween(240, easing = FastOutSlowInEasing)) }
        launch { cardAlpha.animateTo(1f, tween(200)) }
        launch {
            cardScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            flipRotation.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    fun triggerSmoothReturn(exitDirection: Float = -enterDir) {
        if (isClosing) return
        isClosing = true
        scope.launch {
            launch { scrimAlpha.animateTo(0f, tween(240, easing = FastOutSlowInEasing)) }
            launch { cardAlpha.animateTo(0f, tween(220, easing = FastOutSlowInEasing)) }
            launch { cardScale.animateTo(0.74f, tween(240, easing = FastOutSlowInEasing)) }
            val job = launch { flipRotation.animateTo(exitDirection, tween(240, easing = FastOutSlowInEasing)) }
            job.join()
            onDismissFinished()
        }
    }

    BackHandler { triggerSmoothReturn() }

    var dragX by remember { mutableFloatStateOf(0f) }
    var selectedNotification by remember(app.packageName) { mutableStateOf<LiveNotification?>(null) }
    var replyMode by remember(app.packageName) { mutableStateOf(false) }
    var replyText by remember(app.packageName) { mutableStateOf("") }

    val cardBrush = if (app.builtInId == BuiltInAppId.WEATHER && paletteId == "sky") {
        Brush.verticalGradient(listOf(WeatherSkyStart, WeatherSkyMid, WeatherSkyEnd))
    } else {
        Brush.linearGradient(listOf(startColor, endColor))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimAlpha.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { triggerSmoothReturn() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .graphicsLayer {
                    rotationY = (flipRotation.value + dragX * 0.14f) * flipIntensity
                    translationX = dragX * 0.38f
                    scaleX = cardScale.value
                    scaleY = cardScale.value
                    alpha = cardAlpha.value
                    cameraDistance = 16f * density.density
                }
                .clip(RoundedCornerShape(if (edgeDocked) 18.dp else 26.dp))
                .background(cardBrush)
                .pointerInput(app.packageName) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (abs(dragX) > 65f) {
                                val dir = if (dragX > 0) 86f else -86f
                                triggerSmoothReturn(dir)
                            } else {
                                dragX = 0f
                            }
                        },
                        onDragCancel = { dragX = 0f },
                        onHorizontalDrag = { _, dragAmount -> dragX += dragAmount }
                    )
                }
                .pointerInput(app.packageName) {
                    detectTapGestures(
                        onTap = {
                            if (selectedNotification == null) triggerSmoothReturn()
                        },
                        onDoubleTap = { onDoubleTapOpenApp() }
                    )
                }
                .testTag("expanded_live_card_${app.packageName}")
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .alpha(0.18f)
            ) {
                TileAppVisual(app = app, sizeDp = 112, useWhiteIcons = useWhiteIcons)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                when (app.builtInId) {
                    BuiltInAppId.WEATHER -> ExpandedWeatherCardBody(weatherState = weatherState)
                    BuiltInAppId.MUSIC -> ExpandedMusicCardBody(
                        musicState = musicState,
                        onPlayPause = onMusicPlayPause,
                        onNext = onMusicNext,
                        onPrevious = onMusicPrevious,
                        onSelectTrack = onSelectMusicTrack,
                        onToggleExternalPlayPause = onToggleExternalMediaPlayPause,
                        onExternalNext = onExternalMediaNext,
                        onExternalPrevious = onExternalMediaPrevious
                    )
                    BuiltInAppId.CALL_LOG -> ExpandedCallLogCardBody(
                        recentCalls = recentCalls,
                        hasCallLogPermission = hasCallLogPermission,
                        notifications = notifications,
                        onClose = { triggerSmoothReturn() },
                        onOpenFullApp = onDoubleTapOpenApp
                    )
                    BuiltInAppId.SYSTEM -> ExpandedSystemCardBody(
                        battery = battery,
                        metrics = systemMetrics,
                        onClose = { triggerSmoothReturn() }
                    )
                    BuiltInAppId.CLOCK -> ExpandedClockCardBody(
                        clockText = clockText,
                        onClose = { triggerSmoothReturn() }
                    )
                    BuiltInAppId.NOTES -> ExpandedNotesCardBody(
                        onClose = { triggerSmoothReturn() },
                        onOpenNotes = onDoubleTapOpenApp
                    )
                    BuiltInAppId.GALLERY -> ExpandedGalleryCardBody(
                        photos = galleryPhotos,
                        onClose = { triggerSmoothReturn() },
                        onOpenGallery = onDoubleTapOpenApp
                    )
                    BuiltInAppId.GAMES -> ExpandedGamesCardBody(
                        games = gameApps,
                        stats = appLaunchStats,
                        useWhiteIcons = useWhiteIcons,
                        onLaunchGame = onLaunchGameApp,
                        onOpenGamesHub = onDoubleTapOpenApp,
                        onClose = { triggerSmoothReturn() }
                    )
                    BuiltInAppId.CALCULATOR -> ExpandedCalculatorCardBody(
                        onClose = { triggerSmoothReturn() },
                        onOpenCalc = onDoubleTapOpenApp
                    )
                    BuiltInAppId.SETTINGS -> ExpandedSettingsCardBody(
                        settings = settings,
                        hasNotificationAccess = hasNotificationAccess,
                        notifications = notifications,
                        onOpenNotificationSettings = onOpenNotificationSettings,
                        onClose = { triggerSmoothReturn() }
                    )
                    null -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "recentes",
                                fontFamily = accentFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 36.sp,
                                color = Color.White,
                                letterSpacing = (-1).sp
                            )
                            IconButton(
                                onClick = { triggerSmoothReturn() },
                                modifier = Modifier.testTag("close_expanded_card_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Fechar cartão",
                                    tint = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (selectedNotification != null) {
                            val activeNotif = selectedNotification!!
                            NotificationInlineActionBox(
                                notification = activeNotif,
                                replyMode = replyMode,
                                replyText = replyText,
                                onReplyTextChange = { replyText = it },
                                onEnterReplyMode = { replyMode = true },
                                onSendReply = {
                                    onSendReply(activeNotif.key, replyText)
                                    replyText = ""
                                    replyMode = false
                                    selectedNotification = null
                                },
                                onOpenNotification = {
                                    onOpenNotification(activeNotif)
                                    selectedNotification = null
                                },
                                onOpenApp = onDoubleTapOpenApp,
                                onCancel = {
                                    replyMode = false
                                    selectedNotification = null
                                }
                            )
                        } else if (notifications.isNotEmpty()) {
                            val stripPalettes = listOf(
                                listOf(RoyalBlueStart, Color(0xFF4F8FFF)),
                                listOf(Color(0xFFC826FF), PinkMagentaStart),
                                listOf(WhatsAppGreenEnd, WhatsAppGreenStart),
                                listOf(SettingsIndigoStart, Color(0xFF7B61FF))
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                notifications.take(4).forEachIndexed { idx, notif ->
                                    val stripColors = stripPalettes[idx % stripPalettes.size]
                                    NotificationStripRow(
                                        notification = notif,
                                        colors = stripColors,
                                        onClick = {
                                            selectedNotification = notif
                                            replyMode = false
                                            replyText = ""
                                        }
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.Black.copy(alpha = 0.22f))
                                    .padding(16.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (hasNotificationAccess) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                            contentDescription = null,
                                            tint = Color.White
                                        )
                                        Text(
                                            text = if (hasNotificationAccess) {
                                                "nenhuma notificação recente de ${app.label}."
                                            } else {
                                                "acesso às notificações desativado"
                                            },
                                            fontFamily = accentFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color.White
                                        )
                                    }
                                    if (!hasNotificationAccess) {
                                        Text(
                                            text = "Ative nas configurações do sistema para ver mensagens reais e responder direto neste cartão.",
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                        Button(
                                            onClick = onOpenNotificationSettings,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color.White,
                                                contentColor = Color.Black
                                            ),
                                            modifier = Modifier.testTag("enable_notifications_inline_btn")
                                        ) {
                                            Text(
                                                "Ativar notificações",
                                                fontFamily = accentFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val footerPrimary = when (app.builtInId) {
                        null -> "são as mensagens recentes."
                        BuiltInAppId.CALL_LOG -> "registros recentes de ligações."
                        BuiltInAppId.MUSIC -> "controle rápido de músicas."
                        BuiltInAppId.SYSTEM -> "memória, bateria e armazenamento."
                        BuiltInAppId.GALLERY -> "resumo rápido da sua galeria."
                        BuiltInAppId.GAMES -> "seus jogos e mais jogados."
                        BuiltInAppId.NOTES -> "suas anotações offline."
                        BuiltInAppId.WEATHER -> "previsão do tempo em tempo real."
                        else -> "cartão rápido de ${app.label.lowercase()}."
                    }
                    Text(
                        text = footerPrimary,
                        fontFamily = accentFont,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.94f)
                    )
                    Text(
                        text = "clique 2 vezes pra abrir app.",
                        fontFamily = accentFont,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationStripRow(
    notification: LiveNotification,
    colors: List<Color>,
    onClick: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.horizontalGradient(colors))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("notif_strip_${notification.key}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = notification.title,
                fontFamily = accentFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = notification.message,
                fontFamily = accentFont,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End
            )
        }

        val pic: Bitmap? = notification.pictureBitmap
        if (pic != null) {
            Spacer(modifier = Modifier.width(10.dp))
            Image(
                bitmap = pic.asImageBitmap(),
                contentDescription = "Mídia da notificação",
                modifier = Modifier
                    .size(width = 72.dp, height = 48.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun NotificationInlineActionBox(
    notification: LiveNotification,
    replyMode: Boolean,
    replyText: String,
    onReplyTextChange: (String) -> Unit,
    onEnterReplyMode: () -> Unit,
    onSendReply: () -> Unit,
    onOpenNotification: () -> Unit,
    onOpenApp: () -> Unit,
    onCancel: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black.copy(alpha = 0.34f))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = notification.title,
                        fontFamily = accentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    Text(
                        text = notification.message,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onCancel) {
                    Icon(Icons.Rounded.Close, contentDescription = "Fechar ação", tint = Color.White)
                }
            }

            if (replyMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = onReplyTextChange,
                        placeholder = {
                            Text(
                                "digite sua resposta...",
                                fontFamily = accentFont,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_reply_input")
                    )
                    Button(
                        onClick = onSendReply,
                        enabled = replyText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        modifier = Modifier.testTag("quick_reply_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar")
                    }
                }
            } else {
                Text(
                    text = "O que você deseja fazer?",
                    fontFamily = accentFont,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (notification.canReply) {
                        Button(
                            onClick = onEnterReplyMode,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("notif_action_reply_btn"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                notification.replyLabel,
                                fontFamily = accentFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = if (notification.hasPendingIntent) onOpenNotification else onOpenApp,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("notif_action_open_btn"),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (notification.hasPendingIntent) "Abrir alerta" else "Abrir app",
                            fontFamily = accentFont,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedMusicCardBody(
    musicState: MusicPlayerState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSelectTrack: (Int) -> Unit,
    onToggleExternalPlayPause: () -> Unit,
    onExternalNext: () -> Unit,
    onExternalPrevious: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val ext = musicState.externalMedia
    val totalCards = (if (ext != null) 1 else 0) + musicState.tracks.size
    val initialPage = if (ext != null && ext.isPlaying) {
        0
    } else {
        (if (ext != null) 1 else 0) + musicState.currentIndex.coerceIn(0, (musicState.tracks.size - 1).coerceAtLeast(0))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "música",
                fontFamily = accentFont,
                fontSize = 34.sp,
                color = Color.White,
                letterSpacing = (-1).sp
            )
            Text(
                text = "arraste os álbuns",
                fontFamily = accentFont,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.75f)
            )
        }

        if (totalCards <= 0) {
            Text(
                text = "Player TileCard pronto para tocar.",
                fontFamily = displayFont,
                fontSize = 16.sp,
                color = Color.White
            )
        } else {
            val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { totalCards })
            HorizontalPager(
                state = pagerState,
                pageSpacing = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val isExtCard = ext != null && page == 0
                val trackIdx = if (ext != null) page - 1 else page
                val track = musicState.tracks.getOrNull(trackIdx)
                val title = if (isExtCard) ext!!.title else track?.title ?: "Faixa"
                val subtitle = if (isExtCard) "${ext!!.artist} • ${ext.appPackage.substringAfterLast('.')}" else track?.artist ?: "TileCard"
                val isPlaying = if (isExtCard) ext!!.isPlaying else (musicState.isPlaying && musicState.currentIndex == trackIdx)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black.copy(alpha = 0.22f))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Album, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontFamily = displayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitle,
                                fontFamily = accentFont,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (isExtCard) onExternalPrevious() else onPrevious() },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color.White)
                        }
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable {
                                    if (isExtCard) {
                                        onToggleExternalPlayPause()
                                    } else if (musicState.currentIndex != trackIdx && trackIdx >= 0) {
                                        onSelectTrack(trackIdx)
                                    } else {
                                        onPlayPause()
                                    }
                                }
                                .testTag("expanded_music_play_pause"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pausar" else "Tocar",
                                tint = Color(0xFF8E2DE2),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        IconButton(
                            onClick = { if (isExtCard) onExternalNext() else onNext() },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedCallLogCardBody(
    recentCalls: List<CallLogItem>,
    hasCallLogPermission: Boolean,
    notifications: List<LiveNotification>,
    onClose: () -> Unit,
    onOpenFullApp: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ligações",
                fontFamily = accentFont,
                fontSize = 34.sp,
                color = Color.White,
                letterSpacing = (-1).sp
            )
            IconButton(onClick = onClose, modifier = Modifier.testTag("close_expanded_card_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Fechar cartão", tint = Color.White.copy(alpha = 0.85f))
            }
        }

        if (recentCalls.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                recentCalls.take(4).forEach { call ->
                    val dirIcon = when (call.direction) {
                        CallDirection.MISSED, CallDirection.REJECTED -> Icons.AutoMirrored.Rounded.CallMissed
                        CallDirection.OUTGOING -> Icons.AutoMirrored.Rounded.CallMade
                        else -> Icons.AutoMirrored.Rounded.CallReceived
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.24f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(dirIcon, contentDescription = call.direction.label, tint = Color.White, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = call.displayName,
                                    fontFamily = displayFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${call.direction.label} • ${call.formattedDuration}",
                                    fontFamily = accentFont,
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                        Text(
                            text = call.formattedDate,
                            fontFamily = accentFont,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.24f))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (hasCallLogPermission) Icons.Rounded.Call else Icons.Rounded.PhoneDisabled,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Text(
                            text = if (hasCallLogPermission) {
                                "Nenhuma ligação registrada recentemente."
                            } else {
                                "Permissão de ligações pendente"
                            },
                            fontFamily = accentFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                    Text(
                        text = if (notifications.isNotEmpty()) {
                            "${notifications.size} alerta(s) de chamada recente."
                        } else if (!hasCallLogPermission) {
                            "Abra o app Registros de telefone (clique 2x) para liberar e ver o histórico."
                        } else {
                            "Suas ligações recebidas, efetuadas e perdidas aparecerão aqui."
                        },
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                    if (!hasCallLogPermission) {
                        Button(
                            onClick = onOpenFullApp,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                        ) {
                            Text("Abrir registros", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedSystemCardBody(
    battery: BatteryStatus,
    metrics: SystemMetrics,
    onClose: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "sistema",
                fontFamily = accentFont,
                fontSize = 34.sp,
                color = Color.White,
                letterSpacing = (-1).sp
            )
            IconButton(onClick = onClose, modifier = Modifier.testTag("close_expanded_card_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Fechar cartão", tint = Color.White.copy(alpha = 0.85f))
            }
        }

        // RAM card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.24f))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Memory, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("memória ram", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                    }
                    Text(
                        text = if (metrics.isAvailable) {
                            String.format(Locale.US, "%.1f / %.1f GB (%d%%)", metrics.ramUsedGb, metrics.ramTotalGb, metrics.ramPercent)
                        } else {
                            "Indisponível no momento"
                        },
                        fontFamily = accentFont,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                if (metrics.isAvailable) {
                    LinearProgressIndicator(
                        progress = { (metrics.ramPercent / 100f).coerceIn(0f, 1f) },
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.24f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }
        }

        // Storage & Battery row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.24f))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Storage, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("armazenamento", fontFamily = accentFont, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                    Text(
                        text = if (metrics.storageTotalGb > 0) "${metrics.storageFreeGb} GB livres" else "Ativo",
                        fontFamily = displayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    if (metrics.storageTotalGb > 0) {
                        Text(
                            text = "de ${metrics.storageTotalGb} GB (${metrics.storagePercent}% uso)",
                            fontFamily = accentFont,
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.24f))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("bateria", fontFamily = accentFont, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                    Text(
                        text = "${battery.percent}%",
                        fontFamily = displayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                    Text(
                        text = "${if (battery.isCharging) "Carregando" else battery.healthLabel} • ${battery.temperatureCelsius}°C",
                        fontFamily = accentFont,
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandedClockCardBody(
    clockText: String,
    onClose: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val dateStr = remember {
        SimpleDateFormat("EEEE, dd 'de' MMMM", Locale("pt", "BR")).format(Date())
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "relógio",
                fontFamily = accentFont,
                fontSize = 34.sp,
                color = Color.White,
                letterSpacing = (-1).sp
            )
            IconButton(onClick = onClose, modifier = Modifier.testTag("close_expanded_card_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Fechar cartão", tint = Color.White.copy(alpha = 0.85f))
            }
        }
        Text(
            text = clockText,
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 54.sp,
            lineHeight = 56.sp,
            color = Color.White
        )
        Text(
            text = dateStr,
            fontFamily = accentFont,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.88f)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(alpha = 0.22f))
                .padding(12.dp)
        ) {
            Text(
                text = "Inclui fuso horário mundial, modo foco e cronômetro dentro do cartão.",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.86f)
            )
        }
    }
}

@Composable
private fun ExpandedNotesCardBody(
    onClose: () -> Unit,
    onOpenNotes: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "notas",
                fontFamily = accentFont,
                fontSize = 34.sp,
                color = Color.White,
                letterSpacing = (-1).sp
            )
            IconButton(onClick = onClose, modifier = Modifier.testTag("close_expanded_card_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Fechar cartão", tint = Color.White.copy(alpha = 0.85f))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.22f))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Suas anotações offline",
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Text(
                    text = "Crie cartões coloridos, fixe lembretes no topo e acesse tudo instantaneamente sem precisar de login.",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.86f)
                )
                Button(
                    onClick = onOpenNotes,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                ) {
                    Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Abrir notas", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ExpandedGalleryCardBody(
    photos: List<GalleryPhoto>,
    onClose: () -> Unit,
    onOpenGallery: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "galeria",
                fontFamily = accentFont,
                fontSize = 34.sp,
                color = Color.White,
                letterSpacing = (-1).sp
            )
            IconButton(onClick = onClose, modifier = Modifier.testTag("close_expanded_card_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Fechar cartão", tint = Color.White.copy(alpha = 0.85f))
            }
        }

        if (photos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.22f))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Nenhuma foto adicionada ainda",
                        fontFamily = displayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Adicione fotos do seu aparelho para visualizar os cartões recentes aqui.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                    Button(
                        onClick = onOpenGallery,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                    ) {
                        Text("Escolher fotos", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        } else {
            val favCount = photos.count { it.isFavorite }
            Text(
                text = "${photos.size} ${if (photos.size == 1) "foto salva" else "fotos salvas"} • $favCount favorita(s)",
                fontFamily = accentFont,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.88f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                photos.take(3).forEach { photo ->
                    val bmp = rememberGalleryImageBitmap(photo, 360)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .clickable(onClick = onOpenGallery)
                    ) {
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = photo.caption,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedGamesCardBody(
    games: List<AppEntry>,
    stats: Map<String, GamePlayStat>,
    useWhiteIcons: Boolean,
    onLaunchGame: (AppEntry) -> Unit,
    onOpenGamesHub: () -> Unit,
    onClose: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val topGames = remember(games, stats) {
        games.sortedByDescending { stats[it.packageName]?.playCount ?: 0 }.take(3)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "jogos",
                fontFamily = accentFont,
                fontSize = 34.sp,
                color = Color.White,
                letterSpacing = (-1).sp
            )
            IconButton(onClick = onClose, modifier = Modifier.testTag("close_expanded_card_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Fechar cartão", tint = Color.White.copy(alpha = 0.85f))
            }
        }

        if (topGames.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.24f))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Nenhum jogo adicionado ainda",
                        fontFamily = displayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    Button(
                        onClick = onOpenGamesHub,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                    ) {
                        Text("Abrir Jogos", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        } else {
            topGames.forEach { game ->
                val plays = stats[game.packageName]?.playCount ?: 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.24f))
                        .clickable { onLaunchGame(game) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TileAppVisual(app = game, sizeDp = 34, useWhiteIcons = useWhiteIcons)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = game.label,
                            fontFamily = displayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (plays > 0) "${plays}x jogado" else "Toque para abrir",
                            fontFamily = accentFont,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Jogar", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun ExpandedCalculatorCardBody(
    onClose: () -> Unit,
    onOpenCalc: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "calculadora",
                fontFamily = accentFont,
                fontSize = 32.sp,
                color = Color.White,
                letterSpacing = (-1).sp
            )
            IconButton(onClick = onClose, modifier = Modifier.testTag("close_expanded_card_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Fechar cartão", tint = Color.White.copy(alpha = 0.85f))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.22f))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Cálculos e histórico instantâneos",
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Text(
                    text = "Toque abaixo ou clique 2 vezes para abrir a calculadora completa com histórico.",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.86f)
                )
                Button(
                    onClick = onOpenCalc,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                ) {
                    Text("Abrir calculadora", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ExpandedSettingsCardBody(
    settings: LauncherSettings,
    hasNotificationAccess: Boolean,
    notifications: List<LiveNotification>,
    onOpenNotificationSettings: () -> Unit,
    onClose: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ajustes",
                fontFamily = accentFont,
                fontSize = 34.sp,
                color = Color.White,
                letterSpacing = (-1).sp
            )
            IconButton(onClick = onClose, modifier = Modifier.testTag("close_expanded_card_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Fechar cartão", tint = Color.White.copy(alpha = 0.85f))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.24f))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Tema: ${settings.themeMode.label} • Fonte: ${settings.fontStyle.label}",
                    fontFamily = accentFont,
                    fontSize = 12.sp,
                    color = Color.White
                )
                Text(
                    text = "Ícones: ${settings.iconTheme.label}",
                    fontFamily = accentFont,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Text(
                    text = if (hasNotificationAccess) {
                        "Notificações ao vivo ativas (${notifications.size} neste tile)"
                    } else {
                        "Notificações ao vivo aguardando permissão"
                    },
                    fontFamily = accentFont,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
                if (!hasNotificationAccess) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onOpenNotificationSettings,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                    ) {
                        Text("Ativar notificações", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedWeatherCardBody(weatherState: WeatherUiState) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val data: WeatherData? = (weatherState as? WeatherUiState.Success)?.data
    val city = data?.cityName?.lowercase() ?: "igarassu"
    val temp = data?.tempCelsius?.toString() ?: "--"
    val feels = data?.apparentTemp?.toString() ?: "--"
    val condition = data?.conditionText ?: "Carregando previsão..."

    Box(modifier = Modifier.fillMaxWidth()) {
        SunAndCloudArt(
            modifier = Modifier
                .size(width = 165.dp, height = 115.dp)
                .align(Alignment.CenterEnd)
                .offset(x = 8.dp)
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = city,
                fontFamily = accentFont,
                fontSize = 36.sp,
                color = Color.White,
                letterSpacing = (-1).sp
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "${temp}°",
                    fontFamily = displayFont,
                    fontSize = 62.sp,
                    lineHeight = 62.sp,
                    color = Color.White.copy(alpha = 0.92f)
                )
                Text(
                    text = "graus",
                    fontFamily = displayFont,
                    fontSize = 22.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(bottom = 10.dp, start = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = condition,
                    fontFamily = displayFont,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "sensação de ${feels}°",
                    fontFamily = displayFont,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val hours = data?.hourly?.take(4).orEmpty()
                if (hours.isEmpty()) {
                    listOf("12:00", "13:00", "14:00").forEach { label ->
                        HourlyCircleBadge(time = label, temp = null)
                    }
                } else {
                    hours.forEach { hr ->
                        HourlyCircleBadge(time = hr.timeLabel, temp = "${hr.tempCelsius}°")
                    }
                }
            }
        }
    }
}

@Composable
private fun HourlyCircleBadge(time: String, temp: String?) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(WeatherSunLime),
            contentAlignment = Alignment.Center
        ) {
            if (temp != null) {
                Text(
                    text = temp,
                    fontFamily = accentFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = Color(0xFF1F2405)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = time,
            fontFamily = displayFont,
            fontSize = 12.sp,
            color = Color.White
        )
    }
}

@Composable
fun TileCustomizationDialog(
    app: AppEntry,
    config: PinnedTileConfig,
    isFolder: Boolean = false,
    onDismiss: () -> Unit,
    onSelectPalette: (String) -> Unit,
    onToggleWide: () -> Unit,
    onMoveEarlier: () -> Unit,
    onMoveLater: () -> Unit,
    onUnpin: () -> Unit,
    onEditFolderApps: (() -> Unit)? = null,
    onCreateFolderFromHere: (() -> Unit)? = null,
    onOpenAppInfo: (() -> Unit)? = null,
    onUninstallApp: (() -> Unit)? = null
) {
    val activePalette = config.paletteId ?: app.defaultPaletteId
    val accentFont = LocalLauncherAccentFont.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = app.label.lowercase(),
                        fontFamily = accentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Fechar")
                    }
                }

                Text(
                    text = if (isFolder) "cor da pasta" else "cor do live tile",
                    fontFamily = accentFont,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TilePalettes.forEach { preset ->
                        val selected = preset.id == activePalette
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(preset.start, preset.end)))
                                .then(
                                    if (selected) Modifier.border(2.5.dp, Color.White, RoundedCornerShape(14.dp))
                                    else Modifier
                                )
                                .clickable { onSelectPalette(preset.id) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onMoveEarlier,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Subir", fontFamily = accentFont, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onMoveLater,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Descer", fontFamily = accentFont, fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onToggleWide,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (config.isWide) "Tile 1x1" else "Tile Largo",
                            fontFamily = accentFont,
                            fontSize = 12.sp
                        )
                    }
                    TextButton(
                        onClick = {
                            onUnpin()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isFolder) "Excluir" else "Desafixar", fontFamily = accentFont, fontSize = 12.sp)
                    }
                }

                if (isFolder && onEditFolderApps != null) {
                    OutlinedButton(
                        onClick = onEditFolderApps,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Editar nome e apps da pasta", fontFamily = accentFont, fontSize = 12.sp)
                    }
                } else if (!isFolder && onCreateFolderFromHere != null) {
                    OutlinedButton(
                        onClick = onCreateFolderFromHere,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Criar nova pasta de apps", fontFamily = accentFont, fontSize = 12.sp)
                    }
                }

                if (!isFolder && !app.isBuiltIn && (onOpenAppInfo != null || onUninstallApp != null)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onOpenAppInfo != null) {
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onOpenAppInfo()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Info", fontFamily = accentFont, fontSize = 12.sp)
                            }
                        }
                        if (onUninstallApp != null) {
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onUninstallApp()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Desinstalar", fontFamily = accentFont, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
