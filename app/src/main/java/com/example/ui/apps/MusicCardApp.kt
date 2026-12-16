package com.example.ui.apps

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.MusicPlayerState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MusicVioletEnd
import com.example.ui.theme.MusicVioletStart
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun MusicCardApp(
    musicState: MusicPlayerState,
    hasNotificationAccess: Boolean,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSelectTrack: (Int) -> Unit,
    onSeek: (Long) -> Unit,
    onAddLocalAudio: (List<Uri>) -> Unit,
    onConnectMusicFolder: (Uri) -> Unit,
    onDisconnectMusicFolder: (String) -> Unit,
    onRefreshLibrary: () -> Unit,
    onExternalPlayPause: () -> Unit,
    onExternalNext: () -> Unit,
    onExternalPrevious: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onAddLocalAudio(uris)
    }

    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) onConnectMusicFolder(treeUri)
    }

    LaunchedEffect(Unit) {
        onRefreshLibrary()
    }

    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val tabs = listOf("tocando", "biblioteca", "sistema")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MusicVioletStart, Color(0xFF9C1F78), MusicVioletEnd)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("music_app_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("music_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "música",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { folderLauncher.launch(null) },
                        modifier = Modifier.testTag("music_connect_folder_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CreateNewFolder,
                            contentDescription = "Conectar pasta de músicas",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = { pickerLauncher.launch(arrayOf("audio/*")) },
                        modifier = Modifier.testTag("music_add_files_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Adicionar músicas do aparelho",
                            tint = Color.White
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val selected = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.2f))
                            .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selected) MusicVioletStart else Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                pageSpacing = 14.dp,
                modifier = Modifier.weight(1f)
            ) { page ->
                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 18.dp)
                        .graphicsLayer {
                            rotationY = pageOffset * -22f
                            cameraDistance = 16f * density.density
                        }
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.Black.copy(alpha = 0.24f))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(28.dp))
                        .padding(22.dp)
                ) {
                    when (page) {
                        0 -> NowPlayingCard(
                            state = musicState,
                            onTogglePlayPause = onTogglePlayPause,
                            onNext = onNext,
                            onPrevious = onPrevious,
                            onSeek = onSeek
                        )
                        1 -> LibraryTracksCard(
                            state = musicState,
                            onSelectTrack = { idx ->
                                onSelectTrack(idx)
                                scope.launch { pagerState.animateScrollToPage(0) }
                            },
                            onPickLocal = { pickerLauncher.launch(arrayOf("audio/*")) },
                            onConnectFolder = { folderLauncher.launch(null) },
                            onDisconnectFolder = onDisconnectMusicFolder,
                            onRefreshLibrary = onRefreshLibrary
                        )
                        else -> ExternalMediaControlCard(
                            state = musicState,
                            hasNotificationAccess = hasNotificationAccess,
                            onPlayPause = onExternalPlayPause,
                            onNext = onExternalNext,
                            onPrevious = onExternalPrevious,
                            onOpenNotificationSettings = onOpenNotificationSettings
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NowPlayingCard(
    state: MusicPlayerState,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit
) {
    val track = state.currentTrack
    val infiniteTransition = rememberInfiniteTransition(label = "eq")
    val barPulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar_pulse"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .clip(RoundedCornerShape(36.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.08f))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(36.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (state.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(82.dp)
                        .graphicsLayer {
                            val s = if (state.isPlaying) 0.92f + barPulse * 0.14f else 1f
                            scaleX = s
                            scaleY = s
                        }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = track?.title ?: "Nenhuma faixa",
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = track?.artist ?: "TileCard",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val dur = state.durationMs.coerceAtLeast(1L)
            Slider(
                value = (state.positionMs.toFloat() / dur.toFloat()).coerceIn(0f, 1f),
                onValueChange = { frac -> onSeek((frac * dur).toLong()) },
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatMillis(state.positionMs), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                Text(formatMillis(dur), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.size(56.dp).testTag("music_prev_button")
                ) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color.White, modifier = Modifier.size(36.dp))
                }

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(onClick = onTogglePlayPause)
                        .testTag("music_play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pausar" else "Tocar",
                        tint = MusicVioletStart,
                        modifier = Modifier.size(40.dp)
                    )
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier.size(56.dp).testTag("music_next_button")
                ) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = Color.White, modifier = Modifier.size(36.dp))
                }
            }
        }
    }
}

@Composable
private fun LibraryTracksCard(
    state: MusicPlayerState,
    onSelectTrack: (Int) -> Unit,
    onPickLocal: () -> Unit,
    onConnectFolder: () -> Unit,
    onDisconnectFolder: (String) -> Unit,
    onRefreshLibrary: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("minhas faixas", fontFamily = JetBrainsMonoFamily, fontSize = 20.sp, color = Color.White)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = onConnectFolder,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MusicVioletStart),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pasta", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Button(
                    onClick = onPickLocal,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("MP3", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        if (state.linkedFolderUris.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                state.linkedFolderUris.take(2).forEach { folderUri ->
                    val label = Uri.decode(folderUri).substringAfterLast(':').substringAfterLast('/').ifBlank { "Músicas" }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Folder, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                        Text(label, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = Color.White)
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Desconectar pasta",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier
                                .size(13.dp)
                                .clickable { onDisconnectFolder(folderUri) }
                        )
                    }
                }
                IconButton(onClick = onRefreshLibrary, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Atualizar faixas", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        } else {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Dica: toque em 'Pasta' para conectar a pasta Music ou Downloads do celular automaticamente.",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.78f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(state.tracks) { idx, track ->
                val active = idx == state.currentIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (active) Color.White else Color.White.copy(alpha = 0.14f))
                        .clickable { onSelectTrack(idx) }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("music_track_item_$idx"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (active) MusicVioletStart else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.artist,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = if (active) MusicVioletStart.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.75f)
                        )
                    }
                    Icon(
                        imageVector = if (active && state.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (active) MusicVioletStart else Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ExternalMediaControlCard(
    state: MusicPlayerState,
    hasNotificationAccess: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onOpenNotificationSettings: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("player do android", fontFamily = JetBrainsMonoFamily, fontSize = 22.sp, color = Color.White)
            Text(
                text = "Controle Spotify, YouTube Music ou qualquer outro player ativo no aparelho.",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.84f)
            )
        }

        val ext = state.externalMedia
        if (!hasNotificationAccess) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Ative o acesso às notificações para detectar e controlar players externos aqui.",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Button(
                    onClick = onOpenNotificationSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MusicVioletStart),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ativar acesso", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold)
                }
            }
        } else if (ext == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .padding(18.dp)
            ) {
                Text(
                    text = "Nenhum app externo tocando música no momento. Use a aba 'tocando' para ouvir as faixas da sua pasta ou nativas.",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = Color.White
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(ext.title, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                Text(ext.artist, fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPrevious) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(onClick = onPlayPause),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (ext.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Tocar ou Pausar",
                            tint = MusicVioletStart,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    IconButton(onClick = onNext) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

private fun formatMillis(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
