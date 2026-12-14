package com.example.ui.settings

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.SettingsBackupRestore
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.InstalledApp
import com.example.core.model.LauncherSettings
import com.example.core.model.WeatherState
import com.example.core.util.SystemLauncherUtils
import com.example.data.backup.ParsedBackupFile
import com.example.data.backup.SettingsBackupManager
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.launch

enum class SettingsSection(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val showsLivePreview: Boolean = true
) {
    HOME_SCREEN("Home Screen", "Grid, icons, spacing, dock, indicators", Icons.Rounded.Home),
    APP_LIST("App List", "Layout, vertical spacing, background, blur, columns", Icons.Rounded.Apps),
    GESTURES("Gestures", "10 home gestures, 6 app list gestures", Icons.Rounded.Gesture),
    APP_SEARCH("App Search", "Search bar style, position, results layout", Icons.Rounded.Search),
    THEMES("Themes", "10 modern launcher themes & accent colors", Icons.Rounded.Palette),
    WIDGETS("Widgets", "10 widget themes & Android widgets", Icons.Rounded.Widgets),
    CLOCK_AND_DATE("Clock and Date", "Time, date format, fonts, spacing, alignment", Icons.Rounded.Schedule),
    WEATHER("Weather", "Netrokona, Bangladesh (°C) & forecast options", Icons.Rounded.WbSunny),
    GLASS_EFFECTS("Glass Effects", "Blur intensity, tint, borders, shadows", Icons.Rounded.BlurOn),
    PERFORMANCE("Performance", "Animations, reduced motion, cache, sync", Icons.Rounded.Speed),
    BACKUP_RESTORE("Backup & Restore", "Export or restore launcher settings JSON", Icons.Rounded.SettingsBackupRestore, false),
    ADVANCED("Advanced Settings", "Hidden vault, permissions, licenses, reset", Icons.Rounded.SettingsApplications, false)
}

