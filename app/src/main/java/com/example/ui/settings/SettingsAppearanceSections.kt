package com.example.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.AccentPreset
import com.example.core.model.AetherThemeId
import com.example.core.model.AppListBackgroundStyle
import com.example.core.model.DrawerSortMode
import com.example.core.model.GlassVariant
import com.example.core.model.IconShapeOption
import com.example.core.model.LauncherSettings
import com.example.core.model.PageIndicatorStyle
import com.example.core.model.SearchBarPosition
import com.example.core.model.SearchIconStyle
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.themeSpecFor
import com.example.ui.theme.toColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

fun LazyListScope.homeScreenSettingsItems(
    draft: LauncherSettings,
    onEditDraft: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onOpenWallpaperCustomizer: () -> Unit
) {
    item {
        SettingCard {
            Text("Grid & Icons", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            SliderSetting("Grid Columns: ${draft.gridColumns}", draft.gridColumns.toFloat(), 3f..6f, 2) { v ->
                onEditDraft { it.copy(gridColumns = v.toInt()) }
            }
            SliderSetting("Grid Rows: ${draft.gridRows}", draft.gridRows.toFloat(), 4f..7f, 2) { v ->
                onEditDraft { it.copy(gridRows = v.toInt()) }
            }
            SliderSetting("Icon Size: ${draft.homeIconSizeDp}dp", draft.homeIconSizeDp.toFloat(), 42f..74f) { v ->
                onEditDraft { it.copy(homeIconSizeDp = v.toInt()) }
            }
            SliderSetting("Label Size: ${draft.homeLabelSizeSp}sp", draft.homeLabelSizeSp.toFloat(), 10f..16f, 5) { v ->
                onEditDraft { it.copy(homeLabelSizeSp = v.toInt()) }
            }
            SliderSetting("Horizontal Spacing: ${draft.homeHorizontalSpacingDp}dp", draft.homeHorizontalSpacingDp.toFloat(), 2f..20f) { v ->
                onEditDraft { it.copy(homeHorizontalSpacingDp = v.toInt()) }
            }
            SliderSetting("Vertical Spacing: ${draft.homeVerticalSpacingDp}dp", draft.homeVerticalSpacingDp.toFloat(), 2f..24f) { v ->
                onEditDraft { it.copy(homeVerticalSpacingDp = v.toInt()) }
            }
        }
    }
    item {
        SettingCard {
            Text("Home Elements & Dock", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            SwitchSetting("Show App Labels", "Display app names under home icons", draft.showHomeLabels) { v ->
                onEditDraft { it.copy(showHomeLabels = v) }
            }
            SwitchSetting("Home Search Bar", "Show quick search pill at top of home", draft.showHomeSearchBar) { v ->
                onEditDraft { it.copy(showHomeSearchBar = v) }
            }
            SwitchSetting("Enable Dock", "Pin favorite apps at bottom of home screen", draft.dockEnabled) { v ->
                onEditDraft { it.copy(dockEnabled = v) }
            }
            if (draft.dockEnabled) {
                SliderSetting("Dock Icon Count: ${draft.dockIconCount}", draft.dockIconCount.toFloat(), 2f..6f, 3) { v ->
                    onEditDraft { it.copy(dockIconCount = v.toInt()) }
                }
                SwitchSetting("Transparent Dock", "Hide dock background pill completely", draft.dockTransparent) { v ->
                    onEditDraft { it.copy(dockTransparent = v) }
                }
                if (!draft.dockTransparent) {
                    SliderSetting("Dock Opacity (${(draft.dockBackgroundAlpha * 100).roundToInt()}%)", draft.dockBackgroundAlpha, 0.1f..0.9f) { v ->
                        onEditDraft { it.copy(dockBackgroundAlpha = v) }
                    }
                }
            }
            Text("Page Indicator Style", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PageIndicatorStyle.entries) { style ->
                    FilterChip(
                        selected = draft.pageIndicatorStyle == style,
                        onClick = { onEditDraft { it.copy(pageIndicatorStyle = style) } },
                        label = { Text(style.label) }
                    )
                }
            }
            OutlinedButton(onClick = onOpenWallpaperCustomizer, modifier = Modifier.fillMaxWidth()) {
                Text("Home Wallpaper & Crop Settings")
            }
        }
    }
}

fun LazyListScope.appListSettingsItems(
    draft: LauncherSettings,
    onEditDraft: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onSaveDrawerWallpaperUri: suspend (Uri) -> String?
) {
    item {
        val d = LauncherSettings()
        val hasCustomSpacing = draft.drawerVerticalSpacingDp != d.drawerVerticalSpacingDp ||
            draft.drawerHorizontalSpacingDp != d.drawerHorizontalSpacingDp ||
            draft.drawerItemHeightDp != d.drawerItemHeightDp ||
            draft.drawerItemPaddingDp != d.drawerItemPaddingDp

        SettingCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Layout & Spacing",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = LocalAetherTokens.current.accent
                )
                if (hasCustomSpacing) {
                    Text(
                        text = "Reset Spacing",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LocalAetherTokens.current.secondaryAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onEditDraft {
                                    it.copy(
                                        drawerVerticalSpacingDp = d.drawerVerticalSpacingDp,
                                        drawerHorizontalSpacingDp = d.drawerHorizontalSpacingDp,
                                        drawerItemHeightDp = d.drawerItemHeightDp,
                                        drawerItemPaddingDp = d.drawerItemPaddingDp
                                    )
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("reset_app_list_spacing_button")
                    )
                }
            }
            Text(
                text = "Fine-tune vertical distance, grid density, item height, and padding without clipping labels.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SliderSetting(
                label = "Vertical Spacing",
                value = draft.drawerVerticalSpacingDp.toFloat(),
                range = 2f..36f,
                testTag = "slider_drawer_vertical_spacing",
                valueBadge = "${draft.drawerVerticalSpacingDp} dp",
                onReset = if (draft.drawerVerticalSpacingDp != d.drawerVerticalSpacingDp) {
                    { onEditDraft { it.copy(drawerVerticalSpacingDp = d.drawerVerticalSpacingDp) } }
                } else null
            ) { v ->
                onEditDraft { it.copy(drawerVerticalSpacingDp = v.roundToInt().coerceIn(2, 36)) }
            }

            SliderSetting(
                label = "Horizontal Spacing",
                value = draft.drawerHorizontalSpacingDp.toFloat(),
                range = 2f..24f,
                testTag = "slider_drawer_horizontal_spacing",
                valueBadge = "${draft.drawerHorizontalSpacingDp} dp",
                onReset = if (draft.drawerHorizontalSpacingDp != d.drawerHorizontalSpacingDp) {
                    { onEditDraft { it.copy(drawerHorizontalSpacingDp = d.drawerHorizontalSpacingDp) } }
                } else null
            ) { v ->
                onEditDraft { it.copy(drawerHorizontalSpacingDp = v.roundToInt().coerceIn(2, 24)) }
            }

            SliderSetting(
                label = "Grid Columns",
                value = draft.drawerColumns.toFloat(),
                range = 3f..6f,
                steps = 2,
                testTag = "slider_drawer_columns",
                valueBadge = "${draft.drawerColumns} cols"
            ) { v ->
                onEditDraft { it.copy(drawerColumns = v.roundToInt().coerceIn(3, 6)) }
            }

            SliderSetting(
                label = "App Icon Size",
                value = draft.drawerIconSizeDp.toFloat(),
                range = 36f..76f,
                testTag = "slider_drawer_icon_size",
                valueBadge = "${draft.drawerIconSizeDp} dp"
            ) { v ->
                onEditDraft { it.copy(drawerIconSizeDp = v.roundToInt().coerceIn(36, 76)) }
            }

            SliderSetting(
                label = "App Name Font Size",
                value = draft.drawerLabelSizeSp.toFloat(),
                range = 10f..18f,
                steps = 7,
                testTag = "slider_drawer_label_size",
                valueBadge = "${draft.drawerLabelSizeSp} sp"
            ) { v ->
                onEditDraft { it.copy(drawerLabelSizeSp = v.roundToInt().coerceIn(10, 18)) }
            }

            SliderSetting(
                label = "App Item Height",
                value = if (draft.drawerItemHeightDp <= 0) 68f else draft.drawerItemHeightDp.toFloat(),
                range = 68f..140f,
                testTag = "slider_drawer_item_height",
                valueBadge = if (draft.drawerItemHeightDp <= 0) "Auto" else "${draft.drawerItemHeightDp} dp",
                onReset = if (draft.drawerItemHeightDp != 0) {
                    { onEditDraft { it.copy(drawerItemHeightDp = 0) } }
                } else null
            ) { v ->
                val rounded = v.roundToInt()
                onEditDraft {
                    it.copy(drawerItemHeightDp = if (rounded <= 71) 0 else rounded.coerceIn(72, 140))
                }
            }

            SliderSetting(
                label = "App Item Padding",
                value = draft.drawerItemPaddingDp.toFloat(),
                range = 0f..16f,
                testTag = "slider_drawer_item_padding",
                valueBadge = "${draft.drawerItemPaddingDp} dp",
                onReset = if (draft.drawerItemPaddingDp != d.drawerItemPaddingDp) {
                    { onEditDraft { it.copy(drawerItemPaddingDp = d.drawerItemPaddingDp) } }
                } else null
            ) { v ->
                onEditDraft { it.copy(drawerItemPaddingDp = v.roundToInt().coerceIn(0, 16)) }
            }

            SliderSetting(
                label = "Search Results Spacing",
                value = draft.searchResultSpacingDp.toFloat(),
                range = 4f..24f,
                testTag = "slider_drawer_search_spacing",
                valueBadge = "${draft.searchResultSpacingDp} dp"
            ) { v ->
                onEditDraft { it.copy(searchResultSpacingDp = v.roundToInt().coerceIn(4, 24)) }
            }

            SwitchSetting("Show App Labels", "Display labels beneath drawer icons", draft.showDrawerLabels) { v ->
                onEditDraft { it.copy(showDrawerLabels = v) }
            }
            SwitchSetting("Category Filters", "Show category filter chips above grid", draft.drawerShowCategories) { v ->
                onEditDraft { it.copy(drawerShowCategories = v) }
            }
            SwitchSetting("Follow System Theme", "Light frosted glass when light theme is active", draft.drawerUseSystemTheme) { v ->
                onEditDraft { it.copy(drawerUseSystemTheme = v) }
            }
            Text("Default Sorting", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DrawerSortMode.entries) { mode ->
                    FilterChip(
                        selected = draft.drawerSortMode == mode,
                        onClick = { onEditDraft { it.copy(drawerSortMode = mode) } },
                        label = { Text(mode.label) }
                    )
                }
            }
        }
    }

    item {
        val scope = rememberCoroutineScope()
        val drawerPhotoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                scope.launch {
                    val savedPath = onSaveDrawerWallpaperUri(uri)
                    if (savedPath != null) {
                        onEditDraft {
                            it.copy(
                                drawerBgStyle = AppListBackgroundStyle.CUSTOM_WALLPAPER,
                                drawerCustomWallpaperPath = savedPath
                            )
                        }
                    }
                }
            }
        }

        SettingCard {
            Text(
                text = "App List Appearance (App List Only)",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = LocalAetherTokens.current.accent
            )
            Text(
                text = "Customizes the App Drawer background independently without changing your Home Screen wallpaper.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text("Background Style", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AppListBackgroundStyle.entries) { style ->
                    FilterChip(
                        selected = draft.drawerBgStyle == style,
                        onClick = { onEditDraft { it.copy(drawerBgStyle = style) } },
                        label = { Text(style.label) },
                        modifier = Modifier.testTag("drawer_bg_style_${style.name.lowercase()}")
                    )
                }
            }

            if (draft.drawerBgStyle == AppListBackgroundStyle.SOLID_COLOR ||
                draft.drawerBgStyle == AppListBackgroundStyle.TRANSPARENT ||
                draft.drawerBgStyle == AppListBackgroundStyle.GRADIENT
            ) {
                ColorSwatchSelector(
                    label = if (draft.drawerBgStyle == AppListBackgroundStyle.GRADIENT) "Primary Gradient Color" else "Background Color",
                    selectedHex = draft.drawerBgColorHex,
                    onSelectHex = { hex -> onEditDraft { it.copy(drawerBgColorHex = hex) } }
                )
            }

            if (draft.drawerBgStyle == AppListBackgroundStyle.GRADIENT) {
                ColorSwatchSelector(
                    label = "Secondary Gradient Color",
                    selectedHex = draft.drawerBgSecondaryColorHex,
                    onSelectHex = { hex -> onEditDraft { it.copy(drawerBgSecondaryColorHex = hex) } }
                )
                SliderSetting("Gradient Angle: ${draft.drawerBgGradientAngle}°", draft.drawerBgGradientAngle.toFloat(), 0f..360f) { v ->
                    onEditDraft { it.copy(drawerBgGradientAngle = v.roundToInt()) }
                }
            }

            if (draft.drawerBgStyle == AppListBackgroundStyle.CUSTOM_WALLPAPER) {
                Button(
                    onClick = {
                        drawerPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pick App List Image (Zero-Permission)")
                }
            }

            SliderSetting("Background Transparency (${(draft.drawerBackgroundAlpha * 100).roundToInt()}%)", draft.drawerBackgroundAlpha, 0.1f..0.98f) { v ->
                onEditDraft { it.copy(drawerBackgroundAlpha = v) }
            }
            SliderSetting("Overall Layer Opacity (${(draft.drawerBgOpacity * 100).roundToInt()}%)", draft.drawerBgOpacity, 0.2f..1.0f) { v ->
                onEditDraft { it.copy(drawerBgOpacity = v) }
            }
            SliderSetting("Background Blur Intensity: ${draft.drawerBlurIntensityDp.roundToInt()}dp", draft.drawerBlurIntensityDp, 0f..28f) { v ->
                onEditDraft { it.copy(drawerBlurIntensityDp = v) }
            }
            SliderSetting("Background Dimming (${(draft.drawerBgDim * 100).roundToInt()}%)", draft.drawerBgDim, 0f..0.75f) { v ->
                onEditDraft { it.copy(drawerBgDim = v) }
            }
            SliderSetting("Corner Radius: ${draft.drawerCornerRadiusDp}dp", draft.drawerCornerRadiusDp.toFloat(), 0f..36f) { v ->
                onEditDraft { it.copy(drawerCornerRadiusDp = v.roundToInt()) }
            }
            SwitchSetting("Glassmorphism Effect", "Highlight border and translucent glass feel", draft.drawerGlassEffect) { v ->
                onEditDraft { it.copy(drawerGlassEffect = v) }
            }
            SwitchSetting("Subtle Animated Backdrop", "Gentle ambient color shift inside App List", draft.drawerAnimatedBackdrop) { v ->
                onEditDraft { it.copy(drawerAnimatedBackdrop = v) }
            }
        }
    }
}

