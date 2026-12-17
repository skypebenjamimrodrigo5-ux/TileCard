package com.example.ui.apps

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.AppEntryAnimStyle
import com.example.model.LauncherBackgroundMode
import com.example.model.LauncherIconTheme
import com.example.model.LauncherSettings
import com.example.model.TileGridLoadAnimStyle
import com.example.model.TileNotificationAnimStyle
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LauncherFontStyle
import com.example.ui.theme.LauncherThemeMode
import com.example.ui.theme.LocalLauncherAccentFont
import com.example.ui.theme.PinkMagentaStart
import com.example.ui.theme.SettingsIndigoEnd
import com.example.ui.theme.SettingsIndigoStart
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.WhatsAppGreenStart
import com.example.ui.theme.resolveFontPair
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun SettingsCardApp(
    settings: LauncherSettings,
    hasNotificationAccess: Boolean,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    onTriggerTestNotification: () -> Unit,
    onReopenWelcome: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onTriggerTestNotification()
    }

    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val tabs = listOf("visual", "fundo", "live tiles", "sistema")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SettingsIndigoStart, SettingsIndigoEnd, Color(0xFF1A1446))))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("settings_app_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Voltar",
                        tint = Color.White
                    )
                }
                Text(
                    text = "ajustes",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color.White
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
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
                            .testTag("settings_tab_$label")
                    ) {
                        Text(
                            text = label,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selected) SettingsIndigoEnd else Color.White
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
                            scaleY = 1f - (abs(pageOffset) * 0.06f).coerceAtMost(0.1f)
                            cameraDistance = 16f * density.density
                        }
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(28.dp))
                        .padding(20.dp)
                ) {
                    when (page) {
                        0 -> AppearanceSettingsCard(settings = settings, onUpdate = onUpdateSettings)
                        1 -> BackgroundSettingsCard(settings = settings, onUpdate = onUpdateSettings)
                        2 -> LiveTilesBehaviorCard(settings = settings, onUpdate = onUpdateSettings)
                        else -> SystemIntegrationCard(
                            hasNotificationAccess = hasNotificationAccess,
                            onOpenNotificationSettings = onOpenNotificationSettings,
                            onOpenDefaultHomeSettings = onOpenDefaultHomeSettings,
                            onTriggerTestNotification = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) onTriggerTestNotification()
                                    else notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onTriggerTestNotification()
                                }
                            },
                            onReopenWelcome = onReopenWelcome
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BackgroundSettingsCard(
    settings: LauncherSettings,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    val presetBgColors = listOf(
        0xFF000000L to "Preto Puro",
        0xFF0E0F13L to "Preto OLED",
        0xFF1A1B20L to "Grafite",
        0xFF0E1324L to "Azul Noite",
        0xFF1F1035L to "Roxo Escuro",
        0xFF0B2219L to "Verde Floresta",
        0xFF2B0E17L to "Vinho",
        0xFF0B2536L to "Azul Oceano",
        0xFFE8ECF4L to "Cinza Claro"
    )

    val currentColorInt = settings.customBackgroundColorArgb.toInt()
    val red = ((currentColorInt shr 16) and 0xFF).toFloat()
    val green = ((currentColorInt shr 8) and 0xFF).toFloat()
    val blue = (currentColorInt and 0xFF).toFloat()

    fun updateRgb(r: Int, g: Int, b: Int) {
        val argb = (0xFFL shl 24) or ((r.toLong() and 0xFFL) shl 16) or ((g.toLong() and 0xFFL) shl 8) or (b.toLong() and 0xFFL)
        onUpdate { it.copy(backgroundMode = LauncherBackgroundMode.CUSTOM_COLOR, customBackgroundColorArgb = argb) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = Color.White)
            Text(
                text = "plano de fundo",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 20.sp,
                color = Color.White
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LauncherBackgroundMode.entries.forEach { mode ->
                val selected = settings.backgroundMode == mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) Color.White else Color.White.copy(alpha = 0.14f))
                        .clickable { onUpdate { it.copy(backgroundMode = mode) } }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("bg_mode_${mode.id}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mode.label,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (selected) SettingsIndigoEnd else Color.White
                        )
                        Text(
                            text = mode.subtitle,
                            fontSize = 11.sp,
                            color = if (selected) SettingsIndigoEnd.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.78f)
                        )
                    }
                    if (selected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SettingsIndigoEnd)
                    }
                }
            }
        }

        if (settings.backgroundMode == LauncherBackgroundMode.THEME_DEFAULT) {
            Text(
                text = "estilo do fundo padrão",
                fontFamily = LocalLauncherAccentFont.current,
                fontSize = 16.sp,
                color = Color.White
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LauncherThemeMode.entries.forEach { mode ->
                    val selected = settings.themeMode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.14f))
                            .clickable { onUpdate { it.copy(themeMode = mode) } }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("theme_option_${mode.id}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = mode.label,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = if (selected) SettingsIndigoEnd else Color.White
                        )
                        if (selected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SettingsIndigoEnd)
                        }
                    }
                }
            }
        }

        if (settings.backgroundMode == LauncherBackgroundMode.DEVICE_WALLPAPER) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "escurecimento sobre o papel de parede: ${(settings.wallpaperDimAlpha * 100).roundToInt()}%",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = Color.White
                )
                Slider(
                    value = settings.wallpaperDimAlpha,
                    onValueChange = { v -> onUpdate { it.copy(wallpaperDimAlpha = v) } },
                    valueRange = 0f..0.85f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = PinkMagentaStart)
                )
            }
        }

        if (settings.backgroundMode == LauncherBackgroundMode.CUSTOM_COLOR) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Palette, contentDescription = null, tint = Color.White)
                Text(
                    text = "paleta rápida",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                presetBgColors.forEach { (argb, label) ->
                    val isSelected = settings.customBackgroundColorArgb == argb
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(argb))
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.35f),
                                shape = CircleShape
                            )
                            .clickable {
                                onUpdate {
                                    it.copy(
                                        backgroundMode = LauncherBackgroundMode.CUSTOM_COLOR,
                                        customBackgroundColorArgb = argb
                                    )
                                }
                            }
                            .testTag("bg_color_$label")
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "cor personalizada (RGB)",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(settings.customBackgroundColorArgb))
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                }
                Text("Vermelho: ${red.roundToInt()}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                Slider(
                    value = red,
                    onValueChange = { r -> updateRgb(r.roundToInt(), green.roundToInt(), blue.roundToInt()) },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFFEF4444))
                )
                Text("Verde: ${green.roundToInt()}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                Slider(
                    value = green,
                    onValueChange = { g -> updateRgb(red.roundToInt(), g.roundToInt(), blue.roundToInt()) },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = WhatsAppGreenStart)
                )
                Text("Azul: ${blue.roundToInt()}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                Slider(
                    value = blue,
                    onValueChange = { b -> updateRgb(red.roundToInt(), green.roundToInt(), b.roundToInt()) },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFF3B82F6))
                )
            }
        }
    }
}

