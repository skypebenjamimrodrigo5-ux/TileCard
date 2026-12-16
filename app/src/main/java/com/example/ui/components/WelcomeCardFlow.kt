package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CallLogEnd
import com.example.ui.theme.CallLogStart
import com.example.ui.theme.LocalLauncherAccentFont
import com.example.ui.theme.LocalLauncherDisplayFont
import com.example.ui.theme.MusicVioletEnd
import com.example.ui.theme.MusicVioletStart
import com.example.ui.theme.PinkMagentaEnd
import com.example.ui.theme.PinkMagentaStart
import com.example.ui.theme.RoyalBlueEnd
import com.example.ui.theme.RoyalBlueStart
import com.example.ui.theme.SettingsIndigoEnd
import com.example.ui.theme.SettingsIndigoStart
import com.example.ui.theme.WhatsAppGreenEnd
import com.example.ui.theme.WhatsAppGreenStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun WelcomeCardFlow(
    hasNotificationAccess: Boolean,
    showTileLabels: Boolean,
    onToggleShowTileLabels: (Boolean) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    onFinish: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val accentFont = LocalLauncherAccentFont.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0E0F14), Color(0xFF171923), Color(0xFF11121A))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "tilecard",
                    fontFamily = accentFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 1, 2).forEach { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 28.dp else 10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) PinkMagentaStart else Color.White.copy(alpha = 0.25f)
                                )
                                .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Vertical swipe-up card flow revealing style preference, gestures, and terms
            VerticalPager(
                state = pagerState,
                contentPadding = PaddingValues(vertical = 4.dp),
                pageSpacing = 12.dp,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
            ) { page ->
                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationX = pageOffset * 16f
                            scaleX = 1f - (abs(pageOffset) * 0.05f).coerceAtMost(0.1f)
                            cameraDistance = 16f * density.density
                        }
                ) {
                    when (page) {
                        0 -> WelcomeHeroStep(
                            onNext = { scope.launch { pagerState.animateScrollToPage(1) } }
                        )
                        1 -> WelcomeTileStyleAndGesturesStep(
                            showTileLabels = showTileLabels,
                            onToggleShowTileLabels = onToggleShowTileLabels,
                            onNext = { scope.launch { pagerState.animateScrollToPage(2) } }
                        )
                        else -> WelcomeTermsAndPermissionsStep(
                            hasNotificationAccess = hasNotificationAccess,
                            onOpenNotificationSettings = onOpenNotificationSettings,
                            onOpenDefaultHomeSettings = onOpenDefaultHomeSettings,
                            onBack = { scope.launch { pagerState.animateScrollToPage(1) } },
                            onFinish = onFinish
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeHeroStep(onNext: () -> Unit) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val infinite = rememberInfiniteTransition(label = "hero_float")
    val floatY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
        label = "float_y"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(450)) + slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { 40 }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(SettingsIndigoStart, PinkMagentaStart)))
                        .padding(24.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.tilecard_icon_fg_1797375850971),
                                contentDescription = "Ícone do TileCard Launcher",
                                modifier = Modifier
                                    .size(66.dp)
                                    .graphicsLayer { translationY = floatY }
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            )
                            Column {
                                Text(
                                    text = "bem-vindo ao",
                                    fontFamily = accentFont,
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = "TileCard",
                                    fontFamily = displayFont,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Text(
                            text = "Seu Android com a alma dos Live Tiles e a fluidez de cartões interativos em 3D.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.94f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(MusicVioletStart, MusicVioletEnd)))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                        Text("música & fotos", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        Text("Conecte suas pastas do aparelho e tenha player, álbuns e galeria ao vivo.", fontSize = 12.sp, lineHeight = 16.sp, color = Color.White.copy(alpha = 0.9f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(CallLogStart, CallLogEnd)))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                        Text("notas & pastas", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        Text("Notas offline instantâneas, histórico de ligações e pastas animadas.", fontSize = 12.sp, lineHeight = 16.sp, color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SwipeUpToContinueCard(
            label = "arraste para cima para continuar",
            hint = "ou toque para configurar o visual dos ícones",
            gradientColors = listOf(PinkMagentaStart, PinkMagentaEnd),
            testTag = "welcome_swipe_card",
            onConfirmed = onNext
        )
    }
}

