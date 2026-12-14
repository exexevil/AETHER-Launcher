package com.example.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.LauncherSettings
import com.example.core.model.WeatherState
import com.example.core.model.WeatherWidgetSize
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.weather.WeatherRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun BuiltInWeatherWidget(
    weather: WeatherState,
    settings: LauncherSettings,
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit,
    onSelectCityClick: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    val textColor = Color(settings.weatherColorHex)
    val mutedColor = textColor.copy(alpha = 0.74f)
    val bgAlpha = settings.weatherBackgroundAlpha.coerceIn(0f, 0.95f)

    val tempText = weather.temperatureC?.let { tempC ->
        val value = if (settings.weatherUseFahrenheit) (tempC * 9.0 / 5.0 + 32.0) else tempC
        val unit = if (settings.weatherUseFahrenheit) "°F" else "°C"
        "${value.roundToInt()}$unit"
    } ?: "--°"

    val condition = if (weather.temperatureC != null) {
        WeatherRepository.weatherConditionLabel(weather.weatherCode)
    } else {
        weather.errorMessage ?: "Tap to update"
    }

    val updatedLabel = if (weather.updatedAtMillis > 0L) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(weather.updatedAtMillis))
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .then(
                if (bgAlpha > 0.02f) {
                    Modifier
                        .background(tokens.cardSurface.copy(alpha = bgAlpha))
                        .border(1.dp, tokens.glassBorder, RoundedCornerShape(22.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onSelectCityClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = weatherCodeToIcon(weather.weatherCode),
                    contentDescription = condition,
                    tint = tokens.accent,
                    modifier = Modifier.size(if (settings.weatherSize == WeatherWidgetSize.SMALL) 24.dp else 32.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = tempText,
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = if (settings.weatherSize == WeatherWidgetSize.SMALL) 22.sp else 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = condition,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 13.sp,
                            color = mutedColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "City",
                            tint = mutedColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = weather.cityName,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = mutedColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (settings.weatherShowHumidity && weather.humidityPercent != null && settings.weatherSize != WeatherWidgetSize.SMALL) {
                            Spacer(Modifier.width(10.dp))
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = "Humidity",
                                tint = tokens.accent,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = "${weather.humidityPercent}%",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                color = mutedColor
                            )
                        }
                        if (updatedLabel != null && settings.weatherSize != WeatherWidgetSize.SMALL) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (weather.isStale) "• Cached $updatedLabel" else "• $updatedLabel",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                color = mutedColor.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onRefresh,
                modifier = Modifier.size(40.dp)
            ) {
                if (weather.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = tokens.accent
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh weather",
                        tint = mutedColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (settings.weatherSize == WeatherWidgetSize.LARGE &&
            settings.weatherShowForecast &&
            weather.forecast.isNotEmpty()
        ) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weather.forecast.take(4).forEach { day ->
                    val maxT = formatTempValue(day.maxTempC, settings.weatherUseFahrenheit)
                    val minT = formatTempValue(day.minTempC, settings.weatherUseFahrenheit)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = day.dateLabel,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            color = mutedColor
                        )
                        Spacer(Modifier.height(4.dp))
                        Icon(
                            imageVector = weatherCodeToIcon(day.weatherCode),
                            contentDescription = day.dateLabel,
                            tint = textColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "$maxT° / $minT°",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor
                        )
                    }
                }
            }
        }
    }
}

private fun formatTempValue(tempC: Double, fahrenheit: Boolean): Int {
    val v = if (fahrenheit) (tempC * 9.0 / 5.0 + 32.0) else tempC
    return v.roundToInt()
}

fun weatherCodeToIcon(code: Int): ImageVector = when (code) {
    0, 1 -> Icons.Rounded.WbSunny
    2, 3, 45, 48 -> Icons.Rounded.Cloud
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Rounded.Grain
    71, 73, 75, 77, 85, 86 -> Icons.Rounded.AcUnit
    95, 96, 99 -> Icons.Rounded.Thunderstorm
    else -> Icons.Rounded.WbSunny
}
