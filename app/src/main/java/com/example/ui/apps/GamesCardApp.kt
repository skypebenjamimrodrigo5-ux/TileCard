package com.example.ui.apps

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.AppEntry
import com.example.model.GamePlayStat
import com.example.ui.components.TileAppVisual
import com.example.ui.theme.GamesArcadeEnd
import com.example.ui.theme.GamesArcadeStart
import com.example.ui.theme.LocalLauncherAccentFont
import com.example.ui.theme.LocalLauncherDisplayFont
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GamesCardApp(
    games: List<AppEntry>,
    allApps: List<AppEntry>,
    launchStats: Map<String, GamePlayStat>,
    pinnedPackages: Set<String>,
    useWhiteIcons: Boolean,
    onLaunchGame: (AppEntry) -> Unit,
    onAddGame: (String) -> Unit,
    onRemoveGame: (AppEntry) -> Unit,
    onTogglePin: (AppEntry) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 2 })
    val tabs = listOf("biblioteca", "mais jogados")
    var showAddGamesDialog by remember { mutableStateOf(false) }

    val rankedGames = remember(games, launchStats) {
        games.sortedWith(
            compareByDescending<AppEntry> { launchStats[it.packageName]?.playCount ?: 0 }
                .thenByDescending { launchStats[it.packageName]?.lastPlayedMillis ?: 0L }
                .thenBy { it.label.lowercase() }
        )
    }

    val topMostPlayed = remember(rankedGames, launchStats) {
        val played = rankedGames.filter { (launchStats[it.packageName]?.playCount ?: 0) > 0 }
        (if (played.isNotEmpty()) played else rankedGames).take(5)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1F1147), GamesArcadeStart, Color(0xFF0A4B78))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("games_app_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("games_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Voltar ao Launcher",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "jogos",
                            fontFamily = displayFont,
                            fontSize = 36.sp,
                            letterSpacing = (-1).sp,
                            color = Color.White
                        )
                        Text(
                            text = "${games.size} ${if (games.size == 1) "jogo" else "jogos"}",
                            fontFamily = accentFont,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                Button(
                    onClick = { showAddGamesDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF241152)
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("games_add_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Adicionar", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                tabs.forEachIndexed { idx, title ->
                    val selected = pagerState.currentPage == idx
                    Text(
                        text = title,
                        fontFamily = accentFont,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 20.sp,
                        color = Color.White.copy(alpha = if (selected) 1f else 0.45f),
                        modifier = Modifier
                            .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                            .padding(vertical = 4.dp)
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                if (page == 0) {
                    GamesLibraryTab(
                        games = games,
                        mostPlayed = topMostPlayed,
                        launchStats = launchStats,
                        pinnedPackages = pinnedPackages,
                        useWhiteIcons = useWhiteIcons,
                        onLaunchGame = onLaunchGame,
                        onOpenAddDialog = { showAddGamesDialog = true },
                        onTogglePin = onTogglePin,
                        onRemoveGame = onRemoveGame
                    )
                } else {
                    GamesMostPlayedTab(
                        rankedGames = rankedGames,
                        launchStats = launchStats,
                        useWhiteIcons = useWhiteIcons,
                        onLaunchGame = onLaunchGame,
                        onOpenAddDialog = { showAddGamesDialog = true }
                    )
                }
            }
        }

        if (showAddGamesDialog) {
            AddGamesPickerDialog(
                allApps = allApps.filter { !it.isBuiltIn },
                currentGamePackages = games.map { it.packageName }.toSet(),
                useWhiteIcons = useWhiteIcons,
                onAddGame = onAddGame,
                onRemoveGame = onRemoveGame,
                onDismiss = { showAddGamesDialog = false }
            )
        }
    }
}

@Composable
private fun GamesLibraryTab(
    games: List<AppEntry>,
    mostPlayed: List<AppEntry>,
    launchStats: Map<String, GamePlayStat>,
    pinnedPackages: Set<String>,
    useWhiteIcons: Boolean,
    onLaunchGame: (AppEntry) -> Unit,
    onOpenAddDialog: () -> Unit,
    onTogglePin: (AppEntry) -> Unit,
    onRemoveGame: (AppEntry) -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

    if (games.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black.copy(alpha = 0.24f))
                    .padding(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(56.dp)
                )
                Text(
                    text = "Sua central de jogos está pronta",
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Jogos instalados aparecem aqui automaticamente, ou você pode escolher manualmente clicando abaixo.",
                    fontFamily = accentFont,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onOpenAddDialog,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF241152))
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Adicionar jogos", fontFamily = accentFont, fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (mostPlayed.isNotEmpty()) {
            Text(
                text = "mais jogados",
                fontFamily = accentFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.padding(top = 4.dp)
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(mostPlayed, key = { _, app -> "top_${app.packageName}" }) { idx, game ->
                    val stat = launchStats[game.packageName]
                    val plays = stat?.playCount ?: 0
                    Column(
                        modifier = Modifier
                            .width(146.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF3E1C8A).copy(alpha = 0.92f),
                                        GamesArcadeEnd.copy(alpha = 0.65f)
                                    )
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                            .clickable { onLaunchGame(game) }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TileAppVisual(app = game, sizeDp = 42, useWhiteIcons = useWhiteIcons)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.Black.copy(alpha = 0.28f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    fontFamily = accentFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color.White
                                )
                            }
                        }
                        Text(
                            text = game.label,
                            fontFamily = displayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (plays > 0) "${plays}x jogado" else "Pronto",
                                fontFamily = accentFont,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Jogar",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "todos os jogos",
            fontFamily = accentFont,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.85f)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(games, key = { it.packageName }) { game ->
                val plays = launchStats[game.packageName]?.playCount ?: 0
                val isPinned = pinnedPackages.contains(game.packageName)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.28f))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(20.dp))
                        .clickable { onLaunchGame(game) }
                        .padding(12.dp)
                        .testTag("game_card_${game.packageName}")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            TileAppVisual(app = game, sizeDp = 46, useWhiteIcons = useWhiteIcons)
                            Row {
                                IconButton(
                                    onClick = { onTogglePin(game) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = if (isPinned) "Desafixar" else "Fixar na tela inicial",
                                        tint = if (isPinned) Color.White else Color.White.copy(alpha = 0.42f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveGame(game) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RemoveCircleOutline,
                                        contentDescription = "Remover da lista de jogos",
                                        tint = Color.White.copy(alpha = 0.55f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = game.label,
                                fontFamily = displayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (plays > 0) "${plays} ${if (plays == 1) "vez" else "vezes"}" else "Toque para jogar",
                                fontFamily = accentFont,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GamesMostPlayedTab(
    rankedGames: List<AppEntry>,
    launchStats: Map<String, GamePlayStat>,
    useWhiteIcons: Boolean,
    onLaunchGame: (AppEntry) -> Unit,
    onOpenAddDialog: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

    if (rankedGames.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                Text("Nenhum jogo no ranking ainda", fontFamily = displayFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                OutlinedButton(onClick = onOpenAddDialog, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
                    Text("Adicionar jogo", fontFamily = accentFont)
                }
            }
        }
        return
    }

    val maxPlays = rankedGames.maxOfOrNull { launchStats[it.packageName]?.playCount ?: 0 }?.coerceAtLeast(1) ?: 1

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
    ) {
        itemsIndexed(rankedGames, key = { _, g -> "rank_${g.packageName}" }) { idx, game ->
            val stat = launchStats[game.packageName]
            val plays = stat?.playCount ?: 0
            val lastPlayedStr = stat?.lastPlayedMillis?.takeIf { it > 0L }?.let { ms ->
                SimpleDateFormat("dd/MM HH:mm", Locale("pt", "BR")).format(Date(ms))
            } ?: "Ainda não jogado"

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable { onLaunchGame(game) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (idx == 0 && plays > 0) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.16f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#${idx + 1}",
                        fontFamily = accentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (idx == 0 && plays > 0) Color.Black else Color.White
                    )
                }

                TileAppVisual(app = game, sizeDp = 42, useWhiteIcons = useWhiteIcons)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = game.label,
                        fontFamily = displayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$plays ${if (plays == 1) "sessão" else "sessões"} • $lastPlayedStr",
                        fontFamily = accentFont,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    LinearProgressIndicator(
                        progress = { if (plays == 0) 0f else (plays.toFloat() / maxPlays.toFloat()).coerceIn(0.08f, 1f) },
                        color = GamesArcadeEnd,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }

                Button(
                    onClick = { onLaunchGame(game) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF241152)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Jogar", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun AddGamesPickerDialog(
    allApps: List<AppEntry>,
    currentGamePackages: Set<String>,
    useWhiteIcons: Boolean,
    onAddGame: (String) -> Unit,
    onRemoveGame: (AppEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    var query by remember { mutableStateOf("") }

    val filtered = remember(allApps, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) allApps else allApps.filter { it.label.lowercase().contains(q) }
    }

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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "adicionar jogos",
                            fontFamily = displayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Toque nos jogos instalados",
                            fontFamily = accentFont,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Fechar")
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar app ou jogo...", fontFamily = accentFont, fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_games_search_input")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.packageName }) { app ->
                        val isInGames = currentGamePackages.contains(app.packageName)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isInGames) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    if (isInGames) onRemoveGame(app) else onAddGame(app.packageName)
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF4C1D95)),
                                contentAlignment = Alignment.Center
                            ) {
                                TileAppVisual(app = app, sizeDp = 24, useWhiteIcons = useWhiteIcons)
                            }
                            Text(
                                text = app.label,
                                fontFamily = accentFont,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (isInGames) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (isInGames) "Nos jogos" else "Adicionar aos jogos",
                                tint = if (isInGames) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Concluir", fontFamily = accentFont, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
