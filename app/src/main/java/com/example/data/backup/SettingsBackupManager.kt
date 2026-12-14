package com.example.data.backup

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.core.model.LauncherSettings
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@JsonClass(generateAdapter = false)
data class SettingsBackupEnvelope(
    val format: String? = null,
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val appId: String? = null,
    val appVersion: String? = null,
    val exportedAtIso: String? = null,
    val exportedAtEpochMs: Long? = null,
    val settings: LauncherSettings? = null
) {
    companion object {
        const val BACKUP_FORMAT = "aether_launcher_settings_backup"
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

data class ParsedBackupFile(
    val displayName: String,
    val envelope: SettingsBackupEnvelope
)

class SettingsBackupManager(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val envelopeAdapter = moshi.adapter(SettingsBackupEnvelope::class.java)
        .indent("  ")

    fun suggestedBackupFileName(nowMillis: Long = System.currentTimeMillis()): String {
        val date = Instant.ofEpochMilli(nowMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        return "aether-launcher-settings-${date.format(DateTimeFormatter.ISO_LOCAL_DATE)}.json"
    }

    fun encodeBackupJson(
        settings: LauncherSettings,
        exportedAtMillis: Long = System.currentTimeMillis()
    ): String {
        val isoTimestamp = Instant.ofEpochMilli(exportedAtMillis).toString()
        val envelope = SettingsBackupEnvelope(
            format = SettingsBackupEnvelope.BACKUP_FORMAT,
            schemaVersion = SettingsBackupEnvelope.CURRENT_SCHEMA_VERSION,
            appId = context.packageName,
            appVersion = resolveAppVersionName(),
            exportedAtIso = isoTimestamp,
            exportedAtEpochMs = exportedAtMillis,
            settings = settings
        )
        return envelopeAdapter.toJson(envelope)
    }

    fun decodeBackupJson(rawJson: String): Result<SettingsBackupEnvelope> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("The selected backup file is empty."))
        }
        val parsed = runCatching { envelopeAdapter.fromJson(trimmed) }
            .getOrElse { error ->
                return Result.failure(
                    IllegalArgumentException(
                        "Invalid backup file format. Please select a valid AETHER Launcher JSON backup.",
                        error
                    )
                )
            }
            ?: return Result.failure(
                IllegalArgumentException("Unable to read backup content from the selected file.")
            )

        if (parsed.format != SettingsBackupEnvelope.BACKUP_FORMAT || parsed.settings == null) {
            return Result.failure(
                IllegalArgumentException("Selected JSON file is not an AETHER Launcher settings backup.")
            )
        }

        if (parsed.schemaVersion < 1) {
            return Result.failure(
                IllegalArgumentException("Unsupported backup version (${parsed.schemaVersion}).")
            )
        }

        return Result.success(parsed)
    }

    suspend fun exportSettingsToUri(uri: Uri, settings: LauncherSettings): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val json = encodeBackupJson(settings)
                val outputStream = context.contentResolver.openOutputStream(uri, "wt")
                    ?: context.contentResolver.openOutputStream(uri)
                    ?: throw IOException("Could not open destination file for writing.")

                outputStream.use { stream ->
                    stream.write(json.toByteArray(Charsets.UTF_8))
                    stream.flush()
                }
                resolveDisplayName(uri) ?: suggestedBackupFileName()
            }
        }

    suspend fun readBackupFromUri(uri: Uri): Result<ParsedBackupFile> =
        withContext(Dispatchers.IO) {
            val displayName = resolveDisplayName(uri) ?: "backup.json"
            val rawBytesResult = runCatching {
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: throw IOException("Could not open the selected backup file.")
                inputStream.use { stream ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val read = stream.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_BACKUP_BYTES) {
                            throw IllegalArgumentException("Selected file is too large to be a settings backup.")
                        }
                        output.write(buffer, 0, read)
                    }
                    output.toString(Charsets.UTF_8.name())
                }
            }
            val rawText = rawBytesResult.getOrElse { return@withContext Result.failure(it) }
            val decoded = decodeBackupJson(rawText)
            decoded.map { envelope ->
                ParsedBackupFile(displayName = displayName, envelope = envelope)
            }
        }

    fun formatBackupTimestamp(envelope: SettingsBackupEnvelope): String? {
        val epoch = envelope.exportedAtEpochMs
        if (epoch != null && epoch > 0L) {
            val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy • HH:mm", Locale.getDefault())
            return Instant.ofEpochMilli(epoch)
                .atZone(ZoneId.systemDefault())
                .format(formatter)
        }
        return envelope.exportedAtIso?.takeIf { it.isNotBlank() }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        val queried = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
        }.getOrNull()
        return queried?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment?.substringAfterLast('/')
    }

    private fun resolveAppVersionName(): String {
        return runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            info.versionName ?: "1.0.0"
        }.getOrDefault("1.0.0")
    }

    companion object {
        private const val MAX_BACKUP_BYTES = 2 * 1024 * 1024
    }
}