@Composable
private fun AppearanceSettingsCard(
    settings: LauncherSettings,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "fonte do launcher",
            fontFamily = LocalLauncherAccentFont.current,
            fontSize = 20.sp,
            color = Color.White
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LauncherFontStyle.entries.forEach { fontOpt ->
                val selected = settings.fontStyle == fontOpt
                val (previewAccent, _) = resolveFontPair(fontOpt)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) Color.White else Color.White.copy(alpha = 0.14f))
                        .clickable { onUpdate { it.copy(fontStyle = fontOpt) } }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("font_option_${fontOpt.id}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = fontOpt.label,
                            fontFamily = previewAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (selected) SettingsIndigoEnd else Color.White
                        )
                        Text(
                            text = fontOpt.subtitle,
                            fontFamily = previewAccent,
                            fontSize = 11.sp,
                            color = if (selected) SettingsIndigoEnd.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.78f)
                        )
                    }
                    if (selected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SettingsIndigoEnd)
                    }
                }
            }
        }

        Text(
            text = "estilo dos ícones",
            fontFamily = LocalLauncherAccentFont.current,
            fontSize = 20.sp,
            color = Color.White
        )

        SettingSwitchRow(
            title = "Mostrar nome nos cartões",
            subtitle = "Desative para exibir apenas os ícones no design original",
            checked = settings.showTileLabels,
            onCheckedChange = { v -> onUpdate { it.copy(showTileLabels = v) } }
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LauncherIconTheme.entries.forEach { iconOpt ->
                val selected = settings.iconTheme == iconOpt
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) Color.White else Color.White.copy(alpha = 0.14f))
                        .clickable { onUpdate { it.copy(iconTheme = iconOpt) } }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("icon_theme_option_${iconOpt.id}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = iconOpt.label,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selected) SettingsIndigoEnd else Color.White
                        )
                        Text(
                            text = iconOpt.subtitle,
                            fontSize = 11.sp,
                            color = if (selected) SettingsIndigoEnd.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.78f)
                        )
                    }
                    if (selected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SettingsIndigoEnd)
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "colunas da grade (${settings.gridColumns})",
                fontFamily = LocalLauncherAccentFont.current,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(2, 3).forEach { cols ->
                    val selected = settings.gridColumns == cols
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.15f))
                            .clickable { onUpdate { it.copy(gridColumns = cols) } }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$cols colunas",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) SettingsIndigoEnd else Color.White
                        )
                    }
                }
            }
        }

        Column {
            Text(
                text = "arredondamento dos tiles: ${settings.tileCornerRadiusDp.roundToInt()}dp",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 13.sp,
                color = Color.White
            )
            Slider(
                value = settings.tileCornerRadiusDp,
                onValueChange = { v -> onUpdate { it.copy(tileCornerRadiusDp = v) } },
                valueRange = 8f..32f,
                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = PinkMagentaStart)
            )
        }

        Column {
            Text(
                text = "espaçamento entre tiles: ${settings.tileSpacingDp.roundToInt()}dp",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 13.sp,
                color = Color.White
            )
            Slider(
                value = settings.tileSpacingDp,
                onValueChange = { v -> onUpdate { it.copy(tileSpacingDp = v) } },
                valueRange = 8f..28f,
                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = PinkMagentaStart)
            )
        }
    }
}

