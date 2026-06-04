// app/src/main/java/com/nothing/launcher/viewmodel/HomeViewModel.kt
package com.nothing.launcher.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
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

    // ── Exposed state ─────────────────────────────────────────────────────────

    /**
     * Pairs each persisted [HomeScreenEntity] with its live [AppItem] (or null
     * if the package was uninstalled since the entity was created).
     */
    val gridItems: StateFlow<List<Pair<HomeScreenEntity, AppItem?>>> =
        combine(dao.observeGridItems(), loader.apps) { entities, apps ->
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

    // ── App launch ────────────────────────────────────────────────────────────

    /**
     * Launch the given app, falling back to a package-level launch intent if
     * the explicit activity name fails (e.g. after an app update renamed it).
     */
    fun launchApp(context: Context, packageName: String, activityName: String) {
        val explicit = Intent(Intent.ACTION_MAIN).apply {
            setClassName(packageName, activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        try {
            context.startActivity(explicit)
        } catch (e: Exception) {
            context.packageManager.getLaunchIntentForPackage(packageName)
                ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ?.let { context.startActivity(it) }
        }
    }

    // ── Home screen persistence ───────────────────────────────────────────────

    /**
     * Pin an app to the home grid at [page]/[row]/[col].
     * If the cell is already occupied Room's REPLACE strategy removes the old entry.
     */
    fun pinToGrid(app: AppItem, page: Int, row: Int, col: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsert(
                HomeScreenEntity(
                    id           = UUID.randomUUID().toString(),
                    packageName  = app.packageName,
                    activityName = app.activityName,
                    label        = app.label,
                    page         = page,
                    row          = row,
                    col          = col,
                    isDock       = false
                )
            )
        }
    }

    /**
     * Add an app to the next free dock slot.
     * Does nothing if the dock is already at [LauncherPrefs.dockColumns] capacity.
     */
    fun pinToDock(app: AppItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val maxCols     = prefs.dockColumns
            val occupied    = dao.occupiedDockCols().toSet()
            val freeCol     = (0 until maxCols).firstOrNull { it !in occupied } ?: return@launch
            dao.upsert(
                HomeScreenEntity(
                    id           = UUID.randomUUID().toString(),
                    packageName  = app.packageName,
                    activityName = app.activityName,
                    label        = app.label,
                    page         = 0,
                    row          = 0,
                    col          = freeCol,
                    isDock       = true
                )
            )
        }
    }

    /**
     * Move an existing entity to a new cell (drag-and-drop).
     */
    fun moveItem(entityId: String, page: Int, row: Int, col: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.move(entityId, page, row, col)
        }
    }

    /**
     * Remove an item from the home screen or dock by its [HomeScreenEntity.id].
     */
    fun removeItem(entityId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteById(entityId)
        }
    }

    /**
     * Remove all home-screen slots for a package (called on package uninstall).
     */
    fun removePackage(packageName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteByPackage(packageName)
        }
    }

    // ── System actions ────────────────────────────────────────────────────────

    /** Open system App Info screen for [packageName]. */
    fun openAppInfo(context: Context, packageName: String) {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    /** Trigger system uninstall flow for [packageName]. */
    fun requestUninstall(context: Context, packageName: String) {
        context.startActivity(
            Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    // ── Package Manager refresh ───────────────────────────────────────────────

    /**
     * Called by [PackageChangeReceiver] to refresh the in-memory app list
     * after an install or uninstall.
     */
    fun refreshApps() = loader.refresh()
}
