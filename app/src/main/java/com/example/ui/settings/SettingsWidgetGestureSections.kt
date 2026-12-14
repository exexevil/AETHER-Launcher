package com.example.ui.settings

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.ClockAlignment
import com.example.core.model.ClockDateFormat
import com.example.core.model.ClockFontOption
import com.example.core.model.ClockFontWeight
import com.example.core.model.InstalledApp
import com.example.core.model.LauncherSettings
import com.example.core.model.NetrokonaLocation
import com.example.core.model.WeatherState
import com.example.core.model.WeatherWidgetSize
import com.example.core.model.WidgetContentPosition
import com.example.core.model.WidgetDatePosition
import com.example.core.model.WidgetThemeStyle
import com.example.core.model.WidgetVerticalAlignment
import com.example.services.AetherLockAccessibilityService
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.weather.WeatherRepository
import kotlin.math.roundToInt

fun LazyListScope.widgetsSettingsItems(
    draft: LauncherSettings,
    onEditDraft: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onOpenClockAndDate: () -> Unit,
    onOpenSystemWidgetsSheet: () -> Unit
) {
    item {
        SettingCard {
            Text("10 Stylish Widget Themes", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            SwitchSetting("Show Built-in Clock Widget", "Display AETHER Clock on Home Page 1", draft.clockEnabled) { v ->
                onEditDraft { it.copy(clockEnabled = v) }
            }
            SwitchSetting("Show Built-in Weather Widget", "Netrokona, Bangladesh live Open-Meteo widget", draft.weatherEnabled) { v ->
                onEditDraft { it.copy(weatherEnabled = v) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WidgetThemeStyle.entries.forEach { style ->
                    val selected = draft.widgetThemeStyle == style
                    Surface(
                        color = if (selected) LocalAetherTokens.current.accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onEditDraft { it.copy(widgetThemeStyle = style) } }
                            .testTag("widget_theme_${style.name.lowercase()}")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Column {
                                Text(style.label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    text = if (style.includesWeather) "Unified Clock, Date & Netrokona Weather" else "Standalone Clock & Date Style",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Text("Active", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LocalAetherTokens.current.accent)
                            }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onOpenClockAndDate, modifier = Modifier.weight(1f)) {
                    Text("Clock & Date")
                }
                OutlinedButton(onClick = onOpenSystemWidgetsSheet, modifier = Modifier.weight(1f)) {
                    Text("Android Widgets")
                }
            }
        }
    }
}

fun LazyListScope.clockAndDateSettingsItems(
    draft: LauncherSettings,
    onEditDraft: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    item {
        SettingCard {
            Text("Time Format & Typography", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            SwitchSetting("24-Hour Format", "Display 00:00–23:59 instead of AM/PM", draft.clock24Hour) { v ->
                onEditDraft { it.copy(clock24Hour = v) }
            }
            SwitchSetting("Show Seconds", "Live second counter inside clock widget only", draft.clockShowSeconds) { v ->
                onEditDraft { it.copy(clockShowSeconds = v) }
            }
            Text("Font Family", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ClockFontOption.entries) { fontOpt ->
                    FilterChip(
                        selected = draft.clockFont == fontOpt,
                        onClick = { onEditDraft { it.copy(clockFont = fontOpt) } },
                        label = { Text(fontOpt.label) }
                    )
                }
            }
            Text("Font Weight", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ClockFontWeight.entries) { weight ->
                    FilterChip(
                        selected = draft.clockFontWeight == weight,
                        onClick = { onEditDraft { it.copy(clockFontWeight = weight) } },
                        label = { Text(weight.label) }
                    )
                }
            }
            SliderSetting("Clock Font Size: ${draft.clockFontSizeSp}sp", draft.clockFontSizeSp.toFloat(), 16f..54f) { v ->
                onEditDraft { it.copy(clockFontSizeSp = v.roundToInt()) }
            }
            SwitchSetting("Match Theme Time Color", "Adapt time color to active launcher theme", draft.clockUseThemeColor) { v ->
                onEditDraft { it.copy(clockUseThemeColor = v) }
            }
            if (!draft.clockUseThemeColor) {
                ColorSwatchSelector("Time Text Color", draft.clockColorHex) { hex ->
                    onEditDraft { it.copy(clockColorHex = hex) }
                }
            }
            Text("Time Alignment", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClockAlignment.entries.forEach { align ->
                    FilterChip(
                        selected = draft.clockAlignment == align,
                        onClick = { onEditDraft { it.copy(clockAlignment = align) } },
                        label = { Text(align.label) }
                    )
                }
            }
            SliderSetting("Time Spacing: ${draft.clockSpacingDp}dp", draft.clockSpacingDp.toFloat(), 0f..18f) { v ->
                onEditDraft { it.copy(clockSpacingDp = v.roundToInt()) }
            }
        }
    }

    item {
        SettingCard {
            Text("Date Customization", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            SwitchSetting("Show Date", "Display day and month", draft.clockShowDate) { v ->
                onEditDraft { it.copy(clockShowDate = v) }
            }
            SwitchSetting("Show Weekday", "Display day of the week", draft.clockShowWeekday) { v ->
                onEditDraft { it.copy(clockShowWeekday = v) }
            }
            SwitchSetting("Show Month Name", "Include month alongside day number", draft.clockShowMonth) { v ->
                onEditDraft { it.copy(clockShowMonth = v) }
            }
            Text("Date Format", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClockDateFormat.entries.forEach { fmt ->
                    FilterChip(
                        selected = draft.clockDateFormat == fmt,
                        onClick = { onEditDraft { it.copy(clockDateFormat = fmt) } },
                        label = { Text(fmt.label) }
                    )
                }
            }
            SliderSetting("Date Font Size: ${draft.clockDateFontSizeSp}sp", draft.clockDateFontSizeSp.toFloat(), 10f..24f) { v ->
                onEditDraft { it.copy(clockDateFontSizeSp = v.roundToInt()) }
            }
            SwitchSetting("Match Theme Date Color", "Adapt date color cleanly", draft.clockDateUseThemeColor) { v ->
                onEditDraft { it.copy(clockDateUseThemeColor = v) }
            }
            if (!draft.clockDateUseThemeColor) {
                ColorSwatchSelector("Date Text Color", draft.clockDateColorHex) { hex ->
                    onEditDraft { it.copy(clockDateColorHex = hex) }
                }
            }
            Text("Date Alignment", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClockAlignment.entries.forEach { align ->
                    FilterChip(
                        selected = draft.clockDateAlignment == align,
                        onClick = { onEditDraft { it.copy(clockDateAlignment = align) } },
                        label = { Text(align.label) }
                    )
                }
            }
            SliderSetting("Date Spacing: ${draft.clockDateSpacingDp}dp", draft.clockDateSpacingDp.toFloat(), 0f..14f) { v ->
                onEditDraft { it.copy(clockDateSpacingDp = v.roundToInt()) }
            }
        }
    }

    item {
        SettingCard {
            Text("Widget Container & Layout", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            Text("Date Position", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WidgetDatePosition.entries.forEach { pos ->
                    FilterChip(
                        selected = draft.clockDatePosition == pos,
                        onClick = { onEditDraft { it.copy(clockDatePosition = pos) } },
                        label = { Text(pos.label) }
                    )
                }
            }
            Text("Horizontal Placement", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WidgetContentPosition.entries) { pos ->
                    FilterChip(
                        selected = draft.clockTimePosition == pos,
                        onClick = { onEditDraft { it.copy(clockTimePosition = pos) } },
                        label = { Text(pos.label) }
                    )
                }
            }
            Text("Vertical Alignment", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WidgetVerticalAlignment.entries.forEach { va ->
                    FilterChip(
                        selected = draft.clockVerticalAlignment == va,
                        onClick = { onEditDraft { it.copy(clockVerticalAlignment = va) } },
                        label = { Text(va.label) }
                    )
                }
            }
            SliderSetting("Widget Width (${(draft.clockWidgetWidthFraction * 100).roundToInt()}%)", draft.clockWidgetWidthFraction, 0.6f..1.0f) { v ->
                onEditDraft { it.copy(clockWidgetWidthFraction = v) }
            }
            SliderSetting("Minimum Height: ${if (draft.clockWidgetHeightDp < 72) "Auto" else "${draft.clockWidgetHeightDp}dp"}", draft.clockWidgetHeightDp.toFloat(), 0f..180f) { v ->
                onEditDraft { it.copy(clockWidgetHeightDp = v.roundToInt()) }
            }
            SliderSetting("Internal Padding: ${draft.clockInternalPaddingDp}dp", draft.clockInternalPaddingDp.toFloat(), 4f..28f) { v ->
                onEditDraft { it.copy(clockInternalPaddingDp = v.roundToInt()) }
            }
            SliderSetting("Background Opacity (${(draft.clockBackgroundAlpha * 100).roundToInt()}%)", draft.clockBackgroundAlpha, 0f..0.95f) { v ->
                onEditDraft { it.copy(clockBackgroundAlpha = v) }
            }
            SliderSetting("Corner Radius: ${draft.clockCornerRadiusDp}dp", draft.clockCornerRadiusDp.toFloat(), 4f..36f) { v ->
                onEditDraft { it.copy(clockCornerRadiusDp = v.roundToInt()) }
            }
            SliderSetting("Clock Card Blur: ${draft.clockBlurDp.roundToInt()}dp", draft.clockBlurDp, 0f..24f) { v ->
                onEditDraft { it.copy(clockBlurDp = v) }
            }
            SwitchSetting("Use Theme Clock Card Color", "Adapt card surface to active theme", draft.clockUseThemeBg) { v ->
                onEditDraft { it.copy(clockUseThemeBg = v) }
            }
            if (!draft.clockUseThemeBg) {
                ColorSwatchSelector("Clock Card Background", draft.clockBgColorHex) { hex ->
                    onEditDraft { it.copy(clockBgColorHex = hex) }
                }
            }
        }
    }
}

fun LazyListScope.weatherSettingsItems(
    draft: LauncherSettings,
    weatherState: WeatherState,
    onEditDraft: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onRefreshWeather: () -> Unit
) {
    item {
        SettingCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = LocalAetherTokens.current.accent)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(NetrokonaLocation.CITY_NAME, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = "Fixed location • ${NetrokonaLocation.LATITUDE}° N, ${NetrokonaLocation.LONGITUDE}° E • Celsius (°C)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(onClick = onRefreshWeather, modifier = Modifier.testTag("settings_weather_refresh_btn")) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Refresh", fontSize = 12.sp)
                }
            }

            if (weatherState.temperatureC != null) {
                Text(
                    text = "Current: ${weatherState.temperatureC.roundToInt()}°C • ${WeatherRepository.weatherConditionLabel(weatherState.weatherCode)}",
                    fontSize = 13.sp,
                    color = LocalAetherTokens.current.accent,
                    fontWeight = FontWeight.Medium
                )
            }

            SwitchSetting("Enable Weather Widget", "Show Netrokona weather on Home Screen", draft.weatherEnabled) { v ->
                onEditDraft { it.copy(weatherEnabled = v) }
            }
            Text("Widget Size", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WeatherWidgetSize.entries.forEach { size ->
                    FilterChip(
                        selected = draft.weatherSize == size,
                        onClick = { onEditDraft { it.copy(weatherSize = size) } },
                        label = { Text(size.label) }
                    )
                }
            }
            SwitchSetting("Show Humidity", "Display relative humidity percentage", draft.weatherShowHumidity) { v ->
                onEditDraft { it.copy(weatherShowHumidity = v) }
            }
            SwitchSetting("Show Wind Speed", "Display current wind speed in km/h", draft.weatherShowWind) { v ->
                onEditDraft { it.copy(weatherShowWind = v) }
            }
            SwitchSetting("Show Multi-Day Forecast", "Display outlook in Detailed Forecast size", draft.weatherShowForecast) { v ->
                onEditDraft { it.copy(weatherShowForecast = v) }
            }
            SliderSetting("Weather Card Opacity (${(draft.weatherBackgroundAlpha * 100).roundToInt()}%)", draft.weatherBackgroundAlpha, 0f..0.95f) { v ->
                onEditDraft { it.copy(weatherBackgroundAlpha = v) }
            }
        }
    }
}