@Composable
private fun LiveTilesBehaviorCard(
    settings: LauncherSettings,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "animações & tiles",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 20.sp,
            color = Color.White
        )

        SettingSwitchRow(
            title = "Tiles grudados nas laterais",
            subtitle = "Mantém os cartões encostados nas bordas da tela",
            checked = settings.edgeDockedTiles,
            onCheckedChange = { v -> onUpdate { it.copy(edgeDockedTiles = v) } }
        )

        SettingSwitchRow(
            title = "Barra do Android",
            subtitle = "Mostra ou oculta a barra de status do sistema",
            checked = settings.showAndroidStatusBar,
            onCheckedChange = { v -> onUpdate { it.copy(showAndroidStatusBar = v) } }
        )

        SettingSwitchRow(
            title = "Barra do Launcher",
            subtitle = "Mostra ou oculta bateria e hora do TileCard no topo",
            checked = settings.showLauncherStatusBar,
            onCheckedChange = { v -> onUpdate { it.copy(showLauncherStatusBar = v) } }
        )

        SettingSwitchRow(
            title = "Números marca-d'água",
            subtitle = "Mostra o contador de notificações no canto do cartão",
            checked = settings.showWatermarkCount,
            onCheckedChange = { v -> onUpdate { it.copy(showWatermarkCount = v) } }
        )

        SettingSwitchRow(
            title = "Prévia no Live Tile",
            subtitle = "Mostra a última mensagem direto no tile",
            checked = settings.showNotificationPreview,
            onCheckedChange = { v -> onUpdate { it.copy(showNotificationPreview = v) } }
        )

        SettingSwitchRow(
            title = "Relógio 24 horas",
            subtitle = "Alterna entre 16:45 e 04:45PM na barra",
            checked = settings.use24HourClock,
            onCheckedChange = { v -> onUpdate { it.copy(use24HourClock = v) } }
        )

        Text(
            text = "animação das notificações no cartão",
            fontFamily = LocalLauncherAccentFont.current,
            fontSize = 16.sp,
            color = Color.White
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TileNotificationAnimStyle.entries.forEach { animOpt ->
                val selected = settings.tileNotifAnimStyle == animOpt
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) Color.White else Color.White.copy(alpha = 0.14f))
                        .clickable { onUpdate { it.copy(tileNotifAnimStyle = animOpt) } }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("notif_anim_option_${animOpt.id}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = animOpt.label,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selected) SettingsIndigoEnd else Color.White
                        )
                        Text(
                            text = animOpt.subtitle,
                            fontSize = 11.sp,
                            color = if (selected) SettingsIndigoEnd.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.78f)
                        )
                    }
                    if (selected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SettingsIndigoEnd)
                    }
                }
            }
        }

        Text(
            text = "animação ao abrir e voltar dos apps",
            fontFamily = LocalLauncherAccentFont.current,
            fontSize = 16.sp,
            color = Color.White
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppEntryAnimStyle.entries.forEach { entryOpt ->
                val selected = settings.appEntryAnimStyle == entryOpt
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) Color.White else Color.White.copy(alpha = 0.14f))
                        .clickable { onUpdate { it.copy(appEntryAnimStyle = entryOpt) } }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("entry_anim_option_${entryOpt.id}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entryOpt.label,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selected) SettingsIndigoEnd else Color.White
                        )
                        Text(
                            text = entryOpt.subtitle,
                            fontSize = 11.sp,
                            color = if (selected) SettingsIndigoEnd.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.78f)
                        )
                    }
                    if (selected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SettingsIndigoEnd)
                    }
                }
            }
        }

        Text(
            text = "animação ao carregar a tela inicial",
            fontFamily = LocalLauncherAccentFont.current,
            fontSize = 16.sp,
            color = Color.White
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TileGridLoadAnimStyle.entries.forEach { loadOpt ->
                val selected = settings.tileLoadAnimStyle == loadOpt
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) Color.White else Color.White.copy(alpha = 0.14f))
                        .clickable { onUpdate { it.copy(tileLoadAnimStyle = loadOpt) } }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("load_anim_option_${loadOpt.id}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = loadOpt.label,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selected) SettingsIndigoEnd else Color.White
                        )
                        Text(
                            text = loadOpt.subtitle,
                            fontSize = 11.sp,
                            color = if (selected) SettingsIndigoEnd.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.78f)
                        )
                    }
                    if (selected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SettingsIndigoEnd)
                    }
                }
            }
        }

        Column {
            Text(
                text = "intensidade do giro 3D: ${(settings.flipIntensity * 100).roundToInt()}%",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 13.sp,
                color = Color.White
            )
            Slider(
                value = settings.flipIntensity,
                onValueChange = { v -> onUpdate { it.copy(flipIntensity = v) } },
                valueRange = 0.4f..1.5f,
                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = WhatsAppGreenStart)
            )
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .clickable { onCheckedChange(!checked) }
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.78f)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = WhatsAppGreenStart
            )
        )
    }
}

