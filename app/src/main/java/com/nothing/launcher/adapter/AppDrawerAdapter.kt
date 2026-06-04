// app/src/main/java/com/nothing/launcher/adapter/AppDrawerAdapter.kt
package com.nothing.launcher.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nothing.launcher.databinding.ItemAppDrawerBinding
import com.nothing.launcher.model.AppItem

/**
 * Adapter for the app-drawer grid in [com.nothing.launcher.AppDrawerActivity].
 *
 * Supports real-time search filtering: [setApps] sets the master list;
 * [filter] applies a query to produce the visible subset.  Both ultimately
 * call [submitList] on the [ListAdapter] base which runs DiffUtil on a
 * background thread and dispatches minimal change events to the RecyclerView.
 *
 * Icons are always displayed in colour (drawer never applies mono mode) so
 * the user can easily identify apps visually.
 */
class AppDrawerAdapter(
    private val onAppClick:     (AppItem) -> Unit,
    private val onAppLongClick: (AppItem, View) -> Unit
) : ListAdapter<AppItem, AppDrawerAdapter.ViewHolder>(DiffCallback) {

    private var masterList: List<AppItem> = emptyList()
    private var currentQuery: String      = ""

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Replace the full app list (called when [AppLoader.apps] emits).
     * Reapplies the current search filter so the visible list updates.
     */
    fun setApps(apps: List<AppItem>) {
        masterList = apps
        applyFilter()
    }

    /**
     * Filter the visible list to apps whose label or package name contains [query].
     * An empty query shows all apps.
     */
    fun filter(query: String) {
        currentQuery = query
        applyFilter()
    }

    // ── Private ───────────────────────────────────────────────────────────────

    private fun applyFilter() {
        val filtered = if (currentQuery.isBlank()) {
            masterList
        } else {
            masterList.filter { app ->
                app.label.contains(currentQuery, ignoreCase = true) ||
                app.packageName.contains(currentQuery, ignoreCase = true)
            }
        }
        submitList(filtered.toList())   // toList() creates a new reference → DiffUtil fires
    }

    // ── Adapter overrides ─────────────────────────────────────────────────────

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            ItemAppDrawerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), onAppClick, onAppLongClick)
    }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    class ViewHolder(
        private val binding: ItemAppDrawerBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            app:         AppItem,
            onClick:     (AppItem) -> Unit,
            onLongClick: (AppItem, View) -> Unit
        ) {
            binding.iconView.setAppIcon(app.icon, isMono = false)  // always colour in drawer
            binding.tvLabel.text = app.label.uppercase()

            binding.root.setOnClickListener {
                Log.d("AppDrawerAdapter", "Clicked: ${app.label}")
                onClick(app)
            }

            // Timer-based long-press detection
            val handler = android.os.Handler(android.os.Looper.getMainLooper())
            var longPressRunnable: Runnable? = null
            var lastTouchX = 0f
            var lastTouchY = 0f

            binding.root.setOnTouchListener { v, event ->
                when (event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        lastTouchX = event.x
                        lastTouchY = event.y
                        longPressRunnable = Runnable {
                            Log.d("AppDrawerAdapter", "Long-press detected on ${app.label}")
                            onLongClick(app, v)
                        }
                        handler.postDelayed(longPressRunnable!!, 500)
                        false
                    }
                    android.view.MotionEvent.ACTION_MOVE -> {
                        val dx = (event.x - lastTouchX).toInt()
                        val dy = (event.y - lastTouchY).toInt()
                        if (dx * dx + dy * dy > 10000) {  // ~100px threshold
                            longPressRunnable?.let { handler.removeCallbacks(it) }
                        }
                        false
                    }
                    android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                        longPressRunnable?.let { handler.removeCallbacks(it) }
                        false
                    }
                    else -> false
                }
            }
        }
    }

    // ── DiffUtil ──────────────────────────────────────────────────────────────

    private companion object DiffCallback : DiffUtil.ItemCallback<AppItem>() {
        override fun areItemsTheSame(oldItem: AppItem, newItem: AppItem): Boolean =
            oldItem.stableId == newItem.stableId

        override fun areContentsTheSame(oldItem: AppItem, newItem: AppItem): Boolean =
            oldItem.label == newItem.label && oldItem.stableId == newItem.stableId
    }
}
