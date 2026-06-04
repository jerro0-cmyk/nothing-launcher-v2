// app/src/main/java/com/nothing/launcher/adapter/DockAdapter.kt
package com.nothing.launcher.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nothing.launcher.data.HomeScreenEntity
import com.nothing.launcher.databinding.ItemDockBinding
import com.nothing.launcher.model.AppItem

/**
 * Adapter for the bottom dock strip in [HomeFragment].
 *
 * Dock icons are intentionally larger than grid icons (64 dp vs 56 dp)
 * and carry no label — set in item_dock.xml.
 *
 * The dock holds up to [LauncherPrefs.dockColumns] items (default 4).
 * Enforcement of the cap is done in [HomeViewModel.pinToDock]; this adapter
 * simply renders whatever [dockItems] emits.
 *
 * DiffUtil uses entity ID for item identity and full entity + stableId for
 * content equality, so a mono-mode toggle causes a full rebind without a
 * layout animation.
 */
class DockAdapter(
    private val onAppClick:     (HomeScreenEntity) -> Unit,
    private val onAppLongClick: (HomeScreenEntity, View) -> Unit,
    private val monoMode:       Boolean = false
) : ListAdapter<Pair<HomeScreenEntity, AppItem?>, DockAdapter.ViewHolder>(DiffCallback) {

    // ── Adapter overrides ─────────────────────────────────────────────────────

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            ItemDockBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (entity, appItem) = getItem(position)
        holder.bind(
            entity      = entity,
            appItem     = appItem,
            monoMode    = monoMode,
            onClick     = onAppClick,
            onLongClick = onAppLongClick
        )
    }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    class ViewHolder(
        private val binding: ItemDockBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            entity:      HomeScreenEntity,
            appItem:     AppItem?,
            monoMode:    Boolean,
            onClick:     (HomeScreenEntity) -> Unit,
            onLongClick: (HomeScreenEntity, View) -> Unit
        ) {
            binding.iconView.setAppIcon(appItem?.icon, isMono = monoMode)
            binding.root.setOnClickListener     { onClick(entity) }
            binding.root.setOnLongClickListener { v -> onLongClick(entity, v); true }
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
