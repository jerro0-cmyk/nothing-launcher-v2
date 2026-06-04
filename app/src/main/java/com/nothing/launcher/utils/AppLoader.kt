// app/src/main/java/com/nothing/launcher/utils/AppLoader.kt
package com.nothing.launcher.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import com.nothing.launcher.model.AppItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Process-lifetime component that queries [PackageManager] for all launchable
 * apps and exposes the result as a [StateFlow].
 *
 * Lifecycle
 * ---------
 * [AppLoader] owns a [CoroutineScope] tied to [SupervisorJob] so a failed load
 * does not cancel subsequent refreshes.  Call [destroy] when the process is
 * being torn down (in practice this is handled by Android killing the process,
 * but it is good practice to cancel explicitly in tests).
 *
 * Threading
 * ---------
 * [refresh] dispatches to [Dispatchers.IO] — callers on the main thread are safe.
 * The resulting [StateFlow] value update is thread-safe via MutableStateFlow.
 */
class AppLoader(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pm: PackageManager = context.packageManager

    private val _apps = MutableStateFlow<List<AppItem>>(emptyList())

    /** Live list of all installed launchable apps, sorted alphabetically. */
    val apps: StateFlow<List<AppItem>> = _apps.asStateFlow()

    /**
     * Trigger an asynchronous re-query of the PackageManager.
     * Safe to call from any thread; results are delivered to [apps].
     */
    fun refresh() {
        scope.launch {
            _apps.value = queryInstalledApps()
        }
    }

    /**
     * Cancel all pending loads.  Only needed in tests or explicit teardown.
     */
    fun destroy() = scope.cancel()

    // ── Private ───────────────────────────────────────────────────────────────

    private suspend fun queryInstalledApps(): List<AppItem> =
        withContext(Dispatchers.IO) {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            val infos: List<ResolveInfo> =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(
                        intent,
                        PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
                }

            infos
                .filter { it.activityInfo.packageName != context.packageName }
                .map { ri ->
                    AppItem(
                        packageName  = ri.activityInfo.packageName,
                        activityName = ri.activityInfo.name,
                        label        = ri.loadLabel(pm).toString(),
                        icon         = ri.loadIcon(pm)
                    )
                }
                .sortedBy { it.label.lowercase() }
        }
}
