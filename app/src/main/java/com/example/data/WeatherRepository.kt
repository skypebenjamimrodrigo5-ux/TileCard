package com.example.data

import com.example.model.CitySearchResult
import com.example.model.DailyForecast
import com.example.model.HourlyForecast
import com.example.model.WeatherData
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    val current: CurrentWeatherDto?,
    val hourly: HourlyWeatherDto?,
    val daily: DailyWeatherDto?
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    @Json(name = "temperature_2m") val temperature2m: Double,
    @Json(name = "apparent_temperature") val apparentTemperature: Double,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double,
    @Json(name = "weather_code") val weatherCode: Int,
    @Json(name = "is_day") val isDay: Int
)

@JsonClass(generateAdapter = true)
data class HourlyWeatherDto(
    val time: List<String>,
    @Json(name = "temperature_2m") val temperature2m: List<Double>,
    @Json(name = "weather_code") val weatherCode: List<Int>
)

@JsonClass(generateAdapter = true)
data class DailyWeatherDto(
    val time: List<String>,
    @Json(name = "weather_code") val weatherCode: List<Int>,
    @Json(name = "temperature_2m_max") val temperatureMax: List<Double>,
    @Json(name = "temperature_2m_min") val temperatureMin: List<Double>,
    @Json(name = "precipitation_probability_max") val precipitationProbMax: List<Int>?
)

@JsonClass(generateAdapter = true)
data class GeocodingResponse(
    val results: List<GeocodingItemDto>?
)

@JsonClass(generateAdapter = true)
data class GeocodingItemDto(
    val name: String,
    val admin1: String?,
    val country: String?,
    val latitude: Double,
    val longitude: Double
)

interface OpenMeteoForecastApi {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code,is_day",
        @Query("hourly") hourly: String = "temperature_2m,weather_code",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7
    ): OpenMeteoResponse
}

interface OpenMeteoGeocodingApi {
    @GET("v1/search")
    suspend fun searchCity(
        @Query("name") name: String,
        @Query("count") count: Int = 6,
        @Query("language") language: String = "pt",
        @Query("format") format: String = "json"
    ): GeocodingResponse
}

class WeatherRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val forecastApi = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoForecastApi::class.java)

    private val geocodingApi = Retrofit.Builder()
        .baseUrl("https://geocoding-api.open-meteo.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoGeocodingApi::class.java)

    suspend fun fetchWeather(cityName: String, lat: Double, lon: Double): Result<WeatherData> {
        return runCatching {
            val response = forecastApi.getForecast(latitude = lat, longitude = lon)
            val cur = response.current ?: error("Dados climáticos indisponíveis")

            val hourlyList = buildList {
                val h = response.hourly
                if (h != null) {
                    val nowPrefix = SimpleDateFormat("yyyy-MM-dd'T'HH", Locale.US).format(Date())
                    val startIdx = h.time.indexOfFirst { it.startsWith(nowPrefix) }.coerceAtLeast(0)
                    val endIdx = (startIdx + 12).coerceAtMost(h.time.size)
                    for (i in startIdx until endIdx) {
                        val rawTime = h.time[i]
                        val hhmm = rawTime.substringAfter("T", "12:00").take(5)
                        add(
                            HourlyForecast(
                                timeLabel = hhmm,
                                tempCelsius = h.temperature2m.getOrElse(i) { cur.temperature2m }.roundToInt(),
                                weatherCode = h.weatherCode.getOrElse(i) { cur.weatherCode }
                            )
                        )
                    }
                }
            }

            val dayParser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val dayFormatter = SimpleDateFormat("EEE, dd", Locale("pt", "BR"))
            val dailyList = buildList {
                val d = response.daily
                if (d != null) {
                    for (i in d.time.indices) {
                        val label = if (i == 0) {
                            "Hoje"
                        } else {
                            try {
                                val parsed = dayParser.parse(d.time[i])
                                parsed?.let { dayFormatter.format(it).replaceFirstChar { c -> c.uppercase() } }
                                    ?: d.time[i]
                            } catch (_: Exception) {
                                d.time[i]
                            }
                        }
                        add(
                            DailyForecast(
                                dayLabel = label,
                                minTemp = d.temperatureMin.getOrElse(i) { cur.temperature2m }.roundToInt(),
                                maxTemp = d.temperatureMax.getOrElse(i) { cur.temperature2m }.roundToInt(),
                                weatherCode = d.weatherCode.getOrElse(i) { cur.weatherCode },
                                precipitationProb = d.precipitationProbMax?.getOrNull(i) ?: 0
                            )
                        )
                    }
                }
            }

            WeatherData(
                cityName = cityName,
                tempCelsius = cur.temperature2m.roundToInt(),
                apparentTemp = cur.apparentTemperature.roundToInt(),
                conditionText = mapWeatherCodeToPtBr(cur.weatherCode, cur.isDay == 1),
                weatherCode = cur.weatherCode,
                isDay = cur.isDay == 1,
                humidityPercent = cur.relativeHumidity2m,
                windSpeedKmh = cur.windSpeed10m.roundToInt(),
                hourly = hourlyList,
                daily = dailyList,
                updatedMillis = System.currentTimeMillis()
            )
        }
    }

    suspend fun searchCities(query: String): Result<List<CitySearchResult>> {
        if (query.trim().length < 2) return Result.success(emptyList())
        return runCatching {
            val res = geocodingApi.searchCity(name = query.trim())
            res.results.orEmpty().map {
                CitySearchResult(
                    name = it.name,
                    admin1 = it.admin1,
                    country = it.country,
                    latitude = it.latitude,
                    longitude = it.longitude
                )
            }
        }
    }

    companion object {
        fun mapWeatherCodeToPtBr(code: Int, isDay: Boolean = true): String = when (code) {
            0 -> if (isDay) "Céu limpo e ensolarado" else "Noite de céu limpo"
            1 -> "Predominantemente limpo"
            2 -> "Sol parcialmente nublado"
            3 -> "Céu encoberto"
            45, 48 -> "Neblina ou nevoeiro"
            51, 53, 55 -> "Garoa leve"
            61, 63, 65 -> "Chuva moderada"
            80, 81, 82 -> "Pancadas de chuva"
            95, 96, 99 -> "Tempestade com raios"
            else -> "Tempo estável"
        }
    }
}
