// app/src/main/java/com/nothing/launcher/receiver/BootReceiver.kt
package com.nothing.launcher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nothing.launcher.NothingLauncherApp

/**
 * Wakes the launcher after device reboot.
 *
 * On boot the system restores AppWidget bindings automatically via the
 * AppWidgetHost mechanism.  We only need to:
 *   1. Prime the [AppLoader] app-list cache so the first home-screen draw
 *      has icons immediately instead of waiting for a lazy load.
 *
 * The Room database state (grid positions) survives reboot natively because
 * it is written to disk on every [HomeScreenDao] mutation.
 *
 * Requires RECEIVE_BOOT_COMPLETED permission in AndroidManifest.xml.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        // Trigger PM query so icons are cached before the user sees the home screen
        (context.applicationContext as? NothingLauncherApp)?.appLoader?.refresh()
    }
}
