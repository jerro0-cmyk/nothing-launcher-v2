// app/src/main/java/com/nothing/launcher/receiver/PackageChangeReceiver.kt
package com.nothing.launcher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nothing.launcher.NothingLauncherApp
import com.nothing.launcher.data.LauncherDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Listens for package install / update / removal events and keeps the
 * launcher state in sync:
 *
 *  PACKAGE_ADDED / PACKAGE_REPLACED → refresh [AppLoader] so the new app
 *      appears in the drawer without a launcher restart.
 *
 *  PACKAGE_REMOVED → delete all [HomeScreenEntity] rows for the package so
 *      the home grid doesn't show a dead icon slot, then refresh [AppLoader].
 *
 * Registered in AndroidManifest.xml with a `<data android:scheme="package"/>` filter.
 *
 * Threading: database work is dispatched to [Dispatchers.IO] via a
 * [SupervisorJob]-backed scope so a failed delete doesn't cancel the refresh.
 */
class PackageChangeReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? NothingLauncherApp ?: return
        val packageName = intent.data?.schemeSpecificPart ?: return

        when (intent.action) {
            Intent.ACTION_PACKAGE_REMOVED -> {
                scope.launch {
                    LauncherDatabase.getInstance(context)
                        .homeScreenDao()
                        .deleteByPackage(packageName)
                }
                app.appLoader.refresh()
            }
            Intent.ACTION_PACKAGE_ADDED,
            Intent.ACTION_PACKAGE_REPLACED -> {
                app.appLoader.refresh()
            }
        }
    }
}
