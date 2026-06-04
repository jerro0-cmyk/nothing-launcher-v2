// app/src/main/java/com/nothing/launcher/MainActivity.kt
package com.nothing.launcher

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.nothing.launcher.databinding.ActivityMainBinding
import com.nothing.launcher.utils.GestureHandler

/**
 * Root launcher Activity — the single Activity that owns the ViewPager2 home
 * surface.  Declared with category HOME in AndroidManifest.xml.
 *
 * Page layout (HomePagerAdapter):
 *   Page 0 — WidgetsFragment  (left panel: dot clock, battery, steps)
 *   Page 1 — HomeFragment     (main grid + dock)  ← default
 *
 * Gestures routed here (see GestureHandler):
 *   Swipe UP   → AppDrawerActivity (slide-up transition)
 *   Swipe DOWN → expand system notification panel
 *   Double tap → snap back to HOME page
 *   Back press → snap to HOME page (never exits the launcher)
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var gestureHandler: GestureHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Edge-to-edge: launcher content renders behind status/nav bars
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars     = false   // white status-bar icons
            isAppearanceLightNavigationBars = false
        }
        // Render live wallpaper / wallpaper image behind the transparent bg
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewPager()
        setupGestures()
        setupBackHandler()
    }

    // ── ViewPager2 ────────────────────────────────────────────────────────────

    private fun setupViewPager() {
        binding.viewPager.apply {
            adapter            = HomePagerAdapter(this@MainActivity)
            offscreenPageLimit = 1        // keep widgets page alive while on home
            setCurrentItem(HomePagerAdapter.PAGE_HOME, false)
            // Suppress the default EdgeEffect glow — Nothing OS is clean
            post { getChildAt(0)?.overScrollMode = View.OVER_SCROLL_NEVER }
        }
    }

    // ── Gesture routing ───────────────────────────────────────────────────────

    private fun setupGestures() {
        gestureHandler = GestureHandler(this, object : GestureHandler.Callback {
            override fun onSwipeUp()   = openAppDrawer()
            override fun onSwipeDown() = expandNotifications()
            override fun onDoubleTap() = scrollToHome()
        })
    }

    override fun dispatchTouchEvent(event: android.view.MotionEvent): Boolean {
        // Intercept touch BEFORE ViewPager2 consumes it
        if (::gestureHandler.isInitialized) {
            if (gestureHandler.onTouch(binding.root, event)) {
                return true  // Gesture recognized, consumed
            }
        }
        return super.dispatchTouchEvent(event)
    }

    private fun openAppDrawer() {
        startActivity(
            Intent(this, AppDrawerActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
        )
        overridePendingTransition(R.anim.slide_up, 0)
    }

    @Suppress("DEPRECATION")
    private fun expandNotifications() {
        // Hidden API — works on AOSP and Samsung One UI; fails silently on others
        try {
            val sbService = getSystemService("statusbar")
            val sbClass   = Class.forName("android.app.StatusBarManager")
            sbClass.getMethod("expandNotificationsPanel").invoke(sbService)
        } catch (_: Exception) { /* No-op on restricted builds */ }
    }

    private fun scrollToHome() {
        binding.viewPager.setCurrentItem(HomePagerAdapter.PAGE_HOME, true)
    }

    // ── Back press ────────────────────────────────────────────────────────────

    private fun setupBackHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.viewPager.currentItem != HomePagerAdapter.PAGE_HOME) {
                    scrollToHome()
                }
                // Already on home → do nothing; never allow the launcher to finish()
            }
        })
    }

    // ── Home button re-entry ──────────────────────────────────────────────────

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        scrollToHome()
    }
}
