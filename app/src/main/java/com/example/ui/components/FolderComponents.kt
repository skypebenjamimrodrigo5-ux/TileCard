package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.AppEntry
import com.example.model.LauncherIconTheme
import com.example.model.LauncherSettings
import com.example.model.PinnedTileConfig
import com.example.model.TileFolder
import com.example.model.resolveTileColors
import com.example.ui.theme.LocalLauncherAccentFont
import com.example.ui.theme.LocalLauncherDisplayFont
import com.example.ui.theme.TilePalettes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderLiveTileCard(
    folder: TileFolder,
    folderApps: List<AppEntry>,
    config: PinnedTileConfig,
    settings: LauncherSettings,
    columnIndex: Int,
    totalColumns: Int,
    onTapOpenFolder: () -> Unit,
    onLongPressCustomize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paletteId = config.paletteId ?: folder.paletteId
    val (startColor, endColor) = resolveTileColors(paletteId)
    val density = LocalDensity.current
    val accentFont = LocalLauncherAccentFont.current
    val useWhiteIcons = settings.iconTheme == LauncherIconTheme.WHITE_METRO
    val showLabels = settings.showTileLabels

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var dragOffset by remember { mutableFloatStateOf(0f) }

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "folder_press_scale"
    )
    val animatedTilt by animateFloatAsState(
        targetValue = (dragOffset / 6f).coerceIn(-36f, 36f) * settings.flipIntensity,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "folder_tilt"
    )
    val animatedShift by animateFloatAsState(
        targetValue = dragOffset * 0.25f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "folder_shift"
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

    // Alternate every ~4.5s between horizontal "walking" strip inside card and grouped ordered icons
    var walkingPhase by remember(folder.id) { mutableStateOf(true) }
    LaunchedEffect(folder.id) {
        walkingPhase = true
        delay(4500L + (columnIndex * 450L))
        while (true) {
            walkingPhase = !walkingPhase
            delay(4500L)
        }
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
            .background(Brush.linearGradient(listOf(startColor, endColor)))
            .pointerInput(folder.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        val finalOffset = dragOffset
                        dragOffset = 0f
                        if (abs(finalOffset) > 65f) {
                            onTapOpenFolder()
                        }
                    },
                    onDragCancel = { dragOffset = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragOffset = (dragOffset + dragAmount).coerceIn(-220f, 220f)
                    }
                )
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onTapOpenFolder,
                onLongClick = onLongPressCustomize
            )
            .testTag("folder_tile_${folder.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            // Subtle count badge top-end
            Row(
                modifier = Modifier.align(Alignment.TopEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = folderApps.size.toString(),
                    fontFamily = accentFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 14.dp, bottom = if (showLabels) 22.dp else 4.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = walkingPhase,
                    transitionSpec = {
                        (slideInVertically(tween(420, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(300))) togetherWith
                            (slideOutVertically(tween(420, easing = FastOutSlowInEasing)) { -it } + fadeOut(tween(240)))
                    },
                    label = "folder_anim_${folder.id}"
                ) { isWalking ->
                    if (isWalking && folderApps.isNotEmpty()) {
                        FolderHorizontalMarchStrip(
                            apps = folderApps,
                            useWhiteIcons = useWhiteIcons
                        )
                    } else {
                        FolderGroupedAppsGrid(
                            apps = folderApps,
                            useWhiteIcons = useWhiteIcons
                        )
                    }
                }
            }

            if (showLabels) {
                Text(
                    text = folder.name,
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

@Composable
private fun FolderHorizontalMarchStrip(
    apps: List<AppEntry>,
    useWhiteIcons: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "folder_march")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "folder_march_progress"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.CenterStart
    ) {
        val density = LocalDensity.current
        val containerWidthPx = with(density) { maxWidth.toPx() }
        val iconSizeDp = 38
        val spacingDp = 12
        val itemCount = apps.size.coerceAtLeast(1)
        val totalStripPx = with(density) { ((iconSizeDp + spacingDp) * itemCount).dp.toPx() }

        // Straight horizontal glide strictly inside the clipped tile bounds
        val startX = -totalStripPx * 0.65f
        val endX = containerWidthPx + 12f
        val currentX = startX + (endX - startX) * progress

        Row(
            modifier = Modifier.offset { IntOffset(currentX.roundToInt(), 0) },
            horizontalArrangement = Arrangement.spacedBy(spacingDp.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            apps.forEach { app ->
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    TileAppVisual(app = app, sizeDp = 30, useWhiteIcons = useWhiteIcons)
                }
            }
        }
    }
}

@Composable
private fun FolderGroupedAppsGrid(
    apps: List<AppEntry>,
    useWhiteIcons: Boolean
) {
    val shown = apps.take(6)
    val rows = shown.chunked(if (shown.size <= 4) 2 else 3)
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        rows.forEach { rowApps ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowApps.forEach { app ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        TileAppVisual(app = app, sizeDp = 22, useWhiteIcons = useWhiteIcons)
                    }
                }
            }
        }
    }
}

