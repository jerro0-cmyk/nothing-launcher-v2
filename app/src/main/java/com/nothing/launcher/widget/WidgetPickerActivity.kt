// app/src/main/java/com/nothing/launcher/widget/WidgetPickerActivity.kt
package com.nothing.launcher.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.nothing.launcher.R

/**
 * Thin coordinator that wraps the system widget-picker flow and returns the
 * allocated widget ID to the caller via [setResult].
 *
 * Flow
 * ----
 * 1. Allocate a widget ID from [NothingWidgetHost].
 * 2. Launch [AppWidgetManager.ACTION_APPWIDGET_PICK] — the system shows all
 *    available widget providers.
 * 3a. If the chosen widget has a configure Activity, launch it.
 * 3b. Otherwise proceed directly to [returnResult].
 * 4. Return RESULT_OK + widget ID so the caller can bind the view.
 *
 * Caller example (HomeFragment long-press on empty space):
 *   startActivityForResult(
 *       Intent(this, WidgetPickerActivity::class.java),
 *       REQ_WIDGET
 *   )
 *   // In onActivityResult:
 *   val widgetId = data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1)
 *   val view     = widgetHost.createView(context, widgetId, providerInfo)
 *   container.addView(view)
 *   dao.upsert(HomeScreenEntity(isWidget=true, widgetId=widgetId, ...))
 *
 * Layout: activity_widget_picker.xml — transparent FrameLayout; this Activity
 * has no UI of its own; it's just an intent coordinator.
 */
class WidgetPickerActivity : AppCompatActivity() {

    private lateinit var widgetHost: NothingWidgetHost
    private var pendingWidgetId: Int = INVALID_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_widget_picker)

        widgetHost = NothingWidgetHost(this)

        // If we're being recreated (e.g. orientation change mid-flow),
        // restore the pending ID so the flow can complete correctly.
        pendingWidgetId = savedInstanceState
            ?.getInt(KEY_PENDING_ID, INVALID_ID) ?: INVALID_ID

        if (pendingWidgetId == INVALID_ID) {
            launchSystemPicker()
        }
        // If pendingWidgetId is valid, we're waiting for a configure result —
        // onActivityResult will be called automatically when it returns.
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_PENDING_ID, pendingWidgetId)
    }

    // ── Flow steps ────────────────────────────────────────────────────────────

    private fun launchSystemPicker() {
        pendingWidgetId = widgetHost.allocateAppWidgetId()

        @Suppress("DEPRECATION")
        startActivityForResult(
            Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId)
            },
            REQUEST_PICK
        )
    }

    @Deprecated("Needed for compatibility below API 33 (Android 13)")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != RESULT_OK) {
            // User cancelled — release the allocated ID and close
            if (pendingWidgetId != INVALID_ID) {
                widgetHost.deleteAppWidgetId(pendingWidgetId)
            }
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        when (requestCode) {
            REQUEST_PICK -> {
                val info = AppWidgetManager.getInstance(this)
                    .getAppWidgetInfo(pendingWidgetId)

                if (info?.configure != null) {
                    // Widget requires a configuration step
                    @Suppress("DEPRECATION")
                    startActivityForResult(
                        Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                            component = info.configure
                            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId)
                        },
                        REQUEST_CONFIGURE
                    )
                } else {
                    returnResult()
                }
            }
            REQUEST_CONFIGURE -> returnResult()
        }
    }

    private fun returnResult() {
        setResult(
            RESULT_OK,
            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId)
        )
        finish()
    }

    companion object {
        const val REQUEST_PICK      = 1001
        const val REQUEST_CONFIGURE = 1002
        private const val INVALID_ID    = -1
        private const val KEY_PENDING_ID = "pending_widget_id"
    }
}
