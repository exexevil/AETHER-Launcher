package com.example.ui.launcher

import android.appwidget.AppWidgetHostView
import android.graphics.BitmapFactory
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.apps.AppRepository
import com.example.core.model.BuiltInWallpaper
import com.example.core.model.GestureAction
import com.example.core.model.HomeItemType
import com.example.core.model.HomePlacement
import com.example.core.model.InstalledApp
import com.example.core.model.LauncherSettings
import com.example.core.model.PageIndicatorStyle
import com.example.core.model.WeatherState
import com.example.core.model.WeatherWidgetSize
import com.example.ui.apps.LauncherSearchBar
import com.example.ui.components.AppIconTile
import com.example.ui.components.aetherGlass
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.widgets.AetherWidgetHostManager
import com.example.widgets.BuiltInClockWidget
import com.example.widgets.BuiltInWeatherWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    settings: LauncherSettings,
    appsByKey: Map<String, InstalledApp>,
    placements: List<HomePlacement>,
    weatherState: WeatherState,
    widgetHostManager: AetherWidgetHostManager,
    movingItem: HomePlacement?,
    editingWidget: HomePlacement?,
    isContextMenuOpen: Boolean = false,
    onStartMovingItem: (HomePlacement?) -> Unit,
    onSelectWidgetToEdit: (HomePlacement?) -> Unit,
    onMoveItemToCell: (HomePlacement, Int, Int, Int, Boolean, Int) -> Unit,
    onResizeWidget: (HomePlacement, Int, Int, Int, Int) -> Unit,
    onRemoveHomeItem: (HomePlacement) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenAppMenu: (InstalledApp, HomePlacement) -> Unit = { _, _ -> },
    onOpenAppMenuWithBounds: ((InstalledApp, HomePlacement, Rect?) -> Unit)? = null,
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenCustomization: () -> Unit,
    onOpenSettings: () -> Unit,
    onDoubleTapEmpty: () -> Unit,
    onGestureAction: (GestureAction) -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenWeatherDialog: () -> Unit,
    onOpenClockCustomization: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    val scope = rememberCoroutineScope()
    val pageCount = remember(placements) {
        val maxOccupiedPage = placements.filterNot { it.isDock }.maxOfOrNull { it.page } ?: 0
        maxOf(2, maxOccupiedPage + 2).coerceAtMost(5)
    }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })

    val dockItems = remember(placements) {
        placements.filter { it.isDock }.associateBy { it.dockIndex }
    }

    val dispatchDoubleTap: () -> Unit = {
        if (settings.homeDoubleTapAction == GestureAction.LOCK_SCREEN) {
            onDoubleTapEmpty()
        } else {
            onGestureAction(settings.homeDoubleTapAction)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_root")
    ) {
        // Wallpaper Layer (Home Screen ONLY)
        WallpaperBackdrop(settings = settings)

        var verticalDragTotal by remember { mutableFloatStateOf(0f) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
                // Multi-touch (Two-Finger Tap / Swipe Up / Swipe Down)
                .pointerInput(
                    isContextMenuOpen,
                    settings.homeTwoFingerTapAction,
                    settings.homeTwoFingerSwipeUpAction,
                    settings.homeTwoFingerSwipeDownAction
                ) {
                    if (isContextMenuOpen) return@pointerInput
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var twoFingersActive = false
                        var startCenterY = 0f
                        var lastCenterY = 0f
                        var startTime = 0L
                        var maxTravel = 0f
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val pressed = event.changes.filter { it.pressed }
                            if (pressed.size == 2) {
                                val cy = (pressed[0].position.y + pressed[1].position.y) / 2f
                                if (!twoFingersActive) {
                                    twoFingersActive = true
                                    startCenterY = cy
                                    lastCenterY = cy
                                    startTime = System.currentTimeMillis()
                                    maxTravel = 0f
                                } else {
                                    lastCenterY = cy
                                    maxTravel = maxOf(maxTravel, abs(cy - startCenterY))
                                }
                                pressed.forEach { it.consume() }
                            } else if (twoFingersActive && pressed.isEmpty()) {
                                val dy = lastCenterY - startCenterY
                                val elapsed = System.currentTimeMillis() - startTime
                                when {
                                    dy < -80f -> onGestureAction(settings.homeTwoFingerSwipeUpAction)
                                    dy > 80f -> onGestureAction(settings.homeTwoFingerSwipeDownAction)
                                    maxTravel < 28f && elapsed < 380L -> onGestureAction(settings.homeTwoFingerTapAction)
                                }
                                break
                            } else if (pressed.isEmpty()) {
                                break
                            }
                        }
                    }
                }
                // Boundary horizontal edge swipes (Swipe Left / Swipe Right when pager is at boundary)
                .pointerInput(
                    isContextMenuOpen,
                    settings.homeSwipeLeftAction,
                    settings.homeSwipeRightAction,
                    pagerState.currentPage,
                    pageCount
                ) {
                    if (isContextMenuOpen) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var dxTotal = 0f
                        var dyTotal = 0f
                        var lastX = down.position.x
                        var lastY = down.position.y
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Final)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                if (abs(dxTotal) > 110f && abs(dxTotal) > abs(dyTotal) * 1.4f) {
                                    if (dxTotal < 0f && pagerState.currentPage >= pageCount - 1) {
                                        onGestureAction(settings.homeSwipeLeftAction)
                                    } else if (dxTotal > 0f && pagerState.currentPage == 0) {
                                        onGestureAction(settings.homeSwipeRightAction)
                                    }
                                }
                                break
                            }
                            if (!change.isConsumed) {
                                dxTotal += change.position.x - lastX
                                dyTotal += change.position.y - lastY
                            }
                            lastX = change.position.x
                            lastY = change.position.y
                        }
                    }
                }
                // Single-finger Tap / Double Tap / Long Press
                .pointerInput(
                    isContextMenuOpen,
                    settings.homeSingleTapAction,
                    settings.homeDoubleTapAction,
                    settings.homeLongPressAction
                ) {
                    if (isContextMenuOpen) return@pointerInput
                    detectTapGestures(
                        onTap = if (settings.homeSingleTapAction != GestureAction.NONE) {
                            { onGestureAction(settings.homeSingleTapAction) }
                        } else null,
                        onDoubleTap = { dispatchDoubleTap() },
                        onLongPress = { onGestureAction(settings.homeLongPressAction) }
                    )
                }
                // Single-finger Swipe Up / Swipe Down
                .pointerInput(isContextMenuOpen, settings.swipeUpAction, settings.swipeDownAction) {
                    if (isContextMenuOpen) return@pointerInput
                    detectVerticalDragGestures(
                        onDragStart = { verticalDragTotal = 0f },
                        onVerticalDrag = { _, dragAmount -> verticalDragTotal += dragAmount },
                        onDragEnd = {
                            if (verticalDragTotal < -90f) {
                                onGestureAction(settings.swipeUpAction)
                            } else if (verticalDragTotal > 90f) {
                                onGestureAction(settings.swipeDownAction)
                            }
                            verticalDragTotal = 0f
                        }
                    )
                }
        ) {
            // Active Move / Widget Resize Banner
            AnimatedVisibility(visible = movingItem != null || editingWidget != null) {
                Surface(
                    color = tokens.glassSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .border(1.dp, tokens.accent.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Rounded.OpenWith,
                                contentDescription = "Reposition mode",
                                tint = tokens.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (movingItem != null) {
                                    "Tap any grid cell or dock slot to move"
                                } else {
                                    "Adjust widget size or drag to move"
                                },
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                onStartMovingItem(null)
                                onSelectWidgetToEdit(null)
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Done editing",
                                tint = tokens.accent
                            )
                        }
                    }
                }
            }

            // Optional Home Search Pill using full Search Customization
            if (settings.showHomeSearchBar) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    LauncherSearchBar(
                        settings = settings,
                        query = "",
                        readOnly = true,
                        onReadOnlyClick = onOpenSearch,
                        trailingContent = {
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "AETHER Settings",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        modifier = Modifier.testTag("home_search_pill")
                    )
                }
            }

            // Pager Pages
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val pageItems = remember(placements, pageIndex) {
                    placements.filter { !it.isDock && it.page == pageIndex }
                }
                HomePageGrid(
                    pageIndex = pageIndex,
                    settings = settings,
                    pageItems = pageItems,
                    appsByKey = appsByKey,
                    weatherState = weatherState,
                    widgetHostManager = widgetHostManager,
                    movingItem = movingItem,
                    editingWidget = editingWidget,
                    onTapEmptyCell = { x, y ->
                        if (movingItem != null) {
                            onMoveItemToCell(movingItem, pageIndex, x, y, false, -1)
                            onStartMovingItem(null)
                        } else if (editingWidget != null) {
                            onSelectWidgetToEdit(null)
                        } else if (settings.homeSingleTapAction != GestureAction.NONE) {
                            onGestureAction(settings.homeSingleTapAction)
                        }
                    },
                    onDropToAdjacentPage = { delta ->
                        val nextPage = (pageIndex + delta).coerceIn(0, pageCount - 1)
                        scope.launch { pagerState.animateScrollToPage(nextPage) }
                    },
                    onLaunchApp = onLaunchApp,
                    onOpenAppMenu = onOpenAppMenu,
                    onOpenAppMenuWithBounds = onOpenAppMenuWithBounds,
                    onStartMovingItem = onStartMovingItem,
                    onSelectWidgetToEdit = onSelectWidgetToEdit,
                    onResizeWidget = onResizeWidget,
                    onRemoveHomeItem = onRemoveHomeItem,
                    onRefreshWeather = onRefreshWeather,
                    onOpenWeatherDialog = onOpenWeatherDialog,
                    onOpenClockCustomization = onOpenClockCustomization
                )
            }

            // Page Indicators
            if (settings.pageIndicatorStyle != PageIndicatorStyle.NONE) {
                PageIndicatorBar(
                    currentPage = pagerState.currentPage,
                    pageCount = pageCount,
                    style = settings.pageIndicatorStyle,
                    accent = tokens.accent
                )
            }

            // Dock
            if (settings.dockEnabled) {
                HomeDock(
                    settings = settings,
                    dockItems = dockItems,
                    appsByKey = appsByKey,
                    movingItem = movingItem,
                    onTapDockSlot = { index ->
                        if (movingItem != null && movingItem.type == HomeItemType.APP) {
                            onMoveItemToCell(movingItem, 0, index, 0, true, index)
                            onStartMovingItem(null)
                        }
                    },
                    onLaunchApp = onLaunchApp,
                    onOpenAppMenu = onOpenAppMenu,
                    onOpenAppMenuWithBounds = onOpenAppMenuWithBounds,
                    onOpenDrawer = onOpenDrawer
                )
            }
        }
    }
}

