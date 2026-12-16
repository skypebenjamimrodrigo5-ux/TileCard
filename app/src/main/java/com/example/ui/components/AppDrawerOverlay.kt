package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.AppEntry
import com.example.model.resolveTileColors
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaFamily
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.launch

@Composable
fun AppDrawerOverlay(
    visible: Boolean,
    allApps: List<AppEntry>,
    recentPackages: List<String>,
    pinnedPackages: Set<String>,
    useWhiteIcons: Boolean,
    onClose: () -> Unit,
    onOpenApp: (AppEntry) -> Unit,
    onTogglePin: (AppEntry) -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(androidx.compose.animation.core.tween(240)) + slideInVertically { it / 5 },
        exit = fadeOut(androidx.compose.animation.core.tween(200)) + slideOutVertically { it / 5 }
    ) {
        BackHandler(enabled = visible) { onClose() }

        var searchQuery by remember { mutableStateOf("") }
        var showAlphabetGrid by remember { mutableStateOf(false) }
        val listState = rememberLazyListState()
        val scope = rememberCoroutineScope()
        val accentFont = com.example.ui.theme.LocalLauncherAccentFont.current
        val displayFont = com.example.ui.theme.LocalLauncherDisplayFont.current

        val recentApps = remember(allApps, recentPackages) {
            recentPackages.mapNotNull { pkg -> allApps.firstOrNull { it.packageName == pkg } }
        }

        val filteredApps = remember(allApps, searchQuery) {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) allApps
            else allApps.filter { it.label.lowercase().contains(q) }
        }

        val groupedByLetter = remember(filteredApps) {
            filteredApps.groupBy { app ->
                val ch = app.label.trim().firstOrNull()?.lowercaseChar() ?: '#'
                if (ch.isLetter()) ch.toString() else "#"
            }
        }

        // Compute index map for quick jump
        val letterToListIndex = remember(groupedByLetter, recentApps, searchQuery) {
            val map = mutableMapOf<String, Int>()
            var idx = 0
            if (searchQuery.isBlank() && recentApps.isNotEmpty()) {
                idx += 1 + recentApps.size // "recentes" header + items
            }
            groupedByLetter.forEach { (letter, apps) ->
                map[letter] = idx
                idx += 1 + apps.size
            }
            map
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x9A161820),
                            Color(0xAD1E222D),
                            Color(0xBA14161D)
                        )
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("app_drawer_overlay")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 12.dp)
            ) {
                // Header: Giant "apps" + "pesquisar" pill matching Screenshot 3
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "apps",
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 54.sp,
                        letterSpacing = (-1.5).sp,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.clickable(onClick = onClose)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(156.dp)
                                .height(46.dp)
                                .clip(RoundedCornerShape(23.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.34f),
                                            Color.White.copy(alpha = 0.14f)
                                        )
                                    )
                                )
                                .border(
                                    1.dp,
                                    Color.White.copy(alpha = 0.28f),
                                    RoundedCornerShape(23.dp)
                                )
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 15.sp,
                                    color = Color.White
                                ),
                                cursorBrush = SolidColor(Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("app_drawer_search_input"),
                                decorationBox = { inner ->
                                    if (searchQuery.isEmpty()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Search,
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.65f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "pesquisar",
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 15.sp,
                                                color = Color.White.copy(alpha = 0.65f)
                                            )
                                        }
                                    }
                                    inner()
                                }
                            )
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.2f))
                                .testTag("app_drawer_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Fechar gaveta de apps",
                                tint = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    if (searchQuery.isBlank() && recentApps.isNotEmpty()) {
                        item(key = "header_recentes") {
                            Text(
                                text = "recentes",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 26.sp,
                                color = Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                            )
                        }
                        items(recentApps, key = { "recent_${it.packageName}" }) { app ->
                            DrawerAppRow(
                                app = app,
                                isPinned = pinnedPackages.contains(app.packageName),
                                useWhiteIcons = useWhiteIcons,
                                onClick = { onOpenApp(app) },
                                onLongClick = { onTogglePin(app) },
                                onTogglePinClick = { onTogglePin(app) }
                            )
                        }
                    }

                    groupedByLetter.forEach { (letter, appsInLetter) ->
                        item(key = "letter_$letter") {
                            // Windows Phone dark frosted letter header squircle matching Screenshot 3 ("a")
                            Box(
                                modifier = Modifier
                                    .padding(top = 8.dp, bottom = 2.dp)
                                    .size(width = 96.dp, height = 74.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(0xCC2C2D31),
                                                Color(0xCC4B4843)
                                            )
                                        )
                                    )
                                    .clickable { showAlphabetGrid = true }
                                    .testTag("drawer_letter_$letter"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 36.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                        items(appsInLetter, key = { "alpha_${it.packageName}" }) { app ->
                            DrawerAppRow(
                                app = app,
                                isPinned = pinnedPackages.contains(app.packageName),
                                useWhiteIcons = useWhiteIcons,
                                onClick = { onOpenApp(app) },
                                onLongClick = { onTogglePin(app) },
                                onTogglePinClick = { onTogglePin(app) }
                            )
                        }
                    }
                }
            }

            if (showAlphabetGrid) {
                AlphabetJumpDialog(
                    availableLetters = groupedByLetter.keys.toList(),
                    onDismiss = { showAlphabetGrid = false },
                    onSelectLetter = { letter ->
                        showAlphabetGrid = false
                        val target = letterToListIndex[letter]
                        if (target != null) {
                            scope.launch { listState.animateScrollToItem(target) }
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppRow(
    app: AppEntry,
    isPinned: Boolean,
    useWhiteIcons: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onTogglePinClick: () -> Unit
) {
    val (startColor, endColor) = resolveTileColors(app.defaultPaletteId)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("drawer_app_${app.packageName}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(startColor, endColor))),
                contentAlignment = Alignment.Center
            ) {
                TileAppVisual(app = app, sizeDp = 48, useWhiteIcons = useWhiteIcons)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = app.label,
                    fontFamily = PlusJakartaFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 20.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (app.subtitle.isNotBlank()) {
                    Text(
                        text = app.subtitle,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }
        }

        IconButton(
            onClick = onTogglePinClick,
            modifier = Modifier.testTag("pin_toggle_${app.packageName}")
        ) {
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = if (isPinned) "Desafixar ${app.label}" else "Fixar ${app.label}",
                tint = if (isPinned) Color.White else Color.White.copy(alpha = 0.35f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun AlphabetJumpDialog(
    availableLetters: List<String>,
    onDismiss: () -> Unit,
    onSelectLetter: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF1A1C22)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "ir para letra",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(14.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(260.dp)
                ) {
                    items(availableLetters) { letter ->
                        Box(
                            modifier = Modifier
                                .height(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF2D313B))
                                .clickable { onSelectLetter(letter) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
