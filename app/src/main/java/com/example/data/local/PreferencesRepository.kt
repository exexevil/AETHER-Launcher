package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.AccentPreset
import com.example.core.model.BuiltInWallpaper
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aetherDataStore: DataStore<Preferences> by preferencesDataStore(name = "aether_settings")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val GLASS_ENABLED = booleanPreferencesKey("glass_enabled")
        val TRANSPARENCY_ALPHA = floatPreferencesKey("transparency_alpha")

        val WALLPAPER_SOURCE = stringPreferencesKey("wallpaper_source")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val WALLPAPER_CROP_SCALE = floatPreferencesKey("wallpaper_crop_scale")
        val WALLPAPER_OFFSET_X = floatPreferencesKey("wallpaper_offset_x")
        val WALLPAPER_OFFSET_Y = floatPreferencesKey("wallpaper_offset_y")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val WALLPAPER_BLUR = booleanPreferencesKey("wallpaper_blur")

        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val GRID_ROWS = intPreferencesKey("grid_rows")
        val HOME_ICON_SIZE = intPreferencesKey("home_icon_size")
        val HOME_LABEL_SIZE = intPreferencesKey("home_label_size")
        val SHOW_HOME_LABELS = booleanPreferencesKey("show_home_labels")
        val HOME_H_SPACING = intPreferencesKey("home_h_spacing")
        val HOME_V_SPACING = intPreferencesKey("home_v_spacing")
        val SHOW_HOME_SEARCH_BAR = booleanPreferencesKey("show_home_search_bar")
        val PAGE_INDICATOR_STYLE = stringPreferencesKey("page_indicator_style")

        val DOCK_ENABLED = booleanPreferencesKey("dock_enabled")
        val DOCK_ICON_COUNT = intPreferencesKey("dock_icon_count")
        val DOCK_TRANSPARENT = booleanPreferencesKey("dock_transparent")
        val DOCK_BG_ALPHA = floatPreferencesKey("dock_bg_alpha")

        val DRAWER_COLUMNS = intPreferencesKey("drawer_columns")
        val DRAWER_ICON_SIZE = intPreferencesKey("drawer_icon_size")
        val DRAWER_LABEL_SIZE = intPreferencesKey("drawer_label_size")
        val SHOW_DRAWER_LABELS = booleanPreferencesKey("show_drawer_labels")
        val DRAWER_SORT_MODE = stringPreferencesKey("drawer_sort_mode")
        val DRAWER_SHOW_CATEGORIES = booleanPreferencesKey("drawer_show_categories")
        val DRAWER_BG_ALPHA = floatPreferencesKey("drawer_bg_alpha")
        val DRAWER_USE_SYSTEM_THEME = booleanPreferencesKey("drawer_use_system_theme")

        val CLOCK_ENABLED = booleanPreferencesKey("clock_enabled")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val CLOCK_24H = booleanPreferencesKey("clock_24h")
        val CLOCK_FONT = stringPreferencesKey("clock_font")
        val CLOCK_FONT_SIZE = intPreferencesKey("clock_font_size")
        val CLOCK_ALIGNMENT = stringPreferencesKey("clock_alignment")
        val CLOCK_SHOW_DATE = booleanPreferencesKey("clock_show_date")
        val CLOCK_SHOW_WEEKDAY = booleanPreferencesKey("clock_show_weekday")
        val CLOCK_BG_ALPHA = floatPreferencesKey("clock_bg_alpha")
        val CLOCK_COLOR_HEX = longPreferencesKey("clock_color_hex")

        val WEATHER_ENABLED = booleanPreferencesKey("weather_enabled")
        val WEATHER_SIZE = stringPreferencesKey("weather_size")
        val WEATHER_AUTO_LOCATION = booleanPreferencesKey("weather_auto_location")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val WEATHER_LAT = doublePreferencesKey("weather_lat")
        val WEATHER_LON = doublePreferencesKey("weather_lon")
        val WEATHER_FAHRENHEIT = booleanPreferencesKey("weather_fahrenheit")
        val WEATHER_SHOW_HUMIDITY = booleanPreferencesKey("weather_show_humidity")
        val WEATHER_SHOW_FORECAST = booleanPreferencesKey("weather_show_forecast")
        val WEATHER_BG_ALPHA = floatPreferencesKey("weather_bg_alpha")
        val WEATHER_COLOR_HEX = longPreferencesKey("weather_color_hex")

        val DOUBLE_TAP_SLEEP = booleanPreferencesKey("double_tap_sleep")
        val SWIPE_UP_ACTION = stringPreferencesKey("swipe_up_action")
        val SWIPE_DOWN_ACTION = stringPreferencesKey("swipe_down_action")

        val HIDDEN_PIN_ENABLED = booleanPreferencesKey("hidden_pin_enabled")
        val HIDDEN_BIOMETRIC_ENABLED = booleanPreferencesKey("hidden_biometric_enabled")

        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val BG_WEATHER_REFRESH = booleanPreferencesKey("bg_weather_refresh")

        val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
        val DEFAULT_SEED_DONE = booleanPreferencesKey("default_seed_done")
    }

    val settingsFlow: Flow<LauncherSettings> = context.aetherDataStore.data.map { prefs ->
        LauncherSettings(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.DARK),
            accentPreset = enumOrDefault(prefs[Keys.ACCENT_PRESET], AccentPreset.AETHER_CYAN),
            iconShape = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShapeOption.CIRCLE),
            glassEnabled = prefs[Keys.GLASS_ENABLED] ?: true,
            transparencyAlpha = prefs[Keys.TRANSPARENCY_ALPHA] ?: 0.72f,
            wallpaperSource = enumOrDefault(prefs[Keys.WALLPAPER_SOURCE], BuiltInWallpaper.AURORA_GLASS),
            customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH],
            wallpaperCropScale = prefs[Keys.WALLPAPER_CROP_SCALE] ?: 1.0f,
            wallpaperOffsetX = prefs[Keys.WALLPAPER_OFFSET_X] ?: 0f,
            wallpaperOffsetY = prefs[Keys.WALLPAPER_OFFSET_Y] ?: 0f,
            wallpaperDim = prefs[Keys.WALLPAPER_DIM] ?: 0.15f,
            wallpaperBlurEnabled = prefs[Keys.WALLPAPER_BLUR] ?: false,
            gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(3, 6),
            gridRows = (prefs[Keys.GRID_ROWS] ?: 5).coerceIn(4, 7),
            homeIconSizeDp = (prefs[Keys.HOME_ICON_SIZE] ?: 56).coerceIn(40, 76),
            homeLabelSizeSp = (prefs[Keys.HOME_LABEL_SIZE] ?: 12).coerceIn(10, 16),
            showHomeLabels = prefs[Keys.SHOW_HOME_LABELS] ?: true,
            homeHorizontalSpacingDp = (prefs[Keys.HOME_H_SPACING] ?: 8).coerceIn(2, 20),
            homeVerticalSpacingDp = (prefs[Keys.HOME_V_SPACING] ?: 10).coerceIn(2, 24),
            showHomeSearchBar = prefs[Keys.SHOW_HOME_SEARCH_BAR] ?: false,
            pageIndicatorStyle = enumOrDefault(prefs[Keys.PAGE_INDICATOR_STYLE], PageIndicatorStyle.PILL),
            dockEnabled = prefs[Keys.DOCK_ENABLED] ?: true,
            dockIconCount = (prefs[Keys.DOCK_ICON_COUNT] ?: 4).coerceIn(2, 6),
            dockTransparent = prefs[Keys.DOCK_TRANSPARENT] ?: false,
            dockBackgroundAlpha = prefs[Keys.DOCK_BG_ALPHA] ?: 0.55f,
            drawerColumns = (prefs[Keys.DRAWER_COLUMNS] ?: 4).coerceIn(3, 6),
            drawerIconSizeDp = (prefs[Keys.DRAWER_ICON_SIZE] ?: 54).coerceIn(40, 74),
            drawerLabelSizeSp = (prefs[Keys.DRAWER_LABEL_SIZE] ?: 12).coerceIn(10, 16),
            showDrawerLabels = prefs[Keys.SHOW_DRAWER_LABELS] ?: true,
            drawerSortMode = enumOrDefault(prefs[Keys.DRAWER_SORT_MODE], DrawerSortMode.ALPHABETICAL),
            drawerShowCategories = prefs[Keys.DRAWER_SHOW_CATEGORIES] ?: true,
            drawerBackgroundAlpha = prefs[Keys.DRAWER_BG_ALPHA] ?: 0.78f,
            drawerUseSystemTheme = prefs[Keys.DRAWER_USE_SYSTEM_THEME] ?: false,
            clockEnabled = prefs[Keys.CLOCK_ENABLED] ?: true,
            clockStyle = enumOrDefault(prefs[Keys.CLOCK_STYLE], ClockStyle.DATE_AND_TIME),
            clock24Hour = prefs[Keys.CLOCK_24H] ?: false,
            clockFont = enumOrDefault(prefs[Keys.CLOCK_FONT], ClockFontOption.PLUS_JAKARTA),
            clockFontSizeSp = (prefs[Keys.CLOCK_FONT_SIZE] ?: 20).coerceIn(14, 56),
            clockAlignment = enumOrDefault(prefs[Keys.CLOCK_ALIGNMENT], ClockAlignment.START),
            clockShowDate = prefs[Keys.CLOCK_SHOW_DATE] ?: true,
            clockShowWeekday = prefs[Keys.CLOCK_SHOW_WEEKDAY] ?: true,
            clockBackgroundAlpha = prefs[Keys.CLOCK_BG_ALPHA] ?: 0.0f,
            clockColorHex = prefs[Keys.CLOCK_COLOR_HEX] ?: 0xFFFFFFFF,
            weatherEnabled = prefs[Keys.WEATHER_ENABLED] ?: true,
            weatherSize = enumOrDefault(prefs[Keys.WEATHER_SIZE], WeatherWidgetSize.MEDIUM),
            weatherAutoLocation = prefs[Keys.WEATHER_AUTO_LOCATION] ?: false,
            weatherCityName = prefs[Keys.WEATHER_CITY] ?: "San Francisco",
            weatherLatitude = prefs[Keys.WEATHER_LAT] ?: 37.7749,
            weatherLongitude = prefs[Keys.WEATHER_LON] ?: -122.4194,
            weatherUseFahrenheit = prefs[Keys.WEATHER_FAHRENHEIT] ?: false,
            weatherShowHumidity = prefs[Keys.WEATHER_SHOW_HUMIDITY] ?: true,
            weatherShowForecast = prefs[Keys.WEATHER_SHOW_FORECAST] ?: true,
            weatherBackgroundAlpha = prefs[Keys.WEATHER_BG_ALPHA] ?: 0.42f,
            weatherColorHex = prefs[Keys.WEATHER_COLOR_HEX] ?: 0xFFFFFFFF,
            doubleTapToSleep = prefs[Keys.DOUBLE_TAP_SLEEP] ?: true,
            swipeUpAction = enumOrDefault(prefs[Keys.SWIPE_UP_ACTION], GestureAction.OPEN_APP_DRAWER),
            swipeDownAction = enumOrDefault(prefs[Keys.SWIPE_DOWN_ACTION], GestureAction.OPEN_SEARCH),
            hiddenAppsPinEnabled = prefs[Keys.HIDDEN_PIN_ENABLED] ?: false,
            hiddenAppsBiometricEnabled = prefs[Keys.HIDDEN_BIOMETRIC_ENABLED] ?: true,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            backgroundWeatherRefresh = prefs[Keys.BG_WEATHER_REFRESH] ?: true
        )
    }

    val recentSearchesFlow: Flow<List<String>> = context.aetherDataStore.data.map { prefs ->
        val raw = prefs[Keys.RECENT_SEARCHES].orEmpty()
        if (raw.isBlank()) emptyList() else raw.split("||").filter { it.isNotBlank() }
    }

    val isDefaultSeedDoneFlow: Flow<Boolean> = context.aetherDataStore.data.map { prefs ->
        prefs[Keys.DEFAULT_SEED_DONE] ?: false
    }

    suspend fun markDefaultSeedDone() {
        context.aetherDataStore.edit { it[Keys.DEFAULT_SEED_DONE] = true }
    }

    suspend fun addRecentSearch(query: String) {
        val cleaned = query.trim()
        if (cleaned.length < 2) return
        context.aetherDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES]?.split("||")?.filter { it.isNotBlank() }.orEmpty()
            val updated = (listOf(cleaned) + current.filterNot { it.equals(cleaned, ignoreCase = true) }).take(6)
            prefs[Keys.RECENT_SEARCHES] = updated.joinToString("||")
        }
    }

    suspend fun clearRecentSearches() {
        context.aetherDataStore.edit { it.remove(Keys.RECENT_SEARCHES) }
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.aetherDataStore.edit { prefs ->
            val current = LauncherSettings(
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.DARK),
                accentPreset = enumOrDefault(prefs[Keys.ACCENT_PRESET], AccentPreset.AETHER_CYAN),
                iconShape = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShapeOption.CIRCLE),
                glassEnabled = prefs[Keys.GLASS_ENABLED] ?: true,
                transparencyAlpha = prefs[Keys.TRANSPARENCY_ALPHA] ?: 0.72f,
                wallpaperSource = enumOrDefault(prefs[Keys.WALLPAPER_SOURCE], BuiltInWallpaper.AURORA_GLASS),
                customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH],
                wallpaperCropScale = prefs[Keys.WALLPAPER_CROP_SCALE] ?: 1.0f,
                wallpaperOffsetX = prefs[Keys.WALLPAPER_OFFSET_X] ?: 0f,
                wallpaperOffsetY = prefs[Keys.WALLPAPER_OFFSET_Y] ?: 0f,
                wallpaperDim = prefs[Keys.WALLPAPER_DIM] ?: 0.15f,
                wallpaperBlurEnabled = prefs[Keys.WALLPAPER_BLUR] ?: false,
                gridColumns = prefs[Keys.GRID_COLUMNS] ?: 4,
                gridRows = prefs[Keys.GRID_ROWS] ?: 5,
                homeIconSizeDp = prefs[Keys.HOME_ICON_SIZE] ?: 56,
                homeLabelSizeSp = prefs[Keys.HOME_LABEL_SIZE] ?: 12,
                showHomeLabels = prefs[Keys.SHOW_HOME_LABELS] ?: true,
                homeHorizontalSpacingDp = prefs[Keys.HOME_H_SPACING] ?: 8,
                homeVerticalSpacingDp = prefs[Keys.HOME_V_SPACING] ?: 10,
                showHomeSearchBar = prefs[Keys.SHOW_HOME_SEARCH_BAR] ?: false,
                pageIndicatorStyle = enumOrDefault(prefs[Keys.PAGE_INDICATOR_STYLE], PageIndicatorStyle.PILL),
                dockEnabled = prefs[Keys.DOCK_ENABLED] ?: true,
                dockIconCount = prefs[Keys.DOCK_ICON_COUNT] ?: 4,
                dockTransparent = prefs[Keys.DOCK_TRANSPARENT] ?: false,
                dockBackgroundAlpha = prefs[Keys.DOCK_BG_ALPHA] ?: 0.55f,
                drawerColumns = prefs[Keys.DRAWER_COLUMNS] ?: 4,
                drawerIconSizeDp = prefs[Keys.DRAWER_ICON_SIZE] ?: 54,
                drawerLabelSizeSp = prefs[Keys.DRAWER_LABEL_SIZE] ?: 12,
                showDrawerLabels = prefs[Keys.SHOW_DRAWER_LABELS] ?: true,
                drawerSortMode = enumOrDefault(prefs[Keys.DRAWER_SORT_MODE], DrawerSortMode.ALPHABETICAL),
                drawerShowCategories = prefs[Keys.DRAWER_SHOW_CATEGORIES] ?: true,
                drawerBackgroundAlpha = prefs[Keys.DRAWER_BG_ALPHA] ?: 0.78f,
                drawerUseSystemTheme = prefs[Keys.DRAWER_USE_SYSTEM_THEME] ?: false,
                clockEnabled = prefs[Keys.CLOCK_ENABLED] ?: true,
                clockStyle = enumOrDefault(prefs[Keys.CLOCK_STYLE], ClockStyle.DATE_AND_TIME),
                clock24Hour = prefs[Keys.CLOCK_24H] ?: false,
                clockFont = enumOrDefault(prefs[Keys.CLOCK_FONT], ClockFontOption.PLUS_JAKARTA),
                clockFontSizeSp = prefs[Keys.CLOCK_FONT_SIZE] ?: 20,
                clockAlignment = enumOrDefault(prefs[Keys.CLOCK_ALIGNMENT], ClockAlignment.START),
                clockShowDate = prefs[Keys.CLOCK_SHOW_DATE] ?: true,
                clockShowWeekday = prefs[Keys.CLOCK_SHOW_WEEKDAY] ?: true,
                clockBackgroundAlpha = prefs[Keys.CLOCK_BG_ALPHA] ?: 0.0f,
                clockColorHex = prefs[Keys.CLOCK_COLOR_HEX] ?: 0xFFFFFFFF,
                weatherEnabled = prefs[Keys.WEATHER_ENABLED] ?: true,
                weatherSize = enumOrDefault(prefs[Keys.WEATHER_SIZE], WeatherWidgetSize.MEDIUM),
                weatherAutoLocation = prefs[Keys.WEATHER_AUTO_LOCATION] ?: false,
                weatherCityName = prefs[Keys.WEATHER_CITY] ?: "San Francisco",
                weatherLatitude = prefs[Keys.WEATHER_LAT] ?: 37.7749,
                weatherLongitude = prefs[Keys.WEATHER_LON] ?: -122.4194,
                weatherUseFahrenheit = prefs[Keys.WEATHER_FAHRENHEIT] ?: false,
                weatherShowHumidity = prefs[Keys.WEATHER_SHOW_HUMIDITY] ?: true,
                weatherShowForecast = prefs[Keys.WEATHER_SHOW_FORECAST] ?: true,
                weatherBackgroundAlpha = prefs[Keys.WEATHER_BG_ALPHA] ?: 0.42f,
                weatherColorHex = prefs[Keys.WEATHER_COLOR_HEX] ?: 0xFFFFFFFF,
                doubleTapToSleep = prefs[Keys.DOUBLE_TAP_SLEEP] ?: true,
                swipeUpAction = enumOrDefault(prefs[Keys.SWIPE_UP_ACTION], GestureAction.OPEN_APP_DRAWER),
                swipeDownAction = enumOrDefault(prefs[Keys.SWIPE_DOWN_ACTION], GestureAction.OPEN_SEARCH),
                hiddenAppsPinEnabled = prefs[Keys.HIDDEN_PIN_ENABLED] ?: false,
                hiddenAppsBiometricEnabled = prefs[Keys.HIDDEN_BIOMETRIC_ENABLED] ?: true,
                animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
                reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
                backgroundWeatherRefresh = prefs[Keys.BG_WEATHER_REFRESH] ?: true
            )
            val next = transform(current)
            prefs[Keys.ONBOARDING_COMPLETED] = next.onboardingCompleted
            prefs[Keys.THEME_MODE] = next.themeMode.name
            prefs[Keys.ACCENT_PRESET] = next.accentPreset.name
            prefs[Keys.ICON_SHAPE] = next.iconShape.name
            prefs[Keys.GLASS_ENABLED] = next.glassEnabled
            prefs[Keys.TRANSPARENCY_ALPHA] = next.transparencyAlpha
            prefs[Keys.WALLPAPER_SOURCE] = next.wallpaperSource.name
            if (next.customWallpaperPath != null) {
                prefs[Keys.CUSTOM_WALLPAPER_PATH] = next.customWallpaperPath
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_PATH)
            }
            prefs[Keys.WALLPAPER_CROP_SCALE] = next.wallpaperCropScale
            prefs[Keys.WALLPAPER_OFFSET_X] = next.wallpaperOffsetX
            prefs[Keys.WALLPAPER_OFFSET_Y] = next.wallpaperOffsetY
            prefs[Keys.WALLPAPER_DIM] = next.wallpaperDim
            prefs[Keys.WALLPAPER_BLUR] = next.wallpaperBlurEnabled
            prefs[Keys.GRID_COLUMNS] = next.gridColumns
            prefs[Keys.GRID_ROWS] = next.gridRows
            prefs[Keys.HOME_ICON_SIZE] = next.homeIconSizeDp
            prefs[Keys.HOME_LABEL_SIZE] = next.homeLabelSizeSp
            prefs[Keys.SHOW_HOME_LABELS] = next.showHomeLabels
            prefs[Keys.HOME_H_SPACING] = next.homeHorizontalSpacingDp
            prefs[Keys.HOME_V_SPACING] = next.homeVerticalSpacingDp
            prefs[Keys.SHOW_HOME_SEARCH_BAR] = next.showHomeSearchBar
            prefs[Keys.PAGE_INDICATOR_STYLE] = next.pageIndicatorStyle.name
            prefs[Keys.DOCK_ENABLED] = next.dockEnabled
            prefs[Keys.DOCK_ICON_COUNT] = next.dockIconCount
            prefs[Keys.DOCK_TRANSPARENT] = next.dockTransparent
            prefs[Keys.DOCK_BG_ALPHA] = next.dockBackgroundAlpha
            prefs[Keys.DRAWER_COLUMNS] = next.drawerColumns
            prefs[Keys.DRAWER_ICON_SIZE] = next.drawerIconSizeDp
            prefs[Keys.DRAWER_LABEL_SIZE] = next.drawerLabelSizeSp
            prefs[Keys.SHOW_DRAWER_LABELS] = next.showDrawerLabels
            prefs[Keys.DRAWER_SORT_MODE] = next.drawerSortMode.name
            prefs[Keys.DRAWER_SHOW_CATEGORIES] = next.drawerShowCategories
            prefs[Keys.DRAWER_BG_ALPHA] = next.drawerBackgroundAlpha
            prefs[Keys.DRAWER_USE_SYSTEM_THEME] = next.drawerUseSystemTheme
            prefs[Keys.CLOCK_ENABLED] = next.clockEnabled
            prefs[Keys.CLOCK_STYLE] = next.clockStyle.name
            prefs[Keys.CLOCK_24H] = next.clock24Hour
            prefs[Keys.CLOCK_FONT] = next.clockFont.name
            prefs[Keys.CLOCK_FONT_SIZE] = next.clockFontSizeSp
            prefs[Keys.CLOCK_ALIGNMENT] = next.clockAlignment.name
            prefs[Keys.CLOCK_SHOW_DATE] = next.clockShowDate
            prefs[Keys.CLOCK_SHOW_WEEKDAY] = next.clockShowWeekday
            prefs[Keys.CLOCK_BG_ALPHA] = next.clockBackgroundAlpha
            prefs[Keys.CLOCK_COLOR_HEX] = next.clockColorHex
            prefs[Keys.WEATHER_ENABLED] = next.weatherEnabled
            prefs[Keys.WEATHER_SIZE] = next.weatherSize.name
            prefs[Keys.WEATHER_AUTO_LOCATION] = next.weatherAutoLocation
            prefs[Keys.WEATHER_CITY] = next.weatherCityName
            prefs[Keys.WEATHER_LAT] = next.weatherLatitude
            prefs[Keys.WEATHER_LON] = next.weatherLongitude
            prefs[Keys.WEATHER_FAHRENHEIT] = next.weatherUseFahrenheit
            prefs[Keys.WEATHER_SHOW_HUMIDITY] = next.weatherShowHumidity
            prefs[Keys.WEATHER_SHOW_FORECAST] = next.weatherShowForecast
            prefs[Keys.WEATHER_BG_ALPHA] = next.weatherBackgroundAlpha
            prefs[Keys.WEATHER_COLOR_HEX] = next.weatherColorHex
            prefs[Keys.DOUBLE_TAP_SLEEP] = next.doubleTapToSleep
            prefs[Keys.SWIPE_UP_ACTION] = next.swipeUpAction.name
            prefs[Keys.SWIPE_DOWN_ACTION] = next.swipeDownAction.name
            prefs[Keys.HIDDEN_PIN_ENABLED] = next.hiddenAppsPinEnabled
            prefs[Keys.HIDDEN_BIOMETRIC_ENABLED] = next.hiddenAppsBiometricEnabled
            prefs[Keys.ANIMATIONS_ENABLED] = next.animationsEnabled
            prefs[Keys.REDUCED_MOTION] = next.reducedMotion
            prefs[Keys.BG_WEATHER_REFRESH] = next.backgroundWeatherRefresh
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T {
        if (raw == null) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }
}