fun resetCategoryToDefault(current: LauncherSettings, section: SettingsSection): LauncherSettings {
    val d = LauncherSettings()
    return when (section) {
        SettingsSection.HOME_SCREEN -> current.copy(
            gridColumns = d.gridColumns,
            gridRows = d.gridRows,
            homeIconSizeDp = d.homeIconSizeDp,
            homeLabelSizeSp = d.homeLabelSizeSp,
            showHomeLabels = d.showHomeLabels,
            homeHorizontalSpacingDp = d.homeHorizontalSpacingDp,
            homeVerticalSpacingDp = d.homeVerticalSpacingDp,
            showHomeSearchBar = d.showHomeSearchBar,
            pageIndicatorStyle = d.pageIndicatorStyle,
            dockEnabled = d.dockEnabled,
            dockIconCount = d.dockIconCount,
            dockTransparent = d.dockTransparent,
            dockBackgroundAlpha = d.dockBackgroundAlpha
        )
        SettingsSection.APP_LIST -> current.copy(
            drawerColumns = d.drawerColumns,
            drawerIconSizeDp = d.drawerIconSizeDp,
            drawerLabelSizeSp = d.drawerLabelSizeSp,
            showDrawerLabels = d.showDrawerLabels,
            drawerVerticalSpacingDp = d.drawerVerticalSpacingDp,
            drawerHorizontalSpacingDp = d.drawerHorizontalSpacingDp,
            drawerItemHeightDp = d.drawerItemHeightDp,
            drawerItemPaddingDp = d.drawerItemPaddingDp,
            drawerSortMode = d.drawerSortMode,
            drawerShowCategories = d.drawerShowCategories,
            drawerBackgroundAlpha = d.drawerBackgroundAlpha,
            drawerUseSystemTheme = d.drawerUseSystemTheme,
            drawerBgStyle = d.drawerBgStyle,
            drawerBgColorHex = d.drawerBgColorHex,
            drawerBgSecondaryColorHex = d.drawerBgSecondaryColorHex,
            drawerBgGradientAngle = d.drawerBgGradientAngle,
            drawerBgOpacity = d.drawerBgOpacity,
            drawerBlurIntensityDp = d.drawerBlurIntensityDp,
            drawerGlassEffect = d.drawerGlassEffect,
            drawerBgDim = d.drawerBgDim,
            drawerCornerRadiusDp = d.drawerCornerRadiusDp,
            drawerCustomWallpaperPath = null,
            drawerAnimatedBackdrop = d.drawerAnimatedBackdrop
        )
        SettingsSection.GESTURES -> current.copy(
            doubleTapToSleep = d.doubleTapToSleep,
            homeSingleTapAction = d.homeSingleTapAction,
            homeDoubleTapAction = d.homeDoubleTapAction,
            homeLongPressAction = d.homeLongPressAction,
            swipeUpAction = d.swipeUpAction,
            swipeDownAction = d.swipeDownAction,
            homeSwipeLeftAction = d.homeSwipeLeftAction,
            homeSwipeRightAction = d.homeSwipeRightAction,
            homeTwoFingerSwipeUpAction = d.homeTwoFingerSwipeUpAction,
            homeTwoFingerSwipeDownAction = d.homeTwoFingerSwipeDownAction,
            homeTwoFingerTapAction = d.homeTwoFingerTapAction,
            drawerSwipeUpAction = d.drawerSwipeUpAction,
            drawerSwipeDownAction = d.drawerSwipeDownAction,
            drawerSwipeLeftAction = d.drawerSwipeLeftAction,
            drawerSwipeRightAction = d.drawerSwipeRightAction,
            drawerLongPressAction = d.drawerLongPressAction,
            drawerDoubleTapAction = d.drawerDoubleTapAction,
            gestureLaunchAppKey = null
        )
        SettingsSection.APP_SEARCH -> current.copy(
            searchBarBgColorHex = d.searchBarBgColorHex,
            searchBarUseThemeBg = d.searchBarUseThemeBg,
            searchBarAlpha = d.searchBarAlpha,
            searchBarBlurDp = d.searchBarBlurDp,
            searchBarCornerRadiusDp = d.searchBarCornerRadiusDp,
            searchBarHeightDp = d.searchBarHeightDp,
            searchBarWidthFraction = d.searchBarWidthFraction,
            searchBarPosition = d.searchBarPosition,
            searchIconStyle = d.searchIconStyle,
            searchTextSizeSp = d.searchTextSizeSp,
            searchTextColorHex = d.searchTextColorHex,
            searchUseAutoTextColor = d.searchUseAutoTextColor,
            searchPlaceholderText = d.searchPlaceholderText,
            searchShowClearButton = d.searchShowClearButton,
            searchAnimationEnabled = d.searchAnimationEnabled,
            searchResultBgAlpha = d.searchResultBgAlpha,
            searchResultIconSizeDp = d.searchResultIconSizeDp,
            searchResultSpacingDp = d.searchResultSpacingDp
        )
        SettingsSection.THEMES -> current.copy(
            selectedTheme = d.selectedTheme,
            themeMode = d.themeMode,
            accentPreset = d.accentPreset,
            customAccentHex = d.customAccentHex,
            useCustomAccent = d.useCustomAccent,
            iconShape = d.iconShape
        )
        SettingsSection.WIDGETS -> current.copy(
            widgetThemeStyle = d.widgetThemeStyle,
            clockEnabled = d.clockEnabled,
            weatherEnabled = d.weatherEnabled
        )
        SettingsSection.CLOCK_AND_DATE -> current.copy(
            clockStyle = d.clockStyle,
            clock24Hour = d.clock24Hour,
            clockShowSeconds = d.clockShowSeconds,
            clockFont = d.clockFont,
            clockFontSizeSp = d.clockFontSizeSp,
            clockFontWeight = d.clockFontWeight,
            clockAlignment = d.clockAlignment,
            clockSpacingDp = d.clockSpacingDp,
            clockShowDate = d.clockShowDate,
            clockShowWeekday = d.clockShowWeekday,
            clockShowMonth = d.clockShowMonth,
            clockDateFormat = d.clockDateFormat,
            clockDateColorHex = d.clockDateColorHex,
            clockDateUseThemeColor = d.clockDateUseThemeColor,
            clockDateFontSizeSp = d.clockDateFontSizeSp,
            clockDateAlignment = d.clockDateAlignment,
            clockDateSpacingDp = d.clockDateSpacingDp,
            clockTimePosition = d.clockTimePosition,
            clockDatePosition = d.clockDatePosition,
            clockVerticalAlignment = d.clockVerticalAlignment,
            clockWidgetWidthFraction = d.clockWidgetWidthFraction,
            clockWidgetHeightDp = d.clockWidgetHeightDp,
            clockInternalPaddingDp = d.clockInternalPaddingDp,
            clockBackgroundAlpha = d.clockBackgroundAlpha,
            clockBgColorHex = d.clockBgColorHex,
            clockUseThemeBg = d.clockUseThemeBg,
            clockCornerRadiusDp = d.clockCornerRadiusDp,
            clockBlurDp = d.clockBlurDp,
            clockColorHex = d.clockColorHex,
            clockUseThemeColor = d.clockUseThemeColor
        )
        SettingsSection.WEATHER -> current.copy(
            weatherEnabled = d.weatherEnabled,
            weatherSize = d.weatherSize,
            weatherShowHumidity = d.weatherShowHumidity,
            weatherShowWind = d.weatherShowWind,
            weatherShowForecast = d.weatherShowForecast,
            weatherBackgroundAlpha = d.weatherBackgroundAlpha,
            weatherColorHex = d.weatherColorHex
        )
        SettingsSection.GLASS_EFFECTS -> current.copy(
            glassEnabled = d.glassEnabled,
            transparencyAlpha = d.transparencyAlpha,
            glassBlurDp = d.glassBlurDp,
            glassTintHex = d.glassTintHex,
            glassUseThemeTint = d.glassUseThemeTint,
            glassBorderOpacity = d.glassBorderOpacity,
            glassHighlightIntensity = d.glassHighlightIntensity,
            glassShadowIntensity = d.glassShadowIntensity,
            glassCornerRadiusDp = d.glassCornerRadiusDp,
            glassVariant = d.glassVariant,
            glassLowPowerFallback = d.glassLowPowerFallback
        )
        SettingsSection.PERFORMANCE -> current.copy(
            animationsEnabled = d.animationsEnabled,
            reducedMotion = d.reducedMotion,
            glassLowPowerFallback = d.glassLowPowerFallback,
            backgroundWeatherRefresh = d.backgroundWeatherRefresh
        )
        SettingsSection.BACKUP_RESTORE -> current
        SettingsSection.ADVANCED -> LauncherSettings(onboardingCompleted = current.onboardingCompleted)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    allApps: List<InstalledApp>,
    weatherState: WeatherState,
    initialSection: SettingsSection? = null,
    cacheSizeKb: Int,
    onReplaceSettings: (LauncherSettings) -> Unit,
    onSaveDrawerWallpaperUri: suspend (Uri) -> String?,
    onOpenHiddenApps: () -> Unit,
    onOpenWallpaperCustomizer: () -> Unit,
    onOpenWidgetsCustomizer: () -> Unit,
    onRefreshWeather: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onRequestAccessibilityExplanation: () -> Unit,
    onClearCache: () -> Unit,
    onRelaunchOnboarding: () -> Unit,
    onExportBackup: suspend (Uri) -> Result<String> = {
        Result.failure(UnsupportedOperationException("Backup export is unavailable."))
    },
    onReadBackup: suspend (Uri) -> Result<ParsedBackupFile> = {
        Result.failure(UnsupportedOperationException("Backup restore is unavailable."))
    },
    onApplyRestoredSettings: suspend (LauncherSettings) -> Result<LauncherSettings> = {
        Result.success(it)
    },
    onClose: () -> Unit
) {
    var activeSection by remember(initialSection) { mutableStateOf(initialSection) }
    var draftSettings by remember(settings) { mutableStateOf(settings) }
    var showLicenses by remember { mutableStateOf(false) }
    var showAppPicker by remember { mutableStateOf(false) }
    var showResetAllConfirm by remember { mutableStateOf(false) }
    var isBackupBusy by remember { mutableStateOf(false) }
    var backupStatus by remember { mutableStateOf<BackupStatusFeedback?>(null) }
    var pendingRestoreBackup by remember { mutableStateOf<ParsedBackupFile?>(null) }

    LaunchedEffect(activeSection) {
        // Reset any uncommitted draft edits when switching categories cleanly
        draftSettings = settings
        if (activeSection != SettingsSection.BACKUP_RESTORE) {
            backupStatus = null
            pendingRestoreBackup = null
        }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tokens = LocalAetherTokens.current
    val hasUnsavedChanges = draftSettings != settings

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isBackupBusy = true
            val result = onExportBackup(uri)
            isBackupBusy = false
            result.onSuccess { fileName ->
                val message = "Backup saved successfully as $fileName."
                backupStatus = BackupStatusFeedback(isSuccess = true, message = message)
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }.onFailure { error ->
                val message = error.message ?: "Failed to export settings backup."
                backupStatus = BackupStatusFeedback(isSuccess = false, message = message)
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isBackupBusy = true
            val result = onReadBackup(uri)
            isBackupBusy = false
            result.onSuccess { parsed ->
                pendingRestoreBackup = parsed
            }.onFailure { error ->
                val message = error.message ?: "Could not read the selected backup file."
                backupStatus = BackupStatusFeedback(isSuccess = false, message = message)
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    BackHandler {
        if (activeSection != null) {
            draftSettings = settings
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
                        if (activeSection != null) {
                            draftSettings = settings
                            activeSection = null
                        } else {
                            onClose()
                        }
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
            val section = activeSection
            if (section == null) {
                val isDefault = SystemLauncherUtils.isDefaultLauncher(context)
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()
                ) {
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

                    items(SettingsSection.entries) { entry ->
                        Surface(
                            color = tokens.cardSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    draftSettings = settings
                                    activeSection = entry
                                }
                                .testTag("settings_section_${entry.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = entry.icon,
                                    contentDescription = entry.title,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.title, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                                    Text(
                                        text = entry.subtitle,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                ) {
                    // Sticky Live Customization Preview fixed at TOP of customization categories
                    if (section.showsLivePreview) {
                        LiveCustomizationPreview(
                            section = section,
                            draftSettings = draftSettings,
                            hasUnsavedChanges = hasUnsavedChanges,
                            weatherState = weatherState,
                            onResetCategory = {
                                draftSettings = resetCategoryToDefault(draftSettings, section)
                            },
                            onCancelChanges = {
                                draftSettings = settings
                            },
                            onApplyChanges = {
                                onReplaceSettings(draftSettings)
                            }
                        )
                    }

                    // Bottom scrollable customization controls
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("settings_controls_list")
                    ) {
                        val editDraft: ((LauncherSettings) -> LauncherSettings) -> Unit = { transform ->
                            draftSettings = transform(draftSettings)
                        }
                        when (section) {
                            SettingsSection.HOME_SCREEN -> homeScreenSettingsItems(
                                draft = draftSettings,
                                onEditDraft = editDraft,
                                onOpenWallpaperCustomizer = onOpenWallpaperCustomizer
                            )
                            SettingsSection.APP_LIST -> appListSettingsItems(
                                draft = draftSettings,
                                onEditDraft = editDraft,
                                onSaveDrawerWallpaperUri = onSaveDrawerWallpaperUri
                            )
                            SettingsSection.GESTURES -> gesturesSettingsItems(
                                draft = draftSettings,
                                allApps = allApps,
                                onEditDraft = editDraft,
                                onRequestAccessibilityExplanation = onRequestAccessibilityExplanation,
                                onOpenTargetAppPicker = { showAppPicker = true }
                            )
                            SettingsSection.APP_SEARCH -> appSearchSettingsItems(
                                draft = draftSettings,
                                onEditDraft = editDraft
                            )
                            SettingsSection.THEMES -> themesSettingsItems(
                                draft = draftSettings,
                                onEditDraft = editDraft
                            )
                            SettingsSection.WIDGETS -> widgetsSettingsItems(
                                draft = draftSettings,
                                onEditDraft = editDraft,
                                onOpenClockAndDate = { activeSection = SettingsSection.CLOCK_AND_DATE },
                                onOpenSystemWidgetsSheet = onOpenWidgetsCustomizer
                            )
                            SettingsSection.CLOCK_AND_DATE -> clockAndDateSettingsItems(
                                draft = draftSettings,
                                onEditDraft = editDraft
                            )
                            SettingsSection.WEATHER -> weatherSettingsItems(
                                draft = draftSettings,
                                weatherState = weatherState,
                                onEditDraft = editDraft,
                                onRefreshWeather = onRefreshWeather
                            )
                            SettingsSection.GLASS_EFFECTS -> glassEffectsSettingsItems(
                                draft = draftSettings,
                                onEditDraft = editDraft
                            )
                            SettingsSection.PERFORMANCE -> performanceSettingsItems(
                                draft = draftSettings,
                                cacheSizeKb = cacheSizeKb,
                                onEditDraft = editDraft,
                                onClearCache = onClearCache
                            )
                            SettingsSection.BACKUP_RESTORE -> backupRestoreSettingsItems(
                                isBusy = isBackupBusy,
                                statusFeedback = backupStatus,
                                onExportBackupClick = {
                                    val suggested = SettingsBackupManager(context).suggestedBackupFileName()
                                    exportBackupLauncher.launch(suggested)
                                },
                                onRestoreBackupClick = {
                                    restoreBackupLauncher.launch(
                                        arrayOf("application/json", "text/plain", "*/*")
                                    )
                                }
                            )
                            SettingsSection.ADVANCED -> advancedSettingsItems(
                                onOpenHiddenApps = onOpenHiddenApps,
                                onRequestDefaultLauncher = onRequestDefaultLauncher,
                                onRelaunchOnboarding = onRelaunchOnboarding,
                                onRequestAccessibilityExplanation = onRequestAccessibilityExplanation,
                                onShowLicenses = { showLicenses = true },
                                onResetAllSettings = { showResetAllConfirm = true }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingRestoreBackup?.let { pending ->
        RestoreBackupConfirmationDialog(
            pendingBackup = pending,
            onConfirmRestore = {
                val restoredSettings = pending.envelope.settings
                if (restoredSettings == null) {
                    pendingRestoreBackup = null
                    val message = "Selected backup file does not contain valid settings."
                    backupStatus = BackupStatusFeedback(isSuccess = false, message = message)
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                } else {
                    scope.launch {
                        isBackupBusy = true
                        val applyResult = onApplyRestoredSettings(restoredSettings)
                        isBackupBusy = false
                        pendingRestoreBackup = null
                        applyResult.onSuccess { applied ->
                            draftSettings = applied
                            val message = "Settings restored successfully from ${pending.displayName}."
                            backupStatus = BackupStatusFeedback(isSuccess = true, message = message)
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }.onFailure { error ->
                            val message = error.message ?: "Failed to restore settings from backup."
                            backupStatus = BackupStatusFeedback(isSuccess = false, message = message)
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            },
            onDismiss = { pendingRestoreBackup = null }
        )
    }

    if (showAppPicker) {
        GestureTargetAppPickerDialog(
            apps = allApps,
            selectedKey = draftSettings.gestureLaunchAppKey,
            onSelectApp = { key -> draftSettings = draftSettings.copy(gestureLaunchAppKey = key) },
            onDismiss = { showAppPicker = false }
        )
    }

    if (showResetAllConfirm) {
        AlertDialog(
            onDismissRequest = { showResetAllConfirm = false },
            title = { Text("Reset All Settings?") },
            text = { Text("Restores themes, widgets, gestures, search, glass effects, and app list appearance back to AETHER defaults.") },
            confirmButton = {
                TextButton(onClick = {
                    val reset = LauncherSettings(onboardingCompleted = settings.onboardingCompleted)
                    draftSettings = reset
                    onReplaceSettings(reset)
                    showResetAllConfirm = false
                }) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetAllConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showLicenses) {
        AlertDialog(
            onDismissRequest = { showLicenses = false },
            title = { Text("Open-Source Licenses") },
            text = {
                Text(
                    "Built with Jetpack Compose, AndroidX Room, DataStore, Navigation, Biometric, Retrofit, OkHttp, Moshi, and Coil (Apache License 2.0).\n\nFonts: Space Grotesk, Plus Jakarta Sans, JetBrains Mono (SIL Open Font License).\n\nWeather: Open-Meteo.com (CC BY 4.0) for Netrokona, Bangladesh.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicenses = false }) { Text("Close") }
            }
        )
    }
}
