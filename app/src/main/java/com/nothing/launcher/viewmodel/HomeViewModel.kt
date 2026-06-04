// app/src/main/java/com/nothing/launcher/viewmodel/HomeViewModel.kt
package com.nothing.launcher.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nothing.launcher.data.HomeScreenDao
import com.nothing.launcher.data.HomeScreenEntity
import com.nothing.launcher.model.AppItem
import com.nothing.launcher.utils.AppLoader
import com.nothing.launcher.utils.LauncherPrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Shared ViewModel for [MainActivity] → [HomeFragment] / [WidgetsFragment].
 *
 * State
 * -----
 * [gridItems]  — live list of (entity, resolved AppItem?) pairs for the home grid.
 * [dockItems]  — same for the dock strip.
 *
 * Both are [StateFlow]s backed by Room Flows + the PM-loaded [AppLoader.apps] Flow,
 * combined with [kotlinx.coroutines.flow.combine] so any change to either source
 * triggers a re-emit.  The UI observes these in Lifecycle.State.STARTED via
 * repeatOnLifecycle to prevent wasteful work while backgrounded.
 *
 * Persistence
 * -----------
 * All writes go through [HomeScreenDao] — there is NO hardcoded app list.
 * On first launch [gridItems] will be empty; the user populates it via the
 * app drawer long-press → "Add to Home".
 */
