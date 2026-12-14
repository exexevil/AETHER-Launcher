package com.example.weather

import android.content.Context
import com.example.core.model.ForecastDay
import com.example.core.model.NetrokonaLocation
import com.example.core.model.WeatherState
import com.example.data.local.PreferencesRepository
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class CachedNetrokonaWeather(
    val temperatureC: Double,
    val todayHighC: Double? = null,
    val todayLowC: Double? = null,
    val weatherCode: Int,
    val humidityPercent: Int? = null,
    val windKmh: Double? = null,
    val updatedAtMillis: Long,
    val forecastDates: List<String> = emptyList(),
    val forecastCodes: List<Int> = emptyList(),
    val forecastMaxC: List<Double> = emptyList(),
    val forecastMinC: List<Double> = emptyList()
)

class WeatherRepository(
    context: Context,
    private val preferencesRepository: PreferencesRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val cachedAdapter = moshi.adapter(CachedNetrokonaWeather::class.java)

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val forecastApi: OpenMeteoForecastApi = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoForecastApi::class.java)

    private val _weatherState = MutableStateFlow(
        WeatherState(cityName = NetrokonaLocation.CITY_NAME)
    )
    val weatherState: StateFlow<WeatherState> = _weatherState.asStateFlow()

    private var lastFetchMillis: Long = 0L

    init {
        scope.launch { loadPersistedCacheIfAny() }
    }

    private suspend fun loadPersistedCacheIfAny() {
        val json = preferencesRepository.cachedWeatherJsonFlow.first() ?: return
        val cached = runCatching { cachedAdapter.fromJson(json) }.getOrNull() ?: return
        val count = minOf(
            cached.forecastDates.size,
            cached.forecastCodes.size,
            cached.forecastMaxC.size,
            cached.forecastMinC.size
        )
        val forecast = (0 until count).map { i ->
            ForecastDay(
                dateLabel = cached.forecastDates[i],
                weatherCode = cached.forecastCodes[i],
                maxTempC = cached.forecastMaxC[i],
                minTempC = cached.forecastMinC[i]
            )
        }
        lastFetchMillis = cached.updatedAtMillis
        _weatherState.value = WeatherState(
            isLoading = false,
            cityName = NetrokonaLocation.CITY_NAME,
            temperatureC = cached.temperatureC,
            todayHighC = cached.todayHighC ?: forecast.firstOrNull()?.maxTempC,
            todayLowC = cached.todayLowC ?: forecast.firstOrNull()?.minTempC,
            weatherCode = cached.weatherCode,
            humidityPercent = cached.humidityPercent,
            windKmh = cached.windKmh,
            updatedAtMillis = cached.updatedAtMillis,
            forecast = forecast,
            errorMessage = null,
            isStale = true
        )
    }

    /**
     * Fetches live Open-Meteo weather strictly for Netrokona, Bangladesh in Celsius.
     * Never uses device GPS location and never switches to another city.
     */
    suspend fun refreshWeather(force: Boolean = false) = withContext(Dispatchers.IO) {
        if (_weatherState.value.temperatureC == null) {
            loadPersistedCacheIfAny()
        }

        val now = System.currentTimeMillis()
        val cacheAge = now - lastFetchMillis
        if (!force && cacheAge < 30 * 60 * 1000L && _weatherState.value.temperatureC != null && !_weatherState.value.isStale) {
            return@withContext
        }

        _weatherState.value = _weatherState.value.copy(
            isLoading = true,
            cityName = NetrokonaLocation.CITY_NAME,
            errorMessage = null
        )

        runCatching {
            val response = forecastApi.getForecast(
                latitude = NetrokonaLocation.LATITUDE,
                longitude = NetrokonaLocation.LONGITUDE
            )
            val current = response.current ?: error("Missing current weather data")
            val tempC = current.temperature2m ?: error("Missing current temperature")
            val forecast = buildForecast(response.daily)
            val todayHigh = forecast.firstOrNull()?.maxTempC
            val todayLow = forecast.firstOrNull()?.minTempC
            val updatedAt = System.currentTimeMillis()

            lastFetchMillis = updatedAt

            val newState = WeatherState(
                isLoading = false,
                cityName = NetrokonaLocation.CITY_NAME,
                temperatureC = tempC,
                todayHighC = todayHigh,
                todayLowC = todayLow,
                weatherCode = current.weatherCode ?: 0,
                humidityPercent = current.relativeHumidity2m,
                windKmh = current.windSpeed10m,
                updatedAtMillis = updatedAt,
                forecast = forecast,
                errorMessage = null,
                isStale = false
            )
            _weatherState.value = newState

            val cachePayload = CachedNetrokonaWeather(
                temperatureC = tempC,
                todayHighC = todayHigh,
                todayLowC = todayLow,
                weatherCode = newState.weatherCode,
                humidityPercent = newState.humidityPercent,
                windKmh = newState.windKmh,
                updatedAtMillis = updatedAt,
                forecastDates = forecast.map { it.dateLabel },
                forecastCodes = forecast.map { it.weatherCode },
                forecastMaxC = forecast.map { it.maxTempC },
                forecastMinC = forecast.map { it.minTempC }
            )
            runCatching {
                preferencesRepository.saveCachedWeatherJson(cachedAdapter.toJson(cachePayload))
            }
        }.onFailure { err ->
            val currentState = _weatherState.value
            val hasPriorData = currentState.temperatureC != null
            _weatherState.value = currentState.copy(
                isLoading = false,
                cityName = NetrokonaLocation.CITY_NAME,
                isStale = hasPriorData,
                errorMessage = if (hasPriorData) {
                    "Offline • Showing cached Netrokona weather"
                } else {
                    "Weather unavailable offline (${err.localizedMessage ?: "Check connection"})"
                }
            )
        }
    }

    private fun buildForecast(daily: DailyWeatherDto?): List<ForecastDay> {
        if (daily == null) return emptyList()
        val dates = daily.time.orEmpty()
        val codes = daily.weatherCode.orEmpty()
        val maxTemps = daily.temperatureMax.orEmpty()
        val minTemps = daily.temperatureMin.orEmpty()
        val count = minOf(dates.size, codes.size, maxTemps.size, minTemps.size)
        val formatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())

        return (0 until count).map { idx ->
            val label = runCatching {
                if (idx == 0) "Today" else LocalDate.parse(dates[idx]).format(formatter)
            }.getOrDefault(dates[idx])
            ForecastDay(
                dateLabel = label,
                weatherCode = codes[idx],
                maxTempC = maxTemps[idx],
                minTempC = minTemps[idx]
            )
        }
    }

    companion object {
        fun weatherConditionLabel(code: Int): String = when (code) {
            0 -> "Clear Sky"
            1, 2 -> "Partly Cloudy"
            3 -> "Overcast"
            45, 48 -> "Foggy"
            51, 53, 55, 56, 57 -> "Drizzle"
            61, 63, 65, 66, 67 -> "Rain"
            71, 73, 75, 77 -> "Snow"
            80, 81, 82 -> "Showers"
            85, 86 -> "Snow Showers"
            95, 96, 99 -> "Thunderstorm"
            else -> "Clear"
        }
    }
}
