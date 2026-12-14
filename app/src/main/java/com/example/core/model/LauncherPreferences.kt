package com.example.core.model

import androidx.compose.runtime.Immutable

object NetrokonaLocation {
    const val CITY_NAME = "Netrokona, Bangladesh"
    const val SHORT_NAME = "Netrokona"
    const val COUNTRY = "Bangladesh"
    const val LATITUDE = 24.8709
    const val LONGITUDE = 90.7279
}

enum class AetherThemeId(
    val title: String,
    val subtitle: String,
    val isDark: Boolean
) {
    OBSIDIAN_GLASS("Obsidian Glass", "Deep smoked glass & refined monochrome", true),
    AURORA_NEON("Aurora Neon", "Luminous cyan-emerald glow on dark obsidian", true),
    MINIMAL_WHITE("Minimal White", "Crisp porcelain surfaces & clean readability", false),
    MIDNIGHT_AMOLED("Midnight AMOLED", "True black OLED surfaces & sharp contrast", true),
    ARCTIC_FROST("Arctic Frost", "Cool glacier blue-white frosted translucency", false),
    SUNSET_GRADIENT("Sunset Gradient", "Warm twilight plum & coral-amber gradients", true),
    CYBERPUNK("Cyberpunk", "Electric magenta & cyber neon tech grid", true),
    MATERIAL_YOU("Material You", "Dynamic tonal surfaces & expressive curves", true),
    LAVENDER_DREAM("Lavender Dream", "Soft orchid-lavender glass & gentle tones", false),
    CRYSTAL_CLEAR("Crystal Clear", "High-transparency glass & specular borders", true)
}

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

enum class AppListBackgroundStyle(val label: String) {
    SOLID_COLOR("Solid Color"),
    TRANSPARENT("Transparent"),
    FROSTED_GLASS("Frosted Glass"),
    DARK_GLASS("Dark Glass"),
    LIGHT_GLASS("Light Glass"),
    GRADIENT("Gradient"),
    AMOLED_BLACK("AMOLED Black"),
    CUSTOM_WALLPAPER("Custom Wallpaper")
}

enum class GlassVariant(val label: String) {
    AUTO("Theme Auto"),
    DARK("Dark Glass"),
    LIGHT("Light Glass")
}

enum class SearchBarPosition(val label: String) {
    TOP("Top"),
    BOTTOM("Bottom"),
    FLOATING("Floating Pill")
}

