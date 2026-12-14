package com.example.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.backup.ParsedBackupFile
import com.example.ui.theme.LocalAetherTokens
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class BackupStatusFeedback(
    val isSuccess: Boolean,
    val message: String
)

fun LazyListScope.backupRestoreSettingsItems(
    isBusy: Boolean,
    statusFeedback: BackupStatusFeedback?,
    onExportBackupClick: () -> Unit,
    onRestoreBackupClick: () -> Unit
) {
    if (statusFeedback != null) {
        item {
            val tokens = LocalAetherTokens.current
            val containerColor = if (statusFeedback.isSuccess) {
                tokens.accent.copy(alpha = 0.16f)
            } else {
                MaterialTheme.colorScheme.errorContainer
            }
            val contentColor = if (statusFeedback.isSuccess) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onErrorContainer
            }
            val iconTint = if (statusFeedback.isSuccess) {
                tokens.accent
            } else {
                MaterialTheme.colorScheme.error
            }
            Surface(
                color = containerColor,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("backup_restore_status_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Icon(
                        imageVector = if (statusFeedback.isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                        contentDescription = if (statusFeedback.isSuccess) "Success" else "Error",
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = statusFeedback.message,
                        color = contentColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    if (isBusy) {
        item {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("backup_restore_progress")
            )
        }
    }

    item {
        SettingCard {
            Text(
                text = "Export Settings Backup",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = LocalAetherTokens.current.accent
            )
            Text(
                text = "Save all AETHER Launcher preferences (themes, home grid, dock, app list spacing, search bar, clock, weather, glass effects, and gestures) to a readable .json file in Google Drive, Google Files, internal storage, or any supported storage provider.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onExportBackupClick,
                enabled = !isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("export_backup_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.UploadFile,
                    contentDescription = "Export Backup",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Export Backup (.json)")
            }
        }
    }

    item {
        SettingCard {
            Text(
                text = "Restore Backup",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = LocalAetherTokens.current.accent
            )
            Text(
                text = "Select an existing AETHER Launcher backup JSON file from your device or cloud storage. You will be asked to confirm before your current settings are replaced.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onRestoreBackupClick,
                enabled = !isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("restore_backup_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "Restore Backup",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Restore Backup")
            }
        }
    }
}

@Composable
fun RestoreBackupConfirmationDialog(
    pendingBackup: ParsedBackupFile,
    onConfirmRestore: () -> Unit,
    onDismiss: () -> Unit
) {
    val timestampLabel = pendingBackup.envelope.exportedAtEpochMs
        ?.takeIf { it > 0L }
        ?.let { epoch ->
            val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy • HH:mm", Locale.getDefault())
            Instant.ofEpochMilli(epoch)
                .atZone(ZoneId.systemDefault())
                .format(formatter)
        }
        ?: pendingBackup.envelope.exportedAtIso?.takeIf { it.isNotBlank() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Restore Settings Backup?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "File: ${pendingBackup.displayName}",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                if (timestampLabel != null) {
                    Text(
                        text = "Exported: $timestampLabel",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Restoring this backup will replace your current AETHER Launcher settings. Existing preferences will be overwritten.",
                    fontSize = 13.sp
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmRestore,
                modifier = Modifier.testTag("confirm_restore_backup_button")
            ) {
                Text("Restore")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_restore_backup_button")
            ) {
                Text("Cancel")
            }
        }
    )
}