fun LazyListScope.gesturesSettingsItems(
    draft: LauncherSettings,
    allApps: List<InstalledApp>,
    onEditDraft: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onRequestAccessibilityExplanation: () -> Unit,
    onOpenTargetAppPicker: () -> Unit
) {
    item {
        val context = LocalContext.current
        val accessibilityEnabled = AetherLockAccessibilityService.isServiceEnabled(context)
        val chosenAppLabel = allApps.firstOrNull { it.componentKey == draft.gestureLaunchAppKey }?.displayLabel
            ?: "Not selected"

        SettingCard {
            Text("Target App & Lock Service", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            SwitchSetting(
                title = "Double Tap to Sleep",
                subtitle = if (accessibilityEnabled) "Accessibility Lock Service active" else "Optional AETHER Accessibility service for screen lock & recents",
                checked = draft.doubleTapToSleep
            ) { enabled ->
                onEditDraft {
                    it.copy(
                        doubleTapToSleep = enabled,
                        homeDoubleTapAction = if (enabled) com.example.core.model.GestureAction.LOCK_SCREEN else it.homeDoubleTapAction
                    )
                }
                if (enabled && !accessibilityEnabled) {
                    onRequestAccessibilityExplanation()
                }
            }
            if (!accessibilityEnabled) {
                OutlinedButton(onClick = onRequestAccessibilityExplanation, modifier = Modifier.fillMaxWidth()) {
                    Text("Configure Accessibility Service")
                }
            }
            OutlinedButton(onClick = onOpenTargetAppPicker, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Launch Selected App Target: $chosenAppLabel")
            }
        }
    }

    item {
        SettingCard {
            Text("Home Screen Gestures (10)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            GestureSelectorRow("Single Tap", draft.homeSingleTapAction) { a -> onEditDraft { it.copy(homeSingleTapAction = a) } }
            GestureSelectorRow("Double Tap", draft.homeDoubleTapAction) { a -> onEditDraft { it.copy(homeDoubleTapAction = a) } }
            GestureSelectorRow("Long Press", draft.homeLongPressAction) { a -> onEditDraft { it.copy(homeLongPressAction = a) } }
            GestureSelectorRow("Swipe Up", draft.swipeUpAction) { a -> onEditDraft { it.copy(swipeUpAction = a) } }
            GestureSelectorRow("Swipe Down", draft.swipeDownAction) { a -> onEditDraft { it.copy(swipeDownAction = a) } }
            GestureSelectorRow("Swipe Left (Edge)", draft.homeSwipeLeftAction) { a -> onEditDraft { it.copy(homeSwipeLeftAction = a) } }
            GestureSelectorRow("Swipe Right (Edge)", draft.homeSwipeRightAction) { a -> onEditDraft { it.copy(homeSwipeRightAction = a) } }
            GestureSelectorRow("Two-Finger Swipe Up", draft.homeTwoFingerSwipeUpAction) { a -> onEditDraft { it.copy(homeTwoFingerSwipeUpAction = a) } }
            GestureSelectorRow("Two-Finger Swipe Down", draft.homeTwoFingerSwipeDownAction) { a -> onEditDraft { it.copy(homeTwoFingerSwipeDownAction = a) } }
            GestureSelectorRow("Two-Finger Tap", draft.homeTwoFingerTapAction) { a -> onEditDraft { it.copy(homeTwoFingerTapAction = a) } }
        }
    }

    item {
        SettingCard {
            Text("App List Gestures (6)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            Text(
                text = "Swipe Down works globally anywhere in the App List without disrupting scrolling or icon clicks.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            GestureSelectorRow("Global Swipe Down", draft.drawerSwipeDownAction) { a -> onEditDraft { it.copy(drawerSwipeDownAction = a) } }
            GestureSelectorRow("Swipe Up (Bottom)", draft.drawerSwipeUpAction) { a -> onEditDraft { it.copy(drawerSwipeUpAction = a) } }
            GestureSelectorRow("Swipe Left", draft.drawerSwipeLeftAction) { a -> onEditDraft { it.copy(drawerSwipeLeftAction = a) } }
            GestureSelectorRow("Swipe Right", draft.drawerSwipeRightAction) { a -> onEditDraft { it.copy(drawerSwipeRightAction = a) } }
            GestureSelectorRow("Long Press", draft.drawerLongPressAction) { a -> onEditDraft { it.copy(drawerLongPressAction = a) } }
            GestureSelectorRow("Double Tap", draft.drawerDoubleTapAction) { a -> onEditDraft { it.copy(drawerDoubleTapAction = a) } }
        }
    }
}

fun LazyListScope.performanceSettingsItems(
    draft: LauncherSettings,
    cacheSizeKb: Int,
    onEditDraft: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onClearCache: () -> Unit
) {
    item {
        SettingCard {
            Text("Rendering & Motion", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            SwitchSetting("Smooth Animations", "Enable spring transitions for drawer & icons", draft.animationsEnabled) { v ->
                onEditDraft { it.copy(animationsEnabled = v) }
            }
            SwitchSetting("Reduced Motion", "Minimize scale and movement effects", draft.reducedMotion) { v ->
                onEditDraft { it.copy(reducedMotion = v) }
            }
            SwitchSetting("Lightweight Glass Fallback", "Skip blur & shadow layers for maximum battery efficiency", draft.glassLowPowerFallback) { v ->
                onEditDraft { it.copy(glassLowPowerFallback = v) }
            }
            SwitchSetting("Background Netrokona Weather Sync", "Refresh Netrokona forecast every 30 minutes", draft.backgroundWeatherRefresh) { v ->
                onEditDraft { it.copy(backgroundWeatherRefresh = v) }
            }
            Text("Cached App Icons: $cacheSizeKb KB in memory", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = onClearCache, modifier = Modifier.fillMaxWidth()) {
                Text("Rebuild Icon Cache")
            }
        }
    }
}

fun LazyListScope.advancedSettingsItems(
    onOpenHiddenApps: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onRelaunchOnboarding: () -> Unit,
    onRequestAccessibilityExplanation: () -> Unit,
    onShowLicenses: () -> Unit,
    onResetAllSettings: () -> Unit
) {
    item {
        val context = LocalContext.current
        val accessibilityEnabled = AetherLockAccessibilityService.isServiceEnabled(context)
        SettingCard {
            Text("Security & Permissions", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            Button(
                onClick = onOpenHiddenApps,
                modifier = Modifier.fillMaxWidth().testTag("open_hidden_apps_vault_btn")
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Open Hidden Apps Vault")
            }
            PermissionStatusRow("Netrokona Weather Location", "Locked (Zero GPS Needed)")
            PermissionStatusRow("Accessibility Service", if (accessibilityEnabled) "Enabled" else "Disabled (Optional)")
            PermissionStatusRow("Media Access", "Zero-permission Photo Picker")
            OutlinedButton(onClick = onRequestAccessibilityExplanation, modifier = Modifier.fillMaxWidth()) {
                Text("Accessibility Service Setup")
            }
            OutlinedButton(onClick = onRequestDefaultLauncher, modifier = Modifier.fillMaxWidth()) {
                Text("Default Home App Settings")
            }
        }
    }

    item {
        val context = LocalContext.current
        SettingCard {
            Text("AETHER Launcher", fontFamily = SpaceGroteskFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Version 1.0.0 • com.aether.launcher", fontSize = 13.sp, color = LocalAetherTokens.current.accent)
            Text(
                text = "Native Kotlin & Jetpack Compose launcher with AppWidgetHost integration, Netrokona Open-Meteo weather, Keystore-backed PIN + Biometric hidden apps vault, and zero-tracking privacy.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(onClick = onRelaunchOnboarding, modifier = Modifier.fillMaxWidth()) {
                Text("Revisit Onboarding Guide")
            }
            OutlinedButton(onClick = onShowLicenses, modifier = Modifier.fillMaxWidth()) {
                Text("Open-Source Licenses")
            }
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://open-meteo.com/"))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Weather Data by Open-Meteo")
            }
            OutlinedButton(
                onClick = onResetAllSettings,
                modifier = Modifier.fillMaxWidth().testTag("reset_all_settings_button")
            ) {
                Text("Reset All Customization to Defaults", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun GestureTargetAppPickerDialog(
    apps: List<InstalledApp>,
    selectedKey: String?,
    onSelectApp: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Target App") },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.height(300.dp)
            ) {
                items(apps, key = { it.componentKey }) { app ->
                    val selected = app.componentKey == selectedKey
                    Surface(
                        color = if (selected) LocalAetherTokens.current.accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelectApp(app.componentKey)
                                onDismiss()
                            }
                    ) {
                        Text(
                            text = app.displayLabel,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