@Composable
private fun WallpaperBackdrop(settings: LauncherSettings) {
    val tokens = LocalAetherTokens.current
    val blurMod = if (
        settings.wallpaperBlurEnabled &&
        !settings.glassLowPowerFallback &&
        !settings.reducedMotion &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    ) {
        Modifier.blur(18.dp)
    } else {
        Modifier
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (settings.wallpaperSource) {
            BuiltInWallpaper.SYSTEM_LIVE -> {
                // Transparent so Android system live/static wallpaper shows through
            }
            BuiltInWallpaper.AURORA_GLASS -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_aurora_glass_1797232582867),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().then(blurMod)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    tokens.backgroundGradientStart.copy(alpha = 0.25f),
                                    tokens.backgroundGradientEnd.copy(alpha = 0.20f)
                                )
                            )
                        )
                )
            }
            BuiltInWallpaper.NEBULA_MINIMAL -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_nebula_minimal_1797232584724),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().then(blurMod)
                )
            }
            BuiltInWallpaper.CUSTOM_PHOTO -> {
                val bmp by produceState<ImageBitmap?>(initialValue = null, settings.customWallpaperPath) {
                    val path = settings.customWallpaperPath
                    value = if (path != null) {
                        withContext(Dispatchers.IO) { AppRepository.decodeSampledImageBitmap(path, 1600) }
                    } else {
                        null
                    }
                }
                if (bmp != null) {
                    Image(
                        bitmap = bmp!!,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = settings.wallpaperCropScale
                                scaleY = settings.wallpaperCropScale
                                translationX = settings.wallpaperOffsetX * size.width * 0.35f
                                translationY = settings.wallpaperOffsetY * size.height * 0.35f
                            }
                            .then(blurMod)
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_aurora_glass_1797232582867),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        if (settings.wallpaperDim > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = settings.wallpaperDim.coerceIn(0f, 0.7f)))
            )
        }
    }
}

