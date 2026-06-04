// app/src/main/java/com/nothing/launcher/data/HomeScreenEntity.kt
package com.nothing.launcher.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Room entity representing one persisted slot on the home screen or dock.
 *
 * Grid addressing
 * ---------------
 * page : 0-indexed ViewPager2 page (ignored for dock items)
 * row  : 0-indexed row within the page grid
 * col  : 0-indexed column within the page grid
 *
 * The composite index on (page, row, col, isDock) prevents two items from
 * occupying the same cell and allows efficient position queries.
 */
@Entity(
    tableName = "home_screen_items",
    indices = [
        Index(value = ["page", "row", "col", "isDock"], unique = true)
    ]
)
data class HomeScreenEntity(
    @field:PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    /** Package name of the hosted app (e.g. "com.google.android.gm"). */
    val packageName: String,

    /** Fully-qualified launcher Activity class name. */
    val activityName: String,

    /** Cached label — shown while the PackageManager loads the live icon. */
    val label: String,

    /** ViewPager2 page index. Always 0 for dock items. */
    val page: Int = 0,

    /** Row in the grid (0-indexed from top). */
    val row: Int,

    /** Column in the grid (0-indexed from left). */
    val col: Int,

    /** True when this item lives in the bottom dock strip. */
    val isDock: Boolean = false,

    /** True when this slot hosts an AppWidget instead of an app icon. */
    val isWidget: Boolean = false,

    /** AppWidget ID when [isWidget] is true; -1 otherwise. */
    val widgetId: Int = -1,

    /** Epoch-millis timestamp — used to sort ties on the same page. */
    val addedAt: Long = System.currentTimeMillis()
)
