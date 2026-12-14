package com.example.ui.apps

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.core.model.HomePlacement
import com.example.core.model.IconShapeOption
import com.example.core.model.InstalledApp
import com.example.ui.components.aetherGlass
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.toComposeShape
import java.util.Locale
import kotlin.math.roundToInt

internal fun computeFloatingMenuOffset(
    anchorRect: Rect?,
    menuSize: IntSize,
    containerSize: IntSize,
    safeTopPx: Float,
    safeBottomPx: Float,
    edgePaddingPx: Float,
    gapPx: Float
): IntOffset {
    if (containerSize.width <= 0 || containerSize.height <= 0 || menuSize.width <= 0 || menuSize.height <= 0) {
        return IntOffset.Zero
    }
    if (anchorRect == null) {
        val cx = ((containerSize.width - menuSize.width) / 2f).coerceAtLeast(edgePaddingPx).roundToInt()
        val cy = ((containerSize.height - menuSize.height) / 2f).coerceAtLeast(safeTopPx).roundToInt()
        return IntOffset(cx, cy)
    }

    val maxX = (containerSize.width - menuSize.width - edgePaddingPx).coerceAtLeast(edgePaddingPx)
    val desiredX = anchorRect.center.x - menuSize.width / 2f
    val x = desiredX.coerceIn(edgePaddingPx, maxX).roundToInt()

    val minY = safeTopPx
    val maxY = (containerSize.height - safeBottomPx - menuSize.height).coerceAtLeast(minY)
    val spaceBelow = containerSize.height - safeBottomPx - (anchorRect.bottom + gapPx)
    val spaceAbove = (anchorRect.top - gapPx) - safeTopPx

    val rawY = when {
        spaceBelow >= menuSize.height -> anchorRect.bottom + gapPx
        spaceAbove >= menuSize.height -> anchorRect.top - gapPx - menuSize.height
        spaceBelow >= spaceAbove -> anchorRect.bottom + gapPx
        else -> anchorRect.top - gapPx - menuSize.height
    }
    val y = rawY.coerceIn(minY, maxY).roundToInt()
    return IntOffset(x, y)
}

