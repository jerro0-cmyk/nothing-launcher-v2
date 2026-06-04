// app/src/main/java/com/nothing/launcher/AppDrawerActivity.kt
package com.nothing.launcher

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.nothing.launcher.adapter.AppDrawerAdapter
import com.nothing.launcher.databinding.ActivityAppDrawerBinding
import com.nothing.launcher.model.AppItem
import com.nothing.launcher.viewmodel.HomeViewModel
import com.nothing.launcher.viewmodel.HomeViewModelFactory
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Full-screen, translucent app drawer.
 *
 * Entered from [MainActivity] via swipe-up gesture with a slide-up transition.
 * Exited via back press or app tap, both with a slide-down transition.
 *
 * Layout (activity_app_drawer.xml):
 *   ConstraintLayout (drawer_scrim background)
 *   ├── EditText [etSearch]   — top-anchored search field, NDot font
 *   └── RecyclerView [rvDrawer] — 4-column grid of all installed apps
 *
 * Long-pressing an app opens an "Add to Home" flow that finds the next
 * available grid cell on page 0 and calls [HomeViewModel.pinToGrid].
 *
 * Theme: Theme.NothingLauncher.Translucent (transparent window, FLAG_SHOW_WALLPAPER)
 */
class AppDrawerActivity : AppCompatActivity() {

    private lateinit var binding:        ActivityAppDrawerBinding
    private lateinit var viewModel:      HomeViewModel
    private lateinit var drawerAdapter:  AppDrawerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)

        binding = ActivityAppDrawerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViewModel()
        setupRecyclerView()
        setupSearch()
        setupBackHandler()
        observeApps()
        animateIn()
    }

    // ── ViewModel ─────────────────────────────────────────────────────────────

    private fun initViewModel() {
        val app     = application as NothingLauncherApp
        val factory = HomeViewModelFactory(
            dao    = app.database.homeScreenDao(),
            loader = app.appLoader,
            prefs  = app.prefs
        )
        viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]
    }

    // ── RecyclerView ──────────────────────────────────────────────────────────

    private fun setupRecyclerView() {
        drawerAdapter = AppDrawerAdapter(
            onAppClick = { app ->
                viewModel.launchApp(this, app.packageName, app.activityName)
                closeDrawer()
            },
            onAppLongClick = { app, _ ->
                pinAppToHome(app)
            }
        )

        binding.rvDrawer.apply {
            adapter        = drawerAdapter
            layoutManager  = GridLayoutManager(this@AppDrawerActivity, DRAWER_COLUMNS)
            itemAnimator   = null
            overScrollMode = View.OVER_SCROLL_NEVER
        }
    }

    // ── Search ────────────────────────────────────────────────────────────────

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                drawerAdapter.filter(s?.toString().orEmpty())
            }
        })
    }

    // ── App list observation ──────────────────────────────────────────────────

    private fun observeApps() {
        lifecycleScope.launch {
            (application as NothingLauncherApp).appLoader.apps.collectLatest { apps ->
                drawerAdapter.setApps(apps)
            }
        }
    }

    // ── Pin to home ───────────────────────────────────────────────────────────

    /**
     * Auto-places [app] at the first free cell on page 0 of the home grid.
     * Scans row-major (left-to-right, top-to-bottom) up to gridRows × gridColumns.
     * If the grid is full, the request is silently dropped — a production UI
     * would display a toast or open a page-picker overlay.
     */
    private fun pinAppToHome(app: AppItem) {
        lifecycleScope.launch {
            val prefs    = (application as NothingLauncherApp).prefs
            val cols     = prefs.gridColumns
            val rows     = prefs.gridRows
            val occupied = viewModel.gridItems.value
                .map { it.first }
                .map { it.row to it.col }
                .toSet()

            outer@ for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if ((r to c) !in occupied) {
                        viewModel.pinToGrid(app, page = 0, row = r, col = c)
                        break@outer
                    }
                }
            }
        }
    }

    // ── Back / close ──────────────────────────────────────────────────────────

    private fun setupBackHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = closeDrawer()
        })
    }

    // ── Transitions ───────────────────────────────────────────────────────────

    private fun animateIn() {
        // Post so the view has been measured and height is non-zero
        binding.root.post {
            binding.root.translationY = binding.root.height.toFloat()
            binding.root.animate()
                .translationY(0f)
                .setDuration(300)
                .setInterpolator(DecelerateInterpolator(2.5f))
                .start()
        }
    }

    private fun closeDrawer() {
        binding.root.animate()
            .translationY(binding.root.height.toFloat())
            .setDuration(220)
            .setInterpolator(AccelerateInterpolator(2.5f))
            .withEndAction {
                finish()
                overridePendingTransition(0, 0)
            }
            .start()
    }

    companion object {
        const val DRAWER_COLUMNS = 4
    }
}
