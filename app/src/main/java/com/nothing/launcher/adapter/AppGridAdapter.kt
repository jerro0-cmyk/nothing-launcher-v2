// app/src/main/java/com/nothing/launcher/adapter/AppGridAdapter.kt
package com.nothing.launcher.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nothing.launcher.data.HomeScreenEntity
import com.nothing.launcher.databinding.ItemAppGridBinding
import com.nothing.launcher.model.AppItem

/**
 * RecyclerView adapter for the home-screen icon grid in [HomeFragment].
 *
 * Each item is a [Pair] of:
 *  - [HomeScreenEntity]  — persisted position, label, package info
 *  - [AppItem]?          — live icon + activityName (null while PM is loading
 *                          or if the app was uninstalled)
 *
 * [DiffUtil] compares by entity ID (stable Room PK) for item identity, and by
 * full entity + stable app ID for content equality, ensuring minimal redraws.
 *
 * [monoMode] and [showLabels] are baked into the adapter at construction time.
 * If the user changes these in Settings, the adapter is recreated via
 * Fragment recreation (or the Fragment observes a prefs Flow — future work).
 */
class AppGridAdapter(
    private val onAppClick:     (HomeScreenEntity, AppItem?) -> Unit,
    private val onAppLongClick: (HomeScreenEntity, AppItem?, View) -> Unit,
    private val monoMode:       Boolean = false,
    private val showLabels:     Boolean = true
) : ListAdapter<Pair<HomeScreenEntity, AppItem?>, AppGridAdapter.ViewHolder>(DiffCallback) {

    // ── Adapter overrides ─────────────────────────────────────────────────────

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            ItemAppGridBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (entity, appItem) = getItem(position)
        holder.bind(
            entity       = entity,
            appItem      = appItem,
            monoMode     = monoMode,
            showLabels   = showLabels,
            onClick      = onAppClick,
            onLongClick  = onAppLongClick
        )
    }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    class ViewHolder(
        private val binding: ItemAppGridBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            entity:      HomeScreenEntity,
            appItem:     AppItem?,
            monoMode:    Boolean,
            showLabels:  Boolean,
            onClick:     (HomeScreenEntity, AppItem?) -> Unit,
            onLongClick: (HomeScreenEntity, AppItem?, View) -> Unit
        ) {
            // Icon — NothingIconView handles the squircle bg + optional mono filter
            binding.iconView.setAppIcon(appItem?.icon, isMono = monoMode)

            // Label — cached entity label shown immediately; resolves with PM on next emit
            binding.tvLabel.text       = entity.label.uppercase()
            binding.tvLabel.visibility = if (showLabels) View.VISIBLE else View.GONE

            // Clicks
            binding.root.setOnClickListener     { onClick(entity, appItem) }
            binding.root.setOnLongClickListener { v -> onLongClick(entity, appItem, v); true }
        }
    }

    // ── DiffUtil ──────────────────────────────────────────────────────────────

    private companion object DiffCallback :
        DiffUtil.ItemCallback<Pair<HomeScreenEntity, AppItem?>>() {

        override fun areItemsTheSame(
            oldItem: Pair<HomeScreenEntity, AppItem?>,
            newItem: Pair<HomeScreenEntity, AppItem?>
        ): Boolean = oldItem.first.id == newItem.first.id

        override fun areContentsTheSame(
            oldItem: Pair<HomeScreenEntity, AppItem?>,
            newItem: Pair<HomeScreenEntity, AppItem?>
        ): Boolean =
            oldItem.first         == newItem.first &&
            oldItem.second?.stableId == newItem.second?.stableId
    }
}
