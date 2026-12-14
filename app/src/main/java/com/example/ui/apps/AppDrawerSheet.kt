package com.example.ui.apps

import android.graphics.BitmapFactory
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.apps.AppRepository
import com.example.core.model.AppCategory
import com.example.core.model.AppListBackgroundStyle
import com.example.core.model.DrawerSortMode
import com.example.core.model.GestureAction
import com.example.core.model.InstalledApp
import com.example.core.model.LauncherSettings
import com.example.core.model.SearchBarPosition
import com.example.ui.components.AppIconTile
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.computeContrastMutedTextColor
import com.example.ui.theme.computeContrastTextColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

data class AppListContrastPalette(
    val textColor: Color,
    val mutedTextColor: Color,
    val chipBg: Color
)

fun resolveAppListContrastPalette(settings: LauncherSettings, isThemeDark: Boolean): AppListContrastPalette {
    val effectiveLuminanceColor = when (settings.drawerBgStyle) {
        AppListBackgroundStyle.LIGHT_GLASS -> Color(0xFFF1F5F9)
        AppListBackgroundStyle.AMOLED_BLACK,
        AppListBackgroundStyle.DARK_GLASS,
        AppListBackgroundStyle.CUSTOM_WALLPAPER -> Color(0xFF0A0D14)
        AppListBackgroundStyle.SOLID_COLOR,
        AppListBackgroundStyle.TRANSPARENT -> {
            if (settings.drawerBgDim >= 0.45f) Color(0xFF0A0D14) else Color(settings.drawerBgColorHex)
        }
        AppListBackgroundStyle.GRADIENT -> Color(settings.drawerBgColorHex)
        AppListBackgroundStyle.FROSTED_GLASS -> {
            if (settings.drawerUseSystemTheme && !isThemeDark) Color(0xFFF4F7FC) else Color(0xFF10131C)
        }
    }
    val text = computeContrastTextColor(effectiveLuminanceColor)
    val muted = computeContrastMutedTextColor(effectiveLuminanceColor)
    val chipBg = if (text == Color(0xFF0F172A)) Color(0x140F172A) else Color(0x26FFFFFF)
    return AppListContrastPalette(text, muted, chipBg)
}

