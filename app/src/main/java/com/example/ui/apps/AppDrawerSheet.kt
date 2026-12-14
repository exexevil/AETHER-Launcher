package com.example.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.AppCategory
import com.example.core.model.DrawerSortMode
import com.example.core.model.InstalledApp
import com.example.core.model.LauncherSettings
import com.example.ui.components.AppIconTile
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlin.math.roundToInt

@Composable
fun AppDrawerSheet(
    apps: List<InstalledApp>,
    settings: LauncherSettings,
    searchQuery: String,
    selectedCategory: AppCategory,
    recentSearches: List<String>,
    focusSearchOnOpen: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onSelectCategory: (AppCategory) -> Unit,
    onSelectSortMode: (DrawerSortMode) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val tokens = LocalAetherTokens.current
    val gridState = rememberLazyGridState()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(focusSearchOnOpen) {
        if (focusSearchOnOpen) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val isDarkSurface = if (settings.drawerUseSystemTheme) tokens.isDark else true
    val drawerBackdrop = if (isDarkSurface) {
        Color(0xFF10131C).copy(alpha = settings.drawerBackgroundAlpha.coerceIn(0.35f, 0.96f))
    } else {
        Color(0xFFF5F7FC).copy(alpha = settings.drawerBackgroundAlpha.coerceIn(0.45f, 0.96f))
    }
    val textColor = if (isDarkSurface) Color.White else Color(0xFF0F172A)
    val mutedTextColor = textColor.copy(alpha = 0.68f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(drawerBackdrop)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(10.dp))

            // Frosted Search Pill (matches reference visual aesthetic)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = if (isDarkSurface) Color(0xCC272A34) else Color(0xFFE2E8F0),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .border(1.dp, tokens.glassBorder, RoundedCornerShape(28.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search apps",
                            tint = textColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search apps…",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 15.sp,
                                    color = mutedTextColor
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                cursorBrush = SolidColor(tokens.accent),
                                textStyle = TextStyle(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 15.sp,
                                    color = textColor
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        onSubmitSearch(searchQuery)
                                        apps.firstOrNull()?.let(onLaunchApp)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                                    .testTag("drawer_search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = mutedTextColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isDarkSurface) Color(0x99272A34) else Color(0xFFE2E8F0))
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
                        .background(if (isDarkSurface) Color(0x99272A34) else Color(0xFFE2E8F0))
                        .testTag("drawer_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close App Drawer",
                        tint = textColor
                    )
                }
            }

            // Recent searches when searching
            if (searchQuery.isEmpty() && recentSearches.isNotEmpty() && focusSearchOnOpen) {
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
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
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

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

            // Grid or Empty State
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
            } else {
                Box(modifier = Modifier.weight(1f)) {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(settings.drawerColumns.coerceIn(3, 6)),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp, end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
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
                                onClick = {
                                    if (searchQuery.isNotBlank()) onSubmitSearch(searchQuery)
                                    onLaunchApp(app)
                                },
                                onLongClick = { onLongPressApp(app) }
                            )
                        }
                    }

                    // Minimal sleek scroll thumb indicator matching Screenshot 2
                    val scrollFraction by remember {
                        derivedStateOf {
                            val total = gridState.layoutInfo.totalItemsCount
                            if (total <= 0) 0f
                            else (gridState.firstVisibleItemIndex.toFloat() / total.toFloat()).coerceIn(0f, 0.9f)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .fillMaxHeight()
                            .width(4.dp)
                            .padding(vertical = 16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .offset { IntOffset(0, (scrollFraction * 520f).roundToInt()) }
                                .width(3.dp)
                                .height(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.55f))
                        )
                    }
                }
            }
        }
    }
}