@Composable
fun ExpandedFolderOverlay(
    folder: TileFolder,
    folderApps: List<AppEntry>,
    useWhiteIcons: Boolean,
    flipIntensity: Float,
    edgeDocked: Boolean,
    onDismissFinished: () -> Unit,
    onOpenApp: (AppEntry) -> Unit,
    onEditFolder: () -> Unit
) {
    val (startColor, endColor) = resolveTileColors(folder.paletteId)
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

    val flipRotation = remember(folder.id) { Animatable(-80f) }
    val cardScale = remember(folder.id) { Animatable(0.76f) }
    val cardAlpha = remember(folder.id) { Animatable(0f) }
    val scrimAlpha = remember(folder.id) { Animatable(0f) }
    var isClosing by remember(folder.id) { mutableStateOf(false) }

    LaunchedEffect(folder.id) {
        launch { scrimAlpha.animateTo(0.68f, tween(220, easing = FastOutSlowInEasing)) }
        launch { cardAlpha.animateTo(1f, tween(180)) }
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

    fun triggerClose() {
        if (isClosing) return
        isClosing = true
        scope.launch {
            launch { scrimAlpha.animateTo(0f, tween(220)) }
            launch { cardAlpha.animateTo(0f, tween(200)) }
            launch { cardScale.animateTo(0.76f, tween(220)) }
            val job = launch { flipRotation.animateTo(80f, tween(220)) }
            job.join()
            onDismissFinished()
        }
    }

    BackHandler { triggerClose() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimAlpha.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { triggerClose() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .padding(horizontal = 16.dp)
                .graphicsLayer {
                    rotationY = flipRotation.value * flipIntensity
                    scaleX = cardScale.value
                    scaleY = cardScale.value
                    alpha = cardAlpha.value
                    cameraDistance = 16f * density.density
                }
                .clip(RoundedCornerShape(if (edgeDocked) 20.dp else 28.dp))
                .background(Brush.linearGradient(listOf(startColor, endColor)))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* consume click inside card */ }
                .padding(20.dp)
                .testTag("expanded_folder_overlay_${folder.id}")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = folder.name,
                            fontFamily = displayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${folderApps.size} aplicativos na pasta",
                            fontFamily = accentFont,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.84f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onEditFolder,
                            modifier = Modifier.testTag("edit_folder_btn")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Editar pasta", tint = Color.White)
                        }
                        IconButton(
                            onClick = { triggerClose() },
                            modifier = Modifier.testTag("close_folder_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Fechar pasta", tint = Color.White)
                        }
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(folderApps, key = { it.packageName }) { app ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.22f))
                                .clickable { onOpenApp(app) }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TileAppVisual(app = app, sizeDp = 42, useWhiteIcons = useWhiteIcons)
                            Text(
                                text = app.label,
                                fontFamily = accentFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreateFolderPromptDialog(
    onDismiss: () -> Unit,
    onConfirmCreate: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFFF7A00).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CreateNewFolder,
                            contentDescription = null,
                            tint = Color(0xFFFF7A00)
                        )
                    }
                    Column {
                        Text(
                            text = "Criar pasta na tela inicial?",
                            fontFamily = displayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Reúna 3 ou mais apps em um cartão animado",
                            fontFamily = accentFont,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", fontFamily = accentFont)
                    }
                    Button(
                        onClick = onConfirmCreate,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF7A00),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_create_folder_prompt")
                    ) {
                        Text("Criar pasta", fontFamily = accentFont, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun FolderEditorDialog(
    initialFolder: TileFolder?,
    allApps: List<AppEntry>,
    onDismiss: () -> Unit,
    onSave: (name: String, paletteId: String, appPackages: List<String>) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

    var folderName by remember(initialFolder) {
        mutableStateOf(initialFolder?.name ?: "")
    }
    var selectedPalette by remember(initialFolder) {
        mutableStateOf(initialFolder?.paletteId ?: "orange")
    }
    val selectedPackages = remember(initialFolder) {
        mutableStateListOf<String>().apply {
            initialFolder?.appPackages?.let { addAll(it) }
        }
    }
    var searchQuery by remember { mutableStateOf("") }

    // Put orange first in folder palette selector so default orange stands out immediately
    val orderedPalettes = remember {
        val orange = TilePalettes.firstOrNull { it.id == "orange" }
        val others = TilePalettes.filterNot { it.id == "orange" }
        listOfNotNull(orange) + others
    }

    val filteredApps = remember(allApps, searchQuery) {
        val q = searchQuery.trim().lowercase()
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
                    Text(
                        text = if (initialFolder == null) "nova pasta" else "editar pasta",
                        fontFamily = displayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Fechar")
                    }
                }

                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text("Nome da pasta", fontFamily = accentFont) },
                    placeholder = { Text("Ex: Favoritos, Jogos, Social...", fontFamily = accentFont) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("folder_name_input")
                )

                Text(
                    text = "cor da pasta (padrão laranja)",
                    fontFamily = accentFont,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    orderedPalettes.forEach { preset ->
                        val isSel = preset.id == selectedPalette
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(preset.start, preset.end)))
                                .then(
                                    if (isSel) Modifier.border(2.5.dp, Color.White, RoundedCornerShape(12.dp))
                                    else Modifier
                                )
                                .clickable { selectedPalette = preset.id }
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar apps...", fontFamily = accentFont, fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Selecione no mínimo 3 apps",
                        fontFamily = accentFont,
                        fontSize = 12.sp,
                        color = if (selectedPackages.size >= 3) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = "${selectedPackages.size} selecionado(s)",
                        fontFamily = accentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        val checked = selectedPackages.contains(app.packageName)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    if (checked) selectedPackages.remove(app.packageName)
                                    else selectedPackages.add(app.packageName)
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = app.label,
                                fontFamily = accentFont,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (initialFolder != null && onDelete != null) {
                        OutlinedButton(
                            onClick = {
                                onDelete()
                                onDismiss()
                            }
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Excluir", modifier = Modifier.size(16.dp))
                        }
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", fontFamily = accentFont)
                    }
                    Button(
                        onClick = {
                            onSave(
                                folderName.trim().ifBlank { "Pasta" },
                                selectedPalette,
                                selectedPackages.toList()
                            )
                            onDismiss()
                        },
                        enabled = selectedPackages.size >= 3,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_folder_button")
                    ) {
                        Text("Salvar", fontFamily = accentFont, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
