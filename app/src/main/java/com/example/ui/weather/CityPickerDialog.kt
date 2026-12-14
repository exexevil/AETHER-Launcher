package com.example.ui.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.NetrokonaLocation
import com.example.core.model.WeatherState
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.weather.WeatherRepository
import com.example.widgets.weatherCodeToIcon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Displays detailed live/cached Open-Meteo weather exclusively for Netrokona, Bangladesh.
 */
@Composable
fun NetrokonaWeatherDialog(
    weather: WeatherState,
    onRefresh: () -> Unit,
    onOpenWeatherSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    val updatedLabel = if (weather.updatedAtMillis > 0L) {
        SimpleDateFormat("EEE, HH:mm", Locale.getDefault()).format(Date(weather.updatedAtMillis))
    } else {
        "Not fetched yet"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = tokens.accent)
                Spacer(Modifier.width(8.dp))
                Text(NetrokonaLocation.CITY_NAME, fontFamily = SpaceGroteskFontFamily)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(tokens.cardSurface)
                        .border(1.dp, tokens.glassBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = weather.temperatureC?.let { "${it.roundToInt()}°C" } ?: "--°C",
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (weather.temperatureC != null) {
                                WeatherRepository.weatherConditionLabel(weather.weatherCode)
                            } else {
                                weather.errorMessage ?: "Unavailable"
                            },
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (weather.todayHighC != null && weather.todayLowC != null) {
                            Text(
                                text = "Today: ${weather.todayHighC.roundToInt()}°C / ${weather.todayLowC.roundToInt()}°C",
                                fontSize = 12.sp,
                                color = tokens.accent
                            )
                        }
                    }
                    Icon(
                        imageVector = weatherCodeToIcon(weather.weatherCode),
                        contentDescription = null,
                        tint = tokens.accent,
                        modifier = Modifier.size(42.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Humidity: ${weather.humidityPercent?.let { "$it%" } ?: "--"}", fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Air, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Wind: ${weather.windKmh?.let { "${it.roundToInt()} km/h" } ?: "--"}", fontSize = 13.sp)
                    }
                }

                if (weather.forecast.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    weather.forecast.take(4).forEach { day ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(day.dateLabel, fontSize = 13.sp, modifier = Modifier.width(64.dp))
                            Icon(weatherCodeToIcon(day.weatherCode), contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                            Text("${day.maxTempC.roundToInt()}° / ${day.minTempC.roundToInt()}°C", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Text(
                    text = "Updated: $updatedLabel${if (weather.isStale) " (Cached)" else ""}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Refresh Netrokona Weather")
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenWeatherSettings()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Customize Weather Widget")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
