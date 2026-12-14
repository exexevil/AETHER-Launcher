package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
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
import com.example.core.model.AetherThemeId
import com.example.core.model.AppListBackgroundStyle
import com.example.core.model.BuiltInWallpaper
import com.example.core.model.ClockAlignment
import com.example.core.model.ClockDateFormat
import com.example.core.model.ClockFontOption
import com.example.core.model.ClockFontWeight
import com.example.core.model.ClockStyle
import com.example.core.model.DrawerSortMode
import com.example.core.model.GestureAction
import com.example.core.model.GlassVariant
import com.example.core.model.IconShapeOption
import com.example.core.model.LauncherSettings
import com.example.core.model.NetrokonaLocation
import com.example.core.model.PageIndicatorStyle
import com.example.core.model.SearchBarPosition
import com.example.core.model.SearchIconStyle
import com.example.core.model.ThemeMode
import com.example.core.model.WeatherWidgetSize
import com.example.core.model.WidgetContentPosition
import com.example.core.model.WidgetDatePosition
import com.example.core.model.WidgetThemeStyle
import com.example.core.model.WidgetVerticalAlignment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aetherDataStore: DataStore<Preferences> by preferencesDataStore(name = "aether_settings")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val CUSTOM_ACCENT_HEX = longPreferencesKey("custom_accent_hex")
        val USE_CUSTOM_ACCENT = booleanPreferencesKey("use_custom_accent")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")

        val GLASS_ENABLED = booleanPreferencesKey("glass_enabled")
        val TRANSPARENCY_ALPHA = floatPreferencesKey("transparency_alpha")
        val GLASS_BLUR_DP = floatPreferencesKey("glass_blur_dp")
        val GLASS_TINT_HEX = longPreferencesKey("glass_tint_hex")
        val GLASS_USE_THEME_TINT = booleanPreferencesKey("glass_use_theme_tint")
        val GLASS_BORDER_OPACITY = floatPreferencesKey("glass_border_opacity")
        val GLASS_HIGHLIGHT_INTENSITY = floatPreferencesKey("glass_highlight_intensity")
        val GLASS_SHADOW_INTENSITY = floatPreferencesKey("glass_shadow_intensity")
        val GLASS_CORNER_RADIUS_DP = intPreferencesKey("glass_corner_radius_dp")
        val GLASS_VARIANT = stringPreferencesKey("glass_variant")
        val GLASS_LOW_POWER_FALLBACK = booleanPreferencesKey("glass_low_power_fallback")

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
        val DRAWER_V_SPACING_DP = intPreferencesKey("drawer_v_spacing_dp")
        val DRAWER_H_SPACING_DP = intPreferencesKey("drawer_h_spacing_dp")
        val DRAWER_ITEM_HEIGHT_DP = intPreferencesKey("drawer_item_height_dp")
        val DRAWER_ITEM_PADDING_DP = intPreferencesKey("drawer_item_padding_dp")
        val DRAWER_SORT_MODE = stringPreferencesKey("drawer_sort_mode")
        val DRAWER_SHOW_CATEGORIES = booleanPreferencesKey("drawer_show_categories")
        val DRAWER_BG_ALPHA = floatPreferencesKey("drawer_bg_alpha")
        val DRAWER_USE_SYSTEM_THEME = booleanPreferencesKey("drawer_use_system_theme")
        val DRAWER_BG_STYLE = stringPreferencesKey("drawer_bg_style")
        val DRAWER_BG_COLOR_HEX = longPreferencesKey("drawer_bg_color_hex")
        val DRAWER_BG_SECONDARY_COLOR_HEX = longPreferencesKey("drawer_bg_secondary_color_hex")
        val DRAWER_BG_GRADIENT_ANGLE = intPreferencesKey("drawer_bg_gradient_angle")
        val DRAWER_BG_OPACITY = floatPreferencesKey("drawer_bg_opacity")
        val DRAWER_BLUR_INTENSITY_DP = floatPreferencesKey("drawer_blur_intensity_dp")
        val DRAWER_GLASS_EFFECT = booleanPreferencesKey("drawer_glass_effect")
        val DRAWER_BG_DIM = floatPreferencesKey("drawer_bg_dim")
        val DRAWER_CORNER_RADIUS_DP = intPreferencesKey("drawer_corner_radius_dp")
        val DRAWER_CUSTOM_WALLPAPER_PATH = stringPreferencesKey("drawer_custom_wallpaper_path")
        val DRAWER_ANIMATED_BACKDROP = booleanPreferencesKey("drawer_animated_backdrop")

        val SEARCH_BAR_BG_COLOR_HEX = longPreferencesKey("search_bar_bg_color_hex")
        val SEARCH_BAR_USE_THEME_BG = booleanPreferencesKey("search_bar_use_theme_bg")
        val SEARCH_BAR_ALPHA = floatPreferencesKey("search_bar_alpha")
        val SEARCH_BAR_BLUR_DP = floatPreferencesKey("search_bar_blur_dp")
        val SEARCH_BAR_CORNER_RADIUS_DP = intPreferencesKey("search_bar_corner_radius_dp")
        val SEARCH_BAR_HEIGHT_DP = intPreferencesKey("search_bar_height_dp")
        val SEARCH_BAR_WIDTH_FRACTION = floatPreferencesKey("search_bar_width_fraction")
        val SEARCH_BAR_POSITION = stringPreferencesKey("search_bar_position")
        val SEARCH_ICON_STYLE = stringPreferencesKey("search_icon_style")
        val SEARCH_TEXT_SIZE_SP = intPreferencesKey("search_text_size_sp")
        val SEARCH_TEXT_COLOR_HEX = longPreferencesKey("search_text_color_hex")
        val SEARCH_USE_AUTO_TEXT_COLOR = booleanPreferencesKey("search_use_auto_text_color")
        val SEARCH_PLACEHOLDER_TEXT = stringPreferencesKey("search_placeholder_text")
        val SEARCH_SHOW_CLEAR_BUTTON = booleanPreferencesKey("search_show_clear_button")
        val SEARCH_ANIMATION_ENABLED = booleanPreferencesKey("search_animation_enabled")
        val SEARCH_RESULT_BG_ALPHA = floatPreferencesKey("search_result_bg_alpha")
        val SEARCH_RESULT_ICON_SIZE_DP = intPreferencesKey("search_result_icon_size_dp")
        val SEARCH_RESULT_SPACING_DP = intPreferencesKey("search_result_spacing_dp")

        val WIDGET_THEME_STYLE = stringPreferencesKey("widget_theme_style")
        val CLOCK_ENABLED = booleanPreferencesKey("clock_enabled")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val CLOCK_24H = booleanPreferencesKey("clock_24h")
        val CLOCK_SHOW_SECONDS = booleanPreferencesKey("clock_show_seconds")
        val CLOCK_FONT = stringPreferencesKey("clock_font")
        val CLOCK_FONT_SIZE = intPreferencesKey("clock_font_size")
        val CLOCK_FONT_WEIGHT = stringPreferencesKey("clock_font_weight")
        val CLOCK_ALIGNMENT = stringPreferencesKey("clock_alignment")
        val CLOCK_SPACING_DP = intPreferencesKey("clock_spacing_dp")
        val CLOCK_SHOW_DATE = booleanPreferencesKey("clock_show_date")
        val CLOCK_SHOW_WEEKDAY = booleanPreferencesKey("clock_show_weekday")
        val CLOCK_SHOW_MONTH = booleanPreferencesKey("clock_show_month")
        val CLOCK_DATE_FORMAT = stringPreferencesKey("clock_date_format")
        val CLOCK_DATE_COLOR_HEX = longPreferencesKey("clock_date_color_hex")
        val CLOCK_DATE_USE_THEME_COLOR = booleanPreferencesKey("clock_date_use_theme_color")
        val CLOCK_DATE_FONT_SIZE_SP = intPreferencesKey("clock_date_font_size_sp")
        val CLOCK_DATE_ALIGNMENT = stringPreferencesKey("clock_date_alignment")
        val CLOCK_DATE_SPACING_DP = intPreferencesKey("clock_date_spacing_dp")
        val CLOCK_TIME_POSITION = stringPreferencesKey("clock_time_position")
        val CLOCK_DATE_POSITION = stringPreferencesKey("clock_date_position")
        val CLOCK_VERTICAL_ALIGNMENT = stringPreferencesKey("clock_vertical_alignment")
        val CLOCK_WIDGET_WIDTH_FRACTION = floatPreferencesKey("clock_widget_width_fraction")
        val CLOCK_WIDGET_HEIGHT_DP = intPreferencesKey("clock_widget_height_dp")
        val CLOCK_INTERNAL_PADDING_DP = intPreferencesKey("clock_internal_padding_dp")
        val CLOCK_BG_ALPHA = floatPreferencesKey("clock_bg_alpha")
        val CLOCK_BG_COLOR_HEX = longPreferencesKey("clock_bg_color_hex")
        val CLOCK_USE_THEME_BG = booleanPreferencesKey("clock_use_theme_bg")
        val CLOCK_CORNER_RADIUS_DP = intPreferencesKey("clock_corner_radius_dp")
        val CLOCK_BLUR_DP = floatPreferencesKey("clock_blur_dp")
        val CLOCK_COLOR_HEX = longPreferencesKey("clock_color_hex")
        val CLOCK_USE_THEME_COLOR = booleanPreferencesKey("clock_use_theme_color")

        val WEATHER_ENABLED = booleanPreferencesKey("weather_enabled")
        val WEATHER_SIZE = stringPreferencesKey("weather_size")
        val WEATHER_SHOW_HUMIDITY = booleanPreferencesKey("weather_show_humidity")
        val WEATHER_SHOW_WIND = booleanPreferencesKey("weather_show_wind")
        val WEATHER_SHOW_FORECAST = booleanPreferencesKey("weather_show_forecast")
        val WEATHER_BG_ALPHA = floatPreferencesKey("weather_bg_alpha")
        val WEATHER_COLOR_HEX = longPreferencesKey("weather_color_hex")
        val WEATHER_CACHED_JSON = stringPreferencesKey("weather_cached_json")

        val DOUBLE_TAP_SLEEP = booleanPreferencesKey("double_tap_sleep")
        val HOME_SINGLE_TAP_ACTION = stringPreferencesKey("home_single_tap_action")
        val HOME_DOUBLE_TAP_ACTION = stringPreferencesKey("home_double_tap_action")
        val HOME_LONG_PRESS_ACTION = stringPreferencesKey("home_long_press_action")
        val SWIPE_UP_ACTION = stringPreferencesKey("swipe_up_action")
        val SWIPE_DOWN_ACTION = stringPreferencesKey("swipe_down_action")
        val HOME_SWIPE_LEFT_ACTION = stringPreferencesKey("home_swipe_left_action")
        val HOME_SWIPE_RIGHT_ACTION = stringPreferencesKey("home_swipe_right_action")
        val HOME_TWO_FINGER_SWIPE_UP_ACTION = stringPreferencesKey("home_two_finger_swipe_up_action")
        val HOME_TWO_FINGER_SWIPE_DOWN_ACTION = stringPreferencesKey("home_two_finger_swipe_down_action")
        val HOME_TWO_FINGER_TAP_ACTION = stringPreferencesKey("home_two_finger_tap_action")

        val DRAWER_SWIPE_UP_ACTION = stringPreferencesKey("drawer_swipe_up_action")
        val DRAWER_SWIPE_DOWN_ACTION = stringPreferencesKey("drawer_swipe_down_action")
        val DRAWER_SWIPE_LEFT_ACTION = stringPreferencesKey("drawer_swipe_left_action")
        val DRAWER_SWIPE_RIGHT_ACTION = stringPreferencesKey("drawer_swipe_right_action")
        val DRAWER_LONG_PRESS_ACTION = stringPreferencesKey("drawer_long_press_action")
        val DRAWER_DOUBLE_TAP_ACTION = stringPreferencesKey("drawer_double_tap_action")
        val GESTURE_LAUNCH_APP_KEY = stringPreferencesKey("gesture_launch_app_key")

        val HIDDEN_PIN_ENABLED = booleanPreferencesKey("hidden_pin_enabled")
        val HIDDEN_BIOMETRIC_ENABLED = booleanPreferencesKey("hidden_biometric_enabled")

        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val BG_WEATHER_REFRESH = booleanPreferencesKey("bg_weather_refresh")

        val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
        val DEFAULT_SEED_DONE = booleanPreferencesKey("default_seed_done")
    }

    val settingsFlow: Flow<LauncherSettings> = context.aetherDataStore.data.map { prefs ->
        decodeSettings(prefs)
    }

    val recentSearchesFlow: Flow<List<String>> = context.aetherDataStore.data.map { prefs ->
        val raw = prefs[Keys.RECENT_SEARCHES].orEmpty()
        if (raw.isBlank()) emptyList() else raw.split("||").filter { it.isNotBlank() }
    }

    val isDefaultSeedDoneFlow: Flow<Boolean> = context.aetherDataStore.data.map { prefs ->
        prefs[Keys.DEFAULT_SEED_DONE] ?: false
    }

    val cachedWeatherJsonFlow: Flow<String?> = context.aetherDataStore.data.map { prefs ->
        prefs[Keys.WEATHER_CACHED_JSON]
    }

    suspend fun saveCachedWeatherJson(json: String) {
        context.aetherDataStore.edit { it[Keys.WEATHER_CACHED_JSON] = json }
    }

    suspend fun markDefaultSeedDone() {
        context.aetherDataStore.edit { it[Keys.DEFAULT_SEED_DONE] = true }
    }

    suspend fun addRecentSearch(query: String) {
        val cleaned = query.trim()
        if (cleaned.length < 2) return
        context.aetherDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES]?.split("||")?.filter { it.isNotBlank() }.orEmpty()
            val updated = (listOf(cleaned) + current.filterNot { it.equals(cleaned, ignoreCase = true) }).take(8)
            prefs[Keys.RECENT_SEARCHES] = updated.joinToString("||")
        }
    }

    suspend fun clearRecentSearches() {
        context.aetherDataStore.edit { it.remove(Keys.RECENT_SEARCHES) }
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.aetherDataStore.edit { prefs ->
            val current = decodeSettings(prefs)
            val transformed = transform(current)
            // Enforce Netrokona-only weather location & Celsius unit invariants
            val normalized = transformed.copy(
                weatherAutoLocation = false,
                weatherCityName = NetrokonaLocation.CITY_NAME,
                weatherLatitude = NetrokonaLocation.LATITUDE,
                weatherLongitude = NetrokonaLocation.LONGITUDE,
                weatherUseFahrenheit = false,
                doubleTapToSleep = transformed.homeDoubleTapAction == GestureAction.LOCK_SCREEN ||
                    (transformed.doubleTapToSleep && current.homeDoubleTapAction == transformed.homeDoubleTapAction)
            )
            encodeSettings(prefs, normalized)
        }
    }

    suspend fun restoreSettings(restored: LauncherSettings): LauncherSettings {
        var applied = restored
        context.aetherDataStore.edit { prefs ->
            val current = decodeSettings(prefs)
            val normalized = restored.copy(
                onboardingCompleted = current.onboardingCompleted || restored.onboardingCompleted,
                weatherAutoLocation = false,
                weatherCityName = NetrokonaLocation.CITY_NAME,
                weatherLatitude = NetrokonaLocation.LATITUDE,
                weatherLongitude = NetrokonaLocation.LONGITUDE,
                weatherUseFahrenheit = false,
                doubleTapToSleep = restored.homeDoubleTapAction == GestureAction.LOCK_SCREEN ||
                    restored.doubleTapToSleep
            )
            encodeSettings(prefs, normalized)
            applied = decodeSettings(prefs)
        }
        return applied
    }

    private fun decodeSettings(prefs: Preferences): LauncherSettings {
        val legacyDoubleTapSleep = prefs[Keys.DOUBLE_TAP_SLEEP] ?: true
        val homeDoubleTap = enumOrDefault(
            prefs[Keys.HOME_DOUBLE_TAP_ACTION],
            if (legacyDoubleTapSleep) GestureAction.LOCK_SCREEN else GestureAction.NONE
        )

        return LauncherSettings(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            selectedTheme = enumOrDefault(prefs[Keys.SELECTED_THEME], AetherThemeId.OBSIDIAN_GLASS),
            themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.DARK),
            accentPreset = enumOrDefault(prefs[Keys.ACCENT_PRESET], AccentPreset.AETHER_CYAN),
            customAccentHex = prefs[Keys.CUSTOM_ACCENT_HEX] ?: 0xFF38BDF8,
            useCustomAccent = prefs[Keys.USE_CUSTOM_ACCENT] ?: false,
            iconShape = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShapeOption.CIRCLE),

            glassEnabled = prefs[Keys.GLASS_ENABLED] ?: true,
            transparencyAlpha = (prefs[Keys.TRANSPARENCY_ALPHA] ?: 0.72f).coerceIn(0.15f, 0.96f),
            glassBlurDp = (prefs[Keys.GLASS_BLUR_DP] ?: 14f).coerceIn(0f, 30f),
            glassTintHex = prefs[Keys.GLASS_TINT_HEX] ?: 0xFF1B1E28,
            glassUseThemeTint = prefs[Keys.GLASS_USE_THEME_TINT] ?: true,
            glassBorderOpacity = (prefs[Keys.GLASS_BORDER_OPACITY] ?: 0.28f).coerceIn(0f, 0.85f),
            glassHighlightIntensity = (prefs[Keys.GLASS_HIGHLIGHT_INTENSITY] ?: 0.22f).coerceIn(0f, 0.7f),
            glassShadowIntensity = (prefs[Keys.GLASS_SHADOW_INTENSITY] ?: 0.30f).coerceIn(0f, 0.8f),
            glassCornerRadiusDp = (prefs[Keys.GLASS_CORNER_RADIUS_DP] ?: 20).coerceIn(4, 36),
            glassVariant = enumOrDefault(prefs[Keys.GLASS_VARIANT], GlassVariant.AUTO),
            glassLowPowerFallback = prefs[Keys.GLASS_LOW_POWER_FALLBACK] ?: false,

            wallpaperSource = enumOrDefault(prefs[Keys.WALLPAPER_SOURCE], BuiltInWallpaper.AURORA_GLASS),
            customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH],
            wallpaperCropScale = prefs[Keys.WALLPAPER_CROP_SCALE] ?: 1.0f,
            wallpaperOffsetX = prefs[Keys.WALLPAPER_OFFSET_X] ?: 0f,
            wallpaperOffsetY = prefs[Keys.WALLPAPER_OFFSET_Y] ?: 0f,
            wallpaperDim = (prefs[Keys.WALLPAPER_DIM] ?: 0.15f).coerceIn(0f, 0.7f),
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
            dockBackgroundAlpha = (prefs[Keys.DOCK_BG_ALPHA] ?: 0.55f).coerceIn(0.05f, 0.95f),

            drawerColumns = (prefs[Keys.DRAWER_COLUMNS] ?: 4).coerceIn(3, 6),
            drawerIconSizeDp = (prefs[Keys.DRAWER_ICON_SIZE] ?: 54).coerceIn(36, 76),
            drawerLabelSizeSp = (prefs[Keys.DRAWER_LABEL_SIZE] ?: 12).coerceIn(10, 18),
            showDrawerLabels = prefs[Keys.SHOW_DRAWER_LABELS] ?: true,
            drawerVerticalSpacingDp = (prefs[Keys.DRAWER_V_SPACING_DP] ?: 14).coerceIn(2, 36),
            drawerHorizontalSpacingDp = (prefs[Keys.DRAWER_H_SPACING_DP] ?: 8).coerceIn(2, 24),
            drawerItemHeightDp = (prefs[Keys.DRAWER_ITEM_HEIGHT_DP] ?: 0).let {
                if (it <= 0) 0 else it.coerceIn(72, 140)
            },
            drawerItemPaddingDp = (prefs[Keys.DRAWER_ITEM_PADDING_DP] ?: 4).coerceIn(0, 16),
            drawerSortMode = enumOrDefault(prefs[Keys.DRAWER_SORT_MODE], DrawerSortMode.ALPHABETICAL),
            drawerShowCategories = prefs[Keys.DRAWER_SHOW_CATEGORIES] ?: true,
            drawerBackgroundAlpha = (prefs[Keys.DRAWER_BG_ALPHA] ?: 0.78f).coerceIn(0.05f, 0.98f),
            drawerUseSystemTheme = prefs[Keys.DRAWER_USE_SYSTEM_THEME] ?: false,
            drawerBgStyle = enumOrDefault(prefs[Keys.DRAWER_BG_STYLE], AppListBackgroundStyle.FROSTED_GLASS),
            drawerBgColorHex = prefs[Keys.DRAWER_BG_COLOR_HEX] ?: 0xFF10131C,
            drawerBgSecondaryColorHex = prefs[Keys.DRAWER_BG_SECONDARY_COLOR_HEX] ?: 0xFF1E1B4B,
            drawerBgGradientAngle = (prefs[Keys.DRAWER_BG_GRADIENT_ANGLE] ?: 135).coerceIn(0, 360),
            drawerBgOpacity = (prefs[Keys.DRAWER_BG_OPACITY] ?: 1.0f).coerceIn(0.25f, 1.0f),
            drawerBlurIntensityDp = (prefs[Keys.DRAWER_BLUR_INTENSITY_DP] ?: 16f).coerceIn(0f, 32f),
            drawerGlassEffect = prefs[Keys.DRAWER_GLASS_EFFECT] ?: true,
            drawerBgDim = (prefs[Keys.DRAWER_BG_DIM] ?: 0.22f).coerceIn(0f, 0.8f),
            drawerCornerRadiusDp = (prefs[Keys.DRAWER_CORNER_RADIUS_DP] ?: 24).coerceIn(0, 36),
            drawerCustomWallpaperPath = prefs[Keys.DRAWER_CUSTOM_WALLPAPER_PATH],
            drawerAnimatedBackdrop = prefs[Keys.DRAWER_ANIMATED_BACKDROP] ?: false,

            searchBarBgColorHex = prefs[Keys.SEARCH_BAR_BG_COLOR_HEX] ?: 0xFF272A34,
            searchBarUseThemeBg = prefs[Keys.SEARCH_BAR_USE_THEME_BG] ?: true,
            searchBarAlpha = (prefs[Keys.SEARCH_BAR_ALPHA] ?: 0.80f).coerceIn(0.15f, 1.0f),
            searchBarBlurDp = (prefs[Keys.SEARCH_BAR_BLUR_DP] ?: 12f).coerceIn(0f, 28f),
            searchBarCornerRadiusDp = (prefs[Keys.SEARCH_BAR_CORNER_RADIUS_DP] ?: 28).coerceIn(6, 36),
            searchBarHeightDp = (prefs[Keys.SEARCH_BAR_HEIGHT_DP] ?: 50).coerceIn(40, 68),
            searchBarWidthFraction = (prefs[Keys.SEARCH_BAR_WIDTH_FRACTION] ?: 1.0f).coerceIn(0.68f, 1.0f),
            searchBarPosition = enumOrDefault(prefs[Keys.SEARCH_BAR_POSITION], SearchBarPosition.TOP),
            searchIconStyle = enumOrDefault(prefs[Keys.SEARCH_ICON_STYLE], SearchIconStyle.SEARCH),
            searchTextSizeSp = (prefs[Keys.SEARCH_TEXT_SIZE_SP] ?: 15).coerceIn(12, 20),
            searchTextColorHex = prefs[Keys.SEARCH_TEXT_COLOR_HEX] ?: 0xFFFFFFFF,
            searchUseAutoTextColor = prefs[Keys.SEARCH_USE_AUTO_TEXT_COLOR] ?: true,
            searchPlaceholderText = prefs[Keys.SEARCH_PLACEHOLDER_TEXT]?.ifBlank { "Search apps…" } ?: "Search apps…",
            searchShowClearButton = prefs[Keys.SEARCH_SHOW_CLEAR_BUTTON] ?: true,
            searchAnimationEnabled = prefs[Keys.SEARCH_ANIMATION_ENABLED] ?: true,
            searchResultBgAlpha = (prefs[Keys.SEARCH_RESULT_BG_ALPHA] ?: 0.22f).coerceIn(0f, 0.85f),
            searchResultIconSizeDp = (prefs[Keys.SEARCH_RESULT_ICON_SIZE_DP] ?: 48).coerceIn(34, 68),
            searchResultSpacingDp = (prefs[Keys.SEARCH_RESULT_SPACING_DP] ?: 10).coerceIn(4, 24),

            widgetThemeStyle = enumOrDefault(prefs[Keys.WIDGET_THEME_STYLE], WidgetThemeStyle.PREMIUM_GLASS_CLOCK),
            clockEnabled = prefs[Keys.CLOCK_ENABLED] ?: true,
            clockStyle = enumOrDefault(prefs[Keys.CLOCK_STYLE], ClockStyle.DATE_AND_TIME),
            clock24Hour = prefs[Keys.CLOCK_24H] ?: false,
            clockShowSeconds = prefs[Keys.CLOCK_SHOW_SECONDS] ?: false,
            clockFont = enumOrDefault(prefs[Keys.CLOCK_FONT], ClockFontOption.PLUS_JAKARTA),
            clockFontSizeSp = (prefs[Keys.CLOCK_FONT_SIZE] ?: 26).coerceIn(16, 60),
            clockFontWeight = enumOrDefault(prefs[Keys.CLOCK_FONT_WEIGHT], ClockFontWeight.BOLD),
            clockAlignment = enumOrDefault(prefs[Keys.CLOCK_ALIGNMENT], ClockAlignment.START),
            clockSpacingDp = (prefs[Keys.CLOCK_SPACING_DP] ?: 4).coerceIn(0, 20),
            clockShowDate = prefs[Keys.CLOCK_SHOW_DATE] ?: true,
            clockShowWeekday = prefs[Keys.CLOCK_SHOW_WEEKDAY] ?: true,
            clockShowMonth = prefs[Keys.CLOCK_SHOW_MONTH] ?: true,
            clockDateFormat = enumOrDefault(prefs[Keys.CLOCK_DATE_FORMAT], ClockDateFormat.FULL),
            clockDateColorHex = prefs[Keys.CLOCK_DATE_COLOR_HEX] ?: 0xFFCBD5E1,
            clockDateUseThemeColor = prefs[Keys.CLOCK_DATE_USE_THEME_COLOR] ?: true,
            clockDateFontSizeSp = (prefs[Keys.CLOCK_DATE_FONT_SIZE_SP] ?: 14).coerceIn(10, 24),
            clockDateAlignment = enumOrDefault(prefs[Keys.CLOCK_DATE_ALIGNMENT], ClockAlignment.START),
            clockDateSpacingDp = (prefs[Keys.CLOCK_DATE_SPACING_DP] ?: 4).coerceIn(0, 18),
            clockTimePosition = enumOrDefault(prefs[Keys.CLOCK_TIME_POSITION], WidgetContentPosition.TOP),
            clockDatePosition = enumOrDefault(prefs[Keys.CLOCK_DATE_POSITION], WidgetDatePosition.BELOW),
            clockVerticalAlignment = enumOrDefault(prefs[Keys.CLOCK_VERTICAL_ALIGNMENT], WidgetVerticalAlignment.CENTER),
            clockWidgetWidthFraction = (prefs[Keys.CLOCK_WIDGET_WIDTH_FRACTION] ?: 1.0f).coerceIn(0.6f, 1.0f),
            clockWidgetHeightDp = (prefs[Keys.CLOCK_WIDGET_HEIGHT_DP] ?: 0).coerceIn(0, 240),
            clockInternalPaddingDp = (prefs[Keys.CLOCK_INTERNAL_PADDING_DP] ?: 14).coerceIn(4, 28),
            clockBackgroundAlpha = (prefs[Keys.CLOCK_BG_ALPHA] ?: 0.35f).coerceIn(0f, 0.95f),
            clockBgColorHex = prefs[Keys.CLOCK_BG_COLOR_HEX] ?: 0xFF1B1E28,
            clockUseThemeBg = prefs[Keys.CLOCK_USE_THEME_BG] ?: true,
            clockCornerRadiusDp = (prefs[Keys.CLOCK_CORNER_RADIUS_DP] ?: 22).coerceIn(4, 36),
            clockBlurDp = (prefs[Keys.CLOCK_BLUR_DP] ?: 12f).coerceIn(0f, 28f),
            clockColorHex = prefs[Keys.CLOCK_COLOR_HEX] ?: 0xFFFFFFFF,
            clockUseThemeColor = prefs[Keys.CLOCK_USE_THEME_COLOR] ?: true,

            weatherEnabled = prefs[Keys.WEATHER_ENABLED] ?: true,
            weatherSize = enumOrDefault(prefs[Keys.WEATHER_SIZE], WeatherWidgetSize.MEDIUM),
            weatherAutoLocation = false,
            weatherCityName = NetrokonaLocation.CITY_NAME,
            weatherLatitude = NetrokonaLocation.LATITUDE,
            weatherLongitude = NetrokonaLocation.LONGITUDE,
            weatherUseFahrenheit = false,
            weatherShowHumidity = prefs[Keys.WEATHER_SHOW_HUMIDITY] ?: true,
            weatherShowWind = prefs[Keys.WEATHER_SHOW_WIND] ?: true,
            weatherShowForecast = prefs[Keys.WEATHER_SHOW_FORECAST] ?: true,
            weatherBackgroundAlpha = (prefs[Keys.WEATHER_BG_ALPHA] ?: 0.42f).coerceIn(0f, 0.95f),
            weatherColorHex = prefs[Keys.WEATHER_COLOR_HEX] ?: 0xFFFFFFFF,

            doubleTapToSleep = legacyDoubleTapSleep,
            homeSingleTapAction = enumOrDefault(prefs[Keys.HOME_SINGLE_TAP_ACTION], GestureAction.NONE),
            homeDoubleTapAction = homeDoubleTap,
            homeLongPressAction = enumOrDefault(prefs[Keys.HOME_LONG_PRESS_ACTION], GestureAction.OPEN_CUSTOMIZATION),
            swipeUpAction = enumOrDefault(prefs[Keys.SWIPE_UP_ACTION], GestureAction.OPEN_APP_DRAWER),
            swipeDownAction = enumOrDefault(prefs[Keys.SWIPE_DOWN_ACTION], GestureAction.OPEN_SEARCH),
            homeSwipeLeftAction = enumOrDefault(prefs[Keys.HOME_SWIPE_LEFT_ACTION], GestureAction.NONE),
            homeSwipeRightAction = enumOrDefault(prefs[Keys.HOME_SWIPE_RIGHT_ACTION], GestureAction.NONE),
            homeTwoFingerSwipeUpAction = enumOrDefault(prefs[Keys.HOME_TWO_FINGER_SWIPE_UP_ACTION], GestureAction.OPEN_WIDGETS),
            homeTwoFingerSwipeDownAction = enumOrDefault(prefs[Keys.HOME_TWO_FINGER_SWIPE_DOWN_ACTION], GestureAction.OPEN_QUICK_SETTINGS),
            homeTwoFingerTapAction = enumOrDefault(prefs[Keys.HOME_TWO_FINGER_TAP_ACTION], GestureAction.OPEN_SETTINGS),
            drawerSwipeUpAction = enumOrDefault(prefs[Keys.DRAWER_SWIPE_UP_ACTION], GestureAction.NONE),
            drawerSwipeDownAction = enumOrDefault(prefs[Keys.DRAWER_SWIPE_DOWN_ACTION], GestureAction.CLOSE_APP_DRAWER),
            drawerSwipeLeftAction = enumOrDefault(prefs[Keys.DRAWER_SWIPE_LEFT_ACTION], GestureAction.NONE),
            drawerSwipeRightAction = enumOrDefault(prefs[Keys.DRAWER_SWIPE_RIGHT_ACTION], GestureAction.NONE),
            drawerLongPressAction = enumOrDefault(prefs[Keys.DRAWER_LONG_PRESS_ACTION], GestureAction.OPEN_SETTINGS),
            drawerDoubleTapAction = enumOrDefault(prefs[Keys.DRAWER_DOUBLE_TAP_ACTION], GestureAction.OPEN_SEARCH),
            gestureLaunchAppKey = prefs[Keys.GESTURE_LAUNCH_APP_KEY],

            hiddenAppsPinEnabled = prefs[Keys.HIDDEN_PIN_ENABLED] ?: false,
            hiddenAppsBiometricEnabled = prefs[Keys.HIDDEN_BIOMETRIC_ENABLED] ?: true,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            backgroundWeatherRefresh = prefs[Keys.BG_WEATHER_REFRESH] ?: true
        )
    }

    private fun encodeSettings(prefs: MutablePreferences, next: LauncherSettings) {
        prefs[Keys.ONBOARDING_COMPLETED] = next.onboardingCompleted
        prefs[Keys.SELECTED_THEME] = next.selectedTheme.name
        prefs[Keys.THEME_MODE] = next.themeMode.name
        prefs[Keys.ACCENT_PRESET] = next.accentPreset.name
        prefs[Keys.CUSTOM_ACCENT_HEX] = next.customAccentHex
        prefs[Keys.USE_CUSTOM_ACCENT] = next.useCustomAccent
        prefs[Keys.ICON_SHAPE] = next.iconShape.name

        prefs[Keys.GLASS_ENABLED] = next.glassEnabled
        prefs[Keys.TRANSPARENCY_ALPHA] = next.transparencyAlpha
        prefs[Keys.GLASS_BLUR_DP] = next.glassBlurDp
        prefs[Keys.GLASS_TINT_HEX] = next.glassTintHex
        prefs[Keys.GLASS_USE_THEME_TINT] = next.glassUseThemeTint
        prefs[Keys.GLASS_BORDER_OPACITY] = next.glassBorderOpacity
        prefs[Keys.GLASS_HIGHLIGHT_INTENSITY] = next.glassHighlightIntensity
        prefs[Keys.GLASS_SHADOW_INTENSITY] = next.glassShadowIntensity
        prefs[Keys.GLASS_CORNER_RADIUS_DP] = next.glassCornerRadiusDp
        prefs[Keys.GLASS_VARIANT] = next.glassVariant.name
        prefs[Keys.GLASS_LOW_POWER_FALLBACK] = next.glassLowPowerFallback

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
        prefs[Keys.DRAWER_V_SPACING_DP] = next.drawerVerticalSpacingDp
        prefs[Keys.DRAWER_H_SPACING_DP] = next.drawerHorizontalSpacingDp
        prefs[Keys.DRAWER_ITEM_HEIGHT_DP] = next.drawerItemHeightDp
        prefs[Keys.DRAWER_ITEM_PADDING_DP] = next.drawerItemPaddingDp
        prefs[Keys.DRAWER_SORT_MODE] = next.drawerSortMode.name
        prefs[Keys.DRAWER_SHOW_CATEGORIES] = next.drawerShowCategories
        prefs[Keys.DRAWER_BG_ALPHA] = next.drawerBackgroundAlpha
        prefs[Keys.DRAWER_USE_SYSTEM_THEME] = next.drawerUseSystemTheme
        prefs[Keys.DRAWER_BG_STYLE] = next.drawerBgStyle.name
        prefs[Keys.DRAWER_BG_COLOR_HEX] = next.drawerBgColorHex
        prefs[Keys.DRAWER_BG_SECONDARY_COLOR_HEX] = next.drawerBgSecondaryColorHex
        prefs[Keys.DRAWER_BG_GRADIENT_ANGLE] = next.drawerBgGradientAngle
        prefs[Keys.DRAWER_BG_OPACITY] = next.drawerBgOpacity
        prefs[Keys.DRAWER_BLUR_INTENSITY_DP] = next.drawerBlurIntensityDp
        prefs[Keys.DRAWER_GLASS_EFFECT] = next.drawerGlassEffect
        prefs[Keys.DRAWER_BG_DIM] = next.drawerBgDim
        prefs[Keys.DRAWER_CORNER_RADIUS_DP] = next.drawerCornerRadiusDp
        if (next.drawerCustomWallpaperPath != null) {
            prefs[Keys.DRAWER_CUSTOM_WALLPAPER_PATH] = next.drawerCustomWallpaperPath
        } else {
            prefs.remove(Keys.DRAWER_CUSTOM_WALLPAPER_PATH)
        }
        prefs[Keys.DRAWER_ANIMATED_BACKDROP] = next.drawerAnimatedBackdrop

        prefs[Keys.SEARCH_BAR_BG_COLOR_HEX] = next.searchBarBgColorHex
        prefs[Keys.SEARCH_BAR_USE_THEME_BG] = next.searchBarUseThemeBg
        prefs[Keys.SEARCH_BAR_ALPHA] = next.searchBarAlpha
        prefs[Keys.SEARCH_BAR_BLUR_DP] = next.searchBarBlurDp
        prefs[Keys.SEARCH_BAR_CORNER_RADIUS_DP] = next.searchBarCornerRadiusDp
        prefs[Keys.SEARCH_BAR_HEIGHT_DP] = next.searchBarHeightDp
        prefs[Keys.SEARCH_BAR_WIDTH_FRACTION] = next.searchBarWidthFraction
        prefs[Keys.SEARCH_BAR_POSITION] = next.searchBarPosition.name
        prefs[Keys.SEARCH_ICON_STYLE] = next.searchIconStyle.name
        prefs[Keys.SEARCH_TEXT_SIZE_SP] = next.searchTextSizeSp
        prefs[Keys.SEARCH_TEXT_COLOR_HEX] = next.searchTextColorHex
        prefs[Keys.SEARCH_USE_AUTO_TEXT_COLOR] = next.searchUseAutoTextColor
        prefs[Keys.SEARCH_PLACEHOLDER_TEXT] = next.searchPlaceholderText
        prefs[Keys.SEARCH_SHOW_CLEAR_BUTTON] = next.searchShowClearButton
        prefs[Keys.SEARCH_ANIMATION_ENABLED] = next.searchAnimationEnabled
        prefs[Keys.SEARCH_RESULT_BG_ALPHA] = next.searchResultBgAlpha
        prefs[Keys.SEARCH_RESULT_ICON_SIZE_DP] = next.searchResultIconSizeDp
        prefs[Keys.SEARCH_RESULT_SPACING_DP] = next.searchResultSpacingDp

        prefs[Keys.WIDGET_THEME_STYLE] = next.widgetThemeStyle.name
        prefs[Keys.CLOCK_ENABLED] = next.clockEnabled
        prefs[Keys.CLOCK_STYLE] = next.clockStyle.name
        prefs[Keys.CLOCK_24H] = next.clock24Hour
        prefs[Keys.CLOCK_SHOW_SECONDS] = next.clockShowSeconds
        prefs[Keys.CLOCK_FONT] = next.clockFont.name
        prefs[Keys.CLOCK_FONT_SIZE] = next.clockFontSizeSp
        prefs[Keys.CLOCK_FONT_WEIGHT] = next.clockFontWeight.name
        prefs[Keys.CLOCK_ALIGNMENT] = next.clockAlignment.name
        prefs[Keys.CLOCK_SPACING_DP] = next.clockSpacingDp
        prefs[Keys.CLOCK_SHOW_DATE] = next.clockShowDate
        prefs[Keys.CLOCK_SHOW_WEEKDAY] = next.clockShowWeekday
        prefs[Keys.CLOCK_SHOW_MONTH] = next.clockShowMonth
        prefs[Keys.CLOCK_DATE_FORMAT] = next.clockDateFormat.name
        prefs[Keys.CLOCK_DATE_COLOR_HEX] = next.clockDateColorHex
        prefs[Keys.CLOCK_DATE_USE_THEME_COLOR] = next.clockDateUseThemeColor
        prefs[Keys.CLOCK_DATE_FONT_SIZE_SP] = next.clockDateFontSizeSp
        prefs[Keys.CLOCK_DATE_ALIGNMENT] = next.clockDateAlignment.name
        prefs[Keys.CLOCK_DATE_SPACING_DP] = next.clockDateSpacingDp
        prefs[Keys.CLOCK_TIME_POSITION] = next.clockTimePosition.name
        prefs[Keys.CLOCK_DATE_POSITION] = next.clockDatePosition.name
        prefs[Keys.CLOCK_VERTICAL_ALIGNMENT] = next.clockVerticalAlignment.name
        prefs[Keys.CLOCK_WIDGET_WIDTH_FRACTION] = next.clockWidgetWidthFraction
        prefs[Keys.CLOCK_WIDGET_HEIGHT_DP] = next.clockWidgetHeightDp
        prefs[Keys.CLOCK_INTERNAL_PADDING_DP] = next.clockInternalPaddingDp
        prefs[Keys.CLOCK_BG_ALPHA] = next.clockBackgroundAlpha
        prefs[Keys.CLOCK_BG_COLOR_HEX] = next.clockBgColorHex
        prefs[Keys.CLOCK_USE_THEME_BG] = next.clockUseThemeBg
        prefs[Keys.CLOCK_CORNER_RADIUS_DP] = next.clockCornerRadiusDp
        prefs[Keys.CLOCK_BLUR_DP] = next.clockBlurDp
        prefs[Keys.CLOCK_COLOR_HEX] = next.clockColorHex
        prefs[Keys.CLOCK_USE_THEME_COLOR] = next.clockUseThemeColor

        prefs[Keys.WEATHER_ENABLED] = next.weatherEnabled
        prefs[Keys.WEATHER_SIZE] = next.weatherSize.name
        prefs[Keys.WEATHER_SHOW_HUMIDITY] = next.weatherShowHumidity
        prefs[Keys.WEATHER_SHOW_WIND] = next.weatherShowWind
        prefs[Keys.WEATHER_SHOW_FORECAST] = next.weatherShowForecast
        prefs[Keys.WEATHER_BG_ALPHA] = next.weatherBackgroundAlpha
        prefs[Keys.WEATHER_COLOR_HEX] = next.weatherColorHex

        prefs[Keys.DOUBLE_TAP_SLEEP] = next.doubleTapToSleep
        prefs[Keys.HOME_SINGLE_TAP_ACTION] = next.homeSingleTapAction.name
        prefs[Keys.HOME_DOUBLE_TAP_ACTION] = next.homeDoubleTapAction.name
        prefs[Keys.HOME_LONG_PRESS_ACTION] = next.homeLongPressAction.name
        prefs[Keys.SWIPE_UP_ACTION] = next.swipeUpAction.name
        prefs[Keys.SWIPE_DOWN_ACTION] = next.swipeDownAction.name
        prefs[Keys.HOME_SWIPE_LEFT_ACTION] = next.homeSwipeLeftAction.name
        prefs[Keys.HOME_SWIPE_RIGHT_ACTION] = next.homeSwipeRightAction.name
        prefs[Keys.HOME_TWO_FINGER_SWIPE_UP_ACTION] = next.homeTwoFingerSwipeUpAction.name
        prefs[Keys.HOME_TWO_FINGER_SWIPE_DOWN_ACTION] = next.homeTwoFingerSwipeDownAction.name
        prefs[Keys.HOME_TWO_FINGER_TAP_ACTION] = next.homeTwoFingerTapAction.name
        prefs[Keys.DRAWER_SWIPE_UP_ACTION] = next.drawerSwipeUpAction.name
        prefs[Keys.DRAWER_SWIPE_DOWN_ACTION] = next.drawerSwipeDownAction.name
        prefs[Keys.DRAWER_SWIPE_LEFT_ACTION] = next.drawerSwipeLeftAction.name
        prefs[Keys.DRAWER_SWIPE_RIGHT_ACTION] = next.drawerSwipeRightAction.name
        prefs[Keys.DRAWER_LONG_PRESS_ACTION] = next.drawerLongPressAction.name
        prefs[Keys.DRAWER_DOUBLE_TAP_ACTION] = next.drawerDoubleTapAction.name
        if (next.gestureLaunchAppKey != null) {
            prefs[Keys.GESTURE_LAUNCH_APP_KEY] = next.gestureLaunchAppKey
        } else {
            prefs.remove(Keys.GESTURE_LAUNCH_APP_KEY)
        }

        prefs[Keys.HIDDEN_PIN_ENABLED] = next.hiddenAppsPinEnabled
        prefs[Keys.HIDDEN_BIOMETRIC_ENABLED] = next.hiddenAppsBiometricEnabled
        prefs[Keys.ANIMATIONS_ENABLED] = next.animationsEnabled
        prefs[Keys.REDUCED_MOTION] = next.reducedMotion
        prefs[Keys.BG_WEATHER_REFRESH] = next.backgroundWeatherRefresh
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T {
        if (raw == null) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }
}
