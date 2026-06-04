// app/src/main/java/com/nothing/launcher/utils/LauncherPrefs.kt
package com.nothing.launcher.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Singleton SharedPreferences wrapper for all launcher configuration.
 *
 * Defaults match the Nothing OS baseline:
 *  - 4-column grid
 *  - 5 rows per page
 *  - 4 dock slots
 *  - labels visible
 *  - mono-icon mode off
 *
 * All setters write synchronously via [SharedPreferences.Editor.apply] (async
 * commit to disk — fine for UI prefs that do not need write confirmation).
 *
 * Obtain the singleton via [LauncherPrefs.getInstance]; never construct directly.
 */
class LauncherPrefs private constructor(private val prefs: SharedPreferences) {

    // ── Grid ─────────────────────────────────────────────────────────────────

    var gridColumns: Int
        get() = prefs.getInt(KEY_GRID_COLUMNS, DEFAULT_GRID_COLUMNS)
        set(v) = prefs.edit { putInt(KEY_GRID_COLUMNS, v.coerceIn(3, 6)) }

    var gridRows: Int
        get() = prefs.getInt(KEY_GRID_ROWS, DEFAULT_GRID_ROWS)
        set(v) = prefs.edit { putInt(KEY_GRID_ROWS, v.coerceIn(4, 7)) }

    var dockColumns: Int
        get() = prefs.getInt(KEY_DOCK_COLUMNS, DEFAULT_DOCK_COLUMNS)
        set(v) = prefs.edit { putInt(KEY_DOCK_COLUMNS, v.coerceIn(3, 5)) }

    // ── Appearance ────────────────────────────────────────────────────────────

    /** Render all icons as white mono silhouettes. */
    var monoIcons: Boolean
        get() = prefs.getBoolean(KEY_MONO_ICONS, false)
        set(v) = prefs.edit { putBoolean(KEY_MONO_ICONS, v) }

    /** Show app name labels beneath home-screen icons. */
    var showLabels: Boolean
        get() = prefs.getBoolean(KEY_SHOW_LABELS, true)
        set(v) = prefs.edit { putBoolean(KEY_SHOW_LABELS, v) }

    // ── Navigation ────────────────────────────────────────────────────────────

    /**
     * 0-indexed ViewPager2 page to land on at app start / Home press.
     * 0 = Widgets panel, 1 = Main home grid.
     */
    var defaultPage: Int
        get() = prefs.getInt(KEY_DEFAULT_PAGE, DEFAULT_PAGE)
        set(v) = prefs.edit { putInt(KEY_DEFAULT_PAGE, v.coerceIn(0, 1)) }

    // ── Constants ─────────────────────────────────────────────────────────────

    companion object {
        private const val PREFS_NAME        = "nothing_launcher_prefs"
        private const val KEY_GRID_COLUMNS  = "grid_columns"
        private const val KEY_GRID_ROWS     = "grid_rows"
        private const val KEY_DOCK_COLUMNS  = "dock_columns"
        private const val KEY_MONO_ICONS    = "mono_icons"
        private const val KEY_SHOW_LABELS   = "show_labels"
        private const val KEY_DEFAULT_PAGE  = "default_page"

        const val DEFAULT_GRID_COLUMNS = 4
        const val DEFAULT_GRID_ROWS    = 5
        const val DEFAULT_DOCK_COLUMNS = 4
        const val DEFAULT_PAGE         = 1      // main home grid

        @Volatile private var instance: LauncherPrefs? = null

        fun getInstance(context: Context): LauncherPrefs =
            instance ?: synchronized(this) {
                instance ?: LauncherPrefs(
                    context.applicationContext
                        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                ).also { instance = it }
            }
    }
}
