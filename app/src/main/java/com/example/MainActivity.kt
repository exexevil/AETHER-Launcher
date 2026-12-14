package com.example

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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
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
import com.example.ui.weather.NetrokonaWeatherDialog

class MainActivity : FragmentActivity() {

    private val viewModel: LauncherViewModel by viewModels()
    private val homePressTrigger = mutableStateOf(0L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            AetherLauncherTheme(settings = settings) {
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

private data class ContextMenuTarget(
    val app: InstalledApp,
    val homePlacement: HomePlacement?,
    val anchorRect: Rect?
)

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

    val appsByKey = remember(allApps) { allApps.associateBy { it.componentKey } }

    var isDrawerOpen by remember { mutableStateOf(false) }
    var focusSearchOnOpen by remember { mutableStateOf(false) }
    var showCustomizationSheet by remember { mutableStateOf(false) }
    var customizationSheetTab by remember { mutableIntStateOf(0) }
    var activeOverlay by remember { mutableStateOf(ActiveOverlay.NONE) }
    var initialSettingsSection by remember { mutableStateOf<SettingsSection?>(null) }
    var showWeatherDialog by remember { mutableStateOf(false) }
    var showAccessibilityExplanation by remember { mutableStateOf(false) }
    var showDimSleepOverlay by remember { mutableStateOf(false) }

    var contextMenuTarget by remember { mutableStateOf<ContextMenuTarget?>(null) }
    var movingItem by remember { mutableStateOf<HomePlacement?>(null) }
    var editingWidget by remember { mutableStateOf<HomePlacement?>(null) }

    LaunchedEffect(homePressTick) {
        if (homePressTick > 0L) {
            isDrawerOpen = false
            showCustomizationSheet = false
            activeOverlay = ActiveOverlay.NONE
            contextMenuTarget = null
            movingItem = null
            editingWidget = null
        }
    }

    val defaultLauncherIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { /* Reflected automatically */ }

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
                LauncherEffect.OpenAppDrawer -> {
                    focusSearchOnOpen = false
                    isDrawerOpen = true
                }
                LauncherEffect.CloseAppDrawer -> {
                    isDrawerOpen = false
                    viewModel.setDrawerSearchQuery("")
                }
                LauncherEffect.OpenSearch -> {
                    focusSearchOnOpen = true
                    isDrawerOpen = true
                }
                LauncherEffect.OpenCustomization -> {
                    customizationSheetTab = 0
                    showCustomizationSheet = true
                }
                LauncherEffect.OpenWidgets -> {
                    customizationSheetTab = 1
                    showCustomizationSheet = true
                }
                LauncherEffect.OpenWallpaperSettings -> {
                    customizationSheetTab = 2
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
        HomeScreen(
            settings = settings,
            appsByKey = appsByKey,
            placements = placements,
            weatherState = weatherState,
            widgetHostManager = viewModel.widgetHostManager,
            movingItem = movingItem,
            editingWidget = editingWidget,
            isContextMenuOpen = contextMenuTarget != null,
            onStartMovingItem = { movingItem = it },
            onSelectWidgetToEdit = { editingWidget = it },
            onMoveItemToCell = viewModel::moveHomeItem,
            onResizeWidget = viewModel::resizeWidget,
            onRemoveHomeItem = viewModel::removeHomeItem,
            onLaunchApp = viewModel::launchApp,
            onOpenAppMenu = { app, placement ->
                contextMenuTarget = ContextMenuTarget(app, placement, null)
            },
            onOpenAppMenuWithBounds = { app, placement, rect ->
                contextMenuTarget = ContextMenuTarget(app, placement, rect)
            },
            onOpenSearch = {
                focusSearchOnOpen = true
                isDrawerOpen = true
            },
            onOpenDrawer = {
                focusSearchOnOpen = false
                isDrawerOpen = true
            },
            onOpenCustomization = {
                customizationSheetTab = 0
                showCustomizationSheet = true
            },
            onOpenSettings = {
                initialSettingsSection = null
                activeOverlay = ActiveOverlay.SETTINGS
            },
            onDoubleTapEmpty = viewModel::handleDoubleTapEmptyArea,
            onGestureAction = { action -> viewModel.triggerGestureAction(action, fromDrawer = false) },
            onRefreshWeather = { viewModel.refreshWeatherIfEnabled(force = true) },
            onOpenWeatherDialog = { showWeatherDialog = true },
            onOpenClockCustomization = {
                initialSettingsSection = SettingsSection.CLOCK_AND_DATE
                activeOverlay = ActiveOverlay.SETTINGS
            }
        )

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
                isContextMenuOpen = contextMenuTarget != null,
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
                    contextMenuTarget = ContextMenuTarget(app, null, null)
                },
                onLongPressAppWithBounds = { app, rect ->
                    contextMenuTarget = ContextMenuTarget(app, null, rect)
                },
                onOpenSettings = {
                    initialSettingsSection = null
                    activeOverlay = ActiveOverlay.SETTINGS
                },
                onGestureAction = { action -> viewModel.triggerGestureAction(action, fromDrawer = true) },
                onClose = {
                    isDrawerOpen = false
                    viewModel.setDrawerSearchQuery("")
                }
            )
        }

