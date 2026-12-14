package com.example.ui.launcher

import android.app.Application
import android.appwidget.AppWidgetProviderInfo
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apps.AppRepository
import com.example.core.model.AppCategory
import com.example.core.model.AvailableWidgetInfo
import com.example.core.model.BuiltInWallpaper
import com.example.core.model.DrawerSortMode
import com.example.core.model.GestureAction
import com.example.core.model.HomeItemType
import com.example.core.model.HomePlacement
import com.example.core.model.InstalledApp
import com.example.core.model.LauncherSettings
import com.example.core.model.WeatherState
import com.example.core.util.SystemLauncherUtils
import com.example.data.backup.ParsedBackupFile
import com.example.data.backup.SettingsBackupManager
import com.example.data.local.AetherDatabase
import com.example.data.local.HomeItemEntity
import com.example.data.local.PreferencesRepository
import com.example.security.SecurityManager
import com.example.services.AetherLockAccessibilityService
import com.example.weather.WeatherRepository
import com.example.widgets.AetherWidgetHostManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface LauncherEffect {
    data class ShowMessage(val message: String) : LauncherEffect
    data object RequestLockAccessibilityExplanation : LauncherEffect
    data object OpenAppDrawer : LauncherEffect
    data object CloseAppDrawer : LauncherEffect
    data object OpenSearch : LauncherEffect
    data object OpenCustomization : LauncherEffect
    data object OpenWidgets : LauncherEffect
    data object OpenWallpaperSettings : LauncherEffect
    data object OpenSettings : LauncherEffect
    data class LaunchWidgetBind(val appWidgetId: Int, val providerInfo: AppWidgetProviderInfo) : LauncherEffect
    data class LaunchWidgetConfigure(val appWidgetId: Int) : LauncherEffect
    data object ShowScreenOffDimFallback : LauncherEffect
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AetherDatabase.getInstance(application)
    private val dao = database.aetherDao()
    val preferencesRepository = PreferencesRepository(application)
    val appRepository = AppRepository(application, dao)
    val weatherRepository = WeatherRepository(application, preferencesRepository)
    val widgetHostManager = AetherWidgetHostManager(application)
    val securityManager = SecurityManager(application)
    val settingsBackupManager = SettingsBackupManager(application)

    private val _effects = MutableSharedFlow<LauncherEffect>(extraBufferCapacity = 16)
    val effects = _effects.asSharedFlow()

    val settings: StateFlow<LauncherSettings> = preferencesRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, LauncherSettings())

    val allApps: StateFlow<List<InstalledApp>> = appRepository.appsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val isInitialAppsLoaded: StateFlow<Boolean> = appRepository.isInitialLoadDone

    val visibleApps: StateFlow<List<InstalledApp>> = allApps
        .map { list -> list.filterNot { it.isHidden } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val hiddenApps: StateFlow<List<InstalledApp>> = allApps
        .map { list -> list.filter { it.isHidden } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val homePlacements: StateFlow<List<HomePlacement>> = dao.observeHomeItems()
        .map { entities -> entities.map { it.toModel() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val weatherState: StateFlow<WeatherState> = weatherRepository.weatherState

    val recentSearches: StateFlow<List<String>> = preferencesRepository.recentSearchesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _drawerSearchQuery = MutableStateFlow("")
    val drawerSearchQuery: StateFlow<String> = _drawerSearchQuery.asStateFlow()

    private val _selectedDrawerCategory = MutableStateFlow(AppCategory.ALL)
    val selectedDrawerCategory: StateFlow<AppCategory> = _selectedDrawerCategory.asStateFlow()

    val filteredDrawerApps: StateFlow<List<InstalledApp>> = combine(
        visibleApps,
        settings,
        _drawerSearchQuery,
        _selectedDrawerCategory
    ) { apps, prefs, query, category ->
        val trimmed = query.trim()
        val searched = if (trimmed.isEmpty()) {
            if (prefs.drawerShowCategories && category != AppCategory.ALL) {
                apps.filter { it.category == category }
            } else {
                apps
            }
        } else {
            apps.filter { it.displayLabel.contains(trimmed, ignoreCase = true) }
        }

        when (prefs.drawerSortMode) {
            DrawerSortMode.ALPHABETICAL -> searched.sortedBy { it.displayLabel.lowercase() }
            DrawerSortMode.RECENTLY_INSTALLED -> searched.sortedByDescending { it.firstInstallTime }
            DrawerSortMode.FREQUENTLY_USED -> searched.sortedWith(
                compareByDescending<InstalledApp> { it.launchCount }.thenBy { it.displayLabel.lowercase() }
            )
            DrawerSortMode.CUSTOM -> searched.sortedWith(
                compareBy<InstalledApp> { it.customOrder }.thenBy { it.displayLabel.lowercase() }
            )
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _availableWidgets = MutableStateFlow<List<AvailableWidgetInfo>>(emptyList())
    val availableWidgets: StateFlow<List<AvailableWidgetInfo>> = _availableWidgets.asStateFlow()

    private val _pendingWidgetPlacement = MutableStateFlow<AvailableWidgetInfo?>(null)

    init {
        seedInitialHomeLayoutIfNeeded()
        refreshWeatherIfEnabled()
    }

    private fun seedInitialHomeLayoutIfNeeded() {
        viewModelScope.launch {
            val alreadySeeded = preferencesRepository.isDefaultSeedDoneFlow.first()
            if (alreadySeeded) return@launch
            val apps = appRepository.appsFlow.first { it.isNotEmpty() }
            val currentItems = dao.getAllHomeItemsOnce()
            if (currentItems.isEmpty()) {
                val seedItems = mutableListOf<HomeItemEntity>()
                val preferredKeywords = listOf("dialer", "phone", "messaging", "messages", "chrome", "browser", "camera")
                val dockApps = mutableListOf<InstalledApp>()
                for (kw in preferredKeywords) {
                    val match = apps.firstOrNull { app ->
                        (app.packageName.contains(kw, true) || app.originalLabel.contains(kw, true)) &&
                            dockApps.none { it.componentKey == app.componentKey }
                    }
                    if (match != null && dockApps.size < 4) {
                        dockApps.add(match)
                    }
                }
                for (app in apps) {
                    if (dockApps.size >= 4) break
                    if (dockApps.none { it.componentKey == app.componentKey }) {
                        dockApps.add(app)
                    }
                }
                dockApps.forEachIndexed { idx, app ->
                    seedItems.add(
                        HomeItemEntity(
                            type = HomeItemType.APP.name,
                            page = 0,
                            gridX = idx,
                            gridY = 0,
                            isDock = true,
                            dockIndex = idx,
                            packageName = app.packageName,
                            activityName = app.activityName
                        )
                    )
                }

                val homeStarterApps = apps.filter { candidate ->
                    dockApps.none { it.componentKey == candidate.componentKey }
                }.take(2)
                homeStarterApps.forEachIndexed { idx, app ->
                    seedItems.add(
                        HomeItemEntity(
                            type = HomeItemType.APP.name,
                            page = 0,
                            gridX = idx + 1,
                            gridY = 3,
                            isDock = false,
                            packageName = app.packageName,
                            activityName = app.activityName
                        )
                    )
                }
                dao.insertHomeItems(seedItems)
            }
            preferencesRepository.markDefaultSeedDone()
        }
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            preferencesRepository.updateSettings(transform)
        }
    }

    fun replaceSettings(next: LauncherSettings) {
        viewModelScope.launch {
            preferencesRepository.updateSettings { next }
        }
    }

    suspend fun exportSettingsBackup(uri: Uri): Result<String> {
        return settingsBackupManager.exportSettingsToUri(uri, settings.value)
    }

    suspend fun readSettingsBackup(uri: Uri): Result<ParsedBackupFile> {
        return settingsBackupManager.readBackupFromUri(uri)
    }

    suspend fun applyRestoredSettings(restored: LauncherSettings): Result<LauncherSettings> {
        return runCatching {
            preferencesRepository.restoreSettings(restored)
        }
    }

    fun setDrawerSearchQuery(query: String) {
        _drawerSearchQuery.value = query
    }

    fun submitDrawerSearch(query: String) {
        viewModelScope.launch {
            preferencesRepository.addRecentSearch(query)
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            preferencesRepository.clearRecentSearches()
        }
    }

    fun setDrawerCategory(category: AppCategory) {
        _selectedDrawerCategory.value = category
    }

    fun launchApp(app: InstalledApp) {
        appRepository.launchApp(app)
    }

    fun launchAppByComponentKey(componentKey: String?): Boolean {
        if (componentKey.isNullOrBlank()) return false
        val target = allApps.value.firstOrNull { it.componentKey == componentKey } ?: return false
        return appRepository.launchApp(target)
    }

    fun addAppToHome(app: InstalledApp, targetPage: Int = 0) {
        viewModelScope.launch {
            val currentPrefs = settings.value
            val currentItems = dao.getAllHomeItemsOnce().map { it.toModel() }
            var placed = false
            var page = targetPage
            while (!placed && page < 5) {
                val rStart = if (page == 0 && currentPrefs.clockEnabled) 1 else 0
                for (y in rStart until currentPrefs.gridRows) {
                    for (x in 0 until currentPrefs.gridColumns) {
                        if (!isCellOccupied(currentItems, page, x, y, excludeId = -1L)) {
                            dao.insertHomeItem(
                                HomeItemEntity(
                                    type = HomeItemType.APP.name,
                                    page = page,
                                    gridX = x,
                                    gridY = y,
                                    isDock = false,
                                    packageName = app.packageName,
                                    activityName = app.activityName
                                )
                            )
                            placed = true
                            break
                        }
                    }
                    if (placed) break
                }
                page++
            }
            if (placed) {
                _effects.tryEmit(LauncherEffect.ShowMessage("${app.displayLabel} added to home"))
            } else {
                _effects.tryEmit(LauncherEffect.ShowMessage("No empty grid space available"))
            }
        }
    }

    fun addAppToDock(app: InstalledApp) {
        viewModelScope.launch {
            val currentPrefs = settings.value
            val dockItems = dao.getAllHomeItemsOnce().filter { it.isDock }
            val alreadyPinned = dockItems.any {
                it.packageName == app.packageName && it.activityName == app.activityName
            }
            if (alreadyPinned) {
                _effects.tryEmit(LauncherEffect.ShowMessage("${app.displayLabel} is already in favorites"))
                return@launch
            }
            val usedIndices = dockItems.map { it.dockIndex }.toSet()
            val freeIndex = (0 until currentPrefs.dockIconCount).firstOrNull { it !in usedIndices }
            if (freeIndex != null) {
                dao.insertHomeItem(
                    HomeItemEntity(
                        type = HomeItemType.APP.name,
                        page = 0,
                        gridX = freeIndex,
                        gridY = 0,
                        isDock = true,
                        dockIndex = freeIndex,
                        packageName = app.packageName,
                        activityName = app.activityName
                    )
                )
                _effects.tryEmit(LauncherEffect.ShowMessage("${app.displayLabel} added to favorites"))
            } else {
                _effects.tryEmit(LauncherEffect.ShowMessage("Dock is full. Remove a dock icon first."))
            }
        }
    }

    fun removeAppFromDock(app: InstalledApp) {
        viewModelScope.launch {
            val matching = dao.getAllHomeItemsOnce().filter {
                it.isDock && it.packageName == app.packageName && it.activityName == app.activityName
            }
            matching.forEach { dao.deleteHomeItemById(it.id) }
            if (matching.isNotEmpty()) {
                _effects.tryEmit(LauncherEffect.ShowMessage("${app.displayLabel} removed from favorites"))
            }
        }
    }

    fun moveHomeItem(item: HomePlacement, targetPage: Int, targetX: Int, targetY: Int, toDock: Boolean, dockIndex: Int = -1) {
        viewModelScope.launch {
            val currentItems = dao.getAllHomeItemsOnce().map { it.toModel() }
            if (toDock) {
                val existingAtDock = currentItems.firstOrNull { it.isDock && it.dockIndex == dockIndex && it.id != item.id }
                if (existingAtDock != null) {
                    if (item.isDock) {
                        dao.updateHomeItem(existingAtDock.toEntity().copy(dockIndex = item.dockIndex, gridX = item.dockIndex))
                    } else {
                        return@launch
                    }
                }
                dao.updateHomeItem(
                    item.toEntity().copy(
                        isDock = true,
                        dockIndex = dockIndex,
                        page = 0,
                        gridX = dockIndex,
                        gridY = 0
                    )
                )
            } else {
                val prefs = settings.value
                val clampedX = targetX.coerceIn(0, (prefs.gridColumns - item.spanX).coerceAtLeast(0))
                val clampedY = targetY.coerceIn(0, (prefs.gridRows - item.spanY).coerceAtLeast(0))
                val collides = (clampedX until clampedX + item.spanX).any { cx ->
                    (clampedY until clampedY + item.spanY).any { cy ->
                        isCellOccupied(currentItems, targetPage, cx, cy, excludeId = item.id)
                    }
                }
                if (collides) {
                    if (item.spanX == 1 && item.spanY == 1) {
                        val occupant = currentItems.firstOrNull {
                            !it.isDock && it.page == targetPage && it.gridX == clampedX && it.gridY == clampedY &&
                                it.spanX == 1 && it.spanY == 1 && it.id != item.id
                        }
                        if (occupant != null && !item.isDock) {
                            dao.updateHomeItem(occupant.toEntity().copy(page = item.page, gridX = item.gridX, gridY = item.gridY))
                            dao.updateHomeItem(item.toEntity().copy(isDock = false, dockIndex = -1, page = targetPage, gridX = clampedX, gridY = clampedY))
                            return@launch
                        }
                    }
                    _effects.tryEmit(LauncherEffect.ShowMessage("Space occupied"))
                    return@launch
                }
                dao.updateHomeItem(
                    item.toEntity().copy(
                        isDock = false,
                        dockIndex = -1,
                        page = targetPage,
                        gridX = clampedX,
                        gridY = clampedY
                    )
                )
            }
        }
    }

    fun removeHomeItem(item: HomePlacement) {
        viewModelScope.launch {
            if (item.type == HomeItemType.ANDROID_WIDGET && item.appWidgetId > 0) {
                widgetHostManager.deleteWidgetId(item.appWidgetId)
            }
            dao.deleteHomeItemById(item.id)
        }
    }

    fun resizeWidget(item: HomePlacement, newSpanX: Int, newSpanY: Int, cellWidthDp: Int, cellHeightDp: Int) {
        viewModelScope.launch {
            val prefs = settings.value
            val clampedX = newSpanX.coerceIn(1, prefs.gridColumns - item.gridX)
            val clampedY = newSpanY.coerceIn(1, prefs.gridRows - item.gridY)
            dao.updateHomeItem(item.toEntity().copy(spanX = clampedX, spanY = clampedY))
            if (item.appWidgetId > 0) {
                widgetHostManager.updateWidgetSizeOptions(
                    appWidgetId = item.appWidgetId,
                    widthDp = clampedX * cellWidthDp,
                    heightDp = clampedY * cellHeightDp
                )
            }
        }
    }

    fun loadAvailableWidgets() {
        viewModelScope.launch {
            _availableWidgets.value = widgetHostManager.loadAvailableWidgets(settings.value.gridColumns)
        }
    }

    fun startAddAndroidWidget(info: AvailableWidgetInfo) {
        viewModelScope.launch {
            val appWidgetId = widgetHostManager.allocateWidgetId()
            _pendingWidgetPlacement.value = info
            if (widgetHostManager.bindWidgetIfAllowed(appWidgetId, info.providerInfo)) {
                onWidgetBound(appWidgetId, info.providerInfo)
            } else {
                _effects.tryEmit(LauncherEffect.LaunchWidgetBind(appWidgetId, info.providerInfo))
            }
        }
    }

    fun onWidgetBindResult(granted: Boolean, appWidgetId: Int) {
        val pending = _pendingWidgetPlacement.value
        if (!granted || appWidgetId <= 0 || pending == null) {
            if (appWidgetId > 0) widgetHostManager.deleteWidgetId(appWidgetId)
            _pendingWidgetPlacement.value = null
            _effects.tryEmit(LauncherEffect.ShowMessage("Widget permission not granted"))
            return
        }
        onWidgetBound(appWidgetId, pending.providerInfo)
    }

    private fun onWidgetBound(appWidgetId: Int, info: AppWidgetProviderInfo) {
        if (info.configure != null) {
            _effects.tryEmit(LauncherEffect.LaunchWidgetConfigure(appWidgetId))
        } else {
            finalizeWidgetPlacement(appWidgetId)
        }
    }

    fun onWidgetConfigureResult(ok: Boolean, appWidgetId: Int) {
        if (!ok) {
            if (appWidgetId > 0) widgetHostManager.deleteWidgetId(appWidgetId)
            _pendingWidgetPlacement.value = null
            return
        }
        finalizeWidgetPlacement(appWidgetId)
    }

    private fun finalizeWidgetPlacement(appWidgetId: Int) {
        viewModelScope.launch {
            val info = _pendingWidgetPlacement.value
            _pendingWidgetPlacement.value = null
            val prefs = settings.value
            val currentItems = dao.getAllHomeItemsOnce().map { it.toModel() }
            val spanX = (info?.minSpanX ?: 2).coerceIn(1, prefs.gridColumns)
            val spanY = (info?.minSpanY ?: 2).coerceIn(1, prefs.gridRows)

            var placed = false
            for (page in 0..4) {
                for (y in 0..(prefs.gridRows - spanY)) {
                    for (x in 0..(prefs.gridColumns - spanX)) {
                        val collides = (x until x + spanX).any { cx ->
                            (y until y + spanY).any { cy ->
                                isCellOccupied(currentItems, page, cx, cy, excludeId = -1L)
                            }
                        }
                        if (!collides) {
                            dao.insertHomeItem(
                                HomeItemEntity(
                                    type = HomeItemType.ANDROID_WIDGET.name,
                                    page = page,
                                    gridX = x,
                                    gridY = y,
                                    spanX = spanX,
                                    spanY = spanY,
                                    isDock = false,
                                    packageName = info?.packageName,
                                    appWidgetId = appWidgetId
                                )
                            )
                            placed = true
                            break
                        }
                    }
                    if (placed) break
                }
                if (placed) break
            }

            if (placed) {
                _effects.tryEmit(LauncherEffect.ShowMessage("Widget added to home screen"))
            } else {
                widgetHostManager.deleteWidgetId(appWidgetId)
                _effects.tryEmit(LauncherEffect.ShowMessage("No grid space available for widget"))
            }
        }
    }

    fun renameApp(app: InstalledApp, newName: String?) {
        viewModelScope.launch {
            appRepository.renameApp(app, newName)
        }
    }

    fun setAppHidden(app: InstalledApp, hidden: Boolean) {
        viewModelScope.launch {
            appRepository.setAppHidden(app, hidden)
            _effects.tryEmit(
                LauncherEffect.ShowMessage(
                    if (hidden) "${app.displayLabel} moved to Hidden Apps" else "${app.displayLabel} restored"
                )
            )
        }
    }

    fun saveCustomAppIcon(app: InstalledApp, uri: Uri, scale: Float, offsetX: Float, offsetY: Float) {
        viewModelScope.launch {
            val ok = appRepository.setCustomIcon(app, uri, scale, offsetX, offsetY)
            _effects.tryEmit(
                LauncherEffect.ShowMessage(if (ok) "Custom icon applied" else "Unable to load selected image")
            )
        }
    }

    fun updateCustomAppIconTransform(app: InstalledApp, scale: Float, offsetX: Float, offsetY: Float) {
        viewModelScope.launch {
            appRepository.updateCustomIconTransform(app, scale, offsetX, offsetY)
        }
    }

    fun resetCustomAppIcon(app: InstalledApp) {
        viewModelScope.launch {
            appRepository.resetCustomIcon(app)
            _effects.tryEmit(LauncherEffect.ShowMessage("Restored original icon"))
        }
    }

    fun applyCustomWallpaper(uri: Uri) {
        viewModelScope.launch {
            val path = appRepository.saveCustomWallpaper(uri)
            if (path != null) {
                preferencesRepository.updateSettings {
                    it.copy(
                        wallpaperSource = BuiltInWallpaper.CUSTOM_PHOTO,
                        customWallpaperPath = path,
                        wallpaperCropScale = 1.0f,
                        wallpaperOffsetX = 0f,
                        wallpaperOffsetY = 0f
                    )
                }
                _effects.tryEmit(LauncherEffect.ShowMessage("Home wallpaper applied"))
            } else {
                _effects.tryEmit(LauncherEffect.ShowMessage("Could not load selected image"))
            }
        }
    }

    suspend fun saveDrawerWallpaperFile(uri: Uri): String? {
        return appRepository.saveCustomDrawerWallpaper(uri)
    }

    fun refreshWeatherIfEnabled(force: Boolean = false) {
        viewModelScope.launch {
            val prefs = settings.value
            if (!prefs.weatherEnabled) return@launch
            if (!prefs.backgroundWeatherRefresh && !force) return@launch
            weatherRepository.refreshWeather(force = force)
        }
    }

    fun handleDoubleTapEmptyArea() {
        val prefs = settings.value
        if (!prefs.doubleTapToSleep && prefs.homeDoubleTapAction != GestureAction.LOCK_SCREEN) return
        SystemLauncherUtils.performLightHaptic(getApplication())
        if (AetherLockAccessibilityService.isServiceEnabled(getApplication())) {
            val locked = AetherLockAccessibilityService.tryLockScreen()
            if (!locked) {
                _effects.tryEmit(LauncherEffect.ShowScreenOffDimFallback)
            }
        } else {
            _effects.tryEmit(LauncherEffect.RequestLockAccessibilityExplanation)
        }
    }

    fun triggerGestureAction(action: GestureAction, fromDrawer: Boolean = false) {
        val appContext = getApplication<Application>()
        when (action) {
            GestureAction.NONE -> Unit
            GestureAction.OPEN_APP_DRAWER -> _effects.tryEmit(LauncherEffect.OpenAppDrawer)
            GestureAction.CLOSE_APP_DRAWER -> _effects.tryEmit(LauncherEffect.CloseAppDrawer)
            GestureAction.OPEN_SEARCH,
            GestureAction.OPEN_APP_SEARCH -> _effects.tryEmit(LauncherEffect.OpenSearch)
            GestureAction.OPEN_QUICK_SETTINGS -> {
                if (!SystemLauncherUtils.expandQuickSettings(appContext)) {
                    _effects.tryEmit(LauncherEffect.ShowMessage("Quick Settings panel restricted by system"))
                }
            }
            GestureAction.EXPAND_NOTIFICATIONS -> {
                if (!SystemLauncherUtils.expandNotificationShade(appContext)) {
                    _effects.tryEmit(LauncherEffect.ShowMessage("Notification shade restricted by system"))
                }
            }
            GestureAction.LOCK_SCREEN -> {
                SystemLauncherUtils.performLightHaptic(appContext)
                if (AetherLockAccessibilityService.isServiceEnabled(appContext)) {
                    if (!AetherLockAccessibilityService.tryLockScreen()) {
                        _effects.tryEmit(LauncherEffect.ShowScreenOffDimFallback)
                    }
                } else {
                    _effects.tryEmit(LauncherEffect.RequestLockAccessibilityExplanation)
                }
            }
            GestureAction.OPEN_SETTINGS -> _effects.tryEmit(LauncherEffect.OpenSettings)
            GestureAction.OPEN_RECENT_APPS -> {
                if (AetherLockAccessibilityService.isServiceEnabled(appContext)) {
                    if (!AetherLockAccessibilityService.tryOpenRecentApps()) {
                        _effects.tryEmit(LauncherEffect.ShowMessage("Unable to open Recent Apps"))
                    }
                } else {
                    _effects.tryEmit(LauncherEffect.ShowMessage("Enable AETHER Accessibility service for Recents shortcut"))
                }
            }
            GestureAction.LAUNCH_SELECTED_APP -> {
                val targetKey = settings.value.gestureLaunchAppKey
                val launched = launchAppByComponentKey(targetKey)
                if (launched && fromDrawer) {
                    _effects.tryEmit(LauncherEffect.CloseAppDrawer)
                } else if (!launched) {
                    _effects.tryEmit(LauncherEffect.ShowMessage("Select an app in Gestures settings first"))
                }
            }
            GestureAction.OPEN_WIDGETS -> _effects.tryEmit(LauncherEffect.OpenWidgets)
            GestureAction.OPEN_WALLPAPER_SETTINGS -> _effects.tryEmit(LauncherEffect.OpenWallpaperSettings)
            GestureAction.OPEN_CUSTOMIZATION -> _effects.tryEmit(LauncherEffect.OpenCustomization)
        }
    }

    fun clearLauncherCaches() {
        appRepository.clearIconCaches()
        _effects.tryEmit(LauncherEffect.ShowMessage("Icon cache cleared"))
    }

    private fun isCellOccupied(items: List<HomePlacement>, page: Int, x: Int, y: Int, excludeId: Long): Boolean {
        return items.any { item ->
            !item.isDock &&
                item.id != excludeId &&
                item.page == page &&
                x >= item.gridX && x < item.gridX + item.spanX &&
                y >= item.gridY && y < item.gridY + item.spanY
        }
    }

    private fun HomeItemEntity.toModel(): HomePlacement = HomePlacement(
        id = id,
        type = runCatching { HomeItemType.valueOf(type) }.getOrDefault(HomeItemType.APP),
        page = page,
        gridX = gridX,
        gridY = gridY,
        spanX = spanX,
        spanY = spanY,
        isDock = isDock,
        dockIndex = dockIndex,
        packageName = packageName,
        activityName = activityName,
        appWidgetId = appWidgetId
    )

    private fun HomePlacement.toEntity(): HomeItemEntity = HomeItemEntity(
        id = id,
        type = type.name,
        page = page,
        gridX = gridX,
        gridY = gridY,
        spanX = spanX,
        spanY = spanY,
        isDock = isDock,
        dockIndex = dockIndex,
        packageName = packageName,
        activityName = activityName,
        appWidgetId = appWidgetId
    )

    override fun onCleared() {
        appRepository.unregister()
        super.onCleared()
    }
}
