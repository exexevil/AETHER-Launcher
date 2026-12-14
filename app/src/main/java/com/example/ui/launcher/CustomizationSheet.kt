package com.example.ui.launcher

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.AccentPreset
import com.example.core.model.AetherThemeId
import com.example.core.model.AvailableWidgetInfo
import com.example.core.model.BuiltInWallpaper
import com.example.core.model.IconShapeOption
import com.example.core.model.LauncherSettings
import com.example.core.model.NetrokonaLocation
import com.example.core.model.WidgetThemeStyle
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.themeSpecFor
import com.example.ui.theme.toColors
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizationSheet(
    settings: LauncherSettings,
    initialTab: Int = 0,
    availableWidgets: List<AvailableWidgetInfo>,
    onLoadWidgets: () -> Unit,
    onAddAndroidWidget: (AvailableWidgetInfo) -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onPickCustomWallpaper: (Uri) -> Unit,
    onOpenFullSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0=Quick, 1=Widgets, 2=Wallpaper, 3=Grid, 4=Style

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickCustomWallpaper(uri)
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 1) onLoadWidgets()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Customize AETHER",
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Personalize your space in real time",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenFullSettings()
                    },
                    modifier = Modifier.testTag("open_all_settings_btn")
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("All Settings")
                }
            }

            Spacer(Modifier.height(14.dp))

            val tabs = listOf("Quick", "Widgets", "Wallpaper", "Grid", "Style")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs.size) { idx ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(tabs[idx]) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            when (selectedTab) {
                0 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickCustomizeCard(
                            icon = Icons.Rounded.Widgets,
                            title = "Widgets",
                            subtitle = "Android & 10 Styles",
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTab = 1 }
                        )
                        QuickCustomizeCard(
                            icon = Icons.Rounded.Wallpaper,
                            title = "Wallpaper",
                            subtitle = "Home crop, blur & photos",
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTab = 2 }
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickCustomizeCard(
                            icon = Icons.Rounded.GridView,
                            title = "Grid & Dock",
                            subtitle = "${settings.gridColumns}×${settings.gridRows} layout",
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTab = 3 }
                        )
                        QuickCustomizeCard(
                            icon = Icons.Rounded.Palette,
                            title = "Themes & Icons",
                            subtitle = settings.selectedTheme.title,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTab = 4 }
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = tokens.cardSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Show Home Search Bar", fontWeight = FontWeight.Medium)
                                Text(
                                    "Quick app search pill at top of home",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.showHomeSearchBar,
                                onCheckedChange = { checked ->
                                    onUpdateSettings { it.copy(showHomeSearchBar = checked) }
                                }
                            )
                        }
                    }
                }

                1 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = tokens.cardSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Built-in AETHER Widgets", fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Clock & Date Widget")
                                    Switch(
                                        checked = settings.clockEnabled,
                                        onCheckedChange = { v -> onUpdateSettings { it.copy(clockEnabled = v) } }
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Weather (${NetrokonaLocation.SHORT_NAME})")
                                    Switch(
                                        checked = settings.weatherEnabled,
                                        onCheckedChange = { v -> onUpdateSettings { it.copy(weatherEnabled = v) } }
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(WidgetThemeStyle.entries) { style ->
                                        FilterChip(
                                            selected = settings.widgetThemeStyle == style,
                                            onClick = { onUpdateSettings { it.copy(widgetThemeStyle = style) } },
                                            label = { Text(style.label, fontSize = 12.sp) }
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Installed Android Widgets (${availableWidgets.size})",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        LazyColumn(
                            modifier = Modifier.height(250.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            items(availableWidgets, key = { it.providerInfo.provider.flattenToString() }) { widget ->
                                Surface(
                                    color = tokens.cardSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onAddAndroidWidget(widget)
                                            onDismiss()
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val bmp = remember(widget.previewBitmap) {
                                            widget.previewBitmap?.asImageBitmap()
                                        }
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp,
                                                contentDescription = widget.label,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                            )
                                            Spacer(Modifier.width(12.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = widget.label,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${widget.appName} • ${widget.minSpanX}×${widget.minSpanY}",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Add widget",
                                            tint = tokens.accent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(BuiltInWallpaper.entries) { option ->
                                FilterChip(
                                    selected = settings.wallpaperSource == option,
                                    onClick = {
                                        if (option == BuiltInWallpaper.CUSTOM_PHOTO && settings.customWallpaperPath == null) {
                                            photoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        } else {
                                            onUpdateSettings { it.copy(wallpaperSource = option) }
                                        }
                                    },
                                    label = { Text(option.label) }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Choose Home Photo from Gallery")
                        }

                        if (settings.wallpaperSource == BuiltInWallpaper.CUSTOM_PHOTO) {
                            Text("Crop Zoom (${String.format(Locale.US, "%.1f", settings.wallpaperCropScale)}×)", fontSize = 13.sp)
                            Slider(
                                value = settings.wallpaperCropScale,
                                onValueChange = { v -> onUpdateSettings { it.copy(wallpaperCropScale = v) } },
                                valueRange = 1.0f..2.5f
                            )
                            Text("Horizontal Position", fontSize = 13.sp)
                            Slider(
                                value = settings.wallpaperOffsetX,
                                onValueChange = { v -> onUpdateSettings { it.copy(wallpaperOffsetX = v) } },
                                valueRange = -1.0f..1.0f
                            )
                        }

                        Text("Wallpaper Dim (${(settings.wallpaperDim * 100).toInt()}%)", fontSize = 13.sp)
                        Slider(
                            value = settings.wallpaperDim,
                            onValueChange = { v -> onUpdateSettings { it.copy(wallpaperDim = v) } },
                            valueRange = 0f..0.65f
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Soft Wallpaper Blur")
                            Switch(
                                checked = settings.wallpaperBlurEnabled,
                                onCheckedChange = { v -> onUpdateSettings { it.copy(wallpaperBlurEnabled = v) } }
                            )
                        }
                    }
                }

                3 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Grid Columns: ${settings.gridColumns}", fontWeight = FontWeight.Medium)
                        Slider(
                            value = settings.gridColumns.toFloat(),
                            onValueChange = { v -> onUpdateSettings { it.copy(gridColumns = v.toInt()) } },
                            valueRange = 3f..6f,
                            steps = 2
                        )
                        Text("Grid Rows: ${settings.gridRows}", fontWeight = FontWeight.Medium)
                        Slider(
                            value = settings.gridRows.toFloat(),
                            onValueChange = { v -> onUpdateSettings { it.copy(gridRows = v.toInt()) } },
                            valueRange = 4f..7f,
                            steps = 2
                        )
                        Text("Icon Size: ${settings.homeIconSizeDp}dp", fontWeight = FontWeight.Medium)
                        Slider(
                            value = settings.homeIconSizeDp.toFloat(),
                            onValueChange = { v -> onUpdateSettings { it.copy(homeIconSizeDp = v.toInt()) } },
                            valueRange = 42f..72f
                        )
                        Text("Dock Icons: ${settings.dockIconCount}", fontWeight = FontWeight.Medium)
                        Slider(
                            value = settings.dockIconCount.toFloat(),
                            onValueChange = { v -> onUpdateSettings { it.copy(dockIconCount = v.toInt()) } },
                            valueRange = 2f..6f,
                            steps = 3
                        )
                    }
                }

                4 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Launcher Theme", fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AetherThemeId.entries) { theme ->
                                val spec = themeSpecFor(theme)
                                val selected = settings.selectedTheme == theme
                                FilterChip(
                                    selected = selected,
                                    onClick = { onUpdateSettings { it.copy(selectedTheme = theme) } },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(spec.primaryAccent)
                                        )
                                    },
                                    label = { Text(theme.title) }
                                )
                            }
                        }

                        Text("Accent Color", fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(AccentPreset.entries) { preset ->
                                val (c1, _) = preset.toColors()
                                val selected = !settings.useCustomAccent && settings.accentPreset == preset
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
                                        .clickable {
                                            onUpdateSettings {
                                                it.copy(useCustomAccent = false, accentPreset = preset)
                                            }
                                        }
                                )
                            }
                        }

                        Text("Icon Shape", fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IconShapeOption.entries) { shapeOpt ->
                                FilterChip(
                                    selected = settings.iconShape == shapeOpt,
                                    onClick = { onUpdateSettings { it.copy(iconShape = shapeOpt) } },
                                    label = { Text(shapeOpt.label) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickCustomizeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    Surface(
        color = tokens.cardSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = title, tint = tokens.accent)
            Spacer(Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