@Composable
fun AppContextMenuDialog(
    app: InstalledApp,
    homePlacement: HomePlacement?,
    anchorRect: Rect? = null,
    isFavoriteInDock: Boolean = homePlacement?.isDock == true,
    reducedMotion: Boolean = false,
    iconShape: IconShapeOption,
    onOpen: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onShare: () -> Unit,
    onAddToHome: () -> Unit,
    onAddToDock: () -> Unit,
    onRemoveFromDock: () -> Unit = {},
    onMoveOnHome: () -> Unit,
    onRemoveFromHome: () -> Unit,
    onHideApp: () -> Unit,
    onRenameApp: (String?) -> Unit,
    onSaveCustomIcon: (Uri, Float, Float, Float) -> Unit,
    onUpdateCustomIconTransform: (Float, Float, Float) -> Unit,
    onResetCustomIcon: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    val density = LocalDensity.current
    var showRenameDialog by remember { mutableStateOf(false) }
    var showIconEditor by remember { mutableStateOf(false) }
    var showUninstallConfirm by remember { mutableStateOf(false) }

    var entered by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(Unit) { entered = true }

    val animProgress by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.82f, stiffness = 560f),
        label = "floating_menu_entrance"
    )
    val panelScale = if (reducedMotion) 1f else (0.90f + 0.10f * animProgress)
    val panelAlpha = if (reducedMotion) 1f else animProgress.coerceIn(0f, 1f)

    BackHandler {
        when {
            showUninstallConfirm -> showUninstallConfirm = false
            showRenameDialog -> showRenameDialog = false
            showIconEditor -> showIconEditor = false
            else -> onDismiss()
        }
    }

    val safeTopPx = WindowInsets.statusBars.getTop(density).toFloat() + with(density) { 8.dp.toPx() }
    val safeBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat() + with(density) { 10.dp.toPx() }
    val edgePaddingPx = with(density) { 12.dp.toPx() }
    val gapPx = with(density) { 10.dp.toPx() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(50f)
    ) {
        val containerSize = IntSize(
            width = with(density) { maxWidth.toPx() }.roundToInt(),
            height = with(density) { maxHeight.toPx() }.roundToInt()
        )
        var menuSize by remember { mutableStateOf(IntSize.Zero) }
        val maxMenuHeight = (maxHeight - 48.dp).coerceAtLeast(220.dp)
        val menuWidth = maxWidth.coerceAtMost(298.dp).coerceAtLeast(244.dp)

        // Outside tap scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.Black.copy(alpha = (if (tokens.isDark) 0.36f else 0.22f) * panelAlpha)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .testTag("context_menu_scrim")
        )

        val menuOffset = remember(anchorRect, menuSize, containerSize, safeTopPx, safeBottomPx) {
            computeFloatingMenuOffset(
                anchorRect = anchorRect,
                menuSize = menuSize,
                containerSize = containerSize,
                safeTopPx = safeTopPx,
                safeBottomPx = safeBottomPx,
                edgePaddingPx = edgePaddingPx,
                gapPx = gapPx
            )
        }

        val dividerColor = tokens.glassBorder.copy(alpha = 0.45f)
        val surfaceTint = if (tokens.isDark) Color(0xFF161A26) else Color(0xFFF8FAFC)
        val primaryTextColor = if (tokens.isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
        val mutedTextColor = if (tokens.isDark) Color(0xFF94A3B8) else Color(0xFF475569)

        Box(
            modifier = Modifier
                .offset { menuOffset }
                .width(menuWidth)
                .heightIn(max = maxMenuHeight)
                .onSizeChanged { menuSize = it }
                .graphicsLayer {
                    alpha = panelAlpha
                    scaleX = panelScale
                    scaleY = panelScale
                }
                .aetherGlass(
                    cornerRadius = 22.dp,
                    alphaOverride = if (tokens.isDark) 0.90f else 0.94f,
                    tintOverride = surfaceTint,
                    borderAlphaMultiplier = 1.35f,
                    enableShadow = !tokens.glassLowPowerFallback
                )
                // Consume taps inside panel body so background scrim isn't triggered accidentally
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .testTag("app_context_menu_panel")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                // Compact Selected App Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    val bmp = app.iconImageBitmap ?: remember(app.iconBitmap) { app.iconBitmap?.asImageBitmap() }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(iconShape.toComposeShape())
                            .background(tokens.accent.copy(alpha = 0.16f))
                    ) {
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = app.displayLabel,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = app.displayLabel,
                                tint = primaryTextColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.displayLabel,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = primaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = app.packageName,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            color = mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = tokens.accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = when {
                                homePlacement?.isDock == true -> "Dock"
                                homePlacement != null -> "Home"
                                else -> "App List"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tokens.accent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = dividerColor)
                Spacer(Modifier.height(4.dp))

                // Group 1: Launch & System Info
                ContextActionRow(
                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                    label = "Open",
                    tint = primaryTextColor,
                    testTag = "ctx_action_open"
                ) {
                    onDismiss()
                    onOpen()
                }
                ContextActionRow(
                    icon = Icons.Rounded.Info,
                    label = "App Info",
                    tint = primaryTextColor,
                    testTag = "ctx_action_app_info"
                ) {
                    onDismiss()
                    onAppInfo()
                }

                HorizontalDivider(color = dividerColor, modifier = Modifier.padding(vertical = 4.dp))

                // Group 2: Home & Favorites
                if (homePlacement == null) {
                    ContextActionRow(
                        icon = Icons.AutoMirrored.Rounded.AddToHomeScreen,
                        label = "Add to Home Screen",
                        tint = primaryTextColor,
                        testTag = "ctx_action_add_home"
                    ) {
                        onDismiss()
                        onAddToHome()
                    }
                    if (isFavoriteInDock) {
                        ContextActionRow(
                            icon = Icons.Rounded.StarOutline,
                            label = "Remove from Favorites",
                            tint = primaryTextColor,
                            testTag = "ctx_action_remove_favorites"
                        ) {
                            onDismiss()
                            onRemoveFromDock()
                        }
                    } else {
                        ContextActionRow(
                            icon = Icons.Rounded.Star,
                            label = "Add to Favorites",
                            tint = tokens.accent,
                            testTag = "ctx_action_add_favorites"
                        ) {
                            onDismiss()
                            onAddToDock()
                        }
                    }
                } else {
                    ContextActionRow(
                        icon = Icons.Rounded.OpenWith,
                        label = "Move / Reposition",
                        tint = primaryTextColor,
                        testTag = "ctx_action_move"
                    ) {
                        onDismiss()
                        onMoveOnHome()
                    }
                    if (!homePlacement.isDock) {
                        if (isFavoriteInDock) {
                            ContextActionRow(
                                icon = Icons.Rounded.StarOutline,
                                label = "Remove from Favorites",
                                tint = primaryTextColor,
                                testTag = "ctx_action_remove_favorites"
                            ) {
                                onDismiss()
                                onRemoveFromDock()
                            }
                        } else {
                            ContextActionRow(
                                icon = Icons.Rounded.Star,
                                label = "Add to Favorites",
                                tint = tokens.accent,
                                testTag = "ctx_action_add_favorites"
                            ) {
                                onDismiss()
                                onAddToDock()
                            }
                        }
                    }
                    ContextActionRow(
                        icon = Icons.Rounded.RemoveCircleOutline,
                        label = if (homePlacement.isDock) "Remove from Favorites" else "Remove from Home",
                        tint = primaryTextColor,
                        testTag = "ctx_action_remove_home"
                    ) {
                        onDismiss()
                        onRemoveFromHome()
                    }
                }

                HorizontalDivider(color = dividerColor, modifier = Modifier.padding(vertical = 4.dp))

                // Group 3: Personalization & Sharing
                ContextActionRow(
                    icon = Icons.Rounded.DriveFileRenameOutline,
                    label = "Rename App",
                    tint = primaryTextColor,
                    testTag = "ctx_action_rename"
                ) {
                    showRenameDialog = true
                }
                ContextActionRow(
                    icon = Icons.Rounded.Image,
                    label = "Customize Icon",
                    tint = primaryTextColor,
                    testTag = "ctx_action_customize_icon"
                ) {
                    showIconEditor = true
                }
                ContextActionRow(
                    icon = Icons.Rounded.VisibilityOff,
                    label = "Hide App",
                    tint = primaryTextColor,
                    testTag = "ctx_action_hide"
                ) {
                    onDismiss()
                    onHideApp()
                }
                ContextActionRow(
                    icon = Icons.Rounded.Share,
                    label = "Share",
                    tint = primaryTextColor,
                    testTag = "ctx_action_share"
                ) {
                    onDismiss()
                    onShare()
                }

                HorizontalDivider(color = dividerColor, modifier = Modifier.padding(vertical = 4.dp))

                // Group 4: Destructive
                ContextActionRow(
                    icon = Icons.Rounded.DeleteOutline,
                    label = "Uninstall",
                    tint = MaterialTheme.colorScheme.error,
                    testTag = "ctx_action_uninstall"
                ) {
                    showUninstallConfirm = true
                }
            }
        }
    }

    if (showUninstallConfirm) {
        AlertDialog(
            onDismissRequest = { showUninstallConfirm = false },
            title = { Text("Uninstall ${app.displayLabel}?") },
            text = {
                Text(
                    "Android will prompt you to remove ${app.displayLabel} (${app.packageName}) from your device.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showUninstallConfirm = false
                        onDismiss()
                        onUninstall()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_uninstall_button")
                ) {
                    Text("Uninstall")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showUninstallConfirm = false },
                    modifier = Modifier.testTag("cancel_uninstall_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showRenameDialog) {
        var nameInput by remember { mutableStateOf(app.displayLabel) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Application") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Original name: ${app.originalLabel}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        singleLine = true,
                        label = { Text("Display Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRenameApp(nameInput)
                    showRenameDialog = false
                    onDismiss()
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onRenameApp(null)
                        showRenameDialog = false
                        onDismiss()
                    }) {
                        Text("Restore")
                    }
                    TextButton(onClick = { showRenameDialog = false }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    if (showIconEditor) {
        IconCustomizationDialog(
            app = app,
            iconShape = iconShape,
            onSaveCustomIcon = onSaveCustomIcon,
            onUpdateTransform = onUpdateCustomIconTransform,
            onResetOriginal = {
                onResetCustomIcon()
                showIconEditor = false
                onDismiss()
            },
            onDismiss = { showIconEditor = false }
        )
    }
}

@Composable
private fun IconCustomizationDialog(
    app: InstalledApp,
    iconShape: IconShapeOption,
    onSaveCustomIcon: (Uri, Float, Float, Float) -> Unit,
    onUpdateTransform: (Float, Float, Float) -> Unit,
    onResetOriginal: () -> Unit,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(app.customIconScale) }
    var offsetX by remember { mutableFloatStateOf(app.customIconOffsetX) }
    var offsetY by remember { mutableFloatStateOf(app.customIconOffsetY) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            onSaveCustomIcon(uri, scale, offsetX, offsetY)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize Icon") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val bmp = app.iconImageBitmap ?: remember(app.iconBitmap) { app.iconBitmap?.asImageBitmap() }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(iconShape.toComposeShape())
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline, iconShape.toComposeShape())
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "Icon preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offsetX * size.width * 0.4f
                                    translationY = offsetY * size.height * 0.4f
                                }
                        )
                    }
                }

                Button(
                    onClick = {
                        picker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pick Image from Gallery")
                }

                if (app.customIconPath != null || selectedUri != null) {
                    Text("Crop Zoom (${String.format(Locale.US, "%.1f", scale)}×)", fontSize = 12.sp)
                    Slider(value = scale, onValueChange = { scale = it }, valueRange = 0.8f..2.4f)
                    Text("Horizontal Offset", fontSize = 12.sp)
                    Slider(value = offsetX, onValueChange = { offsetX = it }, valueRange = -1f..1f)
                    Text("Vertical Offset", fontSize = 12.sp)
                    Slider(value = offsetY, onValueChange = { offsetY = it }, valueRange = -1f..1f)
                }

                if (app.customIconPath != null) {
                    OutlinedButton(onClick = onResetOriginal, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Restore Original Icon")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (app.customIconPath != null) {
                    onUpdateTransform(scale, offsetX, offsetY)
                }
                onDismiss()
            }) {
                Text("Done")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun ContextActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
