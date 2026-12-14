package com.example.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.AccentPreset
import com.example.core.model.ClockAlignment
import com.example.core.model.ClockFontOption
import com.example.core.model.ClockStyle
import com.example.core.model.DrawerSortMode
import com.example.core.model.GestureAction
import com.example.core.model.IconShapeOption
import com.example.core.model.LauncherSettings
import com.example.core.model.PageIndicatorStyle
import com.example.core.model.ThemeMode
import com.example.core.model.WeatherWidgetSize
import com.example.core.util.SystemLauncherUtils
import com.example.services.AetherLockAccessibilityService
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.toColors

enum class SettingsSection(val title: String, val subtitle: String, val icon: ImageVector) {
    HOME("Home screen", "Grid, icons, spacing, page indicators", Icons.Rounded.Home),
    DOCK("Dock", "Icon count, transparency, background", Icons.Rounded.Dock),
    DRAWER("App drawer", "Columns, sorting, categories, search", Icons.Rounded.Apps),
    WIDGETS("Widgets", "Clock, weather, Android widgets", Icons.Rounded.Widgets),
    APPEARANCE("Appearance", "Themes, accent colors, icon shapes, glass", Icons.Rounded.Palette),
    GESTURES("Gestures", "Double tap to sleep, swipe actions", Icons.Rounded.Gesture),
    PRIVACY("Privacy & Security", "Hidden apps vault, PIN, biometrics", Icons.Rounded.Lock),
    PERFORMANCE("Performance", "Animations, reduced motion, cache", Icons.Rounded.Speed),
    ABOUT("About", "AETHER Launcher v1.0.0, licenses", Icons.Rounded.Info)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    initialSection: SettingsSection? = null,
    cacheSizeKb: Int,
    hasLocationPermission: Boolean,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onOpenHiddenApps: () -> Unit,
    onOpenWallpaperCustomizer: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onRequestAccessibilityExplanation: () -> Unit,
    onClearCache: () -> Unit,
    onRelaunchOnboarding: () -> Unit,
    onClose: () -> Unit
) {
    var activeSection by remember(initialSection) { mutableStateOf(initialSection) }
    val context = LocalContext.current
    val tokens = LocalAetherTokens.current

    BackHandler {
        if (activeSection != null) {
            activeSection = null
        } else {
            onClose()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Text(
                        text = activeSection?.title ?: "Settings",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (activeSection != null) activeSection = null else onClose()
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (activeSection == null) {
                val isDefault = SystemLauncherUtils.isDefaultLauncher(context)
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()
                ) {
                    // Top status card matching Screenshot 3
                    item {
                        Surface(
                            color = tokens.accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    if (!isDefault) onRequestDefaultLauncher() else onRelaunchOnboarding()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isDefault) Icons.Rounded.CheckCircle else Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = tokens.accent
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isDefault) "AETHER is your default launcher" else "Set AETHER as your default launcher",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = if (isDefault) "Tap to revisit quick setup guide" else "Tap to choose AETHER in Android Home settings",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    items(SettingsSection.entries) { section ->
                        Surface(
                            color = tokens.cardSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { activeSection = section }
                                .testTag("settings_section_${section.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = section.icon,
                                    contentDescription = section.title,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(section.title, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                                    Text(
                                        text = section.subtitle,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                SettingsDetailContent(
                    section = activeSection!!,
                    settings = settings,
                    cacheSizeKb = cacheSizeKb,
                    hasLocationPermission = hasLocationPermission,
                    onUpdateSettings = onUpdateSettings,
                    onOpenHiddenApps = onOpenHiddenApps,
                    onOpenWallpaperCustomizer = onOpenWallpaperCustomizer,
                    onOpenCityPicker = onOpenCityPicker,
                    onRequestLocationPermission = onRequestLocationPermission,
                    onRequestAccessibilityExplanation = onRequestAccessibilityExplanation,
                    onClearCache = onClearCache
                )
            }
        }
    }
}

@Composable
private fun SettingsDetailContent(
    section: SettingsSection,
    settings: LauncherSettings,
    cacheSizeKb: Int,
    hasLocationPermission: Boolean,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onOpenHiddenApps: () -> Unit,
    onOpenWallpaperCustomizer: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestAccessibilityExplanation: () -> Unit,
    onClearCache: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalAetherTokens.current
    var showLicenses by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()
    ) {
        when (section) {
            SettingsSection.HOME -> {
                item {
                    SettingCard {
                        SliderSetting("Grid Columns: ${settings.gridColumns}", settings.gridColumns.toFloat(), 3f..6f, 2) { v ->
                            onUpdateSettings { it.copy(gridColumns = v.toInt()) }
                        }
                        SliderSetting("Grid Rows: ${settings.gridRows}", settings.gridRows.toFloat(), 4f..7f, 2) { v ->
                            onUpdateSettings { it.copy(gridRows = v.toInt()) }
                        }
                        SliderSetting("Icon Size: ${settings.homeIconSizeDp}dp", settings.homeIconSizeDp.toFloat(), 42f..74f) { v ->
                            onUpdateSettings { it.copy(homeIconSizeDp = v.toInt()) }
                        }
                        SliderSetting("Label Size: ${settings.homeLabelSizeSp}sp", settings.homeLabelSizeSp.toFloat(), 10f..16f, 5) { v ->
                            onUpdateSettings { it.copy(homeLabelSizeSp = v.toInt()) }
                        }
                        SliderSetting("Horizontal Spacing: ${settings.homeHorizontalSpacingDp}dp", settings.homeHorizontalSpacingDp.toFloat(), 2f..20f) { v ->
                            onUpdateSettings { it.copy(homeHorizontalSpacingDp = v.toInt()) }
                        }
                        SliderSetting("Vertical Spacing: ${settings.homeVerticalSpacingDp}dp", settings.homeVerticalSpacingDp.toFloat(), 2f..24f) { v ->
                            onUpdateSettings { it.copy(homeVerticalSpacingDp = v.toInt()) }
                        }
                    }
                }
                item {
                    SettingCard {
                        SwitchSetting("Show App Labels", "Display app names under home icons", settings.showHomeLabels) { v ->
                            onUpdateSettings { it.copy(showHomeLabels = v) }
                        }
                        SwitchSetting("Home Search Bar", "Show quick search pill at top of home", settings.showHomeSearchBar) { v ->
                            onUpdateSettings { it.copy(showHomeSearchBar = v) }
                        }
                        Text("Page Indicator Style", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PageIndicatorStyle.entries) { style ->
                                FilterChip(
                                    selected = settings.pageIndicatorStyle == style,
                                    onClick = { onUpdateSettings { it.copy(pageIndicatorStyle = style) } },
                                    label = { Text(style.label) }
                                )
                            }
                        }
                        OutlinedButton(onClick = onOpenWallpaperCustomizer, modifier = Modifier.fillMaxWidth()) {
                            Text("Wallpaper & Crop Settings")
                        }
                    }
                }
            }

            SettingsSection.DOCK -> {
                item {
                    SettingCard {
                        SwitchSetting("Enable Dock", "Pin favorite apps at bottom of home screen", settings.dockEnabled) { v ->
                            onUpdateSettings { it.copy(dockEnabled = v) }
                        }
                        SliderSetting("Dock Icon Count: ${settings.dockIconCount}", settings.dockIconCount.toFloat(), 2f..6f, 3) { v ->
                            onUpdateSettings { it.copy(dockIconCount = v.toInt()) }
                        }
                        SwitchSetting("Transparent Dock", "Hide dock background pill completely", settings.dockTransparent) { v ->
                            onUpdateSettings { it.copy(dockTransparent = v) }
                        }
                        if (!settings.dockTransparent) {
                            SliderSetting("Dock Background Opacity (${(settings.dockBackgroundAlpha * 100).toInt()}%)", settings.dockBackgroundAlpha, 0.1f..0.9f) { v ->
                                onUpdateSettings { it.copy(dockBackgroundAlpha = v) }
                            }
                        }
                    }
                }
            }

            SettingsSection.DRAWER -> {
                item {
                    SettingCard {
                        SliderSetting("Drawer Columns: ${settings.drawerColumns}", settings.drawerColumns.toFloat(), 3f..6f, 2) { v ->
                            onUpdateSettings { it.copy(drawerColumns = v.toInt()) }
                        }
                        SliderSetting("Icon Size: ${settings.drawerIconSizeDp}dp", settings.drawerIconSizeDp.toFloat(), 40f..72f) { v ->
                            onUpdateSettings { it.copy(drawerIconSizeDp = v.toInt()) }
                        }
                        SliderSetting("Label Size: ${settings.drawerLabelSizeSp}sp", settings.drawerLabelSizeSp.toFloat(), 10f..16f, 5) { v ->
                            onUpdateSettings { it.copy(drawerLabelSizeSp = v.toInt()) }
                        }
                        SwitchSetting("Show App Labels", "Display labels beneath drawer icons", settings.showDrawerLabels) { v ->
                            onUpdateSettings { it.copy(showDrawerLabels = v) }
                        }
                        SwitchSetting("Category Filters", "Show category filter chips above grid", settings.drawerShowCategories) { v ->
                            onUpdateSettings { it.copy(drawerShowCategories = v) }
                        }
                        SwitchSetting("Follow System Theme in Drawer", "Use light drawer surface when system light mode is active", settings.drawerUseSystemTheme) { v ->
                            onUpdateSettings { it.copy(drawerUseSystemTheme = v) }
                        }
                        SliderSetting("Drawer Backdrop Opacity (${(settings.drawerBackgroundAlpha * 100).toInt()}%)", settings.drawerBackgroundAlpha, 0.35f..0.96f) { v ->
                            onUpdateSettings { it.copy(drawerBackgroundAlpha = v) }
                        }
                        Text("Default Sorting", fontWeight = FontWeight.Medium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(DrawerSortMode.entries) { mode ->
                                FilterChip(
                                    selected = settings.drawerSortMode == mode,
                                    onClick = { onUpdateSettings { it.copy(drawerSortMode = mode) } },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                    }
                }
            }

            SettingsSection.WIDGETS -> {
                item {
                    SettingCard {
                        Text("Built-in Clock Widget", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = tokens.accent)
                        SwitchSetting("Enable Clock Widget", "Display AETHER Clock on Page 1", settings.clockEnabled) { v ->
                            onUpdateSettings { it.copy(clockEnabled = v) }
                        }
                        Text("Clock Style", fontWeight = FontWeight.Medium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ClockStyle.entries) { style ->
                                FilterChip(
                                    selected = settings.clockStyle == style,
                                    onClick = { onUpdateSettings { it.copy(clockStyle = style) } },
                                    label = { Text(style.label) }
                                )
                            }
                        }
                        Text("Clock Font", fontWeight = FontWeight.Medium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ClockFontOption.entries) { fontOpt ->
                                FilterChip(
                                    selected = settings.clockFont == fontOpt,
                                    onClick = { onUpdateSettings { it.copy(clockFont = fontOpt) } },
                                    label = { Text(fontOpt.label) }
                                )
                            }
                        }
                        Text("Alignment", fontWeight = FontWeight.Medium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ClockAlignment.entries.forEach { align ->
                                FilterChip(
                                    selected = settings.clockAlignment == align,
                                    onClick = { onUpdateSettings { it.copy(clockAlignment = align) } },
                                    label = { Text(align.label) }
                                )
                            }
                        }
                        SwitchSetting("24-Hour Format", "Use 24-hour clock format", settings.clock24Hour) { v ->
                            onUpdateSettings { it.copy(clock24Hour = v) }
                        }
                        SwitchSetting("Show Date", "Display current month & day", settings.clockShowDate) { v ->
                            onUpdateSettings { it.copy(clockShowDate = v) }
                        }
                        SwitchSetting("Show Weekday", "Display day of the week", settings.clockShowWeekday) { v ->
                            onUpdateSettings { it.copy(clockShowWeekday = v) }
                        }
                        SliderSetting("Clock Font Size: ${settings.clockFontSizeSp}sp", settings.clockFontSizeSp.toFloat(), 14f..44f) { v ->
                            onUpdateSettings { it.copy(clockFontSizeSp = v.toInt()) }
                        }
                        SliderSetting("Clock Card Opacity (${(settings.clockBackgroundAlpha * 100).toInt()}%)", settings.clockBackgroundAlpha, 0f..0.85f) { v ->
                            onUpdateSettings { it.copy(clockBackgroundAlpha = v) }
                        }
                    }
                }
                item {
                    SettingCard {
                        Text("Built-in Weather Widget", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = tokens.accent)
                        SwitchSetting("Enable Weather Widget", "Live Open-Meteo conditions & forecast", settings.weatherEnabled) { v ->
                            onUpdateSettings { it.copy(weatherEnabled = v) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WeatherWidgetSize.entries.forEach { size ->
                                FilterChip(
                                    selected = settings.weatherSize == size,
                                    onClick = { onUpdateSettings { it.copy(weatherSize = size) } },
                                    label = { Text(size.label) }
                                )
                            }
                        }
                        SwitchSetting("Fahrenheit (°F)", "Display temperature in Fahrenheit", settings.weatherUseFahrenheit) { v ->
                            onUpdateSettings { it.copy(weatherUseFahrenheit = v) }
                        }
                        SwitchSetting("Show Humidity", "Include relative humidity percentage", settings.weatherShowHumidity) { v ->
                            onUpdateSettings { it.copy(weatherShowHumidity = v) }
                        }
                        SwitchSetting("Show Forecast", "Display multi-day outlook in Large mode", settings.weatherShowForecast) { v ->
                            onUpdateSettings { it.copy(weatherShowForecast = v) }
                        }
                        SwitchSetting("Automatic Location", "Uses coarse device location when permitted", settings.weatherAutoLocation) { enable ->
                            if (enable && !hasLocationPermission) {
                                onRequestLocationPermission()
                            } else {
                                onUpdateSettings { it.copy(weatherAutoLocation = enable) }
                            }
                        }
                        OutlinedButton(onClick = onOpenCityPicker, modifier = Modifier.fillMaxWidth()) {
                            Text("Choose City Manually (${settings.weatherCityName})")
                        }
                    }
                }
            }

            SettingsSection.APPEARANCE -> {
                item {
                    SettingCard {
                        Text("Theme", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                        Text("Accent Color", fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(AccentPreset.entries) { preset ->
                                val (c1, _) = preset.toColors()
                                val selected = settings.accentPreset == preset
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(c1)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) Color.White else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { onUpdateSettings { it.copy(accentPreset = preset) } }
                                )
                            }
                        }
                        Text("Icon Shape", fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IconShapeOption.entries) { shape ->
                                FilterChip(
                                    selected = settings.iconShape == shape,
                                    onClick = { onUpdateSettings { it.copy(iconShape = shape) } },
                                    label = { Text(shape.label) }
                                )
                            }
                        }
                        SwitchSetting("Glassmorphism Effects", "Translucent layered surfaces across launcher UI", settings.glassEnabled) { v ->
                            onUpdateSettings { it.copy(glassEnabled = v) }
                        }
                        SliderSetting("Surface Transparency (${(settings.transparencyAlpha * 100).toInt()}%)", settings.transparencyAlpha, 0.3f..0.95f) { v ->
                            onUpdateSettings { it.copy(transparencyAlpha = v) }
                        }
                    }
                }
            }

            SettingsSection.GESTURES -> {
                val accessibilityEnabled = AetherLockAccessibilityService.isServiceEnabled(context)
                item {
                    SettingCard {
                        SwitchSetting(
                            title = "Double Tap to Sleep",
                            subtitle = if (accessibilityEnabled) {
                                "Accessibility Lock Service active"
                            } else {
                                "Requires AETHER Screen Lock accessibility service"
                            },
                            checked = settings.doubleTapToSleep
                        ) { enabled ->
                            onUpdateSettings { it.copy(doubleTapToSleep = enabled) }
                            if (enabled && !accessibilityEnabled) {
                                onRequestAccessibilityExplanation()
                            }
                        }
                        if (!accessibilityEnabled) {
                            OutlinedButton(
                                onClick = onRequestAccessibilityExplanation,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Enable Screen Lock Accessibility Service")
                            }
                        }
                        Text("Swipe Up Action", fontWeight = FontWeight.Medium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(GestureAction.entries) { action ->
                                FilterChip(
                                    selected = settings.swipeUpAction == action,
                                    onClick = { onUpdateSettings { it.copy(swipeUpAction = action) } },
                                    label = { Text(action.label) }
                                )
                            }
                        }
                        Text("Swipe Down Action", fontWeight = FontWeight.Medium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(GestureAction.entries) { action ->
                                FilterChip(
                                    selected = settings.swipeDownAction == action,
                                    onClick = { onUpdateSettings { it.copy(swipeDownAction = action) } },
                                    label = { Text(action.label) }
                                )
                            }
                        }
                    }
                }
            }

            SettingsSection.PRIVACY -> {
                val accessibilityEnabled = AetherLockAccessibilityService.isServiceEnabled(context)
                item {
                    SettingCard {
                        Button(
                            onClick = onOpenHiddenApps,
                            modifier = Modifier.fillMaxWidth().testTag("open_hidden_apps_vault_btn")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Open Hidden Apps Vault")
                        }
                        Text("Permission Status", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                        PermissionStatusRow("Weather Coarse Location", if (hasLocationPermission) "Granted" else "Not granted (Optional)")
                        PermissionStatusRow("Accessibility Screen Lock", if (accessibilityEnabled) "Enabled" else "Disabled (Optional)")
                        PermissionStatusRow("Storage Access", "Zero-permission Android Photo Picker")
                    }
                }
            }

            SettingsSection.PERFORMANCE -> {
                item {
                    SettingCard {
                        SwitchSetting("Smooth Animations", "Enable spring transitions for drawer & icons", settings.animationsEnabled) { v ->
                            onUpdateSettings { it.copy(animationsEnabled = v) }
                        }
                        SwitchSetting("Reduced Motion", "Minimize scale and movement effects", settings.reducedMotion) { v ->
                            onUpdateSettings { it.copy(reducedMotion = v) }
                        }
                        SwitchSetting("Background Weather Refresh", "Refresh cached weather every 30 minutes", settings.backgroundWeatherRefresh) { v ->
                            onUpdateSettings { it.copy(backgroundWeatherRefresh = v) }
                        }
                        Text("Cached App Icons: ${cacheSizeKb} KB in memory", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedButton(onClick = onClearCache, modifier = Modifier.fillMaxWidth()) {
                            Text("Rebuild Icon Cache")
                        }
                    }
                }
            }

            SettingsSection.ABOUT -> {
                item {
                    SettingCard {
                        Text("AETHER Launcher", fontFamily = SpaceGroteskFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Version 1.0.0 • com.aether.launcher", fontSize = 13.sp, color = tokens.accent)
                        Text("Your Space. Your Style. Your Control.", fontSize = 14.sp)
                        Text(
                            text = "Native Kotlin & Jetpack Compose Android Home Launcher with real AppWidgetHost integration, Open-Meteo live weather, Keystore-backed PIN + Biometric hidden apps vault, and zero-tracking privacy.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(onClick = { showLicenses = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Open-Source Licenses & Weather Attribution")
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
                    }
                }
            }
        }
    }

    if (showLicenses) {
        AlertDialog(
            onDismissRequest = { showLicenses = false },
            title = { Text("Open-Source Licenses") },
            text = {
                Text(
                    "Built with Jetpack Compose, AndroidX Room, DataStore, Navigation, Biometric, Retrofit, OkHttp, Moshi, and Coil (Apache License 2.0).\n\nFonts: Space Grotesk, Plus Jakarta Sans, JetBrains Mono (SIL Open Font License).\n\nWeather: Open-Meteo.com (CC BY 4.0).",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicenses = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun SettingCard(content: @Composable () -> Unit) {
    Surface(
        color = LocalAetherTokens.current.cardSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun SwitchSetting(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, fontWeight = FontWeight.Medium, fontSize = 15.sp)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SliderSetting(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onValueChange: (Float) -> Unit
) {
    Column {
        Text(label, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        Slider(value = value, onValueChange = onValueChange, valueRange = range, steps = steps)
    }
}

@Composable
private fun PermissionStatusRow(name: String, status: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(name, fontSize = 13.sp)
        Text(status, fontSize = 13.sp, color = LocalAetherTokens.current.accent, fontWeight = FontWeight.Medium)
    }
}
