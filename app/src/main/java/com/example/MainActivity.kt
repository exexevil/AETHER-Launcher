package com.example

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.model.HomePlacement
import com.example.core.model.InstalledApp
import com.example.core.util.SystemLauncherUtils
import com.example.services.AetherLockAccessibilityService
import com.example.ui.apps.AppContextMenuDialog
import com.example.ui.apps.AppDrawerSheet
import com.example.ui.launcher.CustomizationSheet
import com.example.ui.launcher.HomeScreen
import com.example.ui.launcher.LauncherEffect
import com.example.ui.launcher.LauncherViewModel
import com.example.ui.onboarding.OnboardingScreen
import com.example.ui.security.HiddenAppsVaultScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsSection
import com.example.ui.theme.AetherLauncherTheme
import com.example.ui.weather.CityPickerDialog

class MainActivity : FragmentActivity() {

    private val viewModel: LauncherViewModel by viewModels()
    private val homePressTrigger = mutableStateOf(0L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            AetherLauncherTheme(
                themeMode = settings.themeMode,
                accentPreset = settings.accentPreset,
                glassEnabled = settings.glassEnabled,
                transparencyAlpha = settings.transparencyAlpha,
                reducedMotion = settings.reducedMotion
            ) {
                AetherLauncherRoot(
                    viewModel = viewModel,
                    homePressTick = homePressTrigger.value
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.widgetHostManager.startListening()
    }

    override fun onStop() {
        viewModel.widgetHostManager.stopListening()
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            homePressTrigger.value = System.currentTimeMillis()
        }
    }

    @Deprecated("Required for AppWidgetHost.startAppWidgetConfigureActivityForResult")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CONFIGURE_WIDGET) {
            val widgetId = data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1) ?: -1
            viewModel.onWidgetConfigureResult(resultCode == Activity.RESULT_OK, widgetId)
        }
    }

    fun launchWidgetConfigure(appWidgetId: Int) {
        runCatching {
            viewModel.widgetHostManager.appWidgetHost.startAppWidgetConfigureActivityForResult(
                this,
                appWidgetId,
                0,
                REQUEST_CONFIGURE_WIDGET,
                null
            )
        }.onFailure {
            viewModel.onWidgetConfigureResult(true, appWidgetId)
        }
    }

    companion object {
        private const val REQUEST_CONFIGURE_WIDGET = 9042
    }
}

private enum class ActiveOverlay {
    NONE,
    SETTINGS,
    HIDDEN_VAULT
}

