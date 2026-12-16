package com.example.ui.apps

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CalcAmberEnd
import com.example.ui.theme.CalcAmberStart
import com.example.ui.theme.ClockCyanEnd
import com.example.ui.theme.ClockCyanStart
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PulseTealEnd
import com.example.ui.theme.PulseTealStart
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.viewmodel.BatteryStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// ==================== CLOCK & FOCUS CARD APP ====================
@Composable
fun ClockCardApp(onBack: () -> Unit) {
    BackHandler { onBack() }
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val tabs = listOf("relógio", "foco", "cronômetro")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ClockCyanStart, ClockCyanEnd, Color(0xFF15226D))))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("clock_app_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("clock_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                }
                Text("relógio", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val selected = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.2f))
                            .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(label, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (selected) ClockCyanEnd else Color.White)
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
                            cameraDistance = 16f * density.density
                        }
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(28.dp))
                        .padding(22.dp)
                ) {
                    when (page) {
                        0 -> WorldClockCard()
                        1 -> FocusTimerCard()
                        else -> StopwatchCard()
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldClockCard() {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val localFmt = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }
    val dateFmt = remember { SimpleDateFormat("EEEE, d 'de' MMMM", Locale("pt", "BR")) }
    val zones = remember {
        listOf(
            "Recife / Brasília" to "America/Recife",
            "Lisboa" to "Europe/Lisbon",
            "Nova York" to "America/New_York",
            "Tóquio" to "Asia/Tokyo"
        )
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(localFmt.format(Date(now)), fontFamily = JetBrainsMonoFamily, fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(dateFmt.format(Date(now)), fontFamily = SpaceGroteskFamily, fontSize = 16.sp, color = Color.White.copy(alpha = 0.85f))
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            zones.forEach { (city, tzId) ->
                val fmt = SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = TimeZone.getTimeZone(tzId) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(city, fontFamily = SpaceGroteskFamily, fontSize = 15.sp, color = Color.White)
                    Text(fmt.format(Date(now)), fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun FocusTimerCard() {
    var secondsLeft by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
        if (secondsLeft == 0) running = false
    }

    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("modo foco", fontFamily = JetBrainsMonoFamily, fontSize = 16.sp, color = Color.White.copy(alpha = 0.85f))
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = String.format(Locale.US, "%02d:%02d", mins, secs),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 64.sp,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { running = !running },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ClockCyanEnd)
            ) {
                Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                Text(if (running) "Pausar" else "Iniciar", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { running = false; secondsLeft = 25 * 60 },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Resetar")
            }
        }
    }
}

@Composable
private fun StopwatchCard() {
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        var last = System.currentTimeMillis()
        while (running) {
            delay(50L)
            val now = System.currentTimeMillis()
            elapsedMs += (now - last)
            last = now
        }
    }
    val secs = (elapsedMs / 1000) % 60
    val mins = (elapsedMs / 60000)
    val tenths = (elapsedMs % 1000) / 10

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("cronômetro", fontFamily = JetBrainsMonoFamily, fontSize = 16.sp, color = Color.White.copy(alpha = 0.85f))
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = String.format(Locale.US, "%02d:%02d.%02d", mins, secs, tenths),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 52.sp,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { running = !running },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ClockCyanEnd)
            ) {
                Text(if (running) "Parar" else "Iniciar", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { running = false; elapsedMs = 0L },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White)
            ) {
                Text("Zerar", fontFamily = JetBrainsMonoFamily)
            }
        }
    }
}

