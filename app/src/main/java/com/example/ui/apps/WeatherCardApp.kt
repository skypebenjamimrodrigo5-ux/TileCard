package com.example.ui.apps

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.CitySearchResult
import com.example.model.WeatherData
import com.example.model.WeatherUiState
import com.example.ui.components.SunAndCloudArt
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.WeatherSkyEnd
import com.example.ui.theme.WeatherSkyMid
import com.example.ui.theme.WeatherSkyStart
import com.example.ui.theme.WeatherSunLime
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun WeatherCardApp(
    weatherState: WeatherUiState,
    citySearchResults: List<CitySearchResult>,
    isSearchingCity: Boolean,
    onRefresh: () -> Unit,
    onSearchCity: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
    onDetectLocation: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onDetectLocation()
    }

    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val tabLabels = listOf("agora", "7 dias", "cidades")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(WeatherSkyStart, WeatherSkyMid, WeatherSkyEnd)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("weather_app_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Metro Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("weather_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "clima",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                }

                Row {
                    IconButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) onDetectLocation()
                            else locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                        modifier = Modifier.testTag("weather_gps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Usar minha localização",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onRefresh, modifier = Modifier.testTag("weather_refresh_button")) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Atualizar previsão",
                            tint = Color.White
                        )
                    }
                }
            }

            // Card tab selector pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                tabLabels.forEachIndexed { idx, label ->
                    val selected = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) Color.White else Color.White.copy(alpha = 0.22f)
                            )
                            .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selected) Color(0xFF283A8F) else Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3D Swiping Card Pager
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
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(28.dp))
                        .padding(20.dp)
                ) {
                    when (page) {
                        0 -> WeatherNowCard(weatherState = weatherState, onRetry = onRefresh)
                        1 -> WeatherWeeklyCard(weatherState = weatherState)
                        else -> WeatherCitySearchCard(
                            citySearchResults = citySearchResults,
                            isSearching = isSearchingCity,
                            onSearch = onSearchCity,
                            onSelectCity = {
                                onSelectCity(it)
                                scope.launch { pagerState.animateScrollToPage(0) }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherNowCard(
    weatherState: WeatherUiState,
    onRetry: () -> Unit
) {
    when (weatherState) {
        is WeatherUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Buscando clima ao vivo...", fontFamily = JetBrainsMonoFamily, color = Color.White)
                }
            }
        }
        is WeatherUiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = weatherState.message,
                        fontFamily = JetBrainsMonoFamily,
                        color = Color.White
                    )
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                    ) {
                        Text("Tentar novamente", fontFamily = JetBrainsMonoFamily)
                    }
                }
            }
        }
        is WeatherUiState.Success -> {
            val data: WeatherData = weatherState.data
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = data.cityName.lowercase(),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 36.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${data.tempCelsius}°",
                                    fontFamily = SpaceGroteskFamily,
                                    fontSize = 72.sp,
                                    lineHeight = 72.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "graus",
                                    fontFamily = SpaceGroteskFamily,
                                    fontSize = 22.sp,
                                    color = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
                                )
                            }
                            Text(
                                text = data.conditionText,
                                fontFamily = SpaceGroteskFamily,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Text(
                                text = "sensação de ${data.apparentTemp}°",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        SunAndCloudArt(modifier = Modifier.size(width = 132.dp, height = 96.dp))
                    }
                }

                // Telemetry Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = Color.White)
                            Column {
                                Text("umidade", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                Text("${data.humidityPercent}%", fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Air, contentDescription = null, tint = Color.White)
                            Column {
                                Text("vento", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                Text("${data.windSpeedKmh} km/h", fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                            }
                        }
                    }
                }

                // Hourly horizontal card strip
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "próximas horas",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(data.hourly) { item ->
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(WeatherSunLime)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${item.tempCelsius}°",
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = item.timeLabel,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherWeeklyCard(weatherState: WeatherUiState) {
    val data = (weatherState as? WeatherUiState.Success)?.data
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "previsão 7 dias",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 24.sp,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(14.dp))
        if (data == null) {
            Text("Carregando dias...", fontFamily = JetBrainsMonoFamily, color = Color.White)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(data.daily) { day ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = day.dayLabel,
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                text = "chuva ${day.precipitationProb}%",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Text(
                            text = "${day.minTemp}° / ${day.maxTemp}°",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherCitySearchCard(
    citySearchResults: List<CitySearchResult>,
    isSearching: Boolean,
    onSearch: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val quickCities = remember {
        listOf(
            CitySearchResult("Igarassu", "Pernambuco", "Brasil", -7.8342, -34.9061),
            CitySearchResult("Recife", "Pernambuco", "Brasil", -8.0476, -34.8770),
            CitySearchResult("São Paulo", "São Paulo", "Brasil", -23.5505, -46.6333),
            CitySearchResult("Rio de Janeiro", "Rio de Janeiro", "Brasil", -22.9068, -43.1729),
            CitySearchResult("Lisboa", "Lisboa", "Portugal", 38.7223, -9.1393)
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "escolher cidade",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 24.sp,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                onSearch(it)
            },
            placeholder = {
                Text("Buscar cidade...", fontFamily = JetBrainsMonoFamily, color = Color.White.copy(alpha = 0.7f))
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White)
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.White.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth().testTag("weather_city_search_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isSearching) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
        }

        val listToShow = if (query.trim().length >= 2 && citySearchResults.isNotEmpty()) {
            citySearchResults
        } else {
            quickCities
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listToShow) { city ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable { onSelectCity(city) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color.White)
                    Column {
                        Text(
                            text = city.name,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Text(
                            text = listOfNotNull(city.admin1, city.country).joinToString(", "),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}
