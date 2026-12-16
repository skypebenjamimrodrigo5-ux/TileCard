package com.example.ui.apps

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CallDirection
import com.example.data.CallLogItem
import com.example.data.CallLogRepository
import com.example.ui.theme.CallLogEnd
import com.example.ui.theme.CallLogStart
import com.example.ui.theme.LocalLauncherAccentFont
import com.example.ui.theme.LocalLauncherDisplayFont
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun CallLogCardApp(onBack: () -> Unit) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val repo = remember { CallLogRepository(context) }
    var hasPermission by remember { mutableStateOf(repo.hasCallLogPermission()) }
    var calls by remember { mutableStateOf<List<CallLogItem>>(emptyList()) }
    var refreshTrigger by remember { mutableStateOf(0) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) refreshTrigger++
    }

    LaunchedEffect(hasPermission, refreshTrigger) {
        if (hasPermission) {
            calls = repo.loadRecentCalls()
        }
    }

    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val tabs = listOf("todas", "perdidas", "efetuadas")

    fun openDialer(number: String?) {
        val uri = if (number.isNullOrBlank() || number == "Número privado") {
            Uri.parse("tel:")
        } else {
            Uri.parse("tel:$number")
        }
        runCatching {
            context.startActivity(Intent(Intent.ACTION_DIAL, uri))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CallLogStart, CallLogEnd, Color(0xFF0F2566))))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("call_log_app_screen")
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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("call_log_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                    Text(
                        text = "registros de telefone",
                        fontFamily = accentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row {
                    IconButton(
                        onClick = { openDialer(null) },
                        modifier = Modifier.testTag("call_log_dialer_button")
                    ) {
                        Icon(Icons.Rounded.Dialpad, contentDescription = "Abrir discador", tint = Color.White)
                    }
                    IconButton(
                        onClick = {
                            if (hasPermission) refreshTrigger++
                            else permissionLauncher.launch(Manifest.permission.READ_CALL_LOG)
                        },
                        modifier = Modifier.testTag("call_log_refresh_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Atualizar chamadas", tint = Color.White)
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
                            fontFamily = accentFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selected) CallLogEnd else Color.White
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
                val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 18.dp)
                        .graphicsLayer {
                            rotationY = offset * -22f
                            scaleY = 1f - (abs(offset) * 0.06f).coerceAtMost(0.1f)
                            cameraDistance = 16f * density.density
                        }
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.Black.copy(alpha = 0.22f))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(28.dp))
                        .padding(20.dp)
                ) {
                    if (!hasPermission) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "acesso aos registros",
                                fontFamily = accentFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Permita a leitura do histórico de chamadas para visualizar ligações recebidas, efetuadas e perdidas nos cartões.",
                                fontFamily = displayFont,
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.READ_CALL_LOG) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = CallLogEnd),
                                modifier = Modifier.fillMaxWidth().testTag("call_log_grant_permission_btn")
                            ) {
                                Text("Permitir registros de chamadas", fontFamily = accentFont, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { openDialer(null) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Abrir Discador", fontFamily = accentFont)
                            }
                        }
                    } else {
                        val filtered = when (page) {
                            1 -> calls.filter { it.direction == CallDirection.MISSED || it.direction == CallDirection.REJECTED }
                            2 -> calls.filter { it.direction == CallDirection.OUTGOING }
                            else -> calls
                        }

                        if (filtered.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.PhoneDisabled, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(44.dp))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Nenhum registro encontrado nesta aba.",
                                        fontFamily = accentFont,
                                        fontSize = 13.sp,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(filtered, key = { it.id }) { item ->
                                    CallLogRowCard(
                                        item = item,
                                        onClickDial = { openDialer(item.number) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CallLogRowCard(
    item: CallLogItem,
    onClickDial: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val (dirIcon, dirTint) = when (item.direction) {
        CallDirection.INCOMING -> Icons.AutoMirrored.Rounded.CallReceived to Color(0xFF4ADE80)
        CallDirection.OUTGOING -> Icons.AutoMirrored.Rounded.CallMade to Color(0xFF60A5FA)
        CallDirection.MISSED, CallDirection.REJECTED -> Icons.AutoMirrored.Rounded.CallMissed to Color(0xFFF87171)
        CallDirection.OTHER -> Icons.Rounded.Call to Color.White
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .clickable(onClick = onClickDial)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("call_log_row_${item.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(dirTint.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(dirIcon, contentDescription = item.direction.label, tint = dirTint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = item.displayName,
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.direction.label} • ${item.formattedDuration}",
                    fontFamily = accentFont,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = item.formattedDate,
                fontFamily = accentFont,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
            Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = "Ligar para ${item.displayName}",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