fun LazyListScope.appSearchSettingsItems(
    draft: LauncherSettings,
    onEditDraft: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    item {
        SettingCard {
            Text("Search Bar Appearance", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            Text("Search Bar Position", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SearchBarPosition.entries.forEach { pos ->
                    FilterChip(
                        selected = draft.searchBarPosition == pos,
                        onClick = { onEditDraft { it.copy(searchBarPosition = pos) } },
                        label = { Text(pos.label) }
                    )
                }
            }
            SwitchSetting("Match Launcher Theme Surface", "Automatically adapt search bar surface to active theme", draft.searchBarUseThemeBg) { v ->
                onEditDraft { it.copy(searchBarUseThemeBg = v) }
            }
            if (!draft.searchBarUseThemeBg) {
                ColorSwatchSelector("Search Bar Background Color", draft.searchBarBgColorHex) { hex ->
                    onEditDraft { it.copy(searchBarBgColorHex = hex) }
                }
            }
            SliderSetting("Search Bar Transparency (${(draft.searchBarAlpha * 100).roundToInt()}%)", draft.searchBarAlpha, 0.15f..0.98f) { v ->
                onEditDraft { it.copy(searchBarAlpha = v) }
            }
            SliderSetting("Search Bar Blur: ${draft.searchBarBlurDp.roundToInt()}dp", draft.searchBarBlurDp, 0f..24f) { v ->
                onEditDraft { it.copy(searchBarBlurDp = v) }
            }
            SliderSetting("Corner Radius: ${draft.searchBarCornerRadiusDp}dp", draft.searchBarCornerRadiusDp.toFloat(), 4f..36f) { v ->
                onEditDraft { it.copy(searchBarCornerRadiusDp = v.roundToInt()) }
            }
            SliderSetting("Height: ${draft.searchBarHeightDp}dp", draft.searchBarHeightDp.toFloat(), 42f..66f) { v ->
                onEditDraft { it.copy(searchBarHeightDp = v.roundToInt()) }
            }
            SliderSetting("Width (${(draft.searchBarWidthFraction * 100).roundToInt()}%)", draft.searchBarWidthFraction, 0.65f..1.0f) { v ->
                onEditDraft { it.copy(searchBarWidthFraction = v) }
            }
        }
    }

    item {
        SettingCard {
            Text("Search Text, Icons & Results", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            Text("Search Icon Style", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SearchIconStyle.entries) { style ->
                    FilterChip(
                        selected = draft.searchIconStyle == style,
                        onClick = { onEditDraft { it.copy(searchIconStyle = style) } },
                        label = { Text(style.label) }
                    )
                }
            }
            OutlinedTextField(
                value = draft.searchPlaceholderText,
                onValueChange = { txt -> onEditDraft { it.copy(searchPlaceholderText = txt.take(36)) } },
                label = { Text("Placeholder Text") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            SliderSetting("Text Size: ${draft.searchTextSizeSp}sp", draft.searchTextSizeSp.toFloat(), 12f..20f, 7) { v ->
                onEditDraft { it.copy(searchTextSizeSp = v.roundToInt()) }
            }
            SwitchSetting("Auto Contrast Text Color", "Automatically keep search text readable", draft.searchUseAutoTextColor) { v ->
                onEditDraft { it.copy(searchUseAutoTextColor = v) }
            }
            if (!draft.searchUseAutoTextColor) {
                ColorSwatchSelector("Search Text Color", draft.searchTextColorHex) { hex ->
                    onEditDraft { it.copy(searchTextColorHex = hex) }
                }
            }
            SwitchSetting("Show Clear Button", "Show × button while typing", draft.searchShowClearButton) { v ->
                onEditDraft { it.copy(searchShowClearButton = v) }
            }
            SwitchSetting("Search Animations", "Smooth transitions for suggestions and results", draft.searchAnimationEnabled) { v ->
                onEditDraft { it.copy(searchAnimationEnabled = v) }
            }
            SliderSetting("Result Card Opacity (${(draft.searchResultBgAlpha * 100).roundToInt()}%)", draft.searchResultBgAlpha, 0f..0.85f) { v ->
                onEditDraft { it.copy(searchResultBgAlpha = v) }
            }
            SliderSetting("Result Icon Size: ${draft.searchResultIconSizeDp}dp", draft.searchResultIconSizeDp.toFloat(), 32f..64f) { v ->
                onEditDraft { it.copy(searchResultIconSizeDp = v.roundToInt()) }
            }
            SliderSetting("Result Spacing: ${draft.searchResultSpacingDp}dp", draft.searchResultSpacingDp.toFloat(), 4f..22f) { v ->
                onEditDraft { it.copy(searchResultSpacingDp = v.roundToInt()) }
            }
        }
    }
}

fun LazyListScope.themesSettingsItems(
    draft: LauncherSettings,
    onEditDraft: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    item {
        SettingCard {
            Text("10 Launcher Themes", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            Text("Tap any theme to preview it live at the top, then tap Apply.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AetherThemeId.entries.forEach { themeId ->
                    val spec = themeSpecFor(themeId)
                    val selected = draft.selectedTheme == themeId
                    Surface(
                        color = if (selected) LocalAetherTokens.current.accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) LocalAetherTokens.current.accent else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onEditDraft {
                                    it.copy(
                                        selectedTheme = themeId,
                                        glassCornerRadiusDp = spec.defaultCornerRadiusDp
                                    )
                                }
                            }
                            .testTag("theme_option_${themeId.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(spec.background)
                                    .border(2.5.dp, spec.primaryAccent, CircleShape)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(themeId.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(themeId.subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    item {
        SettingCard {
            Text("Accent & Icon Shapes", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            Text("Accent Presets", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(AccentPreset.entries) { preset ->
                    val (c1, _) = preset.toColors()
                    val selected = !draft.useCustomAccent && draft.accentPreset == preset
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(c1)
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) Color.White else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { onEditDraft { it.copy(useCustomAccent = false, accentPreset = preset) } }
                    )
                }
            }
            SwitchSetting("Custom Accent Color Override", "Override theme accent with custom swatch", draft.useCustomAccent) { v ->
                onEditDraft { it.copy(useCustomAccent = v) }
            }
            if (draft.useCustomAccent) {
                ColorSwatchSelector("Custom Accent Swatch", draft.customAccentHex) { hex ->
                    onEditDraft { it.copy(customAccentHex = hex, useCustomAccent = true) }
                }
            }
            Text("App Icon Shape", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconShapeOption.entries) { shapeOpt ->
                    FilterChip(
                        selected = draft.iconShape == shapeOpt,
                        onClick = { onEditDraft { it.copy(iconShape = shapeOpt) } },
                        label = { Text(shapeOpt.label) }
                    )
                }
            }
        }
    }
}

fun LazyListScope.glassEffectsSettingsItems(
    draft: LauncherSettings,
    onEditDraft: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    item {
        SettingCard {
            Text("Advanced Glassmorphism", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LocalAetherTokens.current.accent)
            SwitchSetting("Enable Glass Effects", "Translucent layered glass surfaces across launcher", draft.glassEnabled) { v ->
                onEditDraft { it.copy(glassEnabled = v) }
            }
            Text("Glass Style Variant", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassVariant.entries.forEach { variant ->
                    FilterChip(
                        selected = draft.glassVariant == variant,
                        onClick = { onEditDraft { it.copy(glassVariant = variant) } },
                        label = { Text(variant.label) }
                    )
                }
            }
            SliderSetting("Transparency (${(draft.transparencyAlpha * 100).roundToInt()}%)", draft.transparencyAlpha, 0.2f..0.95f) { v ->
                onEditDraft { it.copy(transparencyAlpha = v) }
            }
            SliderSetting("Glass Blur Intensity: ${draft.glassBlurDp.roundToInt()}dp", draft.glassBlurDp, 0f..28f) { v ->
                onEditDraft { it.copy(glassBlurDp = v) }
            }
            SliderSetting("Border Opacity (${(draft.glassBorderOpacity * 100).roundToInt()}%)", draft.glassBorderOpacity, 0f..0.8f) { v ->
                onEditDraft { it.copy(glassBorderOpacity = v) }
            }
            SliderSetting("Highlight Intensity (${(draft.glassHighlightIntensity * 100).roundToInt()}%)", draft.glassHighlightIntensity, 0f..0.65f) { v ->
                onEditDraft { it.copy(glassHighlightIntensity = v) }
            }
            SliderSetting("Shadow Depth (${(draft.glassShadowIntensity * 100).roundToInt()}%)", draft.glassShadowIntensity, 0f..0.7f) { v ->
                onEditDraft { it.copy(glassShadowIntensity = v) }
            }
            SliderSetting("Corner Radius: ${draft.glassCornerRadiusDp}dp", draft.glassCornerRadiusDp.toFloat(), 6f..34f) { v ->
                onEditDraft { it.copy(glassCornerRadiusDp = v.roundToInt()) }
            }
            SwitchSetting("Use Theme Glass Tint", "Automatically match glass tint to selected theme", draft.glassUseThemeTint) { v ->
                onEditDraft { it.copy(glassUseThemeTint = v) }
            }
            if (!draft.glassUseThemeTint) {
                ColorSwatchSelector("Custom Glass Tint", draft.glassTintHex) { hex ->
                    onEditDraft { it.copy(glassTintHex = hex) }
                }
            }
            SwitchSetting("Lightweight Glass Fallback", "Use ultra-fast solid tint without heavy blur or shadows", draft.glassLowPowerFallback) { v ->
                onEditDraft { it.copy(glassLowPowerFallback = v) }
            }
        }
    }
}
