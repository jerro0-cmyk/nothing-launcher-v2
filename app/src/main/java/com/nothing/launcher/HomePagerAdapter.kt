// app/src/main/java/com/nothing/launcher/HomePagerAdapter.kt
package com.nothing.launcher

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

/**
 * Two-page [FragmentStateAdapter] for [MainActivity]'s ViewPager2.
 *
 *   Page 0 — [WidgetsFragment]  (dot clock, battery, steps)
 *   Page 1 — [HomeFragment]     (icon grid + dock)   ← default landing page
 *
 * [FragmentStateAdapter] is preferred over [FragmentPagerAdapter] for ViewPager2;
 * it manages fragment lifecycles correctly and avoids memory leaks.
 */
class HomePagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = PAGE_COUNT

    override fun createFragment(position: Int): Fragment = when (position) {
        PAGE_WIDGETS -> WidgetsFragment()
        PAGE_HOME    -> HomeFragment()
        else         -> throw IllegalArgumentException("Unknown ViewPager2 page: $position")
    }

    companion object {
        const val PAGE_WIDGETS = 0
        const val PAGE_HOME    = 1
        const val PAGE_COUNT   = 2
    }
}