@Composable
fun AppListBackgroundLayer(
    settings: LauncherSettings,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAetherTokens.current
    val cornerRadius = settings.drawerCornerRadiusDp.coerceIn(0, 36).dp
    val shape = RoundedCornerShape(cornerRadius)
    val transparencyAlpha = settings.drawerBackgroundAlpha.coerceIn(0.08f, 0.98f)
    val opacity = settings.drawerBgOpacity.coerceIn(0.15f, 1.0f)

    val blurActive = settings.drawerBgStyle == AppListBackgroundStyle.CUSTOM_WALLPAPER &&
        settings.drawerBlurIntensityDp >= 2f &&
        !settings.glassLowPowerFallback &&
        !settings.reducedMotion &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val animShift = if (settings.drawerAnimatedBackdrop && settings.animationsEnabled && !settings.reducedMotion) {
        val transition = rememberInfiniteTransition(label = "drawer_backdrop_anim")
        val shift by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shift"
        )
        shift
    } else {
        0f
    }

    Box(
        modifier = modifier
            .clip(shape)
            .alpha(opacity)
    ) {
        val backdropMod = Modifier.matchParentSize()
        val wallpaperBlurMod = if (blurActive) {
            backdropMod.blur((settings.drawerBlurIntensityDp * 0.42f).coerceIn(1f, 14f).dp)
        } else {
            backdropMod
        }

        when (settings.drawerBgStyle) {
            AppListBackgroundStyle.SOLID_COLOR -> {
                Box(modifier = backdropMod.background(Color(settings.drawerBgColorHex).copy(alpha = transparencyAlpha)))
            }
            AppListBackgroundStyle.TRANSPARENT -> {
                val subtleAlpha = (transparencyAlpha * 0.42f).coerceIn(0.06f, 0.55f)
                Box(modifier = backdropMod.background(Color(settings.drawerBgColorHex).copy(alpha = subtleAlpha)))
            }
            AppListBackgroundStyle.FROSTED_GLASS -> {
                val tint = if (settings.drawerUseSystemTheme && !tokens.isDark) {
                    Color(0xFFF1F5F9)
                } else {
                    tokens.glassSurface
                }
                Box(modifier = backdropMod.background(tint.copy(alpha = transparencyAlpha)))
            }
            AppListBackgroundStyle.DARK_GLASS -> {
                Box(
                    modifier = backdropMod.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF141824).copy(alpha = transparencyAlpha),
                                Color(0xFF090C14).copy(alpha = (transparencyAlpha + 0.08f).coerceAtMost(0.98f))
                            )
                        )
                    )
                )
            }
            AppListBackgroundStyle.LIGHT_GLASS -> {
                Box(
                    modifier = backdropMod.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFF8FAFC).copy(alpha = transparencyAlpha),
                                Color(0xFFE2E8F0).copy(alpha = (transparencyAlpha + 0.05f).coerceAtMost(0.98f))
                            )
                        )
                    )
                )
            }
            AppListBackgroundStyle.GRADIENT -> {
                val c1 = Color(settings.drawerBgColorHex).copy(alpha = transparencyAlpha)
                val c2 = Color(settings.drawerBgSecondaryColorHex).copy(alpha = transparencyAlpha)
                val angleRad = Math.toRadians((settings.drawerBgGradientAngle + animShift * 28f).toDouble())
                val dx = cos(angleRad).toFloat()
                val dy = sin(angleRad).toFloat()
                Box(
                    modifier = backdropMod.background(
                        Brush.linearGradient(
                            colors = listOf(c1, c2),
                            start = Offset(0f, 0f),
                            end = Offset(750f * (dx + 1f), 900f * (dy + 1f))
                        )
                    )
                )
            }
            AppListBackgroundStyle.AMOLED_BLACK -> {
                Box(modifier = backdropMod.background(Color.Black.copy(alpha = transparencyAlpha.coerceAtLeast(0.88f))))
            }
            AppListBackgroundStyle.CUSTOM_WALLPAPER -> {
                val bmp by produceState<ImageBitmap?>(initialValue = null, settings.drawerCustomWallpaperPath) {
                    val path = settings.drawerCustomWallpaperPath
                    value = if (path != null) {
                        withContext(Dispatchers.IO) { AppRepository.decodeSampledImageBitmap(path, 1440) }
                    } else {
                        null
                    }
                }
                if (bmp != null) {
                    Image(
                        bitmap = bmp!!,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = wallpaperBlurMod
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_aurora_glass_1797232582867),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = wallpaperBlurMod
                    )
                }
            }
        }

        if (settings.drawerAnimatedBackdrop && settings.drawerBgStyle != AppListBackgroundStyle.GRADIENT) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                tokens.accent.copy(alpha = 0.05f + 0.06f * animShift),
                                Color.Transparent,
                                tokens.secondaryAccent.copy(alpha = 0.04f + 0.05f * (1f - animShift))
                            )
                        )
                    )
            )
        }

        if (settings.drawerBgDim > 0.01f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = settings.drawerBgDim.coerceIn(0f, 0.78f)))
            )
        }

        if (settings.drawerGlassEffect) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(
                        width = 1.dp,
                        color = tokens.glassBorder.copy(alpha = (tokens.glassBorderOpacity * 0.9f).coerceIn(0.08f, 0.7f)),
                        shape = shape
                    )
            )
        }
    }
}

