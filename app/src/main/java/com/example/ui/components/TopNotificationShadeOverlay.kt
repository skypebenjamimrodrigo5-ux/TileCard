package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.MusicPlayerState
import com.example.model.AppEntry
import com.example.model.LiveNotification
import com.example.model.resolveTileColors
import com.example.ui.theme.BatteryGreenPill
import com.example.ui.theme.LocalLauncherAccentFont
import com.example.ui.theme.LocalLauncherDisplayFont
import com.example.ui.theme.MusicVioletEnd
import com.example.ui.theme.MusicVioletStart
import com.example.ui.theme.PinkMagentaStart
import com.example.ui.theme.RoyalBlueStart
import com.example.ui.theme.SettingsIndigoEnd
import com.example.ui.theme.SettingsIndigoStart
import com.example.ui.theme.WhatsAppGreenEnd
import com.example.ui.theme.WhatsAppGreenStart
import com.example.ui.viewmodel.BatteryStatus
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun TopNotificationShadeOverlay(
    battery: BatteryStatus,
    clockText: String,
    notifications: List<LiveNotification>,
    appsByPackage: Map<String, AppEntry>,
    musicState: MusicPlayerState,
    hasNotificationAccess: Boolean,
    useWhiteIcons: Boolean,
    flipIntensity: Float,
    onDismissFinished: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenMusicApp: () -> Unit,
    onSelectMusicTrack: (Int) -> Unit,
    onToggleMusicPlayPause: () -> Unit,
    onNextMusicTrack: () -> Unit,
    onPrevMusicTrack: () -> Unit,
    onToggleExternalPlayPause: () -> Unit,
    onExternalNext: () -> Unit,
    onExternalPrev: () -> Unit,
    onSendReply: (notificationKey: String, replyText: String) -> Unit,
    onOpenNotification: (LiveNotification) -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val shadeFlipX = remember { Animatable(-46f) }
    val shadeScale = remember { Animatable(0.88f) }
    val shadeAlpha = remember { Animatable(0f) }
    val scrimAlpha = remember { Animatable(0f) }
    var isClosing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch { scrimAlpha.animateTo(0.72f, tween(240, easing = FastOutSlowInEasing)) }
        launch { shadeAlpha.animateTo(1f, tween(200)) }
        launch {
            shadeScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            shadeFlipX.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    fun closeSmoothly() {
        if (isClosing) return
        isClosing = true
        scope.launch {
            launch { scrimAlpha.animateTo(0f, tween(220, easing = FastOutSlowInEasing)) }
            launch { shadeAlpha.animateTo(0f, tween(200, easing = FastOutSlowInEasing)) }
            launch { shadeScale.animateTo(0.86f, tween(220, easing = FastOutSlowInEasing)) }
            val job = launch { shadeFlipX.animateTo(-48f, tween(220, easing = FastOutSlowInEasing)) }
            job.join()
            onDismissFinished()
        }
    }

    BackHandler { closeSmoothly() }

    var dragUpOffset by remember { mutableFloatStateOf(0f) }
    var activeReplyNotifKey by remember { mutableStateOf<String?>(null) }
    var replyText by remember { mutableStateOf("") }

    val dateStr = remember {
        SimpleDateFormat("EEEE, dd 'de' MMMM", Locale("pt", "BR")).format(Date())
    }

    val hasExternalMedia = musicState.externalMedia != null
    val isAnyMusicPlaying = musicState.isPlaying || (musicState.externalMedia?.isPlaying == true)
    val showMusicDeck = isAnyMusicPlaying || musicState.currentTrack != null || hasExternalMedia

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimAlpha.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { closeSmoothly() }
            .testTag("top_notification_shade_overlay"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 0f)
                    rotationX = shadeFlipX.value * flipIntensity
                    translationY = (dragUpOffset * 0.45f).coerceAtMost(0f)
                    scaleX = shadeScale.value
                    scaleY = shadeScale.value
                    alpha = shadeAlpha.value
                    cameraDistance = 16f * density.density
                }
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1F2330), Color(0xFF14161E))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(28.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* consume clicks inside shade */ }
                .padding(18.dp)
        ) {
            // Top summary: Clock, Date, Battery %, Total Notifications Count, Settings & Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = clockText,
                        fontFamily = displayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        lineHeight = 38.sp,
                        color = Color.White
                    )
                    Text(
                        text = dateStr,
                        fontFamily = accentFont,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                when {
                                    battery.percent <= 15 -> Color(0xFFD92D20)
                                    battery.percent <= 30 -> Color(0xFFEAAA08)
                                    else -> BatteryGreenPill
                                }
                            )
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (battery.isCharging) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = "Carregando",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "${battery.percent}%",
                                fontFamily = accentFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            closeSmoothly()
                            onOpenSettings()
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Ajustes", tint = Color.White, modifier = Modifier.size(18.dp))
                    }

                    IconButton(
                        onClick = { closeSmoothly() },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .testTag("close_top_shade_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Fechar painel", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Swipeable Music & Albums Card Deck inside the shade
            if (showMusicDeck) {
                ShadeMusicAlbumsCardDeck(
                    musicState = musicState,
                    appsByPackage = appsByPackage,
                    onOpenMusicApp = {
                        closeSmoothly()
                        onOpenMusicApp()
                    },
                    onSelectTrack = onSelectMusicTrack,
                    onTogglePlayPause = onToggleMusicPlayPause,
                    onNextTrack = onNextMusicTrack,
                    onPrevTrack = onPrevMusicTrack,
                    onToggleExternalPlayPause = onToggleExternalPlayPause,
                    onExternalNext = onExternalNext,
                    onExternalPrev = onExternalPrev
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Total notifications header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (notifications.isNotEmpty()) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (notifications.isEmpty()) {
                            "notificações (0)"
                        } else {
                            "notificações totais (${notifications.size})"
                        },
                        fontFamily = accentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }

                if (!hasNotificationAccess) {
                    Text(
                        text = "ativar acesso",
                        fontFamily = accentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = PinkMagentaStart,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenNotificationSettings)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Notifications list
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                if (notifications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (hasNotificationAccess) {
                                    "Nenhuma notificação no momento."
                                } else {
                                    "Ative o acesso às notificações para listar aqui todas as mensagens e alertas do aparelho."
                                },
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            if (!hasNotificationAccess) {
                                Button(
                                    onClick = onOpenNotificationSettings,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color.Black
                                    )
                                ) {
                                    Text("Permitir notificações", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                } else {
                    val stripPalettes = listOf(
                        listOf(RoyalBlueStart, Color(0xFF3B82F6)),
                        listOf(Color(0xFFC826FF), PinkMagentaStart),
                        listOf(WhatsAppGreenEnd, WhatsAppGreenStart),
                        listOf(SettingsIndigoStart, SettingsIndigoEnd)
                    )
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(notifications, key = { _, n -> n.key }) { idx, notif ->
                            val app = appsByPackage[notif.packageName]
                            val paletteColors = app?.defaultPaletteId?.let {
                                val (s, e) = resolveTileColors(it)
                                listOf(s, e)
                            } ?: stripPalettes[idx % stripPalettes.size]

                            ShadeNotificationCard(
                                notification = notif,
                                app = app,
                                useWhiteIcons = useWhiteIcons,
                                gradientColors = paletteColors,
                                isReplying = activeReplyNotifKey == notif.key,
                                replyText = replyText,
                                onReplyTextChange = { replyText = it },
                                onToggleReply = {
                                    if (activeReplyNotifKey == notif.key) {
                                        activeReplyNotifKey = null
                                    } else {
                                        activeReplyNotifKey = notif.key
                                        replyText = ""
                                    }
                                },
                                onSendReply = {
                                    onSendReply(notif.key, replyText)
                                    replyText = ""
                                    activeReplyNotifKey = null
                                },
                                onOpen = {
                                    closeSmoothly()
                                    onOpenNotification(notif)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Drag up handle bar to close shade smoothly
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (dragUpOffset < -28f) closeSmoothly()
                                dragUpOffset = 0f
                            },
                            onDragCancel = { dragUpOffset = 0f },
                            onVerticalDrag = { _, dragAmount -> dragUpOffset += dragAmount }
                        )
                    }
                    .clickable { closeSmoothly() }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.45f))
                )
            }
        }
    }
}

