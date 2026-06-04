// app/src/main/java/com/nothing/launcher/data/LauncherDatabase.kt
package com.nothing.launcher.data

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Single Room database for the Nothing Launcher.
 *
 * Schema version history
 * ----------------------
 * 1 — Initial schema: home_screen_items table
 *
 * [fallbackToDestructiveMigration] is intentional for this launcher:
 * losing grid positions on a schema bump is recoverable (user re-pins apps),
 * and avoids complex migration code for a non-critical local store.
 *
 * Access via [NothingLauncherApp.database] — never construct directly.
 */
@Database(
    entities = [HomeScreenEntity::class],
    version = 1,
    exportSchema = false          // set true + provide schemaLocation to audit migrations
)
abstract class LauncherDatabase : RoomDatabase() {

    abstract fun homeScreenDao(): HomeScreenDao

    companion object {

        private const val DB_NAME = "nothing_launcher.db"
        private const val TAG = "NothingLauncher"

        @Volatile
        private var instance: LauncherDatabase? = null

        fun getInstance(context: Context): LauncherDatabase =
            instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }

        private fun buildDatabase(context: Context): LauncherDatabase {
            Log.d(TAG, "Building LauncherDatabase...")
            return Room.databaseBuilder(
                context.applicationContext,
                LauncherDatabase::class.java,
                DB_NAME
            )
                .fallbackToDestructiveMigration()
                .build()
                .also { Log.d(TAG, "LauncherDatabase initialized successfully") }
        }
    }
}