class HomeViewModel(
    private val dao:    HomeScreenDao,
    private val loader: AppLoader,
    private val prefs:  LauncherPrefs
) : ViewModel() {

    companion object {
        private const val TAG = "NothingLauncher"
    }

    // ── Exposed state ─────────────────────────────────────────────────────────

    /**
     * Pairs each persisted [HomeScreenEntity] with its live [AppItem] (or null
     * if the package was uninstalled since the entity was created).
     */
    val gridItems: StateFlow<List<Pair<HomeScreenEntity, AppItem?>>> =
        combine(dao.observeGridItems(), loader.apps) { entities, apps ->
            Log.d(TAG, "gridItems: loaded ${entities.size} entities, ${apps.size} apps")
            entities.map { entity ->
                entity to apps.find { it.packageName == entity.packageName }
            }
        }.stateIn(
            scope          = viewModelScope,
            started        = SharingStarted.WhileSubscribed(5_000),
            initialValue   = emptyList()
        )

    val dockItems: StateFlow<List<Pair<HomeScreenEntity, AppItem?>>> =
        combine(dao.observeDockItems(), loader.apps) { entities, apps ->
            Log.d(TAG, "dockItems: loaded ${entities.size} entities, ${apps.size} apps")
            entities.map { entity ->
                entity to apps.find { it.packageName == entity.packageName }
            }
        }.stateIn(
            scope          = viewModelScope,
            started        = SharingStarted.WhileSubscribed(5_000),
            initialValue   = emptyList()
        )

    /** Whether mono-icon mode is currently active (read from prefs). */
    val monoIcons: Boolean get() = prefs.monoIcons

    /** Whether app labels should be shown beneath icons. */
    val showLabels: Boolean get() = prefs.showLabels

    // ── Writes ────────────────────────────────────────────────────────────────

    /**
     * Persist a new app icon to the home grid or dock.
     * Called from [AppDrawerFragment] via "Add to Home".
     */
    fun pinApp(
        packageName: String,
        activityName: String,
        label: String,
        isDock: Boolean = false
    ) = viewModelScope.launch {
        val nextCol = if (isDock) nextDockColumn() else 0
        val nextRow = if (isDock) 0 else nextGridRow()
        val page = if (isDock) 0 else currentPage()

        val entity = HomeScreenEntity(
            id          = UUID.randomUUID().toString(),
            packageName = packageName,
            activityName = activityName,
            label       = label,
            page        = page,
            row         = nextRow,
            col         = nextCol,
            isDock      = isDock
        )
        dao.upsert(entity)
        Log.d(TAG, "Pinned $label to ${if (isDock) "dock" else "home screen"}")
    }

    /**
     * Move an item to a new grid position (via drag-drop).
     */
    fun moveItem(id: String, page: Int, row: Int, col: Int) = viewModelScope.launch {
        dao.move(id, page, row, col)
        Log.d(TAG, "Moved item $id to page=$page row=$row col=$col")
    }

    /**
     * Unpin an item from the home screen or dock.
     */
    fun unpinItem(id: String) = viewModelScope.launch {
        dao.deleteById(id)
        Log.d(TAG, "Unpinned item $id")
    }

    /**
     * Handle package uninstall via broadcast receiver.
     */
    fun removePackage(packageName: String) = viewModelScope.launch {
        dao.deleteByPackage(packageName)
        Log.d(TAG, "Removed all items for package $packageName")
    }

    /**
     * Update a single entity (e.g. after resolving icon from PM).
     */
    fun updateItem(entity: HomeScreenEntity) = viewModelScope.launch {
        dao.update(entity)
    }

    /**
     * Wipe the home screen (factory reset / debug).
     */
    fun clearAllItems() = viewModelScope.launch {
        dao.deleteAll()
        Log.d(TAG, "Cleared all home screen items")
    }

    /**
     * Launch an app by package and activity name.
     */
    fun launchApp(context: Context, packageName: String, activityName: String) {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                setClassName(packageName, activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "Launched $packageName/$activityName")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch app: $packageName/$activityName", e)
        }
    }

    /**
     * Launch an app (convenience overload).
     */
    fun launchApp(context: Context, app: AppItem) {
        launchApp(context, app.packageName, app.activityName)
    }

    /**
     * Pin app to home grid at specified position.
     */
    fun pinToGrid(
        packageName: String,
        activityName: String,
        label: String,
        page: Int = 1,
        row: Int = 0,
        col: Int = 0
    ) = viewModelScope.launch {
        val entity = HomeScreenEntity(
            id = UUID.randomUUID().toString(),
            packageName = packageName,
            activityName = activityName,
            label = label,
            page = page,
            row = row,
            col = col,
            isDock = false
        )
        dao.upsert(entity)
        Log.d(TAG, "Pinned $label to grid at page=$page row=$row col=$col")
    }

    /**
     * Pin app to grid (convenience overload).
     */
    fun pinToGrid(app: AppItem, page: Int = 1, row: Int = 0, col: Int = 0) {
        pinToGrid(app.packageName, app.activityName, app.label, page, row, col)
    }

    /**
     * Pin app to dock.
     */
    fun pinToDock(
        packageName: String,
        activityName: String,
        label: String
    ) = viewModelScope.launch {
        val nextCol = nextDockColumn()
        val entity = HomeScreenEntity(
            id = UUID.randomUUID().toString(),
            packageName = packageName,
            activityName = activityName,
            label = label,
            page = 0,
            row = 0,
            col = nextCol,
            isDock = true
        )
        dao.upsert(entity)
        Log.d(TAG, "Pinned $label to dock at column $nextCol")
    }

    /**
     * Pin app to dock (convenience overload).
     */
    fun pinToDock(app: AppItem) {
        pinToDock(app.packageName, app.activityName, app.label)
    }

    /**
     * Remove item from home screen or dock (alias for unpinItem).
     */
    fun removeItem(id: String) {
        unpinItem(id)
    }

    /**
     * Open app info screen.
     */
    fun openAppInfo(context: Context, packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
            }
            context.startActivity(intent)
            Log.d(TAG, "Opened app info for $packageName")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open app info: $packageName", e)
        }
    }

    /**
     * Request app uninstall.
     */
    fun requestUninstall(context: Context, packageName: String) {
        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
            }
            context.startActivity(intent)
            Log.d(TAG, "Requested uninstall for $packageName")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to request uninstall: $packageName", e)
        }
    }

    /**
     * Request system settings permission to tweak launcher behavior.
     */
    fun requestSettingsPermission(context: Context) {
        val intent = Intent(Settings.ACTION_SETTINGS)
        context.startActivity(intent)
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private suspend fun nextDockColumn(): Int {
        val occupied = dao.occupiedDockCols()
        return (0..3).first { it !in occupied }
    }

    private suspend fun nextGridRow(): Int = withContext(Dispatchers.IO) {
        // Return row 0; caller decides column placement via UI
        0
    }

    private suspend fun currentPage(): Int = withContext(Dispatchers.IO) {
        // TODO: track active page in MainActivity and pass to ViewModel
        1  // default to home page
    }
}
