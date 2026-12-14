package com.example.ui.launcher

import android.appwidget.AppWidgetHostView
import android.graphics.BitmapFactory
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.core.model.BuiltInWallpaper
import com.example.core.model.GestureAction
import com.example.core.model.HomeItemType
import com.example.core.model.HomePlacement
import com.example.core.model.InstalledApp
import com.example.core.model.LauncherSettings
import com.example.core.model.PageIndicatorStyle
import com.example.core.model.WeatherState
import com.example.ui.components.AppIconTile
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.widgets.AetherWidgetHostManager
import com.example.widgets.BuiltInClockWidget
import com.example.widgets.BuiltInWeatherWidget
import kotlinx.coroutines.launch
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
    onStartMovingItem: (HomePlacement?) -> Unit,
    onSelectWidgetToEdit: (HomePlacement?) -> Unit,
    onMoveItemToCell: (HomePlacement, Int, Int, Int, Boolean, Int) -> Unit,
    onResizeWidget: (HomePlacement, Int, Int, Int, Int) -> Unit,
    onRemoveHomeItem: (HomePlacement) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenAppMenu: (InstalledApp, HomePlacement) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenCustomization: () -> Unit,
    onOpenSettings: () -> Unit,
    onDoubleTapEmpty: () -> Unit,
    onGestureAction: (GestureAction) -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenCityPicker: () -> Unit,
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

    Box(modifier = Modifier.fillMaxSize()) {
        // Wallpaper Layer
        WallpaperBackdrop(settings = settings)

        // Gesture + Content Layer
        var verticalDragTotal by remember { mutableFloatStateOf(0f) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .pointerInput(settings.doubleTapToSleep, settings.swipeUpAction, settings.swipeDownAction) {
                    detectTapGestures(
                        onDoubleTap = { onDoubleTapEmpty() },
                        onLongPress = { onOpenCustomization() }
                    )
                }
                .pointerInput(settings.swipeUpAction, settings.swipeDownAction) {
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

            // Optional Home Search Pill
            if (settings.showHomeSearchBar) {
                Surface(
                    color = tokens.glassSurface,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .height(48.dp)
                        .border(1.dp, tokens.glassBorder, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .clickable(onClick = onOpenSearch)
                        .testTag("home_search_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search apps",
                                tint = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Search apps…",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "AETHER Settings",
                                tint = Color.White.copy(alpha = 0.78f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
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
                        }
                    },
                    onDropToAdjacentPage = { delta ->
                        val nextPage = (pageIndex + delta).coerceIn(0, pageCount - 1)
                        scope.launch { pagerState.animateScrollToPage(nextPage) }
                    },
                    onLaunchApp = onLaunchApp,
                    onOpenAppMenu = onOpenAppMenu,
                    onStartMovingItem = onStartMovingItem,
                    onSelectWidgetToEdit = onSelectWidgetToEdit,
                    onResizeWidget = onResizeWidget,
                    onRemoveHomeItem = onRemoveHomeItem,
                    onRefreshWeather = onRefreshWeather,
                    onOpenCityPicker = onOpenCityPicker,
                    onOpenClockCustomization = onOpenClockCustomization,
                    onDoubleTapEmpty = onDoubleTapEmpty,
                    onLongPressEmpty = onOpenCustomization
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
                    onOpenDrawer = onOpenDrawer
                )
            }
        }
    }
}

@Composable
private fun WallpaperBackdrop(settings: LauncherSettings) {
    val blurMod = if (settings.wallpaperBlurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(18.dp)
    } else {
        Modifier
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (settings.wallpaperSource) {
            BuiltInWallpaper.SYSTEM_LIVE -> {
                // Transparent so the underlying Android system wallpaper shows through
            }
            BuiltInWallpaper.AURORA_GLASS -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_aurora_glass_1797232582867),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().then(blurMod)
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
                val bmp = remember(settings.customWallpaperPath) {
                    settings.customWallpaperPath?.let { path ->
                        runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
                    }
                }
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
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
    onStartMovingItem: (HomePlacement?) -> Unit,
    onSelectWidgetToEdit: (HomePlacement?) -> Unit,
    onResizeWidget: (HomePlacement, Int, Int, Int, Int) -> Unit,
    onRemoveHomeItem: (HomePlacement) -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onOpenClockCustomization: () -> Unit,
    onDoubleTapEmpty: () -> Unit,
    onLongPressEmpty: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    val density = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Page 0 header: built-in Clock & Weather widgets
        if (pageIndex == 0 && (settings.clockEnabled || settings.weatherEnabled)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                if (settings.clockEnabled) {
                    BuiltInClockWidget(
                        settings = settings,
                        onClick = onOpenClockCustomization
                    )
                }
                if (settings.weatherEnabled) {
                    BuiltInWeatherWidget(
                        weather = weatherState,
                        settings = settings,
                        onRefresh = onRefreshWeather,
                        onSelectCityClick = onOpenCityPicker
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

            // Interactive cell targets when moving or double-tapping empty area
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
                                if (movingItem != null && !occupied) {
                                    Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(tokens.accent.copy(alpha = 0.14f))
                                        .border(1.dp, tokens.accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                        .clickable { onTapEmptyCell(x, y) }
                                } else if (movingItem != null) {
                                    Modifier.clickable { onTapEmptyCell(x, y) }
                                } else {
                                    Modifier.pointerInput(x, y) {
                                        detectTapGestures(
                                            onDoubleTap = { onDoubleTapEmpty() },
                                            onLongPress = { onLongPressEmpty() }
                                        )
                                    }
                                }
                            )
                    )
                }
            }

            // Render placed apps & real Android widgets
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
                                    onLongClick = { onOpenAppMenu(app, placement) }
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

                                // Resize & Move & Remove Overlay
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
    onOpenDrawer: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    val bgAlpha = if (settings.dockTransparent) 0f else settings.dockBackgroundAlpha.coerceIn(0f, 0.9f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(28.dp))
            .then(
                if (bgAlpha > 0.02f) {
                    Modifier
                        .background(tokens.cardSurface.copy(alpha = bgAlpha))
                        .border(1.dp, tokens.glassBorder, RoundedCornerShape(28.dp))
                } else {
                    Modifier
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
                    if (app != null && placement != null) {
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
                            onLongClick = { onOpenAppMenu(app, placement) }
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
