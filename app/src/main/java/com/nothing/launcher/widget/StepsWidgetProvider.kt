// app/src/main/java/com/nothing/launcher/widget/StepsWidgetProvider.kt
package com.nothing.launcher.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.RemoteViews
import com.nothing.launcher.R
import com.nothing.launcher.ui.DotProgressBarView

/**
 * AppWidget provider: step count as a dot-progress bar.
 *
 * Current status: STUB — displays 0 steps until Health Connect is integrated.
 *
 * Health Connect integration guide
 * ---------------------------------
 * 1. Dependency (already in build.gradle):
 *      implementation 'androidx.health.connect:connect-client:1.1.0-alpha07'
 *
 * 2. Manifest permission (already in AndroidManifest.xml):
 *      <uses-permission android:name="android.permission.health.READ_STEPS" />
 *
 * 3. Request runtime permission before first use via:
 *      PermissionController.createRequestPermissionResultContract()
 *    (do this in a Settings activity, NOT in the widget provider).
 *
 * 4. Replace the body of [fetchStepsFromHealthConnect] below with:
 *
 *    val client = HealthConnectClient.getOrCreate(context)
 *    val now    = Instant.now()
 *    val start  = now.truncatedTo(ChronoUnit.DAYS)
 *    val req    = ReadRecordsRequest(
 *        StepsRecord::class,
 *        TimeRangeFilter.between(start, now)
 *    )
 *    return runCatching { client.readRecords(req).records.sumOf { it.count }.toInt() }
 *           .getOrDefault(0)
 *
 * Widget layout: res/layout/widget_steps.xml
 *   ImageView [ivStepsDots]   — rendered [DotProgressBarView] bitmap
 *   TextView  [tvStepsCount]  — "4,521"
 *   TextView  [tvStepsLabel]  — "STEPS" (static)
 */
class StepsWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val steps = fetchStepsFromHealthConnect(context)
        appWidgetIds.forEach { id ->
            updateWidget(context, appWidgetManager, id, steps, DAILY_GOAL)
        }
    }

    companion object {

        private const val DAILY_GOAL = 10_000

        /**
         * Stub — returns 0 until Health Connect is wired up.
         * Make this a suspend function and call from a coroutine scope
         * once the real Health Connect query is in place.
         */
        private fun fetchStepsFromHealthConnect(@Suppress("UNUSED_PARAMETER") context: Context): Int = 0

        fun updateWidget(
            context: Context,
            man: AppWidgetManager,
            widgetId: Int,
            steps: Int,
            goal: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_steps)
            views.setTextViewText(R.id.tvStepsCount, "%,d".format(steps))

            val progress = if (goal > 0) (steps.toFloat() / goal).coerceIn(0f, 1f) else 0f
            views.setImageViewBitmap(R.id.ivStepsDots, renderBarBitmap(context, progress))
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
