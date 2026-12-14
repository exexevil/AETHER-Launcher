package com.example.weather

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.example.core.model.CitySearchResult
import com.example.core.model.ForecastDay
import com.example.core.model.WeatherState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

class WeatherRepository(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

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

    private val geocodingApi: OpenMeteoGeocodingApi = Retrofit.Builder()
        .baseUrl("https://geocoding-api.open-meteo.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoGeocodingApi::class.java)

    private val _weatherState = MutableStateFlow(WeatherState())
    val weatherState: StateFlow<WeatherState> = _weatherState.asStateFlow()

    private var lastFetchMillis: Long = 0L
    private var lastFetchKey: String = ""

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun refreshWeather(
        cityName: String,
        latitude: Double,
        longitude: Double,
        autoLocation: Boolean,
        force: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        var targetLat = latitude
        var targetLon = longitude
        var resolvedCity = cityName

        if (autoLocation && hasLocationPermission()) {
            val location = getBestLastKnownLocation()
            if (location != null) {
                targetLat = location.latitude
                targetLon = location.longitude
                resolvedCity = reverseGeocodeCity(targetLat, targetLon) ?: cityName
            }
        }

        val fetchKey = "${"%.2f".format(Locale.US, targetLat)},${"%.2f".format(Locale.US, targetLon)}"
        val cacheAge = now - lastFetchMillis
        if (!force && fetchKey == lastFetchKey && cacheAge < 30 * 60 * 1000L && _weatherState.value.temperatureC != null) {
            return@withContext
        }

        _weatherState.value = _weatherState.value.copy(
            isLoading = true,
            cityName = resolvedCity,
            errorMessage = null
        )

        runCatching {
            val response = forecastApi.getForecast(
                latitude = targetLat,
                longitude = targetLon
            )
            val current = response.current ?: error("Missing current weather data")
            val forecast = buildForecast(response.daily)

            lastFetchMillis = System.currentTimeMillis()
            lastFetchKey = fetchKey

            _weatherState.value = WeatherState(
                isLoading = false,
                cityName = resolvedCity,
                temperatureC = current.temperature2m,
                weatherCode = current.weatherCode ?: 0,
                humidityPercent = current.relativeHumidity2m,
                windKmh = current.windSpeed10m,
                updatedAtMillis = lastFetchMillis,
                forecast = forecast,
                errorMessage = null,
                isStale = false
            )
        }.onFailure { err ->
            val currentState = _weatherState.value
            val hasPriorData = currentState.temperatureC != null
            _weatherState.value = currentState.copy(
                isLoading = false,
                cityName = resolvedCity,
                isStale = hasPriorData,
                errorMessage = if (hasPriorData) {
                    "Showing cached weather (offline)"
                } else {
                    "Weather unavailable: ${err.localizedMessage ?: "Check connection"}"
                }
            )
        }
    }

    suspend fun searchCities(query: String): List<CitySearchResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        runCatching {
            val response = geocodingApi.searchCity(trimmed)
            response.results.orEmpty().map {
                CitySearchResult(
                    name = it.name,
                    country = it.country.orEmpty(),
                    admin1 = it.admin1,
                    latitude = it.latitude,
                    longitude = it.longitude
                )
            }
        }.getOrDefault(emptyList())
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(): Location? {
        if (!hasLocationPermission()) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER
        )
        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching { manager.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || loc.time > best.time) {
                best = loc
            }
        }
        return best
    }

    @Suppress("DEPRECATION")
    private fun reverseGeocodeCity(lat: Double, lon: Double): String? {
        return runCatching {
            val geocoder = Geocoder(context, Locale.getDefault())
            val list = geocoder.getFromLocation(lat, lon, 1)
            list?.firstOrNull()?.let { addr ->
                addr.locality ?: addr.subAdminArea ?: addr.adminArea
            }
        }.getOrNull()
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
