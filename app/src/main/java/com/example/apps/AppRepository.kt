package com.example.apps

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.core.model.AppCategory
import com.example.core.model.InstalledApp
import com.example.data.local.AetherDao
import com.example.data.local.AppCustomizationEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap

class AppRepository(
    private val context: Context,
    private val dao: AetherDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val packageManager: PackageManager = context.packageManager

    private val iconCache = ConcurrentHashMap<String, Bitmap>()
    private val imageBitmapCache = ConcurrentHashMap<String, ImageBitmap>()
    private val customIconCache = ConcurrentHashMap<String, Bitmap>()
    private val customImageBitmapCache = ConcurrentHashMap<String, ImageBitmap>()
    private val rawAppsFlow = MutableStateFlow<List<RawAppEntry>>(emptyList())
    private val _isInitialLoadDone = MutableStateFlow(false)
    val isInitialLoadDone: StateFlow<Boolean> = _isInitialLoadDone.asStateFlow()

    private data class RawAppEntry(
        val packageName: String,
        val activityName: String,
        val originalLabel: String,
        val firstInstallTime: Long,
        val category: AppCategory,
        val iconBitmap: Bitmap?,
        val iconImageBitmap: ImageBitmap?
    ) {
        val componentKey: String get() = "$packageName/$activityName"
    }

    val appsFlow = combine(
        rawAppsFlow,
        dao.observeAppCustomizations()
    ) { rawList, customizations ->
        val customMap = customizations.associateBy { it.componentKey }
        rawList.map { raw ->
            val custom = customMap[raw.componentKey]
            val customBitmap = custom?.customIconPath?.let { path ->
                loadCustomBitmapCached(raw.componentKey, path)
            }
            val customImage = if (customBitmap != null) {
                customImageBitmapCache.getOrPut(raw.componentKey) { customBitmap.asImageBitmap() }
            } else {
                null
            }
            InstalledApp(
                packageName = raw.packageName,
                activityName = raw.activityName,
                originalLabel = raw.originalLabel,
                displayLabel = custom?.customLabel?.takeIf { it.isNotBlank() } ?: raw.originalLabel,
                customIconPath = custom?.customIconPath,
                customIconScale = custom?.customIconScale ?: 1.0f,
                customIconOffsetX = custom?.customIconOffsetX ?: 0f,
                customIconOffsetY = custom?.customIconOffsetY ?: 0f,
                isHidden = custom?.isHidden ?: false,
                launchCount = custom?.launchCount ?: 0,
                firstInstallTime = raw.firstInstallTime,
                customOrder = custom?.customOrder ?: 0,
                category = raw.category,
                iconBitmap = customBitmap ?: raw.iconBitmap,
                iconImageBitmap = customImage ?: raw.iconImageBitmap
            )
        }
    }.flowOn(Dispatchers.IO)

    private val launcherCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            scope.launch {
                val prefix = "$packageName/"
                iconCache.keys.filter { it.startsWith(prefix) }.forEach {
                    iconCache.remove(it)
                    imageBitmapCache.remove(it)
                }
                customIconCache.keys.filter { it.startsWith(prefix) }.forEach {
                    customIconCache.remove(it)
                    customImageBitmapCache.remove(it)
                }
                dao.deleteHomeItemsByPackage(packageName)
                dao.deleteCustomizationsByPackage(packageName)
                refreshInstalledApps()
            }
        }

        override fun onPackageAdded(packageName: String, user: UserHandle) {
            scope.launch { refreshInstalledApps() }
        }

        override fun onPackageChanged(packageName: String, user: UserHandle) {
            scope.launch {
                val prefix = "$packageName/"
                iconCache.keys.filter { it.startsWith(prefix) }.forEach {
                    iconCache.remove(it)
                    imageBitmapCache.remove(it)
                }
                refreshInstalledApps()
            }
        }

        override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            scope.launch { refreshInstalledApps() }
        }

        override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            scope.launch { refreshInstalledApps() }
        }
    }

    init {
        runCatching { launcherApps.registerCallback(launcherCallback) }
        scope.launch { refreshInstalledApps() }
    }

    fun unregister() {
        runCatching { launcherApps.unregisterCallback(launcherCallback) }
    }

    suspend fun refreshInstalledApps() = withContext(Dispatchers.IO) {
        val user = Process.myUserHandle()
        val activities: List<LauncherActivityInfo> = runCatching {
            launcherApps.getActivityList(null, user)
        }.getOrDefault(emptyList())

        val entries = activities
            .filter { it.applicationInfo.packageName != context.packageName }
            .map { info ->
                val pkg = info.applicationInfo.packageName
                val act = info.componentName.className
                val key = "$pkg/$act"
                val bitmap = iconCache[key] ?: runCatching {
                    val drawable = info.getBadgedIcon(0)
                    drawableToBitmap(drawable, 144).also {
                        iconCache[key] = it
                        imageBitmapCache[key] = it.asImageBitmap()
                    }
                }.getOrNull()
                val imageBitmap = if (bitmap != null) {
                    imageBitmapCache.getOrPut(key) { bitmap.asImageBitmap() }
                } else {
                    null
                }

                val installTime = runCatching {
                    packageManager.getPackageInfo(pkg, 0).firstInstallTime
                }.getOrDefault(0L)

                RawAppEntry(
                    packageName = pkg,
                    activityName = act,
                    originalLabel = info.label?.toString() ?: pkg,
                    firstInstallTime = installTime,
                    category = resolveCategory(info.applicationInfo, pkg),
                    iconBitmap = bitmap,
                    iconImageBitmap = imageBitmap
                )
            }
            .sortedBy { it.originalLabel.lowercase() }

        rawAppsFlow.value = entries
        _isInitialLoadDone.value = true
    }

    fun launchApp(app: InstalledApp): Boolean {
        val launched = runCatching {
            launcherApps.startMainActivity(app.componentName, Process.myUserHandle(), null, null)
            true
        }.getOrElse {
            runCatching {
                val intent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    component = app.componentName
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                }
                context.startActivity(intent)
                true
            }.getOrDefault(false)
        }
        if (launched) {
            scope.launch {
                val existing = dao.getCustomization(app.componentKey)
                if (existing == null) {
                    dao.upsertCustomization(
                        AppCustomizationEntity(
                            componentKey = app.componentKey,
                            packageName = app.packageName,
                            launchCount = 1
                        )
                    )
                } else {
                    dao.incrementLaunchCount(app.componentKey)
                }
            }
        }
        return launched
    }

    fun openAppInfo(app: InstalledApp) {
        runCatching {
            launcherApps.startAppDetailsActivity(app.componentName, Process.myUserHandle(), null, null)
        }.onFailure {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${app.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun uninstallApp(app: InstalledApp) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:${app.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun shareApp(app: InstalledApp) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Check out ${app.displayLabel}: https://play.google.com/store/apps/details?id=${app.packageName}"
            )
        }
        val chooser = Intent.createChooser(shareIntent, "Share ${app.displayLabel}").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    suspend fun renameApp(app: InstalledApp, newLabel: String?) = withContext(Dispatchers.IO) {
        val current = dao.getCustomization(app.componentKey) ?: AppCustomizationEntity(
            componentKey = app.componentKey,
            packageName = app.packageName
        )
        dao.upsertCustomization(
            current.copy(customLabel = newLabel?.trim()?.takeIf { it.isNotEmpty() })
        )
    }

    suspend fun setAppHidden(app: InstalledApp, hidden: Boolean) = withContext(Dispatchers.IO) {
        val current = dao.getCustomization(app.componentKey) ?: AppCustomizationEntity(
            componentKey = app.componentKey,
            packageName = app.packageName
        )
        dao.upsertCustomization(current.copy(isHidden = hidden))
        if (hidden) {
            dao.deleteHomeItemsByPackage(app.packageName)
        }
    }

    suspend fun setCustomIcon(
        app: InstalledApp,
        sourceUri: Uri,
        scale: Float,
        offsetX: Float,
        offsetY: Float
    ): Boolean = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "custom_icons").apply { mkdirs() }
        val safeName = app.componentKey.replace("/", "_").replace(".", "_") + ".png"
        val destFile = File(dir, safeName)

        val saved = runCatching {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                val raw = BitmapFactory.decodeStream(input) ?: return@runCatching false
                val scaled = scaleCenterBitmap(raw, 256)
                FileOutputStream(destFile).use { out ->
                    scaled.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                if (raw != scaled) raw.recycle()
                true
            } ?: false
        }.getOrDefault(false)

        if (!saved) return@withContext false

        customIconCache.remove(app.componentKey)
        customImageBitmapCache.remove(app.componentKey)
        val current = dao.getCustomization(app.componentKey) ?: AppCustomizationEntity(
            componentKey = app.componentKey,
            packageName = app.packageName
        )
        dao.upsertCustomization(
            current.copy(
                customIconPath = destFile.absolutePath,
                customIconScale = scale,
                customIconOffsetX = offsetX,
                customIconOffsetY = offsetY
            )
        )
        true
    }

    suspend fun updateCustomIconTransform(
        app: InstalledApp,
        scale: Float,
        offsetX: Float,
        offsetY: Float
    ) = withContext(Dispatchers.IO) {
        val current = dao.getCustomization(app.componentKey) ?: return@withContext
        dao.upsertCustomization(
            current.copy(
                customIconScale = scale,
                customIconOffsetX = offsetX,
                customIconOffsetY = offsetY
            )
        )
    }

    suspend fun resetCustomIcon(app: InstalledApp) = withContext(Dispatchers.IO) {
        customIconCache.remove(app.componentKey)
        customImageBitmapCache.remove(app.componentKey)
        val current = dao.getCustomization(app.componentKey) ?: return@withContext
        current.customIconPath?.let { path -> runCatching { File(path).delete() } }
        dao.upsertCustomization(
            current.copy(
                customIconPath = null,
                customIconScale = 1.0f,
                customIconOffsetX = 0f,
                customIconOffsetY = 0f
            )
        )
    }

    suspend fun saveCustomWallpaper(uri: Uri): String? = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "wallpaper").apply { mkdirs() }
        val dest = File(dir, "custom_wallpaper_${System.currentTimeMillis()}.jpg")
        // Clean old custom wallpapers
        dir.listFiles()?.forEach { if (it.isFile) it.delete() }
        val ok = runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { out -> input.copyTo(out) }
                true
            } ?: false
        }.getOrDefault(false)
        if (ok) dest.absolutePath else null
    }

    suspend fun saveCustomDrawerWallpaper(uri: Uri): String? = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "drawer_wallpaper").apply { mkdirs() }
        val dest = File(dir, "drawer_bg_${System.currentTimeMillis()}.jpg")
        dir.listFiles()?.forEach { if (it.isFile) it.delete() }
        val ok = runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { out -> input.copyTo(out) }
                true
            } ?: false
        }.getOrDefault(false)
        if (ok) dest.absolutePath else null
    }

    fun clearIconCaches() {
        iconCache.clear()
        imageBitmapCache.clear()
        customIconCache.clear()
        customImageBitmapCache.clear()
        scope.launch { refreshInstalledApps() }
    }

    fun getIconCacheSizeKb(): Int {
        val totalBytes = iconCache.values.sumOf { it.allocationByteCount } +
            customIconCache.values.sumOf { it.allocationByteCount }
        return totalBytes / 1024
    }

    private fun loadCustomBitmapCached(componentKey: String, path: String): Bitmap? {
        customIconCache[componentKey]?.let { return it }
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            BitmapFactory.decodeFile(file.absolutePath)?.also {
                customIconCache[componentKey] = it
            }
        }.getOrNull()
    }

    private fun resolveCategory(appInfo: ApplicationInfo, packageName: String): AppCategory {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.COMMUNICATION
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
                ApplicationInfo.CATEGORY_PRODUCTIVITY,
                ApplicationInfo.CATEGORY_NEWS -> return AppCategory.PRODUCTIVITY
            }
        }
        val lower = packageName.lowercase()
        return when {
            lower.contains("message") || lower.contains("mail") || lower.contains("dialer") ||
                lower.contains("phone") || lower.contains("chat") || lower.contains("whatsapp") ||
                lower.contains("telegram") -> AppCategory.COMMUNICATION
            lower.contains("music") || lower.contains("camera") || lower.contains("gallery") ||
                lower.contains("video") || lower.contains("spotify") || lower.contains("youtube") -> AppCategory.MEDIA
            lower.contains("note") || lower.contains("calc") || lower.contains("calendar") ||
                lower.contains("chrome") || lower.contains("browser") || lower.contains("drive") ||
                lower.contains("docs") -> AppCategory.PRODUCTIVITY
            lower.contains("game") -> AppCategory.GAMES
            else -> AppCategory.UTILITIES
        }
    }

    private fun drawableToBitmap(drawable: Drawable, targetSizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null &&
            drawable.bitmap.width <= targetSizePx * 2
        ) {
            return drawable.bitmap
        }
        val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(targetSizePx) ?: targetSizePx
        val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(targetSizePx) ?: targetSizePx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun scaleCenterBitmap(source: Bitmap, maxDim: Int): Bitmap {
        val ratio = minOf(maxDim.toFloat() / source.width, maxDim.toFloat() / source.height)
        if (ratio >= 1f) return source
        val newW = (source.width * ratio).toInt().coerceAtLeast(1)
        val newH = (source.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }

    companion object {
        fun decodeSampledImageBitmap(path: String, maxDimPx: Int = 1600): ImageBitmap? {
            return runCatching {
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, boundsOpts)
                var sampleSize = 1
                val maxSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
                while (maxSide / sampleSize > maxDimPx) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                BitmapFactory.decodeFile(path, decodeOpts)?.asImageBitmap()
            }.getOrNull()
        }
    }
}
