// app/src/main/java/com/nothing/launcher/data/HomeScreenDao.kt
package com.nothing.launcher.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for [HomeScreenEntity].
 *
 * All read operations return [Flow] so the UI can react to changes
 * (drag-drop, package install/remove) without manual polling.
 *
 * All write operations are suspend functions — call them from a coroutine
 * scoped to viewModelScope or a repository scope.
 */
@Dao
interface HomeScreenDao {

    // ── Reads ─────────────────────────────────────────────────────────────────

    /**
     * Observe all non-dock, non-widget app slots ordered by position.
     * The UI collects this Flow and joins it with the live [AppItem] list.
     */
    @Query(
        """
        SELECT * FROM home_screen_items
        WHERE isDock = 0 AND isWidget = 0
        ORDER BY page ASC, `row` ASC, `col` ASC
        """
    )
    fun observeGridItems(): Flow<List<HomeScreenEntity>>

    /**
     * Observe all dock slots ordered left-to-right.
     */
    @Query("SELECT * FROM home_screen_items WHERE isDock = 1 ORDER BY `col` ASC")
    fun observeDockItems(): Flow<List<HomeScreenEntity>>

    /**
     * Observe all widget slots (for widget-host reattachment after reboot).
     */
    @Query("SELECT * FROM home_screen_items WHERE isWidget = 1")
    fun observeWidgetItems(): Flow<List<HomeScreenEntity>>

    /**
     * One-shot query used during package-removed cleanup.
     */
    @Query("SELECT * FROM home_screen_items WHERE packageName = :packageName")
    suspend fun findByPackage(packageName: String): List<HomeScreenEntity>

    /**
     * Count current dock occupants — used to enforce the max-4 dock limit.
     */
    @Query("SELECT COUNT(*) FROM home_screen_items WHERE isDock = 1")
    suspend fun dockCount(): Int

    /**
     * Find the first free column in the dock (0..3), or -1 if full.
     */
    @Query(
        """
        SELECT `col` FROM home_screen_items
        WHERE isDock = 1
        ORDER BY `col` ASC
        """
    )
    suspend fun occupiedDockCols(): List<Int>

    // ── Writes ────────────────────────────────────────────────────────────────

    /**
     * Insert or replace a slot.  Called when pinning an app, dropping an icon
     * onto a new cell, or restoring a widget binding.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: HomeScreenEntity)

    /**
     * Update an existing entity in-place (e.g. after a drag-drop move).
     */
    @Update
    suspend fun update(item: HomeScreenEntity)

    /**
     * Delete one slot by primary key.
     */
    @Query("DELETE FROM home_screen_items WHERE id = :id")
    suspend fun deleteById(id: String)

    /**
     * Remove all home-screen and dock slots for a given package —
     * called when [PackageChangeReceiver] detects an uninstall.
     */
    @Query("DELETE FROM home_screen_items WHERE packageName = :packageName")
    suspend fun deleteByPackage(packageName: String)

    /**
     * Move a slot to a new (page, row, col).  Used for drag-and-drop without
     * needing to fetch the full entity first.
     */
    @Query(
        """
        UPDATE home_screen_items
        SET page = :page, `row` = :row, `col` = :col
        WHERE id = :id
        """
    )
    suspend fun move(id: String, page: Int, row: Int, col: Int)

    /**
     * Wipe everything — used during factory reset or debug.
     */
    @Query("DELETE FROM home_screen_items")
    suspend fun deleteAll()
}
