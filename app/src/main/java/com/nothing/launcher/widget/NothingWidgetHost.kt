// app/src/main/java/com/nothing/launcher/widget/NothingWidgetHost.kt
package com.nothing.launcher.widget

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.content.Context

/**
 * Custom [AppWidgetHost] that wraps every third-party widget in a
 * [NothingWidgetHostView] — giving it the black rounded-rect frame and
 * optional greyscale filter consistent with the launcher's design system.
 *
 * Lifecycle (call from MainActivity)
 * ------------------------------------
 *   onStart()  → widgetHost.startListening()
 *   onStop()   → widgetHost.stopListening()
 *
 * Adding a widget
 * ---------------
 *   1. val id = widgetHost.allocateAppWidgetId()
 *   2. Launch WidgetPickerActivity (handles bind + configure)
 *   3. val view = widgetHost.createView(context, id, providerInfo)
 *   4. container.addView(view)
 *   5. Persist via HomeScreenDao.upsert(HomeScreenEntity(isWidget=true, widgetId=id, ...))
 *
 * [HOST_ID] encodes "NOTH" in hex to avoid collision with other launcher
 * processes that may also host widgets.
 */
class NothingWidgetHost(context: Context) : AppWidgetHost(context, HOST_ID) {

    override fun onCreateView(
        context: Context,
        appWidgetId: Int,
        appWidget: AppWidgetProviderInfo?
    ): AppWidgetHostView = NothingWidgetHostView(context)

    companion object {
        const val HOST_ID = 0x4E4F5448   // "NOTH" as 4 bytes
    }
}
