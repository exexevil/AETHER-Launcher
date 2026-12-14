package com.example.widgets

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.ClockAlignment
import com.example.core.model.ClockDateFormat
import com.example.core.model.ClockFontOption
import com.example.core.model.ClockFontWeight
import com.example.core.model.LauncherSettings
import com.example.core.model.NetrokonaLocation
import com.example.core.model.WeatherState
import com.example.core.model.WidgetContentPosition
import com.example.core.model.WidgetDatePosition
import com.example.core.model.WidgetThemeStyle
import com.example.core.model.WidgetVerticalAlignment
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.weather.WeatherRepository
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Renders AETHER's 10 stylish Clock, Date, and Unified Dashboard widgets.
 * Time updates are scoped strictly inside this composable so the rest of the launcher never recomposes per tick.
 */
@Composable
fun BuiltInClockWidget(
    settings: LauncherSettings,
    modifier: Modifier = Modifier,
    weather: WeatherState = WeatherState(),
    fixedTimeMillis: Long? = null,
    onRefreshWeather: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var currentTimeMillis by remember(fixedTimeMillis) {
        mutableLongStateOf(fixedTimeMillis ?: System.currentTimeMillis())
    }

    if (fixedTimeMillis == null) {
        if (settings.clockShowSeconds) {
            LaunchedEffect(settings.clockShowSeconds) {
                while (true) {
                    currentTimeMillis = System.currentTimeMillis()
                    val msUntilNextSec = 1000L - (currentTimeMillis % 1000L)
                    delay(msUntilNextSec.coerceIn(200L, 1000L))
                }
            }
        } else {
            DisposableEffect(context) {
                currentTimeMillis = System.currentTimeMillis()
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(ctx: Context?, intent: Intent?) {
                        currentTimeMillis = System.currentTimeMillis()
                    }
                }
                val filter = IntentFilter().apply {
                    addAction(Intent.ACTION_TIME_TICK)
                    addAction(Intent.ACTION_TIME_CHANGED)
                    addAction(Intent.ACTION_TIMEZONE_CHANGED)
                    addAction(Intent.ACTION_DATE_CHANGED)
                }
                runCatching { context.registerReceiver(receiver, filter) }
                onDispose {
                    runCatching { context.unregisterReceiver(receiver) }
                }
            }
        }
    }

    val tokens = LocalAetherTokens.current
    val locale = Locale.getDefault()
    val date = remember(currentTimeMillis) { Date(currentTimeMillis) }

    val timePattern = remember(settings.clock24Hour, settings.clockShowSeconds) {
        when {
            settings.clock24Hour && settings.clockShowSeconds -> "HH:mm:ss"
            settings.clock24Hour -> "HH:mm"
            settings.clockShowSeconds -> "h:mm:ss"
            else -> "h:mm"
        }
    }
    val timeText = remember(currentTimeMillis, timePattern) {
        SimpleDateFormat(timePattern, locale).format(date)
    }
    val amPmText = remember(currentTimeMillis, settings.clock24Hour) {
        if (settings.clock24Hour) "" else SimpleDateFormat("a", locale).format(date)
    }

    val dateLine = remember(
        currentTimeMillis,
        settings.clockShowDate,
        settings.clockShowWeekday,
        settings.clockShowMonth,
        settings.clockDateFormat
    ) {
        buildFormattedDate(
            date = date,
            locale = locale,
            showDate = settings.clockShowDate,
            showWeekday = settings.clockShowWeekday,
            showMonth = settings.clockShowMonth,
            format = settings.clockDateFormat
        )
    }

    val fontFamily: FontFamily = when (settings.clockFont) {
        ClockFontOption.SPACE_GROTESK -> SpaceGroteskFontFamily
        ClockFontOption.PLUS_JAKARTA -> PlusJakartaSansFontFamily
        ClockFontOption.JETBRAINS_MONO -> JetBrainsMonoFontFamily
        ClockFontOption.SYSTEM_SERIF -> FontFamily.Serif
        ClockFontOption.SYSTEM_SANS -> FontFamily.SansSerif
    }

    val fontWeight = when (settings.clockFontWeight) {
        ClockFontWeight.LIGHT -> FontWeight.Light
        ClockFontWeight.REGULAR -> FontWeight.Normal
        ClockFontWeight.MEDIUM -> FontWeight.Medium
        ClockFontWeight.SEMI_BOLD -> FontWeight.SemiBold
        ClockFontWeight.BOLD -> FontWeight.Bold
    }

    val style = settings.widgetThemeStyle
    val timeColor = when {
        style == WidgetThemeStyle.NEON_DIGITAL_CLOCK -> tokens.accent
        !settings.clockUseThemeColor -> Color(settings.clockColorHex)
        style == WidgetThemeStyle.AMOLED_CLOCK -> Color.White
        else -> MaterialTheme.colorScheme.onBackground
    }
    val dateColor = when {
        !settings.clockDateUseThemeColor -> Color(settings.clockDateColorHex)
        style == WidgetThemeStyle.NEON_DIGITAL_CLOCK -> tokens.secondaryAccent
        else -> timeColor.copy(alpha = 0.78f)
    }

    val cornerDp = settings.clockCornerRadiusDp.coerceIn(4, 36).dp
    val shape = RoundedCornerShape(cornerDp)

    val containerBgAlpha = when (style) {
        WidgetThemeStyle.PREMIUM_GLASS_CLOCK,
        WidgetThemeStyle.FROSTED_GLASS_WEATHER -> settings.clockBackgroundAlpha.coerceAtLeast(0.32f)
        WidgetThemeStyle.AMOLED_CLOCK -> 0.96f
        WidgetThemeStyle.GRADIENT_CLOCK -> settings.clockBackgroundAlpha.coerceAtLeast(0.55f)
        WidgetThemeStyle.MODERN_WEATHER_AND_CLOCK,
        WidgetThemeStyle.MINIMAL_DASHBOARD_WIDGET -> settings.clockBackgroundAlpha.coerceAtLeast(0.42f)
        else -> settings.clockBackgroundAlpha
    }.coerceIn(0f, 0.98f)

    val baseBgColor = when {
        style == WidgetThemeStyle.AMOLED_CLOCK -> Color.Black
        settings.clockUseThemeBg -> tokens.glassSurface
        else -> Color(settings.clockBgColorHex)
    }

    val bgModifier = when {
        style == WidgetThemeStyle.GRADIENT_CLOCK -> {
            Modifier.background(
                Brush.linearGradient(
                    colors = listOf(
                        tokens.accent.copy(alpha = (containerBgAlpha * 0.52f).coerceIn(0.18f, 0.85f)),
                        tokens.secondaryAccent.copy(alpha = (containerBgAlpha * 0.45f).coerceIn(0.15f, 0.80f)),
                        baseBgColor.copy(alpha = containerBgAlpha)
                    )
                )
            )
        }
        containerBgAlpha > 0.02f -> Modifier.background(baseBgColor.copy(alpha = containerBgAlpha))
        else -> Modifier
    }

    val borderMod = when {
        style == WidgetThemeStyle.NEON_DIGITAL_CLOCK ->
            Modifier.border(1.2.dp, tokens.accent.copy(alpha = 0.65f), shape)
        style == WidgetThemeStyle.AMOLED_CLOCK ->
            Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), shape)
        containerBgAlpha > 0.02f ->
            Modifier.border(1.dp, tokens.glassBorder, shape)
        else -> Modifier
    }

    val horizontalAlign = when (settings.clockAlignment) {
        ClockAlignment.START -> Alignment.Start
        ClockAlignment.CENTER -> Alignment.CenterHorizontally
        ClockAlignment.END -> Alignment.End
    }
    val rowArrangement = when (settings.clockAlignment) {
        ClockAlignment.START -> Arrangement.Start
        ClockAlignment.CENTER -> Arrangement.Center
        ClockAlignment.END -> Arrangement.End
    }
    val textAlign = when (settings.clockAlignment) {
        ClockAlignment.START -> TextAlign.Start
        ClockAlignment.CENTER -> TextAlign.Center
        ClockAlignment.END -> TextAlign.End
    }
    val dateTextAlign = when (settings.clockDateAlignment) {
        ClockAlignment.START -> TextAlign.Start
        ClockAlignment.CENTER -> TextAlign.Center
        ClockAlignment.END -> TextAlign.End
    }
    val verticalArrangement = when (settings.clockVerticalAlignment) {
        WidgetVerticalAlignment.TOP -> Arrangement.Top
        WidgetVerticalAlignment.CENTER -> Arrangement.Center
        WidgetVerticalAlignment.BOTTOM -> Arrangement.Bottom
    }

    val outerAlign = when (settings.clockTimePosition) {
        WidgetContentPosition.RIGHT -> Alignment.CenterEnd
        WidgetContentPosition.LEFT -> Alignment.CenterStart
        else -> when (settings.clockAlignment) {
            ClockAlignment.START -> Alignment.CenterStart
            ClockAlignment.CENTER -> Alignment.Center
            ClockAlignment.END -> Alignment.CenterEnd
        }
    }

    val heightMod = if (settings.clockWidgetHeightDp >= 72) {
        Modifier.heightIn(min = settings.clockWidgetHeightDp.dp)
    } else {
        Modifier
    }

    val blurActive = settings.clockBlurDp >= 2f &&
        !settings.glassLowPowerFallback &&
        !settings.reducedMotion &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        containerBgAlpha > 0.05f

    Box(
        contentAlignment = outerAlign,
        modifier = modifier
            .fillMaxWidth()
            .testTag("builtin_clock_widget")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(settings.clockWidgetWidthFraction.coerceIn(0.6f, 1.0f))
                .then(heightMod)
                .clip(shape)
        ) {
            // Dedicated backdrop layer so blur (when enabled) never blurs foreground text!
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(bgModifier)
                    .then(
                        if (blurActive) {
                            Modifier.blur((settings.clockBlurDp * 0.45f).coerceIn(1f, 12f).dp)
                        } else {
                            Modifier
                        }
                    )
            )

            Column(
                verticalArrangement = verticalArrangement,
                horizontalAlignment = horizontalAlign,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(heightMod)
                    .then(borderMod)
                    .clickable(onClick = onClick)
                    .padding(settings.clockInternalPaddingDp.coerceIn(4, 28).dp)
            ) {
                val timeStyle = TextStyle(
                    fontFamily = if (style == WidgetThemeStyle.ELEGANT_TYPOGRAPHY_CLOCK) FontFamily.Serif else fontFamily,
                    fontSize = settings.clockFontSizeSp.coerceIn(16, 60).sp,
                    fontWeight = if (style == WidgetThemeStyle.MINIMAL_DIGITAL_CLOCK) FontWeight.Light else fontWeight,
                    color = timeColor,
                    letterSpacing = when (style) {
                        WidgetThemeStyle.NEON_DIGITAL_CLOCK -> 1.5.sp
                        WidgetThemeStyle.ELEGANT_TYPOGRAPHY_CLOCK -> 0.5.sp
                        else -> (-0.5).sp
                    },
                    shadow = if (style == WidgetThemeStyle.NEON_DIGITAL_CLOCK) {
                        Shadow(color = tokens.accent.copy(alpha = 0.7f), offset = Offset.Zero, blurRadius = 14f)
                    } else {
                        Shadow.None
                    }
                )

                val renderTimeBlock: @Composable () -> Unit = {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = rowArrangement,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = timeText, style = timeStyle)
                        if (amPmText.isNotEmpty()) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = amPmText,
                                fontFamily = fontFamily,
                                fontSize = (settings.clockFontSizeSp * 0.44f).coerceIn(11f, 20f).sp,
                                fontWeight = FontWeight.Medium,
                                color = dateColor,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                    }
                }

                val renderDateBlock: @Composable () -> Unit = {
                    if (dateLine.isNotEmpty()) {
                        Text(
                            text = dateLine,
                            fontFamily = if (style == WidgetThemeStyle.NEON_DIGITAL_CLOCK) JetBrainsMonoFontFamily else PlusJakartaSansFontFamily,
                            fontSize = settings.clockDateFontSizeSp.coerceIn(10, 24).sp,
                            fontWeight = FontWeight.Medium,
                            color = dateColor,
                            textAlign = dateTextAlign,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = settings.clockDateSpacingDp.coerceIn(0, 14).dp)
                        )
                    }
                }

                when (style) {
                    WidgetThemeStyle.MODERN_WEATHER_AND_CLOCK,
                    WidgetThemeStyle.FROSTED_GLASS_WEATHER,
                    WidgetThemeStyle.MINIMAL_DASHBOARD_WIDGET -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(settings.clockSpacingDp.dp)
                            ) {
                                if (settings.clockDatePosition == WidgetDatePosition.ABOVE) {
                                    renderDateBlock()
                                    renderTimeBlock()
                                } else {
                                    renderTimeBlock()
                                    renderDateBlock()
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            CompactNetrokonaWeatherChip(
                                weather = weather,
                                settings = settings,
                                textColor = timeColor,
                                mutedColor = dateColor,
                                isDashboard = style == WidgetThemeStyle.MINIMAL_DASHBOARD_WIDGET,
                                onRefresh = onRefreshWeather,
                                onClick = onWeatherClick
                            )
                        }
                    }

                    else -> {
                        when (settings.clockDatePosition) {
                            WidgetDatePosition.ABOVE -> {
                                renderDateBlock()
                                Spacer(Modifier.height(settings.clockSpacingDp.dp))
                                renderTimeBlock()
                            }
                            WidgetDatePosition.INLINE -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (amPmText.isNotEmpty()) "$timeText $amPmText" else timeText,
                                        style = timeStyle,
                                        textAlign = textAlign
                                    )
                                    if (dateLine.isNotEmpty()) {
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = dateLine,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = settings.clockDateFontSizeSp.coerceIn(10, 22).sp,
                                            color = dateColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            WidgetDatePosition.BELOW -> {
                                renderTimeBlock()
                                if (dateLine.isNotEmpty()) {
                                    Spacer(Modifier.height(settings.clockSpacingDp.dp))
                                    renderDateBlock()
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
private fun CompactNetrokonaWeatherChip(
    weather: WeatherState,
    settings: LauncherSettings,
    textColor: Color,
    mutedColor: Color,
    isDashboard: Boolean,
    onRefresh: () -> Unit,
    onClick: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    val tempText = weather.temperatureC?.let { "${it.roundToInt()}°C" } ?: "--°C"
    val condition = if (weather.temperatureC != null) {
        WeatherRepository.weatherConditionLabel(weather.weatherCode)
    } else {
        "Netrokona"
    }

    Column(
        horizontalAlignment = Alignment.End,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(tokens.accent.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = weatherCodeToIcon(weather.weatherCode),
                contentDescription = condition,
                tint = tokens.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = tempText,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Spacer(Modifier.width(4.dp))
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.size(24.dp)
            ) {
                if (weather.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = tokens.accent)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh Netrokona weather",
                        tint = mutedColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
        Text(
            text = "${NetrokonaLocation.SHORT_NAME} • $condition",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            color = mutedColor,
            maxLines = 1
        )
        if (isDashboard) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                if (settings.weatherShowHumidity && weather.humidityPercent != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("${weather.humidityPercent}%", fontSize = 10.sp, color = mutedColor)
                    }
                }
                if (settings.weatherShowWind && weather.windKmh != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Air, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("${weather.windKmh.roundToInt()} km/h", fontSize = 10.sp, color = mutedColor)
                    }
                }
            }
        }
    }
}

private fun buildFormattedDate(
    date: Date,
    locale: Locale,
    showDate: Boolean,
    showWeekday: Boolean,
    showMonth: Boolean,
    format: ClockDateFormat
): String {
    if (!showDate && !showWeekday) return ""
    val patternParts = mutableListOf<String>()
    if (showWeekday) {
        patternParts += if (format == ClockDateFormat.SHORT) "EEE" else "EEEE"
    }
    if (showDate) {
        when {
            showMonth && format == ClockDateFormat.SHORT -> patternParts += "MMM d"
            showMonth && format == ClockDateFormat.FULL -> patternParts += "MMMM d"
            !showMonth -> patternParts += "d"
        }
    }
    val pattern = patternParts.joinToString(", ")
    if (pattern.isEmpty()) return ""
    return SimpleDateFormat(pattern, locale).format(date)
}
