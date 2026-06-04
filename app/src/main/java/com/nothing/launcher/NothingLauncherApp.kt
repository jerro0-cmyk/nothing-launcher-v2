// app/src/main/java/com/nothing/launcher/NothingLauncherApp.kt
package com.nothing.launcher

import android.app.Application
import com.nothing.launcher.data.LauncherDatabase
import com.nothing.launcher.utils.AppLoader
import com.nothing.launcher.utils.LauncherPrefs

/**
 * Application singleton — the single source of truth for process-wide
 * shared dependencies (database, app loader, preferences).
 *
 * All three are lazy so they are only initialised on first access, which
 * typically happens when the first Activity is created.  The exception is
 * [appLoader.refresh()] which is kicked off in [onCreate] to prime the
 * app list as early as possible so the home grid is ready by the time
 * the user sees the launcher.
 *
 * Declared in AndroidManifest.xml:
 *   android:name=".NothingLauncherApp"
 */
class NothingLauncherApp : Application() {

    /** Room database — access via [database.homeScreenDao()]. */
    val database: LauncherDatabase by lazy { LauncherDatabase.getInstance(this) }

    /** PackageManager wrapper — provides [appLoader.apps] StateFlow. */
    val appLoader: AppLoader by lazy { AppLoader(this) }

    /** SharedPreferences wrapper — grid columns, icon mode, etc. */
    val prefs: LauncherPrefs by lazy { LauncherPrefs.getInstance(this) }

    override fun onCreate() {
        super.onCreate()
        // Kick off the PM query immediately so icons are ready by first draw.
        appLoader.refresh()
    }

    companion object {
        /**
         * Convenience accessor — only use after [onCreate] has been called.
         * Prefer injecting via [HomeViewModelFactory] in production code.
         */
        lateinit var instance: NothingLauncherApp
            private set
    }

    init {
        instance = this
    }
}