@Composable
private fun SystemIntegrationCard(
    hasNotificationAccess: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    onTriggerTestNotification: () -> Unit,
    onReopenWelcome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "integrações reais",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 20.sp,
            color = Color.White
        )

        Button(
            onClick = onOpenNotificationSettings,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (hasNotificationAccess) WhatsAppGreenStart else Color.White,
                contentColor = if (hasNotificationAccess) Color.White else SettingsIndigoEnd
            ),
            modifier = Modifier.fillMaxWidth().testTag("settings_notif_access_btn")
        ) {
            Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (hasNotificationAccess) "Acesso às notificações ativo" else "Ativar acesso às notificações",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold
            )
        }

        Button(
            onClick = onOpenDefaultHomeSettings,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = SettingsIndigoEnd),
            modifier = Modifier.fillMaxWidth().testTag("settings_default_home_btn")
        ) {
            Icon(Icons.Rounded.Home, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Definir TileCard como Launcher Padrão", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold)
        }

        Button(
            onClick = onTriggerTestNotification,
            colors = ButtonDefaults.buttonColors(containerColor = PinkMagentaStart, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().testTag("settings_test_notif_btn")
        ) {
            Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Testar Notificação + Resposta Rápida", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold)
        }

        Button(
            onClick = onReopenWelcome,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Rever Cartões de Boas-vindas", fontFamily = JetBrainsMonoFamily)
        }
    }
}
