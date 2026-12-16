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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Swipe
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
            .padding(vertical = 18.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top step indicator pills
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

            Spacer(modifier = Modifier.height(18.dp))

            // 3D Swiping Card Pager matching all other TileCard apps!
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
                        .graphicsLayer {
                            rotationY = pageOffset * -24f
                            scaleY = 1f - (abs(pageOffset) * 0.06f).coerceAtMost(0.1f)
                            cameraDistance = 16f * density.density
                        }
                ) {
                    when (page) {
                        0 -> WelcomeHeroStep(
                            onNext = { scope.launch { pagerState.animateScrollToPage(1) } }
                        )
                        1 -> WelcomeInteractiveDemoStep(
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
                        Text("música & clima", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        Text("Apps próprios no estilo cartão, com som ao vivo e previsão em tempo real.", fontSize = 12.sp, lineHeight = 16.sp, color = Color.White.copy(alpha = 0.9f))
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
                        Text("registros & mais", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        Text("Histórico de ligações, relógio, calculadora e ajustes completos.", fontSize = 12.sp, lineHeight = 16.sp, color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        SwipeToContinueCard(
            label = "arraste o cartão para ver os gestos",
            hint = "ou deslize a tela para o lado",
            gradientColors = listOf(PinkMagentaStart, PinkMagentaEnd),
            testTag = "welcome_swipe_card",
            onConfirmed = onNext
        )
    }
}

@Composable
private fun WelcomeInteractiveDemoStep(onNext: () -> Unit) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val infinite = rememberInfiniteTransition(label = "demo_flip")
    val demoTilt by infinite.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Reverse),
        label = "demo_tilt"
    )
    val density = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF222531))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Swipe, contentDescription = null, tint = PinkMagentaStart)
                        Text("gestos em 3D", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                    }
                    Text(
                        text = "• Toque 1x no tile: abre o app direto.\n" +
                            "• Segure e arraste de leve: prévia elástica em blob das notificações.\n" +
                            "• Arraste até o fim: gira e centraliza o cartão de recentes para responder sem sair do Launcher!",
                        fontFamily = displayFont,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }

            // Animated Mini Live Tile Demo Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .graphicsLayer {
                        rotationY = demoTilt
                        cameraDistance = 14f * density.density
                    }
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(RoyalBlueStart, RoyalBlueEnd)))
                    .padding(20.dp)
            ) {
                Text(
                    text = "3",
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 96.sp,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(38.dp).align(Alignment.TopEnd)
                )
                Column(modifier = Modifier.align(Alignment.BottomEnd), horizontalAlignment = Alignment.End) {
                    Text("Cartão Interativo 3D", fontFamily = displayFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                    Text("Arraste qualquer tile lateralmente", fontFamily = accentFont, fontSize = 12.sp, color = Color.White.copy(alpha = 0.86f))
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        SwipeToContinueCard(
            label = "continuar para permissões",
            hint = "deslize o cartão para a direita",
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
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF222531))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        text = "• Seus apps, notificações e preferências ficam exclusivamente no seu aparelho.\n" +
                            "• O acesso às notificações exibe mensagens nos Live Tiles e permite respostas rápidas.\n" +
                            "• O app de Clima consulta apenas a cidade escolhida via Open-Meteo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f),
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
                    .padding(18.dp)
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
                        Spacer(modifier = Modifier.height(4.dp))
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
                    .padding(18.dp)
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
                        Spacer(modifier = Modifier.height(4.dp))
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

        Spacer(modifier = Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SwipeToContinueCard(
                label = "aceitar e abrir launcher",
                hint = "arraste para entrar na sua tela inicial",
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
fun SwipeToContinueCard(
    label: String,
    hint: String,
    gradientColors: List<Color>,
    testTag: String,
    onConfirmed: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val density = LocalDensity.current
    val accentFont = LocalLauncherAccentFont.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
            .testTag(testTag)
    ) {
        val maxDragPx = with(density) { (maxWidth - 78.dp).toPx() }.coerceAtLeast(100f)
        val progress = (offsetX.value / maxDragPx).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = label,
                    fontFamily = accentFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.9f - progress * 0.4f)
                )
                Text(
                    text = hint,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .padding(7.dp)
                .size(68.dp)
                .graphicsLayer {
                    rotationY = progress * 24f
                    cameraDistance = 12f * density.density
                }
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(gradientColors))
                .clickable { onConfirmed() }
                .pointerInput(maxDragPx) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                if (offsetX.value > maxDragPx * 0.55f) {
                                    offsetX.animateTo(maxDragPx, spring(stiffness = Spring.StiffnessMediumLow))
                                    delay(90L)
                                    onConfirmed()
                                } else {
                                    offsetX.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch { offsetX.animateTo(0f, spring()) }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch {
                                val next = (offsetX.value + dragAmount).coerceIn(0f, maxDragPx)
                                offsetX.snapTo(next)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
