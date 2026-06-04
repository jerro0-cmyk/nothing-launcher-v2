// app/src/main/java/com/nothing/launcher/widget/BatteryWidgetProvider.kt
package com.nothing.launcher.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.BatteryManager
import android.view.View
import android.widget.RemoteViews
import com.nothing.launcher.R
import com.nothing.launcher.ui.DotProgressBarView

/**
 * AppWidget provider: battery level as a dot-progress bar.
 *
 * Update triggers
 * ---------------
 *  • [ACTION_BATTERY_CHANGED] — real-time, received via [onReceive] override.
 *    This fires whenever the battery level or charging state changes.
 *  • [AppWidgetManager] periodic update via `updatePeriodMillis` in
 *    res/xml/battery_widget_info.xml (30 min — only a safety fallback).
 *
 * Widget layout: res/layout/widget_battery.xml
 *   ImageView [ivBatteryDots] — rendered [DotProgressBarView] bitmap
 *   TextView  [tvBatteryPct]  — "74%"
 *   TextView  [tvBatteryLabel]— "BATTERY" (static)
 */
class BatteryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pct = readBatteryLevel(context)
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id, pct) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action != Intent.ACTION_BATTERY_CHANGED) return

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        if (level < 0) return

        val pct = level * 100 / scale
        val man = AppWidgetManager.getInstance(context)
        val ids = man.getAppWidgetIds(ComponentName(context, BatteryWidgetProvider::class.java))
        ids.forEach { id -> updateWidget(context, man, id, pct) }
    }

    companion object {

        private fun readBatteryLevel(context: Context): Int {
            val intent = context.registerReceiver(
                null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            ) ?: return 0
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            return if (level >= 0) level * 100 / scale else 0
        }

        fun updateWidget(
            context: Context,
            man: AppWidgetManager,
            widgetId: Int,
            pct: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_battery)
            views.setTextViewText(R.id.tvBatteryPct, "$pct%")
            views.setImageViewBitmap(R.id.ivBatteryDots, renderBarBitmap(context, pct / 100f))
            man.updateAppWidget(widgetId, views)
        }

        private fun renderBarBitmap(context: Context, progress: Float): Bitmap {
            val density = context.resources.displayMetrics.density
            val w = (200 * density).toInt().coerceAtLeast(1)
            val h = (14  * density).toInt().coerceAtLeast(1)

            val bar = DotProgressBarView(context).apply {
                dotCount = 20
                setProgress(progress)
            }
            bar.measure(
                View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
            )
            bar.layout(0, 0, w, h)

            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            bar.draw(Canvas(bmp))
            return bmp
        }
    }
}
