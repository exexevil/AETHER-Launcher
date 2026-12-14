package com.example.core.model

import androidx.compose.runtime.Immutable

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

enum class AccentPreset(val label: String) {
    AETHER_CYAN("Aether Cyan"),
    NEBULA_VIOLET("Nebula Violet"),
    EMERALD_PULSE("Emerald Pulse"),
    SOLAR_AMBER("Solar Amber"),
    ROSE_QUARTZ("Rose Quartz"),
    DYNAMIC_SYSTEM("System Dynamic")
}

enum class IconShapeOption(val label: String) {
    CIRCLE("Circle"),
    SQUIRCLE("Squircle"),
    ROUNDED_SQUARE("Rounded Square"),
    TEARDROP("Teardrop"),
    SHARP_MODERN("Soft Tile")
}

enum class DrawerSortMode(val label: String) {
    ALPHABETICAL("A – Z"),
    RECENTLY_INSTALLED("Recent"),
    FREQUENTLY_USED("Frequent"),
    CUSTOM("Custom")
}

enum class PageIndicatorStyle(val label: String) {
    PILL("Modern Pill"),
    DOTS("Minimal Dots"),
    LINE("Progress Line"),
    NONE("Hidden")
}

enum class ClockStyle(val label: String) {
    MINIMAL_DIGITAL("Minimal Digital"),
    LARGE_DIGITAL("Large Digital"),
    EDITORIAL_SERIF("Editorial Display"),
    DATE_AND_TIME("Date & Time"),
    STACKED_MODERN("Stacked Modern"),
    TRANSPARENT("Transparent"),
    GLASS("Glassmorphic")
}

enum class ClockFontOption(val label: String) {
    SPACE_GROTESK("Space Grotesk"),
    PLUS_JAKARTA("Plus Jakarta"),
    JETBRAINS_MONO("JetBrains Mono")
}

enum class ClockAlignment(val label: String) {
    START("Left"),
    CENTER("Center"),
    END("Right")
}

enum class WeatherWidgetSize(val label: String) {
    SMALL("Compact"),
    MEDIUM("Balanced"),
    LARGE("Detailed Forecast")
}

enum class GestureAction(val label: String) {
    NONE("None"),
    LOCK_SCREEN("Lock Screen"),
    OPEN_APP_DRAWER("Open App Drawer"),
    OPEN_SEARCH("Open App Search"),
    OPEN_CUSTOMIZATION("Customize Home"),
    OPEN_SETTINGS("AETHER Settings"),
    EXPAND_NOTIFICATIONS("Expand Notifications")
}

enum class BuiltInWallpaper(val label: String) {
    AURORA_GLASS("Aurora Glass"),
    NEBULA_MINIMAL("Nebula Ribbon"),
    SYSTEM_LIVE("System Wallpaper"),
    CUSTOM_PHOTO("Custom Photo")
}

@Immutable
data class LauncherSettings(
    val onboardingCompleted: Boolean = false,
    // Appearance
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPreset: AccentPreset = AccentPreset.AETHER_CYAN,
    val iconShape: IconShapeOption = IconShapeOption.CIRCLE,
    val glassEnabled: Boolean = true,
    val transparencyAlpha: Float = 0.72f,
    // Wallpaper
    val wallpaperSource: BuiltInWallpaper = BuiltInWallpaper.AURORA_GLASS,
    val customWallpaperPath: String? = null,
    val wallpaperCropScale: Float = 1.0f,
    val wallpaperOffsetX: Float = 0f,
    val wallpaperOffsetY: Float = 0f,
    val wallpaperDim: Float = 0.15f,
    val wallpaperBlurEnabled: Boolean = false,
    // Home Screen Grid & Icons
    val gridColumns: Int = 4,
    val gridRows: Int = 5,
    val homeIconSizeDp: Int = 56,
    val homeLabelSizeSp: Int = 12,
    val showHomeLabels: Boolean = true,
    val homeHorizontalSpacingDp: Int = 8,
    val homeVerticalSpacingDp: Int = 10,
    val showHomeSearchBar: Boolean = false,
    val pageIndicatorStyle: PageIndicatorStyle = PageIndicatorStyle.PILL,
    // Dock
    val dockEnabled: Boolean = true,
    val dockIconCount: Int = 4,
    val dockTransparent: Boolean = false,
    val dockBackgroundAlpha: Float = 0.55f,
    // App Drawer
    val drawerColumns: Int = 4,
    val drawerIconSizeDp: Int = 54,
    val drawerLabelSizeSp: Int = 12,
    val showDrawerLabels: Boolean = true,
    val drawerSortMode: DrawerSortMode = DrawerSortMode.ALPHABETICAL,
    val drawerShowCategories: Boolean = true,
    val drawerBackgroundAlpha: Float = 0.78f,
    val drawerUseSystemTheme: Boolean = false,
    // Clock Widget
    val clockEnabled: Boolean = true,
    val clockStyle: ClockStyle = ClockStyle.DATE_AND_TIME,
    val clock24Hour: Boolean = false,
    val clockFont: ClockFontOption = ClockFontOption.PLUS_JAKARTA,
    val clockFontSizeSp: Int = 20,
    val clockAlignment: ClockAlignment = ClockAlignment.START,
    val clockShowDate: Boolean = true,
    val clockShowWeekday: Boolean = true,
    val clockBackgroundAlpha: Float = 0.0f,
    val clockColorHex: Long = 0xFFFFFFFF,
    // Weather Widget
    val weatherEnabled: Boolean = true,
    val weatherSize: WeatherWidgetSize = WeatherWidgetSize.MEDIUM,
    val weatherAutoLocation: Boolean = false,
    val weatherCityName: String = "San Francisco",
    val weatherLatitude: Double = 37.7749,
    val weatherLongitude: Double = -122.4194,
    val weatherUseFahrenheit: Boolean = false,
    val weatherShowHumidity: Boolean = true,
    val weatherShowForecast: Boolean = true,
    val weatherBackgroundAlpha: Float = 0.42f,
    val weatherColorHex: Long = 0xFFFFFFFF,
    // Gestures
    val doubleTapToSleep: Boolean = true,
    val swipeUpAction: GestureAction = GestureAction.OPEN_APP_DRAWER,
    val swipeDownAction: GestureAction = GestureAction.OPEN_SEARCH,
    // Security
    val hiddenAppsPinEnabled: Boolean = false,
    val hiddenAppsBiometricEnabled: Boolean = true,
    // Performance
    val animationsEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val backgroundWeatherRefresh: Boolean = true
)