// ==================== CALCULATOR CARD APP ====================
@Composable
fun CalculatorCardApp(onBack: () -> Unit) {
    BackHandler { onBack() }
    val pagerState = rememberPagerState(pageCount = { 2 })
    val history = remember { mutableStateListOf<String>() }
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var clearOnNextDigit by remember { mutableStateOf(false) }

    fun pressDigit(d: String) {
        if (clearOnNextDigit || display == "0") {
            display = if (d == ".") "0." else d
            clearOnNextDigit = false
        } else if (d != "." || !display.contains(".")) {
            display += d
        }
    }

    fun evaluate(op: String? = pendingOp) {
        val left = firstOperand ?: return
        val right = display.toDoubleOrNull() ?: return
        val res = when (op) {
            "+" -> left + right
            "-" -> left - right
            "×" -> left * right
            "÷" -> if (right != 0.0) left / right else Double.NaN
            else -> right
        }
        val formatted = if (res.isNaN()) "Erro" else if (res % 1.0 == 0.0) res.toLong().toString() else String.format(Locale.US, "%.4f", res).trimEnd('0').trimEnd('.')
        history.add(0, "$left $op $right = $formatted")
        display = formatted
        firstOperand = res.takeIf { !it.isNaN() }
        clearOnNextDigit = true
    }

    fun pressOp(op: String) {
        if (firstOperand != null && !clearOnNextDigit) {
            evaluate()
        } else {
            firstOperand = display.toDoubleOrNull()
        }
        pendingOp = op
        clearOnNextDigit = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CalcAmberStart, CalcAmberEnd)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("calculator_app_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("calc_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                    Text("calculadora", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                }
                Text(
                    text = if (pagerState.currentPage == 0) "arraste -> histórico" else "<- teclado",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                pageSpacing = 14.dp,
                modifier = Modifier.weight(1f)
            ) { page ->
                if (page == 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 18.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.Black.copy(alpha = 0.22f))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = pendingOp?.let { "${firstOperand ?: ""} $it" } ?: "",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 16.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            Text(
                                text = display,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 48.sp,
                                color = Color.White,
                                maxLines = 1,
                                textAlign = TextAlign.End
                            )
                        }

                        val rows = listOf(
                            listOf("C", "⌫", "%", "÷"),
                            listOf("7", "8", "9", "×"),
                            listOf("4", "5", "6", "-"),
                            listOf("1", "2", "3", "+"),
                            listOf("0", ".", "=")
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    row.forEach { key ->
                                        val weight = if (key == "0") 2f else 1f
                                        val isOp = key in listOf("÷", "×", "-", "+", "=")
                                        Box(
                                            modifier = Modifier
                                                .weight(weight)
                                                .height(64.dp)
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(
                                                    if (key == "=") Color.White
                                                    else if (isOp) Color.White.copy(alpha = 0.28f)
                                                    else Color.White.copy(alpha = 0.16f)
                                                )
                                                .clickable {
                                                    when (key) {
                                                        "C" -> { display = "0"; firstOperand = null; pendingOp = null }
                                                        "⌫" -> display = if (display.length > 1) display.dropLast(1) else "0"
                                                        "%" -> display = ((display.toDoubleOrNull() ?: 0.0) / 100.0).toString()
                                                        "÷", "×", "-", "+" -> pressOp(key)
                                                        "=" -> { evaluate(); pendingOp = null; firstOperand = null }
                                                        else -> pressDigit(key)
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = key,
                                                fontFamily = SpaceGroteskFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 24.sp,
                                                color = if (key == "=") CalcAmberEnd else Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 18.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.Black.copy(alpha = 0.22f))
                            .padding(20.dp)
                    ) {
                        Text("histórico", fontFamily = JetBrainsMonoFamily, fontSize = 24.sp, color = Color.White)
                        Spacer(modifier = Modifier.height(12.dp))
                        if (history.isEmpty()) {
                            Text("Nenhum cálculo ainda.", fontFamily = JetBrainsMonoFamily, color = Color.White.copy(alpha = 0.7f))
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(history) { entry ->
                                    Text(
                                        text = entry,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 15.sp,
                                        color = Color.White,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.14f))
                                            .padding(12.dp)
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

// ==================== SYSTEM PULSE & COMPASS CARD APP ====================
@Composable
fun SystemPulseCardApp(
    battery: BatteryStatus,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var hasCompass by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        if (accel == null || mag == null) {
            hasCompass = false
            onDispose { }
        } else {
            val grav = FloatArray(3)
            val geomag = FloatArray(3)
            val rotMat = FloatArray(9)
            val orient = FloatArray(3)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                        System.arraycopy(event.values, 0, grav, 0, 3)
                    } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                        System.arraycopy(event.values, 0, geomag, 0, 3)
                    }
                    if (SensorManager.getRotationMatrix(rotMat, null, grav, geomag)) {
                        SensorManager.getOrientation(rotMat, orient)
                        val deg = Math.toDegrees(orient[0].toDouble()).toFloat()
                        azimuthDeg = (deg + 360f) % 360f
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val storageStats = remember {
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalGb = (stat.blockCountLong * stat.blockSizeLong) / (1024f * 1024f * 1024f)
            val freeGb = (stat.availableBlocksLong * stat.blockSizeLong) / (1024f * 1024f * 1024f)
            "${freeGb.roundToInt()} GB livres de ${totalGb.roundToInt()} GB"
        }.getOrDefault("Armazenamento ativo")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PulseTealStart, PulseTealEnd)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("system_app_screen")
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("system_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                }
                Text("sistema", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
            }

            // Battery Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                    Column {
                        Text("${battery.percent}% • ${if (battery.isCharging) "Carregando" else "Em uso"}", fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                        Text("Saúde: ${battery.healthLabel} • ${battery.temperatureCelsius}°C", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                    }
                }
            }

            // Storage Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(Icons.Rounded.Storage, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                    Column {
                        Text("armazenamento", fontFamily = JetBrainsMonoFamily, fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                        Text(storageStats, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White)
                    }
                }
            }

            // Live Sensor Compass Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Explore, contentDescription = null, tint = Color.White)
                            Text("bússola", fontFamily = JetBrainsMonoFamily, fontSize = 14.sp, color = Color.White)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (hasCompass) "${azimuthDeg.roundToInt()}° N" else "Sensor magnético ausente neste dispositivo",
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (hasCompass) 26.sp else 14.sp,
                            color = Color.White
                        )
                    }
                    if (hasCompass) {
                        Canvas(modifier = Modifier.size(72.dp).aspectRatio(1f)) {
                            drawCircle(color = Color.White.copy(alpha = 0.25f))
                            val rad = Math.toRadians((-azimuthDeg - 90).toDouble())
                            val end = Offset(
                                x = center.x + (size.minDimension * 0.38f * cos(rad)).toFloat(),
                                y = center.y + (size.minDimension * 0.38f * sin(rad)).toFloat()
                            )
                            drawLine(color = Color.White, start = center, end = end, strokeWidth = 6f, cap = StrokeCap.Round)
                        }
                    }
                }
            }

            Button(
                onClick = { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = PulseTealEnd),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Wifi, contentDescription = null)
                Text("  Configurações de Wi-Fi", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}