@Composable
private fun HomePageGrid(
    pageIndex: Int,
    settings: LauncherSettings,
    pageItems: List<HomePlacement>,
    appsByKey: Map<String, InstalledApp>,
    weatherState: WeatherState,
    widgetHostManager: AetherWidgetHostManager,
    movingItem: HomePlacement?,
    editingWidget: HomePlacement?,
    onTapEmptyCell: (Int, Int) -> Unit,
    onDropToAdjacentPage: (Int) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenAppMenu: (InstalledApp, HomePlacement) -> Unit,
    onOpenAppMenuWithBounds: ((InstalledApp, HomePlacement, Rect?) -> Unit)? = null,
    onStartMovingItem: (HomePlacement?) -> Unit,
    onSelectWidgetToEdit: (HomePlacement?) -> Unit,
    onResizeWidget: (HomePlacement, Int, Int, Int, Int) -> Unit,
    onRemoveHomeItem: (HomePlacement) -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenWeatherDialog: () -> Unit,
    onOpenClockCustomization: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    val density = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        if (pageIndex == 0 && (settings.clockEnabled || settings.weatherEnabled)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                if (settings.clockEnabled) {
                    BuiltInClockWidget(
                        settings = settings,
                        weather = weatherState,
                        onRefreshWeather = onRefreshWeather,
                        onWeatherClick = onOpenWeatherDialog,
                        onClick = onOpenClockCustomization
                    )
                }
                val showSeparateWeather = settings.weatherEnabled && (
                    !settings.clockEnabled ||
                        !settings.widgetThemeStyle.includesWeather ||
                        settings.weatherSize == WeatherWidgetSize.LARGE
                    )
                if (showSeparateWeather) {
                    BuiltInWeatherWidget(
                        weather = weatherState,
                        settings = settings,
                        onRefresh = onRefreshWeather,
                        onClick = onOpenWeatherDialog
                    )
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val cols = settings.gridColumns
            val rows = settings.gridRows
            val hSpacingPx = with(density) { settings.homeHorizontalSpacingDp.dp.toPx() }
            val vSpacingPx = with(density) { settings.homeVerticalSpacingDp.dp.toPx() }
            val totalW = with(density) { maxWidth.toPx() }
            val totalH = with(density) { maxHeight.toPx() }
            val cellW = ((totalW - hSpacingPx * (cols - 1)) / cols).coerceAtLeast(1f)
            val cellH = ((totalH - vSpacingPx * (rows - 1)) / rows).coerceAtLeast(1f)
            val cellWDp = with(density) { cellW.toDp() }
            val cellHDp = with(density) { cellH.toDp() }

            if (movingItem != null) {
                for (y in 0 until rows) {
                    for (x in 0 until cols) {
                        val leftPx = (x * (cellW + hSpacingPx)).roundToInt()
                        val topPx = (y * (cellH + vSpacingPx)).roundToInt()
                        val occupied = pageItems.any { item ->
                            x >= item.gridX && x < item.gridX + item.spanX &&
                                y >= item.gridY && y < item.gridY + item.spanY
                        }
                        Box(
                            modifier = Modifier
                                .offset { IntOffset(leftPx, topPx) }
                                .size(cellWDp, cellHDp)
                                .then(
                                    if (!occupied) {
                                        Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(tokens.accent.copy(alpha = 0.14f))
                                            .border(1.dp, tokens.accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { onTapEmptyCell(x, y) }
                        )
                    }
                }
            }

            pageItems.forEach { placement ->
                val clampedX = placement.gridX.coerceIn(0, cols - 1)
                val clampedY = placement.gridY.coerceIn(0, rows - 1)
                val spanX = placement.spanX.coerceIn(1, cols - clampedX)
                val spanY = placement.spanY.coerceIn(1, rows - clampedY)

                val leftPx = (clampedX * (cellW + hSpacingPx)).roundToInt()
                val topPx = (clampedY * (cellH + vSpacingPx)).roundToInt()
                val itemW = cellWDp * spanX + settings.homeHorizontalSpacingDp.dp * (spanX - 1)
                val itemH = cellHDp * spanY + settings.homeVerticalSpacingDp.dp * (spanY - 1)

                var dragOffset by remember(placement.id) { mutableStateOf(Offset.Zero) }
                var isDragging by remember(placement.id) { mutableStateOf(false) }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                leftPx + dragOffset.x.roundToInt(),
                                topPx + dragOffset.y.roundToInt()
                            )
                        }
                        .size(itemW, itemH)
                        .pointerInput(placement.id, movingItem?.id) {
                            if (movingItem?.id == placement.id) {
                                detectDragGestures(
                                    onDragStart = { isDragging = true },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffset += dragAmount
                                        if (leftPx + dragOffset.x < -cellW * 0.45f) {
                                            onDropToAdjacentPage(-1)
                                        } else if (leftPx + dragOffset.x + (cellW * spanX) > totalW + cellW * 0.45f) {
                                            onDropToAdjacentPage(1)
                                        }
                                    },
                                    onDragEnd = {
                                        isDragging = false
                                        val finalCenterX = leftPx + dragOffset.x + cellW / 2f
                                        val finalCenterY = topPx + dragOffset.y + cellH / 2f
                                        val targetX = (finalCenterX / (cellW + hSpacingPx)).toInt().coerceIn(0, cols - spanX)
                                        val targetY = (finalCenterY / (cellH + vSpacingPx)).toInt().coerceIn(0, rows - spanY)
                                        dragOffset = Offset.Zero
                                        onTapEmptyCell(targetX, targetY)
                                    },
                                    onDragCancel = {
                                        isDragging = false
                                        dragOffset = Offset.Zero
                                    }
                                )
                            }
                        }
                ) {
                    when (placement.type) {
                        HomeItemType.APP -> {
                            val key = "${placement.packageName}/${placement.activityName}"
                            val app = appsByKey[key]
                            if (app != null && !app.isHidden) {
                                AppIconTile(
                                    app = app,
                                    iconSize = settings.homeIconSizeDp.dp,
                                    labelSizeSp = settings.homeLabelSizeSp,
                                    showLabel = settings.showHomeLabels,
                                    iconShape = settings.iconShape,
                                    reducedMotion = settings.reducedMotion,
                                    isSelectedForMove = movingItem?.id == placement.id || isDragging,
                                    onClick = {
                                        if (movingItem != null) {
                                            onTapEmptyCell(clampedX, clampedY)
                                        } else {
                                            onLaunchApp(app)
                                        }
                                    },
                                    onLongClick = { onOpenAppMenu(app, placement) },
                                    onLongClickWithBounds = { rect ->
                                        if (onOpenAppMenuWithBounds != null) {
                                            onOpenAppMenuWithBounds(app, placement, rect)
                                        } else {
                                            onOpenAppMenu(app, placement)
                                        }
                                    }
                                )
                            }
                        }

                        HomeItemType.ANDROID_WIDGET -> {
                            val isEditingThis = editingWidget?.id == placement.id
                            val info = remember(placement.appWidgetId) {
                                widgetHostManager.getWidgetInfo(placement.appWidgetId)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .then(
                                        if (isEditingThis) {
                                            Modifier.border(2.dp, tokens.accent, RoundedCornerShape(18.dp))
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                if (info != null) {
                                    AndroidView(
                                        factory = {
                                            widgetHostManager.createHostView(placement.appWidgetId, info)
                                        },
                                        update = { hostView: AppWidgetHostView ->
                                            hostView.setOnLongClickListener {
                                                onSelectWidgetToEdit(placement)
                                                true
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Surface(
                                        color = tokens.glassSurface,
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "Widget unavailable",
                                                color = Color.White.copy(alpha = 0.7f),
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }

                                if (isEditingThis) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.45f))
                                            .padding(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.align(Alignment.TopEnd),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            SmallControlChip(
                                                icon = Icons.Rounded.DragIndicator,
                                                contentDescription = "Move widget"
                                            ) {
                                                onSelectWidgetToEdit(null)
                                                onStartMovingItem(placement)
                                            }
                                            SmallControlChip(
                                                icon = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Remove widget"
                                            ) {
                                                onSelectWidgetToEdit(null)
                                                onRemoveHomeItem(placement)
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.align(Alignment.BottomCenter),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            SmallControlChip(Icons.Rounded.Remove, "Narrower") {
                                                onResizeWidget(placement, spanX - 1, spanY, cellWDp.value.toInt(), cellHDp.value.toInt())
                                            }
                                            SmallControlChip(Icons.Rounded.Add, "Wider") {
                                                onResizeWidget(placement, spanX + 1, spanY, cellWDp.value.toInt(), cellHDp.value.toInt())
                                            }
                                            SmallControlChip(Icons.Rounded.Remove, "Shorter") {
                                                onResizeWidget(placement, spanX, spanY - 1, cellWDp.value.toInt(), cellHDp.value.toInt())
                                            }
                                            SmallControlChip(Icons.Rounded.Add, "Taller") {
                                                onResizeWidget(placement, spanX, spanY + 1, cellWDp.value.toInt(), cellHDp.value.toInt())
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallControlChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        color = Color(0xCC111827),
        shape = CircleShape,
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun PageIndicatorBar(
    currentPage: Int,
    pageCount: Int,
    style: PageIndicatorStyle,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (style) {
            PageIndicatorStyle.PILL -> {
                repeat(pageCount) { idx ->
                    val active = idx == currentPage
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(6.dp)
                            .width(if (active) 22.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) accent else Color.White.copy(alpha = 0.35f))
                    )
                }
            }
            PageIndicatorStyle.DOTS -> {
                repeat(pageCount) { idx ->
                    val active = idx == currentPage
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (active) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) Color.White else Color.White.copy(alpha = 0.35f))
                    )
                }
            }
            PageIndicatorStyle.LINE -> {
                Box(
                    modifier = Modifier
                        .width(84.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    val frac = (currentPage + 1f) / pageCount.toFloat()
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(frac)
                            .clip(CircleShape)
                            .background(accent)
                    )
                }
            }
            PageIndicatorStyle.NONE -> Unit
        }
    }
}

@Composable
private fun HomeDock(
    settings: LauncherSettings,
    dockItems: Map<Int, HomePlacement>,
    appsByKey: Map<String, InstalledApp>,
    movingItem: HomePlacement?,
    onTapDockSlot: (Int) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenAppMenu: (InstalledApp, HomePlacement) -> Unit,
    onOpenAppMenuWithBounds: ((InstalledApp, HomePlacement, Rect?) -> Unit)? = null,
    onOpenDrawer: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    val bgAlpha = if (settings.dockTransparent) 0f else settings.dockBackgroundAlpha.coerceIn(0f, 0.92f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .then(
                if (bgAlpha > 0.02f) {
                    Modifier.aetherGlass(
                        cornerRadius = 28.dp,
                        alphaOverride = bgAlpha,
                        tintOverride = tokens.cardSurface,
                        enableShadow = false
                    )
                } else {
                    Modifier.clip(RoundedCornerShape(28.dp))
                }
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (slot in 0 until settings.dockIconCount) {
                val placement = dockItems[slot]
                val key = placement?.let { "${it.packageName}/${it.activityName}" }
                val app = key?.let { appsByKey[it] }?.takeIf { !it.isHidden }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height((settings.homeIconSizeDp + 12).dp)
                        .then(
                            if (movingItem != null && movingItem.type == HomeItemType.APP) {
                                Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(tokens.accent.copy(alpha = 0.16f))
                                    .clickable { onTapDockSlot(slot) }
                            } else {
                                Modifier
                            }
                        )
                ) {
                    if (placement != null && app != null) {
                        AppIconTile(
                            app = app,
                            iconSize = settings.homeIconSizeDp.dp,
                            labelSizeSp = settings.homeLabelSizeSp,
                            showLabel = false,
                            iconShape = settings.iconShape,
                            reducedMotion = settings.reducedMotion,
                            isSelectedForMove = movingItem?.id == placement.id,
                            onClick = {
                                if (movingItem != null) {
                                    onTapDockSlot(slot)
                                } else {
                                    onLaunchApp(app)
                                }
                            },
                            onLongClick = { onOpenAppMenu(app, placement) },
                            onLongClickWithBounds = { rect ->
                                if (onOpenAppMenuWithBounds != null) {
                                    onOpenAppMenuWithBounds(app, placement, rect)
                                } else {
                                    onOpenAppMenu(app, placement)
                                }
                            }
                        )
                    } else if (movingItem != null) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Place in dock",
                            tint = tokens.accent
                        )
                    } else if (slot == settings.dockIconCount - 1 && dockItems.isEmpty()) {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = "Open App Drawer",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
