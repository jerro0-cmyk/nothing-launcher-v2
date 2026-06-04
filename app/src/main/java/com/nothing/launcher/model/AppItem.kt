// app/src/main/java/com/nothing/launcher/model/AppItem.kt
package com.nothing.launcher.model

import android.graphics.drawable.Drawable

/**
 * In-memory representation of one installed, launchable application.
 *
 * [AppItem] is intentionally NOT a Room entity — icons are Drawable objects
 * that cannot be serialised to SQLite.  Persistence is handled separately
 * by [HomeScreenEntity] which stores only the package and activity name.
 *
 * Equality is based solely on [packageName] + [activityName] so that
 * DiffUtil can detect icon reloads without triggering spurious re-binds.
 */
data class AppItem(
    /** Unique package name (e.g. "com.google.android.gm"). */
    val packageName: String,

    /** Fully-qualified launcher Activity class name. */
    val activityName: String,

    /** Human-readable label returned by PackageManager. */
    val label: String,

    /**
     * Icon drawable loaded from PackageManager.
     * Null only during the brief window between DB restore and PM load.
     */
    val icon: Drawable? = null
) {
    /**
     * Stable string key for DiffUtil and Room joins.
     * Format: "com.example.app/com.example.app.MainActivity"
     */
    val stableId: String get() = "$packageName/$activityName"
}