enum class SearchIconStyle(val label: String) {
    SEARCH("Classic Magnifier"),
    SPARKLE("Aether Sparkle"),
    TUNE("Quick Filter"),
    MINIMAL("Minimal Dot"),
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

enum class WidgetThemeStyle(val label: String, val includesWeather: Boolean) {
    MINIMAL_DIGITAL_CLOCK("Minimal Digital Clock", false),
    PREMIUM_GLASS_CLOCK("Premium Glass Clock", false),
    NEON_DIGITAL_CLOCK("Neon Digital Clock", false),
    ELEGANT_TYPOGRAPHY_CLOCK("Elegant Typography Clock", false),
    MINIMAL_DATE_AND_TIME("Minimal Date & Time", false),
    MODERN_WEATHER_AND_CLOCK("Modern Weather & Clock", true),
    FROSTED_GLASS_WEATHER("Frosted Glass Weather", true),
    AMOLED_CLOCK("AMOLED Clock", false),
    GRADIENT_CLOCK("Gradient Clock", false),
    MINIMAL_DASHBOARD_WIDGET("Minimal Dashboard Widget", true)
}

enum class ClockFontOption(val label: String) {
    SPACE_GROTESK("Space Grotesk"),
    PLUS_JAKARTA("Plus Jakarta"),
    JETBRAINS_MONO("JetBrains Mono"),
    SYSTEM_SERIF("Editorial Serif"),
    SYSTEM_SANS("Clean Sans")
}

enum class ClockFontWeight(val label: String) {
    LIGHT("Light"),
    REGULAR("Regular"),
    MEDIUM("Medium"),
    SEMI_BOLD("Semi Bold"),
    BOLD("Bold")
}

enum class ClockAlignment(val label: String) {
    START("Left"),
    CENTER("Center"),
    END("Right")
}

enum class ClockDateFormat(val label: String) {
    SHORT("Short"),
    FULL("Full")
}

enum class WidgetContentPosition(val label: String) {
    TOP("Top"),
    BOTTOM("Bottom"),
    LEFT("Left"),
    RIGHT("Right")
}

enum class WidgetDatePosition(val label: String) {
    BELOW("Below Time"),
    ABOVE("Above Time"),
    INLINE("Inline")
}

enum class WidgetVerticalAlignment(val label: String) {
    TOP("Top"),
    CENTER("Center"),
    BOTTOM("Bottom")
}

enum class WeatherWidgetSize(val label: String) {
    SMALL("Compact"),
    MEDIUM("Balanced"),
    LARGE("Detailed Forecast")
}

enum class GestureAction(val label: String) {
    NONE("None / Disabled"),
    OPEN_APP_DRAWER("Open App Drawer"),
    CLOSE_APP_DRAWER("Close App Drawer"),
    OPEN_SEARCH("Open Search"),
    OPEN_APP_SEARCH("Open App Search"),
    OPEN_QUICK_SETTINGS("Open Quick Settings"),
    EXPAND_NOTIFICATIONS("Open Notifications"),
    LOCK_SCREEN("Lock Screen"),
    OPEN_SETTINGS("Open Settings"),
    OPEN_RECENT_APPS("Open Recent Apps"),
    LAUNCH_SELECTED_APP("Launch Selected App"),
    OPEN_WIDGETS("Open Widgets"),
    OPEN_WALLPAPER_SETTINGS("Open Wallpaper Settings"),
    OPEN_CUSTOMIZATION("Open Customization")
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
    // Appearance & 10 Modern Themes
    val selectedTheme: AetherThemeId = AetherThemeId.OBSIDIAN_GLASS,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPreset: AccentPreset = AccentPreset.AETHER_CYAN,
    val customAccentHex: Long = 0xFF38BDF8,
    val useCustomAccent: Boolean = false,
    val iconShape: IconShapeOption = IconShapeOption.CIRCLE,
    // Advanced Glassmorphism
    val glassEnabled: Boolean = true,
    val transparencyAlpha: Float = 0.72f,
    val glassBlurDp: Float = 14f,
    val glassTintHex: Long = 0xFF1B1E28,
    val glassUseThemeTint: Boolean = true,
    val glassBorderOpacity: Float = 0.28f,
    val glassHighlightIntensity: Float = 0.22f,
    val glassShadowIntensity: Float = 0.30f,
    val glassCornerRadiusDp: Int = 20,
    val glassVariant: GlassVariant = GlassVariant.AUTO,
    val glassLowPowerFallback: Boolean = false,
    // Wallpaper (Home Screen only)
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
    // App Drawer / App List & Dedicated Background Customization
    val drawerColumns: Int = 4,
    val drawerIconSizeDp: Int = 54,
    val drawerLabelSizeSp: Int = 12,
    val showDrawerLabels: Boolean = true,
    val drawerVerticalSpacingDp: Int = 14,
    val drawerHorizontalSpacingDp: Int = 8,
    val drawerItemHeightDp: Int = 0,
    val drawerItemPaddingDp: Int = 4,
    val drawerSortMode: DrawerSortMode = DrawerSortMode.ALPHABETICAL,
    val drawerShowCategories: Boolean = true,
    val drawerBackgroundAlpha: Float = 0.78f,
    val drawerUseSystemTheme: Boolean = false,
    val drawerBgStyle: AppListBackgroundStyle = AppListBackgroundStyle.FROSTED_GLASS,
    val drawerBgColorHex: Long = 0xFF10131C,
    val drawerBgSecondaryColorHex: Long = 0xFF1E1B4B,
    val drawerBgGradientAngle: Int = 135,
    val drawerBgOpacity: Float = 1.0f,
    val drawerBlurIntensityDp: Float = 16f,
    val drawerGlassEffect: Boolean = true,
    val drawerBgDim: Float = 0.22f,
    val drawerCornerRadiusDp: Int = 24,
    val drawerCustomWallpaperPath: String? = null,
    val drawerAnimatedBackdrop: Boolean = false,
    // App Search Customization
    val searchBarBgColorHex: Long = 0xFF272A34,
    val searchBarUseThemeBg: Boolean = true,
    val searchBarAlpha: Float = 0.80f,
    val searchBarBlurDp: Float = 12f,
    val searchBarCornerRadiusDp: Int = 28,
    val searchBarHeightDp: Int = 50,
    val searchBarWidthFraction: Float = 1.0f,
    val searchBarPosition: SearchBarPosition = SearchBarPosition.TOP,
    val searchIconStyle: SearchIconStyle = SearchIconStyle.SEARCH,
    val searchTextSizeSp: Int = 15,
    val searchTextColorHex: Long = 0xFFFFFFFF,
    val searchUseAutoTextColor: Boolean = true,
    val searchPlaceholderText: String = "Search apps…",
    val searchShowClearButton: Boolean = true,
    val searchAnimationEnabled: Boolean = true,
    val searchResultBgAlpha: Float = 0.22f,
    val searchResultIconSizeDp: Int = 48,
    val searchResultSpacingDp: Int = 10,
    // Clock & Date + 10 Stylish Widget Themes
    val widgetThemeStyle: WidgetThemeStyle = WidgetThemeStyle.PREMIUM_GLASS_CLOCK,
    val clockEnabled: Boolean = true,
    val clockStyle: ClockStyle = ClockStyle.DATE_AND_TIME,
    val clock24Hour: Boolean = false,
    val clockShowSeconds: Boolean = false,
    val clockFont: ClockFontOption = ClockFontOption.PLUS_JAKARTA,
    val clockFontSizeSp: Int = 26,
    val clockFontWeight: ClockFontWeight = ClockFontWeight.BOLD,
    val clockAlignment: ClockAlignment = ClockAlignment.START,
    val clockSpacingDp: Int = 4,
    val clockShowDate: Boolean = true,
    val clockShowWeekday: Boolean = true,
    val clockShowMonth: Boolean = true,
    val clockDateFormat: ClockDateFormat = ClockDateFormat.FULL,
    val clockDateColorHex: Long = 0xFFCBD5E1,
    val clockDateUseThemeColor: Boolean = true,
    val clockDateFontSizeSp: Int = 14,
    val clockDateAlignment: ClockAlignment = ClockAlignment.START,
    val clockDateSpacingDp: Int = 4,
    val clockTimePosition: WidgetContentPosition = WidgetContentPosition.TOP,
    val clockDatePosition: WidgetDatePosition = WidgetDatePosition.BELOW,
    val clockVerticalAlignment: WidgetVerticalAlignment = WidgetVerticalAlignment.CENTER,
    val clockWidgetWidthFraction: Float = 1.0f,
    val clockWidgetHeightDp: Int = 0,
    val clockInternalPaddingDp: Int = 14,
    val clockBackgroundAlpha: Float = 0.35f,
    val clockBgColorHex: Long = 0xFF1B1E28,
    val clockUseThemeBg: Boolean = true,
    val clockCornerRadiusDp: Int = 22,
    val clockBlurDp: Float = 12f,
    val clockColorHex: Long = 0xFFFFFFFF,
    val clockUseThemeColor: Boolean = true,
    // Weather Widget (Fixed strictly to Netrokona, Bangladesh in Celsius)
    val weatherEnabled: Boolean = true,
    val weatherSize: WeatherWidgetSize = WeatherWidgetSize.MEDIUM,
    val weatherAutoLocation: Boolean = false,
    val weatherCityName: String = NetrokonaLocation.CITY_NAME,
    val weatherLatitude: Double = NetrokonaLocation.LATITUDE,
    val weatherLongitude: Double = NetrokonaLocation.LONGITUDE,
    val weatherUseFahrenheit: Boolean = false,
    val weatherShowHumidity: Boolean = true,
    val weatherShowWind: Boolean = true,
    val weatherShowForecast: Boolean = true,
    val weatherBackgroundAlpha: Float = 0.42f,
    val weatherColorHex: Long = 0xFFFFFFFF,
    // Gestures (Home + App List + Selected App target)
    val doubleTapToSleep: Boolean = true,
    val homeSingleTapAction: GestureAction = GestureAction.NONE,
    val homeDoubleTapAction: GestureAction = GestureAction.LOCK_SCREEN,
    val homeLongPressAction: GestureAction = GestureAction.OPEN_CUSTOMIZATION,
    val swipeUpAction: GestureAction = GestureAction.OPEN_APP_DRAWER,
    val swipeDownAction: GestureAction = GestureAction.OPEN_SEARCH,
    val homeSwipeLeftAction: GestureAction = GestureAction.NONE,
    val homeSwipeRightAction: GestureAction = GestureAction.NONE,
    val homeTwoFingerSwipeUpAction: GestureAction = GestureAction.OPEN_WIDGETS,
    val homeTwoFingerSwipeDownAction: GestureAction = GestureAction.OPEN_QUICK_SETTINGS,
    val homeTwoFingerTapAction: GestureAction = GestureAction.OPEN_SETTINGS,
    val drawerSwipeUpAction: GestureAction = GestureAction.NONE,
    val drawerSwipeDownAction: GestureAction = GestureAction.CLOSE_APP_DRAWER,
    val drawerSwipeLeftAction: GestureAction = GestureAction.NONE,
    val drawerSwipeRightAction: GestureAction = GestureAction.NONE,
    val drawerLongPressAction: GestureAction = GestureAction.OPEN_SETTINGS,
    val drawerDoubleTapAction: GestureAction = GestureAction.OPEN_SEARCH,
    val gestureLaunchAppKey: String? = null,
    // Security
    val hiddenAppsPinEnabled: Boolean = false,
    val hiddenAppsBiometricEnabled: Boolean = true,
    // Performance
    val animationsEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val backgroundWeatherRefresh: Boolean = true
)
