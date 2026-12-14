package com.example.ui.settings

import android.graphics.BitmapFactory
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.apps.AppRepository
import com.example.core.model.BuiltInWallpaper
import com.example.core.model.LauncherSettings
import com.example.core.model.SearchBarPosition
import com.example.core.model.WeatherState
import com.example.core.model.WeatherWidgetSize
import com.example.ui.apps.AppListBackgroundLayer
import com.example.ui.apps.LauncherSearchBar
import com.example.ui.apps.resolveAppListContrastPalette
import com.example.ui.components.aetherGlass
import com.example.ui.theme.AetherLauncherTheme
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.toComposeShape
import com.example.widgets.BuiltInClockWidget
import com.example.widgets.BuiltInWeatherWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun LiveCustomizationPreview(
    section: SettingsSection,
    draftSettings: LauncherSettings,
    hasUnsavedChanges: Boolean,
    weatherState: WeatherState,
    onResetCategory: () -> Unit,
    onCancelChanges: () -> Unit,
    onApplyChanges: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("live_customization_preview")
    ) {
        AetherLauncherTheme(settings = draftSettings) {
            val tokens = LocalAetherTokens.current
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 165.dp, max = 220.dp)
                    .border(1.dp, tokens.glassBorder.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (section) {
                        SettingsSection.HOME_SCREEN -> HomePreviewContent(draftSettings, weatherState)
                        SettingsSection.APP_LIST -> AppListPreviewContent(draftSettings)
                        SettingsSection.APP_SEARCH -> AppSearchPreviewContent(draftSettings)
                        SettingsSection.THEMES -> ThemePreviewContent(draftSettings)
                        SettingsSection.WIDGETS,
                        SettingsSection.CLOCK_AND_DATE -> WidgetAndClockPreviewContent(draftSettings, weatherState)
                        SettingsSection.WEATHER -> WeatherPreviewContent(draftSettings, weatherState)
                        SettingsSection.GLASS_EFFECTS -> GlassPreviewContent(draftSettings)
                        SettingsSection.GESTURES -> GestureInteractivePreviewContent(draftSettings)
                        SettingsSection.PERFORMANCE -> PerformancePreviewContent(draftSettings)
                        SettingsSection.BACKUP_RESTORE,
                        SettingsSection.ADVANCED -> Unit
                    }

                    // Live tag badge in corner
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.52f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (hasUnsavedChanges) "LIVE PREVIEW • UNSAVED" else "LIVE PREVIEW",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (hasUnsavedChanges) tokens.accent else Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Action Bar: Reset to Default | Cancel | Apply
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onResetCategory,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("preview_reset_button")
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Reset", fontSize = 12.sp)
            }

            Spacer(Modifier.weight(1f))

            OutlinedButton(
                onClick = onCancelChanges,
                enabled = hasUnsavedChanges,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.testTag("preview_cancel_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Cancel", fontSize = 12.sp)
            }

            Button(
                onClick = onApplyChanges,
                enabled = hasUnsavedChanges,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("preview_apply_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Apply", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun PreviewWallpaperBackdrop(settings: LauncherSettings) {
    when (settings.wallpaperSource) {
        BuiltInWallpaper.SYSTEM_LIVE -> {
            val tokens = LocalAetherTokens.current
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(tokens.backgroundGradientStart, tokens.backgroundGradientEnd)
                        )
                    )
            )
        }
        BuiltInWallpaper.NEBULA_MINIMAL -> {
            Image(
                painter = painterResource(id = R.drawable.img_wallpaper_nebula_minimal_1797232584724),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        BuiltInWallpaper.CUSTOM_PHOTO -> {
            val bmp by produceState<ImageBitmap?>(initialValue = null, settings.customWallpaperPath) {
                val path = settings.customWallpaperPath
                value = if (path != null) {
                    withContext(Dispatchers.IO) { AppRepository.decodeSampledImageBitmap(path, 960) }
                } else {
                    null
                }
            }
            if (bmp != null) {
                Image(bitmap = bmp!!, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_aurora_glass_1797232582867),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        BuiltInWallpaper.AURORA_GLASS -> {
            Image(
                painter = painterResource(id = R.drawable.img_wallpaper_aurora_glass_1797232582867),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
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

@Composable
private fun HomePreviewContent(settings: LauncherSettings, weather: WeatherState) {
    val tokens = LocalAetherTokens.current
    val shape = settings.iconShape.toComposeShape()
    Box(modifier = Modifier.fillMaxSize()) {
        PreviewWallpaperBackdrop(settings)
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            if (settings.showHomeSearchBar) {
                LauncherSearchBar(
                    settings = settings.copy(searchBarHeightDp = 40),
                    query = "",
                    readOnly = true
                )
            } else if (settings.clockEnabled) {
                Text(
                    text = "12:30 PM • Netrokona ${weather.temperatureC?.roundToInt() ?: 27}°C",
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(settings.homeHorizontalSpacingDp.coerceIn(4, 16).dp)
            ) {
                val sampleNames = listOf("Messages", "Camera", "Notes", "Music").take(settings.gridColumns.coerceIn(3, 5))
                sampleNames.forEachIndexed { idx, name ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size((settings.homeIconSizeDp * 0.56f).dp)
                                .clip(shape)
                                .background(
                                    if (idx % 2 == 0) tokens.accent.copy(alpha = 0.88f) else tokens.secondaryAccent.copy(alpha = 0.88f)
                                )
                        ) {
                            Icon(Icons.Rounded.Apps, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        if (settings.showHomeLabels) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = name,
                                fontSize = (settings.homeLabelSizeSp * 0.85f).sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (settings.dockEnabled) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (!settings.dockTransparent) {
                                Modifier.aetherGlass(
                                    cornerRadius = 16.dp,
                                    alphaOverride = settings.dockBackgroundAlpha,
                                    enableShadow = false
                                )
                            } else Modifier
                        )
                        .padding(vertical = 6.dp, horizontal = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        repeat(settings.dockIconCount.coerceIn(2, 6)) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(shape)
                                    .background(Color.White.copy(alpha = 0.82f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppListPreviewContent(settings: LauncherSettings) {
    val tokens = LocalAetherTokens.current
    val palette = resolveAppListContrastPalette(settings, tokens.isDark)
    val shape = settings.iconShape.toComposeShape()
    val cols = settings.drawerColumns.coerceIn(3, 6)
    val vSpacing = (settings.drawerVerticalSpacingDp * 0.55f).dp
    val hSpacing = (settings.drawerHorizontalSpacingDp * 0.65f).dp
    val itemPad = (settings.drawerItemPaddingDp * 0.55f).dp
    val iconSize = (settings.drawerIconSizeDp * 0.48f).dp
    val labelSize = (settings.drawerLabelSizeSp * 0.80f).sp

    Box(modifier = Modifier.fillMaxSize()) {
        // Underlying home wallpaper behind drawer so transparency/blur shows realistically!
        PreviewWallpaperBackdrop(settings)
        AppListBackgroundLayer(
            settings = settings,
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("app_list_live_spacing_preview")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.chipBg)
                        .padding(horizontal = 10.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.mutedTextColor, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = settings.searchPlaceholderText.ifBlank { "Search apps…" },
                        fontSize = 11.sp,
                        color = palette.mutedTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.chipBg)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "V:${settings.drawerVerticalSpacingDp}dp H:${settings.drawerHorizontalSpacingDp}dp",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textColor
                    )
                }
            }

            val rowSamples = listOf(
                listOf("Calculator", "Calendar", "Files", "Clock", "Notes", "Music").take(cols),
                listOf("Camera", "Weather", "Browser", "Photos", "Mail", "Dialer").take(cols)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(vSpacing),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowSamples.forEachIndexed { rowIdx, rowApps ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(hSpacing)
                    ) {
                        rowApps.forEachIndexed { idx, label ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (settings.drawerItemHeightDp > 0) {
                                            Modifier.heightIn(min = (settings.drawerItemHeightDp * 0.48f).dp)
                                        } else Modifier
                                    )
                                    .padding(itemPad)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(iconSize)
                                        .clip(shape)
                                        .background(
                                            if ((idx + rowIdx) % 2 == 0) {
                                                tokens.accent.copy(alpha = 0.85f)
                                            } else {
                                                tokens.secondaryAccent.copy(alpha = 0.85f)
                                            }
                                        )
                                ) {
                                    Icon(Icons.Rounded.Apps, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                                if (settings.showDrawerLabels) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = label,
                                        fontSize = labelSize,
                                        color = palette.textColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppSearchPreviewContent(settings: LauncherSettings) {
    val tokens = LocalAetherTokens.current
    Box(modifier = Modifier.fillMaxSize()) {
        PreviewWallpaperBackdrop(settings)
        AppListBackgroundLayer(settings = settings, modifier = Modifier.fillMaxSize())
        val palette = resolveAppListContrastPalette(settings, tokens.isDark)
        Column(
            verticalArrangement = if (settings.searchBarPosition == SearchBarPosition.BOTTOM) Arrangement.Bottom else Arrangement.Top,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            if (settings.searchBarPosition != SearchBarPosition.BOTTOM) {
                LauncherSearchBar(settings = settings, query = "calc", readOnly = true)
                Spacer(Modifier.height(settings.searchResultSpacingDp.coerceIn(4, 16).dp))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(tokens.cardSurface.copy(alpha = settings.searchResultBgAlpha.coerceIn(0f, 0.92f)))
                    .border(1.dp, tokens.glassBorder.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size((settings.searchResultIconSizeDp * 0.65f).dp)
                        .clip(settings.iconShape.toComposeShape())
                        .background(tokens.accent)
                ) {
                    Icon(Icons.Rounded.Apps, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text("Calculator", color = palette.textColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
            if (settings.searchBarPosition == SearchBarPosition.BOTTOM) {
                Spacer(Modifier.height(settings.searchResultSpacingDp.coerceIn(4, 16).dp))
                LauncherSearchBar(settings = settings, query = "calc", readOnly = true)
            }
        }
    }
}

@Composable
private fun ThemePreviewContent(settings: LauncherSettings) {
    val tokens = LocalAetherTokens.current
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(tokens.backgroundGradientStart, tokens.backgroundGradientEnd)
                )
            )
            .padding(14.dp)
    ) {
        Text(
            text = settings.selectedTheme.title,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = settings.selectedTheme.subtitle,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aetherGlass(cornerRadius = 14.dp)
                    .padding(10.dp)
            ) {
                Column {
                    Text("Glass Card", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(tokens.accent)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("Primary Accent", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aetherGlass(cornerRadius = 14.dp)
                    .padding(10.dp)
            ) {
                Column {
                    Text("Secondary", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(tokens.secondaryAccent)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("Highlight", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetAndClockPreviewContent(settings: LauncherSettings, weather: WeatherState) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        PreviewWallpaperBackdrop(settings)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BuiltInClockWidget(
                settings = settings,
                weather = weather,
                fixedTimeMillis = 1765704600000L
            )
            if (settings.weatherEnabled && !settings.widgetThemeStyle.includesWeather && settings.weatherSize == WeatherWidgetSize.SMALL) {
                BuiltInWeatherWidget(
                    weather = weather,
                    settings = settings,
                    onRefresh = {},
                    onClick = {}
                )
            }
        }
    }
}

@Composable
private fun WeatherPreviewContent(settings: LauncherSettings, weather: WeatherState) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        PreviewWallpaperBackdrop(settings)
        Box(modifier = Modifier.padding(12.dp)) {
            BuiltInWeatherWidget(
                weather = weather,
                settings = settings,
                onRefresh = {},
                onClick = {}
            )
        }
    }
}

@Composable
private fun GlassPreviewContent(settings: LauncherSettings) {
    val tokens = LocalAetherTokens.current
    Box(modifier = Modifier.fillMaxSize()) {
        PreviewWallpaperBackdrop(settings)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(105.dp)
                    .aetherGlass()
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = if (settings.glassLowPowerFallback) "Low-Power Glass" else "Frosted Surface",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Alpha ${(settings.transparencyAlpha * 100).roundToInt()}% • Radius ${settings.glassCornerRadiusDp}dp",
                        fontSize = 11.sp,
                        color = tokens.accent
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(0.75f)
                    .height(105.dp)
                    .aetherGlass(borderAlphaMultiplier = 1.25f)
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
                    Text("Border", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Text("${(settings.glassBorderOpacity * 100).roundToInt()}%", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = tokens.accent)
                }
            }
        }
    }
}

@Composable
private fun GestureInteractivePreviewContent(settings: LauncherSettings) {
    val tokens = LocalAetherTokens.current
    var lastDetected by remember { mutableStateOf("Tap, double-tap, long-press, or swipe here") }
    var dragDy by remember { mutableFloatStateOf(0f) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(listOf(tokens.backgroundGradientStart, tokens.backgroundGradientEnd))
            )
            .testTag("gesture_preview_pad")
            .pointerInput(settings) {
                detectTapGestures(
                    onTap = { lastDetected = "Single Tap → ${settings.homeSingleTapAction.label}" },
                    onDoubleTap = { lastDetected = "Double Tap → ${settings.homeDoubleTapAction.label}" },
                    onLongPress = { lastDetected = "Long Press → ${settings.homeLongPressAction.label}" }
                )
            }
            .pointerInput(settings) {
                detectVerticalDragGestures(
                    onDragStart = { dragDy = 0f },
                    onVerticalDrag = { _, amt -> dragDy += amt },
                    onDragEnd = {
                        lastDetected = when {
                            dragDy < -40f -> "Swipe Up → ${settings.swipeUpAction.label}"
                            dragDy > 40f -> "Swipe Down → ${settings.swipeDownAction.label}"
                            else -> lastDetected
                        }
                        dragDy = 0f
                    }
                )
            }
            .padding(14.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = lastDetected,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "App List Swipe Down → ${settings.drawerSwipeDownAction.label}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PerformancePreviewContent(settings: LauncherSettings) {
    val tokens = LocalAetherTokens.current
    val motionActive = settings.animationsEnabled && !settings.reducedMotion
    val shift = if (motionActive) {
        val transition = rememberInfiniteTransition(label = "perf_motion")
        val v by transition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
            label = "motion_dot"
        )
        v
    } else {
        0f
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.cardSurface)
            .padding(14.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (motionActive) "Fluid Springs Active" else "Reduced Motion Mode",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.accent
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset((shift * 64f).roundToInt(), 0) }
                        .size(22.dp, 12.dp)
                        .clip(CircleShape)
                        .background(tokens.accent)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (settings.glassLowPowerFallback) "Lightweight Glass Enabled" else "Full Glass Highlights Enabled",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
