package com.example.core.model

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.graphics.Bitmap
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

enum class AppCategory(val label: String) {
    ALL("All"),
    COMMUNICATION("Social"),
    MEDIA("Media"),
    PRODUCTIVITY("Tools"),
    GAMES("Games"),
    UTILITIES("System")
}

@Immutable
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val originalLabel: String,
    val displayLabel: String,
    val customIconPath: String? = null,
    val customIconScale: Float = 1.0f,
    val customIconOffsetX: Float = 0f,
    val customIconOffsetY: Float = 0f,
    val isHidden: Boolean = false,
    val launchCount: Int = 0,
    val firstInstallTime: Long = 0L,
    val customOrder: Int = 0,
    val category: AppCategory = AppCategory.UTILITIES,
    val iconBitmap: Bitmap? = null,
    val iconImageBitmap: ImageBitmap? = null
) {
    val componentKey: String get() = "$packageName/$activityName"
    val componentName: ComponentName get() = ComponentName(packageName, activityName)
}

enum class HomeItemType {
    APP,
    ANDROID_WIDGET,
    CLOCK_WIDGET,
    WEATHER_WIDGET
}

@Immutable
data class HomePlacement(
    val id: Long = 0L,
    val type: HomeItemType,
    val page: Int,
    val gridX: Int,
    val gridY: Int,
    val spanX: Int = 1,
    val spanY: Int = 1,
    val isDock: Boolean = false,
    val dockIndex: Int = -1,
    val packageName: String? = null,
    val activityName: String? = null,
    val appWidgetId: Int = -1
)

@Immutable
data class ForecastDay(
    val dateLabel: String,
    val weatherCode: Int,
    val maxTempC: Double,
    val minTempC: Double
)

@Immutable
data class WeatherState(
    val isLoading: Boolean = false,
    val cityName: String = NetrokonaLocation.CITY_NAME,
    val temperatureC: Double? = null,
    val todayHighC: Double? = null,
    val todayLowC: Double? = null,
    val weatherCode: Int = 0,
    val humidityPercent: Int? = null,
    val windKmh: Double? = null,
    val updatedAtMillis: Long = 0L,
    val forecast: List<ForecastDay> = emptyList(),
    val errorMessage: String? = null,
    val isStale: Boolean = false
)

@Immutable
data class CitySearchResult(
    val name: String,
    val country: String,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double
)

@Immutable
data class AvailableWidgetInfo(
    val providerInfo: AppWidgetProviderInfo,
    val label: String,
    val appName: String,
    val packageName: String,
    val minSpanX: Int,
    val minSpanY: Int,
    val previewBitmap: Bitmap? = null
)
