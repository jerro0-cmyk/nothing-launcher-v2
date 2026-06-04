// app/src/main/java/com/nothing/launcher/HomeFragment.kt
package com.nothing.launcher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.nothing.launcher.adapter.AppGridAdapter
import com.nothing.launcher.adapter.DockAdapter
import com.nothing.launcher.data.HomeScreenEntity
import com.nothing.launcher.databinding.FragmentHomeBinding
import com.nothing.launcher.model.AppItem
import com.nothing.launcher.viewmodel.HomeViewModel
import com.nothing.launcher.viewmodel.HomeViewModelFactory
import kotlinx.coroutines.launch

/**
 * Main home-screen page (ViewPager2 page 1).
 *
 * Layout structure (fragment_home.xml):
 *   ConstraintLayout
 *   ├── RecyclerView  [rvGrid]   — 4-column GridLayoutManager, icon grid
 *   └── LinearLayout [dockBar]  — frosted pill at bottom
 *       └── RecyclerView [rvDock] — horizontal, 4 icons max
 *
 * The ViewModel is scoped to the parent Activity so HomeFragment and
 * AppDrawerActivity share the same instance and pinning from the drawer
 * instantly reflects here via the Room → Flow → StateFlow pipeline.
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel:    HomeViewModel
    private lateinit var gridAdapter:  AppGridAdapter
    private lateinit var dockAdapter:  DockAdapter

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewModel()
        setupGrid()
        setupDock()
        observeState()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // ── ViewModel ─────────────────────────────────────────────────────────────

    private fun initViewModel() {
        val app     = requireActivity().application as NothingLauncherApp
        val factory = HomeViewModelFactory(
            dao    = app.database.homeScreenDao(),
            loader = app.appLoader,
            prefs  = app.prefs
        )
        // Scoped to Activity so AppDrawerActivity changes reflect here
        viewModel = ViewModelProvider(requireActivity(), factory)[HomeViewModel::class.java]
    }

    // ── Icon grid ─────────────────────────────────────────────────────────────

    private fun setupGrid() {
        gridAdapter = AppGridAdapter(
            onAppClick = { entity, _ ->
                viewModel.launchApp(requireContext(), entity.packageName, entity.activityName)
            },
            onAppLongClick = { entity, appItem, anchor ->
                showIconContextMenu(entity, appItem, anchor)
            },
            monoMode   = viewModel.monoIcons,
            showLabels = viewModel.showLabels
        )

        binding.rvGrid.apply {
            adapter       = gridAdapter
            layoutManager = GridLayoutManager(requireContext(), GRID_COLUMNS)
            itemAnimator  = null                 // No bouncy animations
            overScrollMode = View.OVER_SCROLL_NEVER
        }
    }

    // ── Dock ──────────────────────────────────────────────────────────────────

    private fun setupDock() {
        dockAdapter = DockAdapter(
            onAppClick = { entity ->
                viewModel.launchApp(requireContext(), entity.packageName, entity.activityName)
            },
            onAppLongClick = { entity, anchor ->
                showDockContextMenu(entity, anchor)
            },
            monoMode = viewModel.monoIcons
        )

        binding.rvDock.apply {
            adapter       = dockAdapter
            layoutManager = LinearLayoutManager(
                requireContext(), LinearLayoutManager.HORIZONTAL, false
            )
            itemAnimator  = null
            overScrollMode = View.OVER_SCROLL_NEVER
        }
    }

    // ── State collection ──────────────────────────────────────────────────────

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Grid items
                launch {
                    viewModel.gridItems.collect { items ->
                        gridAdapter.submitList(items)
                    }
                }
                // Dock items
                launch {
                    viewModel.dockItems.collect { items ->
                        dockAdapter.submitList(items)
                    }
                }
            }
        }
    }

    // ── Context menus ─────────────────────────────────────────────────────────

    private fun showIconContextMenu(entity: HomeScreenEntity, appItem: AppItem?, anchor: View) {
        PopupMenu(requireContext(), anchor).apply {
            menuInflater.inflate(R.menu.menu_app_icon, menu)
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_remove    -> { viewModel.removeItem(entity.id); true }
                    R.id.action_add_dock  -> { appItem?.let { viewModel.pinToDock(it) }; true }
                    R.id.action_app_info  -> {
                        viewModel.openAppInfo(requireContext(), entity.packageName)
                        true
                    }
                    R.id.action_uninstall -> {
                        viewModel.requestUninstall(requireContext(), entity.packageName)
                        true
                    }
                    else -> false
                }
            }
            show()
        }
    }

    private fun showDockContextMenu(entity: HomeScreenEntity, anchor: View) {
        PopupMenu(requireContext(), anchor).apply {
            menu.add(0, R.id.action_remove, 0, getString(R.string.action_remove))
            setOnMenuItemClickListener { item ->
                if (item.itemId == R.id.action_remove) {
                    viewModel.removeItem(entity.id); true
                } else false
            }
            show()
        }
    }

    companion object {
        const val GRID_COLUMNS = 4
    }
}