@Composable
private fun WelcomeTileStyleAndGesturesStep(
    showTileLabels: Boolean,
    onToggleShowTileLabels: (Boolean) -> Unit,
    onNext: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF222531))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "nome nos cartões?",
                        fontFamily = accentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Escolha como quer ver os apps na tela inicial (você pode mudar depois nos Ajustes):",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Option 1: Show app labels (Classic readable)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (showTileLabels) Brush.linearGradient(listOf(RoyalBlueStart, RoyalBlueEnd))
                                    else Brush.linearGradient(listOf(Color(0xFF2B2F3D), Color(0xFF2B2F3D)))
                                )
                                .border(
                                    width = if (showTileLabels) 2.dp else 1.dp,
                                    color = if (showTileLabels) Color.White else Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { onToggleShowTileLabels(true) }
                                .padding(14.dp)
                                .testTag("welcome_labels_on_card")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Apps, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                Text("Com nomes", fontFamily = displayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                                Text("Nome grande e legível embaixo de cada tile", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                            }
                        }

                        // Option 2: Icon only (Original design)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (!showTileLabels) Brush.linearGradient(listOf(PinkMagentaStart, PinkMagentaEnd))
                                    else Brush.linearGradient(listOf(Color(0xFF2B2F3D), Color(0xFF2B2F3D)))
                                )
                                .border(
                                    width = if (!showTileLabels) 2.dp else 1.dp,
                                    color = if (!showTileLabels) Color.White else Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { onToggleShowTileLabels(false) }
                                .padding(14.dp)
                                .testTag("welcome_labels_off_card")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                Text("Só ícones", fontFamily = displayFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                                Text("Visual limpo estilo design original sem texto", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1E222E))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "dicas rápidas",
                        fontFamily = accentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = PinkMagentaStart
                    )
                    Text(
                        text = "• Arraste qualquer cartão para o lado para ver notificações ou resumo do app.\n" +
                            "• Segure no espaço vazio abaixo dos tiles para criar pastas laranjas animadas.\n" +
                            "• Puxe o topo para ver notificações e arraste mais uma vez para controles rápidos.",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SwipeUpToContinueCard(
            label = "arraste para cima: ver termos",
            hint = "último passo para abrir o launcher",
            gradientColors = listOf(RoyalBlueStart, RoyalBlueEnd),
            testTag = "welcome_demo_swipe_card",
            onConfirmed = onNext
        )
    }
}

@Composable
private fun WelcomeTermsAndPermissionsStep(
    hasNotificationAccess: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF222531))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = PinkMagentaStart)
                        Text(
                            text = "termos & privacidade",
                            fontFamily = accentFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "• Seus apps, notas, pastas e notificações ficam 100% no seu aparelho.\n" +
                            "• Suas pastas de Música e Galeria usam acesso seguro do Android somente onde você escolher.\n" +
                            "• O app de Clima consulta apenas a cidade configurada via Open-Meteo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.84f),
                        lineHeight = 19.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            if (hasNotificationAccess) listOf(WhatsAppGreenStart, WhatsAppGreenEnd)
                            else listOf(RoyalBlueStart, RoyalBlueEnd)
                        )
                    )
                    .clickable(onClick = onOpenNotificationSettings)
                    .padding(16.dp)
                    .testTag("welcome_notification_perm_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasNotificationAccess) "notificações ativas" else "ativar live notifications",
                            fontFamily = accentFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (hasNotificationAccess) {
                                "Tudo pronto! Suas mensagens aparecerão nos cartões."
                            } else {
                                "Toque para permitir leitura de notificações e respostas nos tiles."
                            },
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Icon(
                        imageVector = if (hasNotificationAccess) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(SettingsIndigoStart, SettingsIndigoEnd)))
                    .clickable(onClick = onOpenDefaultHomeSettings)
                    .padding(16.dp)
                    .testTag("welcome_home_perm_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "definir como launcher padrão",
                            fontFamily = accentFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Opcional: use o TileCard como tela inicial oficial do aparelho.",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SwipeUpToContinueCard(
                label = "arraste para cima e abrir",
                hint = "aceitar termos e entrar no launcher",
                gradientColors = listOf(WhatsAppGreenStart, WhatsAppGreenEnd),
                testTag = "welcome_finish_swipe_card",
                onConfirmed = onFinish
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = onBack,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text("Voltar", fontFamily = accentFont)
                }
                Button(
                    onClick = onFinish,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    modifier = Modifier.testTag("welcome_enter_button")
                ) {
                    Text("Entrar agora", fontFamily = accentFont, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SwipeUpToContinueCard(
    label: String,
    hint: String,
    gradientColors: List<Color>,
    testTag: String,
    onConfirmed: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val offsetY = remember { Animatable(0f) }
    val density = LocalDensity.current
    val accentFont = LocalLauncherAccentFont.current

    val infinite = rememberInfiniteTransition(label = "swipe_up_hint")
    val nudge by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "arrow_nudge"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
            .clickable { onConfirmed() }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            if (offsetY.value < -36f) {
                                offsetY.animateTo(-72f, spring(stiffness = Spring.StiffnessMediumLow))
                                delay(70L)
                                onConfirmed()
                            } else {
                                offsetY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch { offsetY.animateTo(0f, spring()) }
                    },
                    onVerticalDrag = { _, dragAmount ->
                        scope.launch {
                            val next = (offsetY.value + dragAmount).coerceIn(-90f, 12f)
                            offsetY.snapTo(next)
                        }
                    }
                )
            }
            .testTag(testTag)
    ) {
        val progress = (-offsetY.value / 72f).coerceIn(0f, 1f)

        Row(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, offsetY.value.roundToInt()) }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .graphicsLayer {
                        rotationX = progress * 20f
                        cameraDistance = 12f * density.density
                    }
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(gradientColors)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier
                        .size(34.dp)
                        .graphicsLayer { translationY = nudge }
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontFamily = accentFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = hint,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.68f)
                )
            }
        }
    }
}