@Composable
private fun AetherLauncherRoot(
    viewModel: LauncherViewModel,
    homePressTick: Long
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = LocalActivity.current as? MainActivity
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allApps by viewModel.allApps.collectAsStateWithLifecycle()
    val drawerApps by viewModel.filteredDrawerApps.collectAsStateWithLifecycle()
    val placements by viewModel.homePlacements.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val searchQuery by viewModel.drawerSearchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedDrawerCategory.collectAsStateWithLifecycle()
    val availableWidgets by viewModel.availableWidgets.collectAsStateWithLifecycle()
    val citySearchResults by viewModel.citySearchResults.collectAsStateWithLifecycle()
    val isCitySearching by viewModel.isCitySearching.collectAsStateWithLifecycle()

    val appsByKey = remember(allApps) { allApps.associateBy { it.componentKey } }

    var isDrawerOpen by remember { mutableStateOf(false) }
    var focusSearchOnOpen by remember { mutableStateOf(false) }
    var showCustomizationSheet by remember { mutableStateOf(false) }
    var activeOverlay by remember { mutableStateOf(ActiveOverlay.NONE) }
    var initialSettingsSection by remember { mutableStateOf<SettingsSection?>(null) }
    var showCityPicker by remember { mutableStateOf(false) }
    var showAccessibilityExplanation by remember { mutableStateOf(false) }
    var showDimSleepOverlay by remember { mutableStateOf(false) }

    var contextMenuTarget by remember { mutableStateOf<Pair<InstalledApp, HomePlacement?>?>(null) }
    var movingItem by remember { mutableStateOf<HomePlacement?>(null) }
    var editingWidget by remember { mutableStateOf<HomePlacement?>(null) }

    // Return to clean home screen when hardware/gesture Home is pressed
    LaunchedEffect(homePressTick) {
        if (homePressTick > 0L) {
            isDrawerOpen = false
            showCustomizationSheet = false
            activeOverlay = ActiveOverlay.NONE
            movingItem = null
            editingWidget = null
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.enableAutoWeatherLocation(granted)
    }

    val defaultLauncherIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { /* Result reflected automatically via RoleManager / PackageManager check */ }

    val widgetBindLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val widgetId = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1) ?: -1
        viewModel.onWidgetBindResult(result.resultCode == Activity.RESULT_OK, widgetId)
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is LauncherEffect.ShowMessage -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                LauncherEffect.RequestLockAccessibilityExplanation -> {
                    showAccessibilityExplanation = true
                }
                LauncherEffect.RequestLocationPermission -> {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
                LauncherEffect.OpenAppDrawer -> {
                    focusSearchOnOpen = false
                    isDrawerOpen = true
                }
                LauncherEffect.OpenSearch -> {
                    focusSearchOnOpen = true
                    isDrawerOpen = true
                }
                LauncherEffect.OpenCustomization -> {
                    showCustomizationSheet = true
                }
                LauncherEffect.OpenSettings -> {
                    initialSettingsSection = null
                    activeOverlay = ActiveOverlay.SETTINGS
                }
                is LauncherEffect.LaunchWidgetBind -> {
                    val intent = viewModel.widgetHostManager.createBindIntent(
                        effect.appWidgetId,
                        effect.providerInfo
                    )
                    widgetBindLauncher.launch(intent)
                }
                is LauncherEffect.LaunchWidgetConfigure -> {
                    activity?.launchWidgetConfigure(effect.appWidgetId)
                }
                LauncherEffect.ShowScreenOffDimFallback -> {
                    showDimSleepOverlay = true
                }
            }
        }
    }

    if (!settings.onboardingCompleted) {
        OnboardingScreen(
            settings = settings,
            onUpdateSettings = viewModel::updateSettings,
            onRequestDefaultLauncher = {
                defaultLauncherIntentLauncher.launch(
                    SystemLauncherUtils.createRequestDefaultHomeIntent(context)
                )
            },
            onComplete = {
                viewModel.updateSettings { it.copy(onboardingCompleted = true) }
            }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Home Screen (always rendered at base for instant startup)
        HomeScreen(
            settings = settings,
            appsByKey = appsByKey,
            placements = placements,
            weatherState = weatherState,
            widgetHostManager = viewModel.widgetHostManager,
            movingItem = movingItem,
            editingWidget = editingWidget,
            onStartMovingItem = { movingItem = it },
            onSelectWidgetToEdit = { editingWidget = it },
            onMoveItemToCell = viewModel::moveHomeItem,
            onResizeWidget = viewModel::resizeWidget,
            onRemoveHomeItem = viewModel::removeHomeItem,
            onLaunchApp = viewModel::launchApp,
            onOpenAppMenu = { app, placement ->
                contextMenuTarget = app to placement
            },
            onOpenSearch = {
                focusSearchOnOpen = true
                isDrawerOpen = true
            },
            onOpenDrawer = {
                focusSearchOnOpen = false
                isDrawerOpen = true
            },
            onOpenCustomization = { showCustomizationSheet = true },
            onOpenSettings = {
                initialSettingsSection = null
                activeOverlay = ActiveOverlay.SETTINGS
            },
            onDoubleTapEmpty = viewModel::handleDoubleTapEmptyArea,
            onGestureAction = viewModel::triggerGestureAction,
            onRefreshWeather = { viewModel.refreshWeatherIfEnabled(force = true) },
            onOpenCityPicker = { showCityPicker = true },
            onOpenClockCustomization = {
                initialSettingsSection = SettingsSection.WIDGETS
                activeOverlay = ActiveOverlay.SETTINGS
            }
        )

        // App Drawer Overlay
        val animDuration = if (settings.animationsEnabled && !settings.reducedMotion) 240 else 0
        AnimatedVisibility(
            visible = isDrawerOpen && activeOverlay == ActiveOverlay.NONE,
            enter = slideInVertically(tween(animDuration)) { it / 3 } + fadeIn(tween(animDuration)),
            exit = slideOutVertically(tween(animDuration)) { it / 3 } + fadeOut(tween(animDuration))
        ) {
            AppDrawerSheet(
                apps = drawerApps,
                settings = settings,
                searchQuery = searchQuery,
                selectedCategory = selectedCategory,
                recentSearches = recentSearches,
                focusSearchOnOpen = focusSearchOnOpen,
                onSearchQueryChange = viewModel::setDrawerSearchQuery,
                onSubmitSearch = viewModel::submitDrawerSearch,
                onClearRecentSearches = viewModel::clearRecentSearches,
                onSelectCategory = viewModel::setDrawerCategory,
                onSelectSortMode = { mode ->
                    viewModel.updateSettings { it.copy(drawerSortMode = mode) }
                },
                onLaunchApp = { app ->
                    viewModel.launchApp(app)
                    isDrawerOpen = false
                },
                onLongPressApp = { app ->
                    contextMenuTarget = app to null
                },
                onOpenSettings = {
                    initialSettingsSection = null
                    activeOverlay = ActiveOverlay.SETTINGS
                },
                onClose = {
                    isDrawerOpen = false
                    viewModel.setDrawerSearchQuery("")
                }
            )
        }

        // Settings Screen Overlay
        AnimatedVisibility(
            visible = activeOverlay == ActiveOverlay.SETTINGS,
            enter = fadeIn(tween(animDuration)),
            exit = fadeOut(tween(animDuration))
        ) {
            SettingsScreen(
                settings = settings,
                initialSection = initialSettingsSection,
                cacheSizeKb = viewModel.appRepository.getIconCacheSizeKb(),
                hasLocationPermission = viewModel.weatherRepository.hasLocationPermission(),
                onUpdateSettings = viewModel::updateSettings,
                onOpenHiddenApps = { activeOverlay = ActiveOverlay.HIDDEN_VAULT },
                onOpenWallpaperCustomizer = {
                    activeOverlay = ActiveOverlay.NONE
                    showCustomizationSheet = true
                },
                onOpenCityPicker = { showCityPicker = true },
                onRequestLocationPermission = {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                },
                onRequestDefaultLauncher = {
                    defaultLauncherIntentLauncher.launch(
                        SystemLauncherUtils.createRequestDefaultHomeIntent(context)
                    )
                },
                onRequestAccessibilityExplanation = { showAccessibilityExplanation = true },
                onClearCache = viewModel::clearLauncherCaches,
                onRelaunchOnboarding = {
                    activeOverlay = ActiveOverlay.NONE
                    viewModel.updateSettings { it.copy(onboardingCompleted = false) }
                },
                onClose = { activeOverlay = ActiveOverlay.NONE }
            )
        }

        // Hidden Apps Biometric/PIN Vault Overlay
        AnimatedVisibility(
            visible = activeOverlay == ActiveOverlay.HIDDEN_VAULT,
            enter = fadeIn(tween(animDuration)),
            exit = fadeOut(tween(animDuration))
        ) {
            HiddenAppsVaultScreen(
                allApps = allApps,
                settings = settings,
                securityManager = viewModel.securityManager,
                onToggleHidden = viewModel::setAppHidden,
                onUpdateSettings = viewModel::updateSettings,
                onLaunchApp = { app ->
                    viewModel.launchApp(app)
                    activeOverlay = ActiveOverlay.NONE
                },
                onBack = { activeOverlay = ActiveOverlay.SETTINGS }
            )
        }

        // Screen-dim fallback when accessibility lock is unavailable
        if (showDimSleepOverlay) {
            BackHandler { showDimSleepOverlay = false }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable { showDimSleepOverlay = false }
            ) {
                Text(
                    text = "Tap anywhere to wake AETHER",
                    color = Color.White.copy(alpha = 0.25f),
                    fontSize = 12.sp
                )
            }
        }
    }

    // Long-press Home Customization Sheet
    if (showCustomizationSheet) {
        CustomizationSheet(
            settings = settings,
            availableWidgets = availableWidgets,
            onLoadWidgets = viewModel::loadAvailableWidgets,
            onAddAndroidWidget = viewModel::startAddAndroidWidget,
            onUpdateSettings = viewModel::updateSettings,
            onPickCustomWallpaper = viewModel::applyCustomWallpaper,
            onOpenFullSettings = {
                initialSettingsSection = null
                activeOverlay = ActiveOverlay.SETTINGS
            },
            onDismiss = { showCustomizationSheet = false }
        )
    }

    // Long-press App Context Menu
    contextMenuTarget?.let { (app, placement) ->
        AppContextMenuDialog(
            app = app,
            homePlacement = placement,
            iconShape = settings.iconShape,
            onOpen = {
                viewModel.launchApp(app)
                isDrawerOpen = false
            },
            onAppInfo = { viewModel.appRepository.openAppInfo(app) },
            onUninstall = { viewModel.appRepository.uninstallApp(app) },
            onShare = { viewModel.appRepository.shareApp(app) },
            onAddToHome = {
                viewModel.addAppToHome(app)
                isDrawerOpen = false
            },
            onAddToDock = {
                viewModel.addAppToDock(app)
                isDrawerOpen = false
            },
            onMoveOnHome = {
                if (placement != null) {
                    movingItem = placement
                }
            },
            onRemoveFromHome = {
                if (placement != null) {
                    viewModel.removeHomeItem(placement)
                }
            },
            onHideApp = { viewModel.setAppHidden(app, true) },
            onRenameApp = { newName -> viewModel.renameApp(app, newName) },
            onSaveCustomIcon = { uri, scale, ox, oy ->
                viewModel.saveCustomAppIcon(app, uri, scale, ox, oy)
            },
            onUpdateCustomIconTransform = { scale, ox, oy ->
                viewModel.updateCustomAppIconTransform(app, scale, ox, oy)
            },
            onResetCustomIcon = { viewModel.resetCustomAppIcon(app) },
            onDismiss = { contextMenuTarget = null }
        )
    }

    // Weather City Picker
    if (showCityPicker) {
        CityPickerDialog(
            currentCity = settings.weatherCityName,
            isAutoLocation = settings.weatherAutoLocation,
            searchResults = citySearchResults,
            isSearching = isCitySearching,
            onSearchCity = viewModel::searchCities,
            onSelectCity = viewModel::selectManualCity,
            onUseAutoLocation = {
                if (viewModel.weatherRepository.hasLocationPermission()) {
                    viewModel.enableAutoWeatherLocation(true)
                } else {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            },
            onDismiss = { showCityPicker = false }
        )
    }

    // Double Tap to Sleep Accessibility Explanation Dialog
    if (showAccessibilityExplanation) {
        AlertDialog(
            onDismissRequest = { showAccessibilityExplanation = false },
            title = { Text("Enable Double Tap to Sleep") },
            text = {
                Text(
                    "To lock your screen when you double-tap an empty area on the home screen, Android requires enabling the AETHER Screen Lock accessibility service.\n\nAETHER never collects keystrokes, never reads screen text, and only performs the system screen-lock action when you double-tap empty space."
                )
            },
            confirmButton = {
                Button(onClick = {
                    showAccessibilityExplanation = false
                    AetherLockAccessibilityService.openAccessibilitySettings(context)
                }) {
                    Text("Open Accessibility Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAccessibilityExplanation = false
                    showDimSleepOverlay = true
                }) {
                    Text("Use Screen Dim")
                }
            }
        )
    }
}
