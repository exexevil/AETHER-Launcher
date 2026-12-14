package com.example.widgets

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.ClockAlignment
import com.example.core.model.ClockFontOption
import com.example.core.model.ClockStyle
import com.example.core.model.LauncherSettings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BuiltInClockWidget(
    settings: LauncherSettings,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(context) {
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
        context.registerReceiver(receiver, filter)
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    val tokens = LocalAetherTokens.current
    val locale = Locale.getDefault()
    val date = remember(currentTimeMillis) { Date(currentTimeMillis) }

    val timePattern = if (settings.clock24Hour) "HH:mm" else "h:mm"
    val amPmPattern = if (settings.clock24Hour) "" else " a"
    val timeText = remember(currentTimeMillis, settings.clock24Hour) {
        SimpleDateFormat(timePattern, locale).format(date)
    }
    val amPmText = remember(currentTimeMillis, settings.clock24Hour) {
        if (settings.clock24Hour) "" else SimpleDateFormat("a", locale).format(date)
    }
    val dateLine = remember(currentTimeMillis, settings.clockShowDate, settings.clockShowWeekday) {
        when {
            settings.clockShowWeekday && settings.clockShowDate ->
                SimpleDateFormat("EEEE, MMMM d", locale).format(date)
            settings.clockShowDate ->
                SimpleDateFormat("MMMM d", locale).format(date)
            settings.clockShowWeekday ->
                SimpleDateFormat("EEEE", locale).format(date)
            else -> ""
        }
    }

    val fontFamily: FontFamily = when (settings.clockFont) {
        ClockFontOption.SPACE_GROTESK -> SpaceGroteskFontFamily
        ClockFontOption.PLUS_JAKARTA -> PlusJakartaSansFontFamily
        ClockFontOption.JETBRAINS_MONO -> JetBrainsMonoFontFamily
    }

    val textColor = Color(settings.clockColorHex)
    val mutedColor = textColor.copy(alpha = 0.78f)
    val horizontalAlign = when (settings.clockAlignment) {
        ClockAlignment.START -> Alignment.Start
        ClockAlignment.CENTER -> Alignment.CenterHorizontally
        ClockAlignment.END -> Alignment.End
    }
    val textAlign = when (settings.clockAlignment) {
        ClockAlignment.START -> TextAlign.Start
        ClockAlignment.CENTER -> TextAlign.Center
        ClockAlignment.END -> TextAlign.End
    }

    val bgAlpha = when (settings.clockStyle) {
        ClockStyle.GLASS -> settings.clockBackgroundAlpha.coerceAtLeast(0.32f)
        ClockStyle.TRANSPARENT -> 0f
        else -> settings.clockBackgroundAlpha
    }

    val containerModifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .then(
            if (bgAlpha > 0.01f) {
                Modifier
                    .background(tokens.cardSurface.copy(alpha = bgAlpha))
                    .border(1.dp, tokens.glassBorder, RoundedCornerShape(22.dp))
            } else {
                Modifier
            }
        )
        .clickable(onClick = onClick)
        .padding(
            horizontal = if (bgAlpha > 0.01f) 18.dp else 6.dp,
            vertical = if (bgAlpha > 0.01f) 14.dp else 6.dp
        )

    Column(
        modifier = containerModifier,
        horizontalAlignment = horizontalAlign
    ) {
        when (settings.clockStyle) {
            ClockStyle.DATE_AND_TIME -> {
                val compactDate = if (settings.clockShowDate) {
                    SimpleDateFormat("MMMM d", locale).format(date)
                } else ""
                val prefix = if (settings.clockShowWeekday && !settings.clockShowDate) {
                    SimpleDateFormat("EEEE", locale).format(date)
                } else compactDate
                val combined = if (prefix.isNotEmpty()) "$prefix, $timeText$amPmPattern" else "$timeText$amPmPattern"
                Text(
                    text = combined.trim(),
                    fontFamily = fontFamily,
                    fontSize = settings.clockFontSizeSp.coerceIn(16, 36).sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor,
                    textAlign = textAlign
                )
            }

            ClockStyle.MINIMAL_DIGITAL, ClockStyle.TRANSPARENT -> {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeText,
                        fontFamily = fontFamily,
                        fontSize = (settings.clockFontSizeSp + 14).coerceIn(28, 60).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor
                    )
                    if (amPmText.isNotEmpty()) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = amPmText,
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = mutedColor,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }
                if (dateLine.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = dateLine,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 14.sp,
                        color = mutedColor,
                        textAlign = textAlign
                    )
                }
            }

            ClockStyle.LARGE_DIGITAL, ClockStyle.GLASS -> {
                Text(
                    text = if (amPmText.isNotEmpty()) "$timeText $amPmText" else timeText,
                    fontFamily = fontFamily,
                    fontSize = (settings.clockFontSizeSp + 24).coerceIn(36, 72).sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    letterSpacing = (-1.5).sp,
                    textAlign = textAlign
                )
                if (dateLine.isNotEmpty()) {
                    Text(
                        text = dateLine,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = mutedColor,
                        textAlign = textAlign
                    )
                }
            }

            ClockStyle.EDITORIAL_SERIF -> {
                Text(
                    text = SimpleDateFormat(if (settings.clock24Hour) "HH\nmm" else "hh\nmm", locale).format(date),
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = (settings.clockFontSizeSp + 22).coerceIn(38, 68).sp,
                    lineHeight = (settings.clockFontSizeSp + 18).coerceIn(36, 62).sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    textAlign = textAlign
                )
                if (dateLine.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = dateLine.uppercase(locale),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 1.6.sp,
                        color = tokens.accent,
                        textAlign = textAlign
                    )
                }
            }

            ClockStyle.STACKED_MODERN -> {
                val parts = timeText.split(":")
                val hours = parts.getOrElse(0) { "12" }
                val mins = parts.getOrElse(1) { "00" }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(tokens.accent.copy(alpha = 0.22f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = hours,
                            fontFamily = fontFamily,
                            fontSize = (settings.clockFontSizeSp + 14).coerceIn(28, 52).sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    }
                    Text(
                        text = mins,
                        fontFamily = fontFamily,
                        fontSize = (settings.clockFontSizeSp + 14).coerceIn(28, 52).sp,
                        fontWeight = FontWeight.Light,
                        color = textColor
                    )
                    if (dateLine.isNotEmpty()) {
                        Column(modifier = Modifier.padding(start = 6.dp)) {
                            if (settings.clockShowWeekday) {
                                Text(
                                    text = SimpleDateFormat("EEEE", locale).format(date),
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textColor
                                )
                            }
                            if (settings.clockShowDate) {
                                Text(
                                    text = SimpleDateFormat("MMM d", locale).format(date),
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    color = mutedColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