@Composable
private fun ShadeMusicAlbumsCardDeck(
    musicState: MusicPlayerState,
    appsByPackage: Map<String, AppEntry>,
    onOpenMusicApp: () -> Unit,
    onSelectTrack: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onToggleExternalPlayPause: () -> Unit,
    onExternalNext: () -> Unit,
    onExternalPrev: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val density = LocalDensity.current

    val ext = musicState.externalMedia
    val totalCards = (if (ext != null) 1 else 0) + musicState.tracks.size
    if (totalCards <= 0) return

    val initialPage = if (ext != null && ext.isPlaying) {
        0
    } else {
        (if (ext != null) 1 else 0) + musicState.currentIndex.coerceIn(0, (musicState.tracks.size - 1).coerceAtLeast(0))
    }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { totalCards })

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MusicVioletStart, modifier = Modifier.size(16.dp))
                Text(
                    text = "música & álbuns (arraste pro lado)",
                    fontFamily = accentFont,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
            Text(
                text = "abrir player",
                fontFamily = accentFont,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenMusicApp)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(end = 26.dp),
            pageSpacing = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val isExtCard = ext != null && page == 0
            val trackIdx = if (ext != null) page - 1 else page
            val track = musicState.tracks.getOrNull(trackIdx)

            val cardTitle = if (isExtCard) ext!!.title else track?.title ?: "Música"
            val extLabel = if (isExtCard) {
                appsByPackage[ext!!.appPackage]?.label ?: ext.appPackage.substringAfterLast('.')
            } else {
                ""
            }
            val cardSubtitle = if (isExtCard) "${ext!!.artist} • $extLabel" else track?.artist ?: "TileCard Studio"
            val isCardPlaying = if (isExtCard) ext!!.isPlaying else (musicState.isPlaying && musicState.currentIndex == trackIdx)

            val albumPalette = listOf(
                listOf(MusicVioletStart, MusicVioletEnd),
                listOf(Color(0xFF4F46E5), Color(0xFF06B6D4)),
                listOf(Color(0xFFDB2777), Color(0xFF9333EA)),
                listOf(Color(0xFF059669), Color(0xFF0D9488)),
                listOf(Color(0xFFEA580C), Color(0xFFDC2626))
            )[page % 5]

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationY = offset * -16f
                        scaleY = 1f - (abs(offset) * 0.05f).coerceAtMost(0.08f)
                        cameraDistance = 14f * density.density
                    }
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(albumPalette))
                    .clickable {
                        if (!isExtCard && trackIdx >= 0 && musicState.currentIndex != trackIdx) {
                            onSelectTrack(trackIdx)
                        } else {
                            onOpenMusicApp()
                        }
                    }
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Album,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cardTitle,
                                fontFamily = displayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = cardSubtitle,
                                fontFamily = accentFont,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (isExtCard) onExternalPrev() else onPrevTrack()
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color.White)
                        }
                        IconButton(
                            onClick = {
                                if (isExtCard) {
                                    onToggleExternalPlayPause()
                                } else if (musicState.currentIndex != trackIdx && trackIdx >= 0) {
                                    onSelectTrack(trackIdx)
                                } else {
                                    onTogglePlayPause()
                                }
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        ) {
                            Icon(
                                imageVector = if (isCardPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isCardPlaying) "Pausar" else "Tocar",
                                tint = albumPalette.last()
                            )
                        }
                        IconButton(
                            onClick = {
                                if (isExtCard) onExternalNext() else onNextTrack()
                            },
                            modifier = Modifier.size(34.dp)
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
private fun ShadeNotificationCard(
    notification: LiveNotification,
    app: AppEntry?,
    useWhiteIcons: Boolean,
    gradientColors: List<Color>,
    isReplying: Boolean,
    replyText: String,
    onReplyTextChange: (String) -> Unit,
    onToggleReply: () -> Unit,
    onSendReply: () -> Unit,
    onOpen: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val timeStr = remember(notification.timestampMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(notification.timestampMillis))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(gradientColors))
            .clickable(onClick = onOpen)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (app != null) {
                    TileAppVisual(app = app, sizeDp = 32, useWhiteIcons = useWhiteIcons)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${notification.appLabel} • ${notification.title}",
                            fontFamily = accentFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = timeStr,
                            fontFamily = accentFont,
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Text(
                        text = notification.message,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (isReplying) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = onReplyTextChange,
                    placeholder = { Text("Responder rápido...", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onSendReply,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar", tint = Color.Black)
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (notification.canReply) {
                    OutlinedButton(
                        onClick = onToggleReply,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(notification.replyLabel, fontFamily = accentFont, fontSize = 11.sp)
                    }
                }
                OutlinedButton(
                    onClick = onOpen,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Abrir", fontFamily = accentFont, fontSize = 11.sp)
                }
            }
        }
    }
}
