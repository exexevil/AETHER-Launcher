package com.example.widgets

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import com.example.core.model.AvailableWidgetInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.ceil

class AetherWidgetHostManager(private val context: Context) {

    val appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(context)
    val appWidgetHost: AppWidgetHost = AppWidgetHost(context.applicationContext, AETHER_HOST_ID)

    fun startListening() {
        runCatching { appWidgetHost.startListening() }
    }

    fun stopListening() {
        runCatching { appWidgetHost.stopListening() }
    }

    fun allocateWidgetId(): Int = appWidgetHost.allocateAppWidgetId()

    fun deleteWidgetId(appWidgetId: Int) {
        if (appWidgetId > 0) {
            runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
        }
    }

    fun bindWidgetIfAllowed(appWidgetId: Int, info: AppWidgetProviderInfo): Boolean {
        return runCatching {
            appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, info.provider)
        }.getOrDefault(false)
    }

    fun createBindIntent(appWidgetId: Int, info: AppWidgetProviderInfo): Intent {
        return Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
        }
    }

    fun getWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo? {
        return runCatching { appWidgetManager.getAppWidgetInfo(appWidgetId) }.getOrNull()
    }

    fun createHostView(appWidgetId: Int, info: AppWidgetProviderInfo): AppWidgetHostView {
        return appWidgetHost.createView(context, appWidgetId, info).apply {
            setAppWidget(appWidgetId, info)
        }
    }

    fun updateWidgetSizeOptions(appWidgetId: Int, widthDp: Int, heightDp: Int) {
        if (appWidgetId <= 0) return
        val options = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, heightDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, heightDp)
        }
        runCatching { appWidgetManager.updateAppWidgetOptions(appWidgetId, options) }
    }

    suspend fun loadAvailableWidgets(gridColumns: Int): List<AvailableWidgetInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val providers = runCatching { appWidgetManager.installedProviders }.getOrDefault(emptyList())
        providers.mapNotNull { info ->
            runCatching {
                val pkg = info.provider.packageName
                val appInfo = pm.getApplicationInfo(pkg, 0)
                val appName = pm.getApplicationLabel(appInfo).toString()
                val label = info.loadLabel(pm).toString()
                val spanX = ceil((info.minWidth + 30) / 70.0).toInt().coerceIn(1, gridColumns)
                val spanY = ceil((info.minHeight + 30) / 70.0).toInt().coerceIn(1, 4)
                val previewDrawable = info.loadPreviewImage(context, 0) ?: info.loadIcon(context, 0)
                val bitmap = previewDrawable?.let { drawableToBitmap(it, 160) }

                AvailableWidgetInfo(
                    providerInfo = info,
                    label = label,
                    appName = appName,
                    packageName = pkg,
                    minSpanX = spanX,
                    minSpanY = spanY,
                    previewBitmap = bitmap
                )
            }.getOrNull()
        }.sortedWith(compareBy({ it.appName.lowercase() }, { it.label.lowercase() }))
    }

    private fun drawableToBitmap(drawable: Drawable, maxDim: Int): Bitmap {
        val rawW = drawable.intrinsicWidth.takeIf { it > 0 } ?: maxDim
        val rawH = drawable.intrinsicHeight.takeIf { it > 0 } ?: maxDim
        val scale = minOf(maxDim.toFloat() / rawW, maxDim.toFloat() / rawH, 1.5f)
        val w = (rawW * scale).toInt().coerceIn(32, maxDim)
        val h = (rawH * scale).toInt().coerceIn(32, maxDim)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, w, h)
        drawable.draw(canvas)
        return bmp
    }

    companion object {
        const val AETHER_HOST_ID = 0x41455448 // "AETH"
    }
}
