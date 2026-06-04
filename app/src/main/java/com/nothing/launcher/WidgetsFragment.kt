// app/src/main/java/com/nothing/launcher/WidgetsFragment.kt
package com.nothing.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.nothing.launcher.databinding.FragmentWidgetsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Left-swipe widgets panel (ViewPager2 page 0).
 *
 * Displays:
 *  1. [DotMatrixClockView] — auto-updating HH:MM dot grid (self-ticking)
 *  2. Date line — "WEDNESDAY, 3 JUNE" in NDot font
 *  3. Battery [DotProgressBarView] — updated via ACTION_BATTERY_CHANGED
 *  4. Steps  [DotProgressBarView]  — Health Connect stub, defaults to 0
 *
 * Battery BroadcastReceiver is registered in [onStart] / unregistered in
 * [onStop] to match the visible lifecycle and avoid memory leaks.
 *
 * Steps integration:
 *   When Health Connect is ready, replace [loadStepsStub] with a
 *   HealthConnectClient.readRecords(StepsRecord::class, ...) call
 *   scoped to viewLifecycleOwner.lifecycleScope.
 */
class WidgetsFragment : Fragment() {

    private var _binding: FragmentWidgetsBinding? = null
    private val binding get() = _binding!!

    // ── Battery receiver ──────────────────────────────────────────────────────

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (level >= 0) applyBattery(level * 100 / scale)
        }
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWidgetsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // DotMatrixClockView self-registers for ACTION_TIME_TICK in onAttachedToWindow
        updateDate()
        loadCurrentBattery()
        loadStepsStub()
    }

    override fun onStart() {
        super.onStart()
        requireContext().registerReceiver(
            batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        updateDate()   // refresh in case date rolled over while backgrounded
    }

    override fun onStop() {
        super.onStop()
        try { requireContext().unregisterReceiver(batteryReceiver) } catch (_: Exception) {}
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private fun updateDate() {
        if (_binding == null) return
        val fmt = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        binding.tvDate.text = fmt.format(Date()).uppercase(Locale.getDefault())
    }

    /**
     * One-shot battery read using the sticky broadcast — gives the current
     * level immediately without waiting for the next change event.
     */
    private fun loadCurrentBattery() {
        val intent = requireContext().registerReceiver(
            null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        ) ?: return
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        if (level >= 0) applyBattery(level * 100 / scale)
    }

    private fun applyBattery(pct: Int) {
        if (_binding == null) return
        binding.batteryBar.setProgress(pct / 100f)
        binding.tvBattery.text = "$pct%"
    }

    /**
     * Steps stub — shows 0 until Health Connect is integrated.
     *
     * To enable real steps:
     * 1. Add to app/build.gradle:
     *      implementation 'androidx.health.connect:connect-client:1.1.0-alpha07'
     * 2. Add to AndroidManifest.xml:
     *      <uses-permission android:name="android.permission.health.READ_STEPS" />
     * 3. Request permission with PermissionController before calling readRecords.
     * 4. Replace this function body with:
     *
     *    viewLifecycleOwner.lifecycleScope.launch {
     *        val client = HealthConnectClient.getOrCreate(requireContext())
     *        val now    = Instant.now()
     *        val start  = now.truncatedTo(ChronoUnit.DAYS)
     *        val req    = ReadRecordsRequest(StepsRecord::class, TimeRangeFilter.between(start, now))
     *        val result = client.readRecords(req)
     *        val total  = result.records.sumOf { it.count }
     *        applySteps(total.toInt())
     *    }
     */
    private fun loadStepsStub() {
        viewLifecycleOwner.lifecycleScope.launch {
            val steps = withContext(Dispatchers.IO) { 0 }   // replace with HC query
            applySteps(steps)
        }
    }

    private fun applySteps(count: Int) {
        if (_binding == null) return
        val goal = 10_000
        binding.stepsBar.setProgress(count.toFloat() / goal.toFloat())
        binding.tvSteps.text = "%,d".format(count)
    }
}
