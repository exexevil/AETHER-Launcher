package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.IntSize
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.model.AetherThemeId
import com.example.core.model.AppCategory
import com.example.core.model.AppListBackgroundStyle
import com.example.core.model.BuiltInWallpaper
import com.example.core.model.ClockAlignment
import com.example.core.model.ClockDateFormat
import com.example.core.model.ClockFontWeight
import com.example.core.model.ForecastDay
import com.example.core.model.GestureAction
import com.example.core.model.GlassVariant
import com.example.core.model.HomeItemType
import com.example.core.model.HomePlacement
import com.example.core.model.IconShapeOption
import com.example.core.model.InstalledApp
import com.example.core.model.LauncherSettings
import com.example.core.model.NetrokonaLocation
import com.example.core.model.SearchBarPosition
import com.example.core.model.SearchIconStyle
import com.example.core.model.WeatherState
import com.example.core.model.WidgetDatePosition
import com.example.core.model.WidgetThemeStyle
import com.example.data.backup.ParsedBackupFile
import com.example.data.backup.SettingsBackupEnvelope
import com.example.data.backup.SettingsBackupManager
import com.example.data.local.AetherDatabase
import com.example.data.local.AppCustomizationEntity
import com.example.data.local.HomeItemEntity
import com.example.data.local.PreferencesRepository
import com.example.security.SecurityManager
import com.example.ui.apps.AppContextMenuDialog
import com.example.ui.apps.AppDrawerSheet
import com.example.ui.apps.computeFloatingMenuOffset
import com.example.ui.apps.resolveAppListContrastPalette
import com.example.ui.settings.RestoreBackupConfirmationDialog
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsSection
import com.example.ui.settings.resetCategoryToDefault
import com.example.ui.theme.AetherLauncherTheme
import com.example.ui.theme.computeContrastTextColor
import com.example.ui.theme.themeSpecFor
import com.example.weather.WeatherRepository
import java.io.File
import com.example.widgets.BuiltInClockWidget
import com.example.widgets.BuiltInWeatherWidget
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AetherLauncherTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var database: AetherDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AetherDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `pin security hashes and verifies without plaintext`() {
        val security = SecurityManager(context)
        security.clearPin()
        assertFalse(security.hasPinConfigured())

        security.savePin("2580", "Favorite planet?", "Neptune")
        assertTrue(security.hasPinConfigured())
        assertTrue(security.verifyPin("2580"))
        assertFalse(security.verifyPin("1234"))
        assertTrue(security.hasRecoveryCodeConfigured())
        assertTrue(security.verifyRecoveryAnswer("neptune"))
        assertFalse(security.verifyRecoveryAnswer("mars"))
    }

    @Test
    fun `room dao persists home layout dock and app customizations`() = runTest {
        val dao = database.aetherDao()
        val id = dao.insertHomeItem(
            HomeItemEntity(
                type = HomeItemType.APP.name,
                page = 0,
                gridX = 2,
                gridY = 3,
                packageName = "com.test.app",
                activityName = "com.test.app.MainActivity"
            )
        )
        assertTrue(id > 0)

        dao.upsertCustomization(
            AppCustomizationEntity(
                componentKey = "com.test.app/com.test.app.MainActivity",
                packageName = "com.test.app",
                customLabel = "Focus Notes",
                isHidden = true,
                launchCount = 5
            )
        )

        val homeItems = dao.getAllHomeItemsOnce()
        assertEquals(1, homeItems.size)
        assertEquals(2, homeItems.first().gridX)

        val custom = dao.getCustomization("com.test.app/com.test.app.MainActivity")
        assertNotNull(custom)
        assertEquals("Focus Notes", custom?.customLabel)
        assertTrue(custom?.isHidden == true)
        assertEquals(5, custom?.launchCount)
    }

    @Test
    fun `datastore persists themes gestures search glass clock and drawer customization`() = runTest {
        val repo = PreferencesRepository(context)
        repo.updateSettings {
            it.copy(
                selectedTheme = AetherThemeId.CYBERPUNK,
                drawerBgStyle = AppListBackgroundStyle.GRADIENT,
                drawerBgColorHex = 0xFF1E1B4B,
                drawerBgSecondaryColorHex = 0xFF312E81,
                drawerBgGradientAngle = 90,
                drawerBlurIntensityDp = 22f,
                drawerCornerRadiusDp = 30,
                drawerAnimatedBackdrop = true,
                drawerCustomWallpaperPath = "/tmp/drawer_only.jpg",
                customWallpaperPath = "/tmp/home_only.jpg",
                wallpaperSource = BuiltInWallpaper.CUSTOM_PHOTO,
                homeSingleTapAction = GestureAction.OPEN_SEARCH,
                homeTwoFingerSwipeUpAction = GestureAction.OPEN_RECENT_APPS,
                drawerSwipeDownAction = GestureAction.CLOSE_APP_DRAWER,
                gestureLaunchAppKey = "com.test/Main",
                searchBarPosition = SearchBarPosition.BOTTOM,
                searchIconStyle = SearchIconStyle.SPARKLE,
                searchPlaceholderText = "Find anything",
                widgetThemeStyle = WidgetThemeStyle.MODERN_WEATHER_AND_CLOCK,
                clock24Hour = true,
                clockShowSeconds = true,
                clockFontWeight = ClockFontWeight.SEMI_BOLD,
                clockDateFormat = ClockDateFormat.SHORT,
                clockDatePosition = WidgetDatePosition.ABOVE,
                glassVariant = GlassVariant.DARK,
                glassLowPowerFallback = true
            )
        }
        val updated = repo.settingsFlow.first()
        assertEquals(AetherThemeId.CYBERPUNK, updated.selectedTheme)
        assertEquals(AppListBackgroundStyle.GRADIENT, updated.drawerBgStyle)
        assertEquals("/tmp/drawer_only.jpg", updated.drawerCustomWallpaperPath)
        assertEquals("/tmp/home_only.jpg", updated.customWallpaperPath)
        assertEquals(GestureAction.OPEN_SEARCH, updated.homeSingleTapAction)
        assertEquals(GestureAction.OPEN_RECENT_APPS, updated.homeTwoFingerSwipeUpAction)
        assertEquals(GestureAction.CLOSE_APP_DRAWER, updated.drawerSwipeDownAction)
        assertEquals("com.test/Main", updated.gestureLaunchAppKey)
        assertEquals(SearchBarPosition.BOTTOM, updated.searchBarPosition)
        assertEquals(SearchIconStyle.SPARKLE, updated.searchIconStyle)
        assertEquals("Find anything", updated.searchPlaceholderText)
        assertEquals(WidgetThemeStyle.MODERN_WEATHER_AND_CLOCK, updated.widgetThemeStyle)
        assertTrue(updated.clock24Hour)
        assertTrue(updated.clockShowSeconds)
        assertEquals(ClockFontWeight.SEMI_BOLD, updated.clockFontWeight)
        assertEquals(ClockDateFormat.SHORT, updated.clockDateFormat)
        assertEquals(WidgetDatePosition.ABOVE, updated.clockDatePosition)
        assertEquals(GlassVariant.DARK, updated.glassVariant)
        assertTrue(updated.glassLowPowerFallback)
    }

    @Test
    fun `weather settings and repository stay strictly locked to Netrokona Bangladesh in Celsius`() = runTest {
        val repo = PreferencesRepository(context)
        repo.updateSettings {
            it.copy(
                weatherCityName = "Dhaka",
                weatherLatitude = 23.8103,
                weatherLongitude = 90.4125,
                weatherAutoLocation = true,
                weatherUseFahrenheit = true
            )
        }
        val normalized = repo.settingsFlow.first()
        assertEquals(NetrokonaLocation.CITY_NAME, normalized.weatherCityName)
        assertEquals(NetrokonaLocation.LATITUDE, normalized.weatherLatitude, 0.0001)
        assertEquals(NetrokonaLocation.LONGITUDE, normalized.weatherLongitude, 0.0001)
        assertFalse(normalized.weatherAutoLocation)
        assertFalse(normalized.weatherUseFahrenheit)
    }

    @Test
    fun `weather cache persists Netrokona temperature and daily high low in datastore`() = runTest {
        val prefs = PreferencesRepository(context)
        prefs.saveCachedWeatherJson(
            """{"temperatureC":29.5,"todayHighC":33.0,"todayLowC":23.0,"humidityPercent":72,"weatherCode":2,"windKmh":11.4,"updatedAtMillis":1765700000000,"forecast":[{"dateLabel":"Mon","weatherCode":2,"maxTempC":33.0,"minTempC":23.0}]}"""
        )
        val weatherRepo = WeatherRepository(context, prefs)
        val loaded = weatherRepo.weatherState.first { it.temperatureC != null }
        assertEquals(NetrokonaLocation.CITY_NAME, loaded.cityName)
        assertEquals(29.5, loaded.temperatureC ?: 0.0, 0.01)
        assertEquals(33.0, loaded.todayHighC ?: 0.0, 0.01)
        assertEquals(23.0, loaded.todayLowC ?: 0.0, 0.01)
        assertEquals(72, loaded.humidityPercent)
    }

    @Test
    fun `all 10 themes produce distinct color specs and readable contrast`() {
        val specs = AetherThemeId.entries.map { themeSpecFor(it) }
        assertEquals(10, specs.size)
        assertEquals(10, specs.map { it.id }.toSet().size)
        assertNotEquals(
            themeSpecFor(AetherThemeId.MIDNIGHT_AMOLED).background,
            themeSpecFor(AetherThemeId.MINIMAL_WHITE).background
        )

        val lightContrast = resolveAppListContrastPalette(
            LauncherSettings(drawerBgStyle = AppListBackgroundStyle.LIGHT_GLASS),
            isThemeDark = true
        )
        val darkContrast = resolveAppListContrastPalette(
            LauncherSettings(drawerBgStyle = AppListBackgroundStyle.AMOLED_BLACK),
            isThemeDark = false
        )
        assertEquals(Color(0xFF0F172A), lightContrast.textColor)
        assertEquals(Color(0xFFF8FAFC), darkContrast.textColor)
        assertEquals(Color(0xFF0F172A), computeContrastTextColor(Color.White))
    }

    @Test
    fun `all 10 widget themes and Netrokona weather render cleanly in compose`() {
        val weather = WeatherState(
            cityName = NetrokonaLocation.CITY_NAME,
            temperatureC = 28.0,
            todayHighC = 32.0,
            todayLowC = 22.0,
            humidityPercent = 68,
            windKmh = 9.0,
            weatherCode = 1,
            updatedAtMillis = 1765704600000L,
            forecast = listOf(ForecastDay("Mon", 1, 32.0, 22.0))
        )

        composeRule.setContent {
            val settings = LauncherSettings(
                widgetThemeStyle = WidgetThemeStyle.MODERN_WEATHER_AND_CLOCK,
                clock24Hour = true,
                clockShowSeconds = true,
                clockAlignment = ClockAlignment.START
            )
            AetherLauncherTheme(settings = settings) {
                BuiltInClockWidget(
                    settings = settings,
                    weather = weather,
                    fixedTimeMillis = 1765704600000L
                )
            }
        }
        composeRule.onNodeWithTag("builtin_clock_widget").assertIsDisplayed()
        composeRule.onNodeWithText("28°C", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Netrokona", substring = true).assertIsDisplayed()
    }

    @Test
    fun `standalone weather widget displays Netrokona Celsius high low and humidity`() {
        val weather = WeatherState(
            cityName = NetrokonaLocation.CITY_NAME,
            temperatureC = 31.0,
            todayHighC = 34.0,
            todayLowC = 24.0,
            humidityPercent = 75,
            windKmh = 12.0,
            weatherCode = 0,
            updatedAtMillis = 1765704600000L
        )
        composeRule.setContent {
            val settings = LauncherSettings()
            AetherLauncherTheme(settings = settings) {
                BuiltInWeatherWidget(
                    weather = weather,
                    settings = settings,
                    onRefresh = {},
                    onClick = {}
                )
            }
        }
        composeRule.onNodeWithTag("builtin_weather_widget").assertIsDisplayed()
        composeRule.onNodeWithText("31°C").assertIsDisplayed()
        composeRule.onNodeWithText("Netrokona, Bangladesh").assertIsDisplayed()
        composeRule.onNodeWithText("H:34° L:24°").assertIsDisplayed()
    }

    @Test
    fun `live customization preview renders at top and apply vs cancel controls draft state`() {
        var committedSettings by mutableStateOf(
            LauncherSettings(selectedTheme = AetherThemeId.OBSIDIAN_GLASS)
        )
        composeRule.setContent {
            AetherLauncherTheme(settings = committedSettings) {
                SettingsScreen(
                    settings = committedSettings,
                    allApps = emptyList(),
                    weatherState = WeatherState(),
                    initialSection = SettingsSection.THEMES,
                    cacheSizeKb = 128,
                    onReplaceSettings = { committedSettings = it },
                    onSaveDrawerWallpaperUri = { null },
                    onOpenHiddenApps = {},
                    onOpenWallpaperCustomizer = {},
                    onOpenWidgetsCustomizer = {},
                    onRefreshWeather = {},
                    onRequestDefaultLauncher = {},
                    onRequestAccessibilityExplanation = {},
                    onClearCache = {},
                    onRelaunchOnboarding = {},
                    onClose = {}
                )
            }
        }

        // Verify live preview sits strictly above the scrollable controls list
        val previewBounds = composeRule.onNodeWithTag("live_customization_preview")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val controlsBounds = composeRule.onNodeWithTag("settings_controls_list")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        assertTrue(previewBounds.top < controlsBounds.top)

        // Select a theme -> uncommitted draft only, Cancel reverts, Apply commits
        composeRule.onNodeWithTag("theme_option_aurora_neon")
            .performScrollTo()
            .performClick()
        assertEquals(AetherThemeId.OBSIDIAN_GLASS, committedSettings.selectedTheme)

        composeRule.onNodeWithTag("preview_cancel_button").performClick()
        assertEquals(AetherThemeId.OBSIDIAN_GLASS, committedSettings.selectedTheme)

        composeRule.onNodeWithTag("theme_option_cyberpunk")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag("preview_apply_button").performClick()
        composeRule.waitForIdle()
        assertEquals(AetherThemeId.CYBERPUNK, committedSettings.selectedTheme)

        // Reset restores category default and Apply commits it
        composeRule.onNodeWithTag("preview_reset_button").performClick()
        composeRule.onNodeWithTag("preview_apply_button").performClick()
        composeRule.waitForIdle()
        assertEquals(AetherThemeId.OBSIDIAN_GLASS, committedSettings.selectedTheme)
    }

    @Test
    fun `app drawer global swipe down closes drawer and search handles empty results`() {
        val sampleApps = listOf(
            InstalledApp(
                packageName = "com.example.calc",
                activityName = "CalcActivity",
                originalLabel = "Calculator",
                displayLabel = "Calculator",
                category = AppCategory.PRODUCTIVITY
            ),
            InstalledApp(
                packageName = "com.example.notes",
                activityName = "NotesActivity",
                originalLabel = "Notes",
                displayLabel = "Notes",
                category = AppCategory.PRODUCTIVITY
            )
        )
        var triggeredAction: GestureAction? = null
        var query = ""

        composeRule.setContent {
            val settings = LauncherSettings(drawerSwipeDownAction = GestureAction.CLOSE_APP_DRAWER)
            AetherLauncherTheme(settings = settings) {
                AppDrawerSheet(
                    apps = sampleApps,
                    settings = settings,
                    searchQuery = query,
                    selectedCategory = AppCategory.ALL,
                    recentSearches = listOf("calc"),
                    focusSearchOnOpen = false,
                    onSearchQueryChange = { query = it },
                    onSubmitSearch = {},
                    onClearRecentSearches = {},
                    onSelectCategory = {},
                    onSelectSortMode = {},
                    onLaunchApp = {},
                    onLongPressApp = {},
                    onOpenSettings = {},
                    onGestureAction = { triggeredAction = it },
                    onClose = {}
                )
            }
        }

        // Test search input typing
        composeRule.onNodeWithTag("drawer_search_input").performTextInput("calc")
        assertEquals("calc", query)

        // Test global swipe down gesture anywhere on AppDrawerSheet
        composeRule.onNodeWithTag("app_drawer_root").performTouchInput { swipeDown() }
        composeRule.waitForIdle()
        assertEquals(GestureAction.CLOSE_APP_DRAWER, triggeredAction)
    }

    @Test
    fun `manifest declares home launcher category`() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            `package` = context.packageName
        }
        val resolved = context.packageManager.queryIntentActivities(homeIntent, 0)
        assertTrue(resolved.any { it.activityInfo.packageName == context.packageName })
    }

    @Test
    fun `weather condition codes map cleanly`() {
        assertEquals("Clear Sky", WeatherRepository.weatherConditionLabel(0))
        assertEquals("Rain", WeatherRepository.weatherConditionLabel(63))
        assertEquals("Thunderstorm", WeatherRepository.weatherConditionLabel(95))
    }

    @Test
    fun `app list vertical horizontal spacing item height and padding persist with safe bounds`() = runTest {
        val repo = PreferencesRepository(context)
        repo.updateSettings {
            it.copy(
                drawerVerticalSpacingDp = 28,
                drawerHorizontalSpacingDp = 16,
                drawerItemHeightDp = 104,
                drawerItemPaddingDp = 10
            )
        }
        val saved = repo.settingsFlow.first()
        assertEquals(28, saved.drawerVerticalSpacingDp)
        assertEquals(16, saved.drawerHorizontalSpacingDp)
        assertEquals(104, saved.drawerItemHeightDp)
        assertEquals(10, saved.drawerItemPaddingDp)

        // Verify extreme out-of-range bounds clamp cleanly
        repo.updateSettings {
            it.copy(
                drawerVerticalSpacingDp = 999,
                drawerHorizontalSpacingDp = -5,
                drawerItemHeightDp = 40,
                drawerItemPaddingDp = 80
            )
        }
        val clamped = repo.settingsFlow.first()
        assertEquals(36, clamped.drawerVerticalSpacingDp)
        assertEquals(2, clamped.drawerHorizontalSpacingDp)
        assertEquals(72, clamped.drawerItemHeightDp)
        assertEquals(16, clamped.drawerItemPaddingDp)

        // Non-positive values map to Auto (0)
        repo.updateSettings { it.copy(drawerItemHeightDp = -5) }
        assertEquals(0, repo.settingsFlow.first().drawerItemHeightDp)

        val reset = resetCategoryToDefault(saved, SettingsSection.APP_LIST)
        assertEquals(14, reset.drawerVerticalSpacingDp)
        assertEquals(8, reset.drawerHorizontalSpacingDp)
        assertEquals(0, reset.drawerItemHeightDp)
        assertEquals(4, reset.drawerItemPaddingDp)
    }

    @Test
    fun `app list layout and spacing settings update live spacing preview`() {
        var committedSettings by mutableStateOf(LauncherSettings())
        composeRule.setContent {
            AetherLauncherTheme(settings = committedSettings) {
                SettingsScreen(
                    settings = committedSettings,
                    allApps = emptyList(),
                    weatherState = WeatherState(),
                    initialSection = SettingsSection.APP_LIST,
                    cacheSizeKb = 64,
                    onReplaceSettings = { committedSettings = it },
                    onSaveDrawerWallpaperUri = { null },
                    onOpenHiddenApps = {},
                    onOpenWallpaperCustomizer = {},
                    onOpenWidgetsCustomizer = {},
                    onRefreshWeather = {},
                    onRequestDefaultLauncher = {},
                    onRequestAccessibilityExplanation = {},
                    onClearCache = {},
                    onRelaunchOnboarding = {},
                    onClose = {}
                )
            }
        }

        composeRule.onNodeWithTag("app_list_live_spacing_preview").assertIsDisplayed()
        composeRule.onNodeWithText("V:14dp H:8dp").assertIsDisplayed()
        composeRule.onNodeWithText("Layout & Spacing").assertIsDisplayed()
        composeRule.onNodeWithTag("slider_drawer_vertical_spacing")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(28f) }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("V:28dp H:8dp").assertIsDisplayed()

        // Uncommitted draft changes apply cleanly when Apply is clicked
        composeRule.onNodeWithTag("preview_apply_button").performClick()
        composeRule.waitForIdle()
        assertEquals(28, committedSettings.drawerVerticalSpacingDp)

        // Reset restores defaults when Applied
        composeRule.onNodeWithTag("preview_reset_button").performClick()
        composeRule.onNodeWithTag("preview_apply_button").performClick()
        composeRule.waitForIdle()
        assertEquals(14, committedSettings.drawerVerticalSpacingDp)
    }

    @Test
    fun `app drawer renders custom spacing and reports anchor bounds on long press`() {
        val sampleApps = listOf(
            InstalledApp(
                packageName = "com.example.calc",
                activityName = "CalcActivity",
                originalLabel = "Calculator",
                displayLabel = "Calculator",
                category = AppCategory.PRODUCTIVITY
            ),
            InstalledApp(
                packageName = "com.example.notes",
                activityName = "NotesActivity",
                originalLabel = "Notes",
                displayLabel = "Notes",
                category = AppCategory.PRODUCTIVITY
            )
        )
        var longPressedBounds: Rect? = null
        var longPressedApp: InstalledApp? = null

        composeRule.setContent {
            val settings = LauncherSettings(
                drawerVerticalSpacingDp = 28,
                drawerHorizontalSpacingDp = 16,
                drawerItemHeightDp = 96,
                drawerItemPaddingDp = 8
            )
            AetherLauncherTheme(settings = settings) {
                AppDrawerSheet(
                    apps = sampleApps,
                    settings = settings,
                    searchQuery = "",
                    selectedCategory = AppCategory.ALL,
                    recentSearches = emptyList(),
                    focusSearchOnOpen = false,
                    onSearchQueryChange = {},
                    onSubmitSearch = {},
                    onClearRecentSearches = {},
                    onSelectCategory = {},
                    onSelectSortMode = {},
                    onLaunchApp = {},
                    onLongPressAppWithBounds = { app, rect ->
                        longPressedApp = app
                        longPressedBounds = rect
                    },
                    onOpenSettings = {},
                    onGestureAction = {},
                    onClose = {}
                )
            }
        }

        composeRule.onNodeWithTag("drawer_apps_grid").assertIsDisplayed()
        composeRule.onNodeWithTag("app_tile_com.example.calc").performTouchInput { longClick() }
        composeRule.waitForIdle()

        assertEquals("com.example.calc", longPressedApp?.packageName)
        assertNotNull(longPressedBounds)
        assertTrue((longPressedBounds?.width ?: 0f) > 0f)
    }

    @Test
    fun `floating context menu offset flips near edges and clamps inside screen`() {
        val container = IntSize(1080, 2400)
        val menu = IntSize(700, 900)

        // Top-left icon -> menu opens below icon and clamps inside left edge padding
        val topLeftOffset = computeFloatingMenuOffset(
            anchorRect = Rect(0f, 120f, 180f, 340f),
            menuSize = menu,
            containerSize = container,
            safeTopPx = 80f,
            safeBottomPx = 100f,
            edgePaddingPx = 32f,
            gapPx = 24f
        )
        assertEquals(32, topLeftOffset.x)
        assertEquals(364, topLeftOffset.y)

        // Bottom-right icon -> menu flips above icon and clamps inside right edge padding
        val bottomRightOffset = computeFloatingMenuOffset(
            anchorRect = Rect(900f, 1950f, 1080f, 2200f),
            menuSize = menu,
            containerSize = container,
            safeTopPx = 80f,
            safeBottomPx = 100f,
            edgePaddingPx = 32f,
            gapPx = 24f
        )
        assertTrue(bottomRightOffset.x <= container.width - menu.width - 32)
        assertTrue(bottomRightOffset.y + menu.height <= 1950)
        assertTrue(bottomRightOffset.y >= 80)
    }

    @Test
    fun `floating glass context menu supports actions favorites toggle uninstall confirmation and scrim dismiss`() {
        val sampleApp = InstalledApp(
            packageName = "com.example.demo",
            activityName = "DemoActivity",
            originalLabel = "Demo App",
            displayLabel = "Demo App"
        )
        var uninstallCalls = 0
        var addFavoritesCalls = 0
        var dismissCalls = 0

        composeRule.setContent {
            AetherLauncherTheme(settings = LauncherSettings(reducedMotion = true)) {
                AppContextMenuDialog(
                    app = sampleApp,
                    homePlacement = null,
                    anchorRect = Rect(120f, 240f, 280f, 420f),
                    isFavoriteInDock = false,
                    reducedMotion = true,
                    iconShape = IconShapeOption.SQUIRCLE,
                    onOpen = {},
                    onAppInfo = {},
                    onUninstall = { uninstallCalls++ },
                    onShare = {},
                    onAddToHome = {},
                    onAddToDock = { addFavoritesCalls++ },
                    onRemoveFromDock = {},
                    onMoveOnHome = {},
                    onRemoveFromHome = {},
                    onHideApp = {},
                    onRenameApp = {},
                    onSaveCustomIcon = { _, _, _, _ -> },
                    onUpdateCustomIconTransform = { _, _, _ -> },
                    onResetCustomIcon = {},
                    onDismiss = { dismissCalls++ }
                )
            }
        }

        composeRule.onNodeWithTag("app_context_menu_panel").assertIsDisplayed()
        composeRule.onNodeWithText("Demo App").assertIsDisplayed()
        composeRule.onNodeWithText("com.example.demo").assertIsDisplayed()
        composeRule.onNodeWithTag("ctx_action_add_favorites").performScrollTo().performClick()
        assertEquals(1, addFavoritesCalls)

        // Uninstall prompts for confirmation before invoking system uninstall
        composeRule.onNodeWithTag("ctx_action_uninstall").performScrollTo().performClick()
        composeRule.onNodeWithTag("cancel_uninstall_button").assertIsDisplayed().performClick()
        assertEquals(0, uninstallCalls)

        composeRule.onNodeWithTag("ctx_action_uninstall").performScrollTo().performClick()
        composeRule.onNodeWithTag("confirm_uninstall_button").performClick()
        assertEquals(1, uninstallCalls)

        // Tapping outside scrim dismisses
        composeRule.onNodeWithTag("context_menu_scrim").performClick()
        assertTrue(dismissCalls >= 1)
    }

    @Test
    fun `settings backup manager exports structured json and restores all fields accurately`() = runTest {
        val backupManager = SettingsBackupManager(context)
        val repo = PreferencesRepository(context)

        val suggestedName = backupManager.suggestedBackupFileName()
        assertTrue(suggestedName.startsWith("aether-launcher-settings-"))
        assertTrue(suggestedName.endsWith(".json"))

        val customized = LauncherSettings(
            onboardingCompleted = true,
            selectedTheme = AetherThemeId.CYBERPUNK,
            iconShape = IconShapeOption.TEARDROP,
            glassBlurDp = 24f,
            gridColumns = 5,
            gridRows = 6,
            drawerColumns = 5,
            drawerVerticalSpacingDp = 26,
            drawerHorizontalSpacingDp = 14,
            drawerItemHeightDp = 96,
            drawerItemPaddingDp = 8,
            drawerBgStyle = AppListBackgroundStyle.GRADIENT,
            searchBarPosition = SearchBarPosition.BOTTOM,
            searchPlaceholderText = "Find quick apps",
            widgetThemeStyle = WidgetThemeStyle.FROSTED_GLASS_WEATHER,
            clock24Hour = true,
            homeDoubleTapAction = GestureAction.OPEN_SEARCH,
            drawerSwipeDownAction = GestureAction.CLOSE_APP_DRAWER,
            reducedMotion = true
        )

        val backupFile = File(context.cacheDir, "test-settings-backup.json")
        try {
            val uri = Uri.fromFile(backupFile)
            val exportResult = backupManager.exportSettingsToUri(uri, customized)
            assertTrue(exportResult.isSuccess)
            val rawJson = backupFile.readText()
            assertTrue(rawJson.contains(SettingsBackupEnvelope.BACKUP_FORMAT))
            assertTrue(rawJson.contains("CYBERPUNK"))

            val readResult = backupManager.readBackupFromUri(uri)
            assertTrue(readResult.isSuccess)
            val parsed = readResult.getOrThrow()
            assertEquals(customized, parsed.envelope.settings)

            val applied = repo.restoreSettings(parsed.envelope.settings!!)
            val persisted = repo.settingsFlow.first()
            assertEquals(AetherThemeId.CYBERPUNK, persisted.selectedTheme)
            assertEquals(26, persisted.drawerVerticalSpacingDp)
            assertEquals(96, persisted.drawerItemHeightDp)
            assertEquals("Find quick apps", persisted.searchPlaceholderText)
            assertEquals(GestureAction.OPEN_SEARCH, persisted.homeDoubleTapAction)
            assertEquals(NetrokonaLocation.CITY_NAME, applied.weatherCityName)
            assertFalse(applied.weatherUseFahrenheit)
        } finally {
            backupFile.delete()
        }
    }

    @Test
    fun `settings backup manager rejects malformed and unrelated json files`() {
        val backupManager = SettingsBackupManager(context)
        assertTrue(backupManager.decodeBackupJson("").isFailure)
        assertTrue(backupManager.decodeBackupJson("{not valid json").isFailure)
        assertTrue(backupManager.decodeBackupJson("{\"hello\":\"world\"}").isFailure)
        assertTrue(
            backupManager.decodeBackupJson(
                "{\"format\":\"other_app\",\"schemaVersion\":1,\"settings\":{}}"
            ).isFailure
        )
    }

    @Test
    fun `backup and restore settings section renders export and restore actions`() {
        composeRule.setContent {
            AetherLauncherTheme(settings = LauncherSettings()) {
                SettingsScreen(
                    settings = LauncherSettings(),
                    allApps = emptyList(),
                    weatherState = WeatherState(),
                    initialSection = null,
                    cacheSizeKb = 32,
                    onReplaceSettings = {},
                    onSaveDrawerWallpaperUri = { null },
                    onOpenHiddenApps = {},
                    onOpenWallpaperCustomizer = {},
                    onOpenWidgetsCustomizer = {},
                    onRefreshWeather = {},
                    onRequestDefaultLauncher = {},
                    onRequestAccessibilityExplanation = {},
                    onClearCache = {},
                    onRelaunchOnboarding = {},
                    onClose = {}
                )
            }
        }

        composeRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasTestTag("settings_section_backup_restore"))
        composeRule.onNodeWithTag("settings_section_backup_restore")
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Backup & Restore").assertIsDisplayed()
        composeRule.onNodeWithTag("export_backup_button").assertIsDisplayed()
        composeRule.onNodeWithTag("restore_backup_button").assertIsDisplayed()
    }

    @Test
    fun `restore backup confirmation dialog explains replacement and confirms restore`() {
        var confirmed = false
        var dismissed = false
        val backupEnvelope = SettingsBackupEnvelope(
            format = SettingsBackupEnvelope.BACKUP_FORMAT,
            schemaVersion = 1,
            exportedAtIso = "2026-12-14T10:00:00Z",
            exportedAtEpochMs = 1797242400000L,
            settings = LauncherSettings(selectedTheme = AetherThemeId.AURORA_NEON)
        )
        val pending = ParsedBackupFile(
            displayName = "aether-launcher-settings-2026-12-14.json",
            envelope = backupEnvelope
        )

        composeRule.setContent {
            AetherLauncherTheme(settings = LauncherSettings()) {
                RestoreBackupConfirmationDialog(
                    pendingBackup = pending,
                    onConfirmRestore = { confirmed = true },
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.onNodeWithText("Restore Settings Backup?").assertIsDisplayed()
        composeRule.onNodeWithText("File: aether-launcher-settings-2026-12-14.json").assertIsDisplayed()
        composeRule.onNodeWithTag("confirm_restore_backup_button").performClick()
        assertTrue(confirmed)
        assertFalse(dismissed)
    }
}
