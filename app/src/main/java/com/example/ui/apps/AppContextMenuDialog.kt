package com.example.ui.apps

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.HomePlacement
import com.example.core.model.IconShapeOption
import com.example.core.model.InstalledApp
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.toComposeShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContextMenuDialog(
    app: InstalledApp,
    homePlacement: HomePlacement?,
    iconShape: IconShapeOption,
    onOpen: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onShare: () -> Unit,
    onAddToHome: () -> Unit,
    onAddToDock: () -> Unit,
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
    var showRenameDialog by remember { mutableStateOf(false) }
    var showIconEditor by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val bmp = remember(app.iconBitmap) { app.iconBitmap?.asImageBitmap() }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(iconShape.toComposeShape())
                        .background(tokens.cardSurface)
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = app.displayLabel,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.displayLabel, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(
                        app.packageName,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = tokens.glassBorder)
            Spacer(Modifier.height(8.dp))

            ContextActionRow(Icons.AutoMirrored.Rounded.OpenInNew, "Open") {
                onDismiss()
                onOpen()
            }
            ContextActionRow(Icons.Rounded.Info, "App Information") {
                onDismiss()
                onAppInfo()
            }
            if (homePlacement == null) {
                ContextActionRow(Icons.AutoMirrored.Rounded.AddToHomeScreen, "Add to Home Screen") {
                    onDismiss()
                    onAddToHome()
                }
                ContextActionRow(Icons.AutoMirrored.Rounded.AddToHomeScreen, "Pin to Dock") {
                    onDismiss()
                    onAddToDock()
                }
            } else {
                ContextActionRow(Icons.Rounded.OpenWith, "Move / Reposition") {
                    onDismiss()
                    onMoveOnHome()
                }
                ContextActionRow(Icons.Rounded.RemoveCircleOutline, "Remove from Home Screen") {
                    onDismiss()
                    onRemoveFromHome()
                }
            }

            ContextActionRow(Icons.Rounded.DriveFileRenameOutline, "Rename Application") {
                showRenameDialog = true
            }
            ContextActionRow(Icons.Rounded.Image, "Change Icon") {
                showIconEditor = true
            }
            ContextActionRow(Icons.Rounded.VisibilityOff, "Hide Application") {
                onDismiss()
                onHideApp()
            }
            ContextActionRow(Icons.Rounded.Share, "Share") {
                onDismiss()
                onShare()
            }
            ContextActionRow(
                icon = Icons.Rounded.DeleteOutline,
                label = "Uninstall",
                tint = MaterialTheme.colorScheme.error
            ) {
                onDismiss()
                onUninstall()
            }
        }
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
                val bmp = remember(app.iconBitmap) { app.iconBitmap?.asImageBitmap() }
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
                    Text("Crop Zoom (${String.format("%.1f", scale)}×)", fontSize = 12.sp)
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
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = tint
        )
    }
}
