// app/src/main/java/com/nothing/launcher/widget/DotClockWidgetProvider.kt
package com.nothing.launcher.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.PorterDuff
import android.view.View
import android.widget.RemoteViews
import com.nothing.launcher.R
import com.nothing.launcher.ui.DotMatrixClockView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * AppWidget provider for the Nothing dot-matrix clock.
 *
 * RemoteViews cannot host custom [View]s directly, so [DotMatrixClockView]
 * is rendered off-screen into a [Bitmap] which is then pushed to an
 * [android.widget.ImageView] inside the widget layout via
 * [RemoteViews.setImageViewBitmap].
 *
 * Update cadence: every 60 s (driven by [android.appwidget.AppWidgetManager]
 * via `updatePeriodMillis` in res/xml/dot_clock_widget_info.xml).  Because
 * Android batches widget updates and may fire them up to 30 min late in Doze,
 * the on-screen clock in [WidgetsFragment] uses the real-time
 * ACTION_TIME_TICK receiver — this provider is for placed home-screen tiles.
 *
 * Widget layout: res/layout/widget_dot_clock.xml
 *   ImageView [ivDotClock] — receives the rendered bitmap
 *   TextView  [tvDate]     — "WEDNESDAY, 3 JUNE"
 */
class DotClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    companion object {

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            widgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_dot_clock)

            // Date line
            val dateFmt = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
            views.setTextViewText(
                R.id.tvDate,
                dateFmt.format(Date()).uppercase(Locale.getDefault())
            )

            // Dot-matrix clock bitmap
            views.setImageViewBitmap(R.id.ivDotClock, renderClockBitmap(context))

            appWidgetManager.updateAppWidget(widgetId, views)
        }

        /**
         * Measure → layout → draw [DotMatrixClockView] into a transparent [Bitmap].
         *
         * Dimensions: 280 dp wide × 72 dp tall — fits a 3×2 widget cell at mdpi..xxxhdpi.
         */
        private fun renderClockBitmap(context: Context): Bitmap {
            val density = context.resources.displayMetrics.density
            val w = (280 * density).toInt().coerceAtLeast(1)
            val h = (72  * density).toInt().coerceAtLeast(1)

            val clockView = DotMatrixClockView(context).apply { use24Hour = true }
            clockView.measure(
                View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
            )
            clockView.layout(0, 0, w, h)

            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            clockView.draw(canvas)
            return bmp
        }
    }
}