@Composable
fun AppDrawerSheet(
    apps: List<InstalledApp>,
    settings: LauncherSettings,
    searchQuery: String,
    selectedCategory: AppCategory,
    recentSearches: List<String>,
    focusSearchOnOpen: Boolean,
    isContextMenuOpen: Boolean = false,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onSelectCategory: (AppCategory) -> Unit,
    onSelectSortMode: (DrawerSortMode) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit = {},
    onLongPressAppWithBounds: ((InstalledApp, Rect?) -> Unit)? = null,
    onOpenSettings: () -> Unit,
    onGestureAction: (GestureAction) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(enabled = !isContextMenuOpen) { onClose() }

    val tokens = LocalAetherTokens.current
    val density = LocalDensity.current
    val gridState = rememberLazyGridState()
    val focusRequester = remember { FocusRequester() }
    val palette = remember(settings, tokens.isDark) {
        resolveAppListContrastPalette(settings, tokens.isDark)
    }
    val textColor = palette.textColor
    val mutedTextColor = palette.mutedTextColor

    LaunchedEffect(focusSearchOnOpen) {
        if (focusSearchOnOpen) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val drawerShape = RoundedCornerShape(settings.drawerCornerRadiusDp.coerceIn(0, 36).dp)
    val swipeDownThresholdPx = with(density) { 80.dp.toPx() }
    val midScrollForceSwipePx = with(density) { 125.dp.toPx() }
    val horizontalSwipePx = with(density) { 90.dp.toPx() }
    val verticalUpThresholdPx = with(density) { 85.dp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(drawerShape)
            .testTag("app_drawer_root")
            // Global App List gestures (Swipe Down anywhere works independently of scroll position!)
            .pointerInput(
                isContextMenuOpen,
                settings.drawerSwipeDownAction,
                settings.drawerSwipeUpAction,
                settings.drawerSwipeLeftAction,
                settings.drawerSwipeRightAction
            ) {
                if (isContextMenuOpen) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val tracker = VelocityTracker()
                    tracker.addPosition(down.uptimeMillis, down.position)
                    var totalDx = 0f
                    var totalDy = 0f
                    var lastPos = down.position
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            val velocity = tracker.calculateVelocity()
                            val atTopOfGrid = gridState.firstVisibleItemIndex == 0 &&
                                gridState.firstVisibleItemScrollOffset == 0
                            val isVertical = abs(totalDy) > abs(totalDx) * 1.2f
                            when {
                                isVertical && totalDy > 0f && (
                                    (atTopOfGrid && totalDy > swipeDownThresholdPx) ||
                                        (totalDy > midScrollForceSwipePx && velocity.y > 750f) ||
                                        totalDy > midScrollForceSwipePx * 1.45f
                                    ) -> {
                                    onGestureAction(settings.drawerSwipeDownAction)
                                }
                                isVertical && totalDy < -verticalUpThresholdPx && !gridState.canScrollForward -> {
                                    onGestureAction(settings.drawerSwipeUpAction)
                                }
                                !isVertical && totalDx < -horizontalSwipePx -> {
                                    onGestureAction(settings.drawerSwipeLeftAction)
                                }
                                !isVertical && totalDx > horizontalSwipePx -> {
                                    onGestureAction(settings.drawerSwipeRightAction)
                                }
                            }
                            break
                        }
                        tracker.addPosition(change.uptimeMillis, change.position)
                        totalDx += change.position.x - lastPos.x
                        totalDy += change.position.y - lastPos.y
                        lastPos = change.position
                    }
                }
            }
            .pointerInput(isContextMenuOpen, settings.drawerDoubleTapAction, settings.drawerLongPressAction) {
                if (isContextMenuOpen) return@pointerInput
                detectTapGestures(
                    onDoubleTap = { onGestureAction(settings.drawerDoubleTapAction) },
                    onLongPress = { onGestureAction(settings.drawerLongPressAction) }
                )
            }
    ) {
        // Dedicated App List Background Layer (independent of Home wallpaper)
        AppListBackgroundLayer(
            settings = settings,
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            val renderSearchRow: @Composable () -> Unit = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        LauncherSearchBar(
                            settings = settings,
                            query = searchQuery,
                            focusRequester = focusRequester,
                            onQueryChange = onSearchQueryChange,
                            onSubmitSearch = {
                                onSubmitSearch(searchQuery)
                                apps.firstOrNull()?.let(onLaunchApp)
                            }
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.chipBg)
                            .testTag("drawer_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Launcher Settings",
                            tint = textColor
                        )
                    }

                    Spacer(Modifier.width(4.dp))

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.chipBg)
                            .testTag("drawer_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close App Drawer",
                            tint = textColor
                        )
                    }
                }
            }

            if (settings.searchBarPosition != SearchBarPosition.BOTTOM) {
                renderSearchRow()
            } else {
                Spacer(Modifier.height(6.dp))
            }

            // Recent searches
            val animateSearch = settings.searchAnimationEnabled && settings.animationsEnabled && !settings.reducedMotion
            AnimatedVisibility(
                visible = searchQuery.isEmpty() && recentSearches.isNotEmpty(),
                enter = if (animateSearch) fadeIn() else fadeIn(tween(0)),
                exit = if (animateSearch) fadeOut() else fadeOut(tween(0))
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    items(recentSearches) { recent ->
                        SuggestionChip(
                            onClick = { onSearchQueryChange(recent) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            label = { Text(recent, fontSize = 12.sp) }
                        )
                    }
                    item {
                        Text(
                            text = "Clear",
                            fontSize = 12.sp,
                            color = tokens.accent,
                            modifier = Modifier
                                .clickable(onClick = onClearRecentSearches)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("clear_recent_searches_button")
                        )
                    }
                }
            }

            // Sort & Categories Strip
            if (searchQuery.isEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (settings.drawerShowCategories) {
                        items(AppCategory.entries) { category ->
                            val selected = selectedCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                label = { Text(category.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = tokens.accent.copy(alpha = 0.24f),
                                    selectedLabelColor = tokens.accent,
                                    labelColor = mutedTextColor
                                )
                            )
                        }
                    }
                    items(DrawerSortMode.entries) { sortMode ->
                        val selected = settings.drawerSortMode == sortMode
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectSortMode(sortMode) },
                            label = { Text(sortMode.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tokens.secondaryAccent.copy(alpha = 0.24f),
                                selectedLabelColor = tokens.secondaryAccent,
                                labelColor = mutedTextColor
                            )
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }

            // Content Area: Empty State, Styled Search Results, or App Grid
            if (apps.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = mutedTextColor,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "No apps match \"$searchQuery\"" else "No apps in this category",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor
                        )
                    }
                }
            } else if (searchQuery.isNotBlank()) {
                // Customized Search Results List
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(settings.searchResultSpacingDp.coerceIn(4, 24).dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("drawer_search_results_list")
                ) {
                    items(apps, key = { it.componentKey }) { app ->
                        val resultCardColor = tokens.cardSurface.copy(
                            alpha = settings.searchResultBgAlpha.coerceIn(0f, 0.92f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(resultCardColor)
                                .border(1.dp, tokens.glassBorder.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                .clickable {
                                    onSubmitSearch(searchQuery)
                                    onLaunchApp(app)
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            AppIconTile(
                                app = app,
                                iconSize = settings.searchResultIconSizeDp.coerceIn(32, 68).dp,
                                labelSizeSp = 12,
                                showLabel = false,
                                iconShape = settings.iconShape,
                                reducedMotion = settings.reducedMotion,
                                labelColor = textColor,
                                itemPaddingDp = 0,
                                onClick = {
                                    onSubmitSearch(searchQuery)
                                    onLaunchApp(app)
                                },
                                onLongClick = { onLongPressApp(app) },
                                onLongClickWithBounds = { rect ->
                                    if (onLongPressAppWithBounds != null) {
                                        onLongPressAppWithBounds(app, rect)
                                    } else {
                                        onLongPressApp(app)
                                    }
                                }
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.displayLabel,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.category.label,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    color = mutedTextColor,
                                    maxLines = 1
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = mutedTextColor
                            )
                        }
                    }
                }
            } else {
                var trackHeightPx by remember { mutableFloatStateOf(0f) }
                Box(modifier = Modifier.weight(1f)) {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(settings.drawerColumns.coerceIn(3, 6)),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp, end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(settings.drawerVerticalSpacingDp.coerceIn(2, 36).dp),
                        horizontalArrangement = Arrangement.spacedBy(settings.drawerHorizontalSpacingDp.coerceIn(2, 24).dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("drawer_apps_grid")
                    ) {
                        items(apps, key = { it.componentKey }) { app ->
                            AppIconTile(
                                app = app,
                                iconSize = settings.drawerIconSizeDp.dp,
                                labelSizeSp = settings.drawerLabelSizeSp,
                                showLabel = settings.showDrawerLabels,
                                iconShape = settings.iconShape,
                                reducedMotion = settings.reducedMotion,
                                labelColor = textColor,
                                itemHeightDp = settings.drawerItemHeightDp,
                                itemPaddingDp = settings.drawerItemPaddingDp,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onLongPressApp(app) },
                                onLongClickWithBounds = { rect ->
                                    if (onLongPressAppWithBounds != null) {
                                        onLongPressAppWithBounds(app, rect)
                                    } else {
                                        onLongPressApp(app)
                                    }
                                }
                            )
                        }
                    }

                    val scrollFraction by remember {
                        derivedStateOf {
                            val total = gridState.layoutInfo.totalItemsCount
                            if (total <= 0) 0f
                            else (gridState.firstVisibleItemIndex.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                        }
                    }
                    val thumbHeightPx = with(density) { 46.dp.toPx() }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .fillMaxHeight()
                            .width(4.dp)
                            .padding(vertical = 16.dp)
                            .onSizeChanged { trackHeightPx = it.height.toFloat() }
                    ) {
                        val travelPx = (trackHeightPx - thumbHeightPx).coerceAtLeast(0f)
                        Box(
                            modifier = Modifier
                                .offset { IntOffset(0, (scrollFraction * travelPx).roundToInt()) }
                                .width(3.dp)
                                .height(46.dp)
                                .clip(CircleShape)
                                .background(textColor.copy(alpha = 0.55f))
                        )
                    }
                }
            }

            if (settings.searchBarPosition == SearchBarPosition.BOTTOM) {
                renderSearchRow()
            }
        }
    }
}