        AnimatedVisibility(
            visible = activeOverlay == ActiveOverlay.SETTINGS,
            enter = fadeIn(tween(animDuration)),
            exit = fadeOut(tween(animDuration))
        ) {
            SettingsScreen(
                settings = settings,
                allApps = allApps,
                weatherState = weatherState,
                initialSection = initialSettingsSection,
                cacheSizeKb = viewModel.appRepository.getIconCacheSizeKb(),
                onReplaceSettings = { next ->
                    viewModel.replaceSettings(next)
                    Toast.makeText(context, "Customization applied", Toast.LENGTH_SHORT).show()
                },
                onSaveDrawerWallpaperUri = viewModel::saveDrawerWallpaperFile,
                onOpenHiddenApps = { activeOverlay = ActiveOverlay.HIDDEN_VAULT },
                onOpenWallpaperCustomizer = {
                    activeOverlay = ActiveOverlay.NONE
                    customizationSheetTab = 2
                    showCustomizationSheet = true
                },
                onOpenWidgetsCustomizer = {
                    activeOverlay = ActiveOverlay.NONE
                    customizationSheetTab = 1
                    showCustomizationSheet = true
                },
                onRefreshWeather = { viewModel.refreshWeatherIfEnabled(force = true) },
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
                onExportBackup = viewModel::exportSettingsBackup,
                onReadBackup = viewModel::readSettingsBackup,
                onApplyRestoredSettings = viewModel::applyRestoredSettings,
                onClose = { activeOverlay = ActiveOverlay.NONE }
            )
        }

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
        contextMenuTarget?.let { target ->
            val app = target.app
            val placement = target.homePlacement
            val isFavoriteInDock = placements.any {
                it.isDock && it.packageName == app.packageName && it.activityName == app.activityName
            }
            AppContextMenuDialog(
                app = app,
                homePlacement = placement,
                anchorRect = target.anchorRect,
                isFavoriteInDock = isFavoriteInDock,
                reducedMotion = settings.reducedMotion,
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
                onRemoveFromDock = { viewModel.removeAppFromDock(app) },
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
    }

    if (showCustomizationSheet) {
        CustomizationSheet(
            settings = settings,
            initialTab = customizationSheetTab,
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

    if (showWeatherDialog) {
        NetrokonaWeatherDialog(
            weather = weatherState,
            onRefresh = { viewModel.refreshWeatherIfEnabled(force = true) },
            onOpenWeatherSettings = {
                showWeatherDialog = false
                initialSettingsSection = SettingsSection.WEATHER
                activeOverlay = ActiveOverlay.SETTINGS
            },
            onDismiss = { showWeatherDialog = false }
        )
    }

    if (showAccessibilityExplanation) {
        AlertDialog(
            onDismissRequest = { showAccessibilityExplanation = false },
            title = { Text("Enable AETHER Accessibility") },
            text = {
                Text(
                    "To lock your screen or open Recent Apps via launcher gestures, Android requires enabling the AETHER Screen Lock accessibility service.\n\nAETHER never collects keystrokes, never reads screen text, and only runs the system action when you trigger your configured gesture."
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
