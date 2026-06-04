// app/src/main/java/com/nothing/launcher/ui/DotProgressBarView.kt
package com.nothing.launcher.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

/**
 * Horizontal progress indicator rendered as a row of filled circles.
 *
 * Used for:
 *  • Battery level  in [WidgetsFragment] and [BatteryWidgetProvider]
 *  • Step count     in [WidgetsFragment] and [StepsWidgetProvider]
 *
 * Lit dots (progress filled) are [litColor] (default white).
 * Unlit dots (remaining capacity) are [unlitColor] (default 16% white).
 *
 * The dot diameter equals the View height, so control dot size entirely via
 * `android:layout_height`.  Horizontal gaps between dots are distributed
 * evenly so dots always fill the full View width.
 *
 * Usage:
 *   bar.setProgress(0.74f)    // 74%
 *   bar.dotCount = 20          // number of segments
 */
class DotProgressBarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // ── Public API ────────────────────────────────────────────────────────────

    /** Number of dots in the bar.  Clamped to 4..50. */
    var dotCount: Int = 20
        set(v) { field = v.coerceIn(4, 50); invalidate() }

    var litColor: Int = Color.WHITE
        set(v) { field = v; litPaint.color = v; invalidate() }

    var unlitColor: Int = Color.argb(40, 255, 255, 255)
        set(v) { field = v; unlitPaint.color = v; invalidate() }

    // ── Paints ────────────────────────────────────────────────────────────────

    private val litPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = litColor; style = Paint.Style.FILL
    }
    private val unlitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = unlitColor; style = Paint.Style.FILL
    }

    // ── Progress state ────────────────────────────────────────────────────────

    private var progress: Float = 0f

    /**
     * Set fill fraction.  Value is clamped to [0.0, 1.0].
     * Triggers an [invalidate].
     */
    fun setProgress(value: Float) {
        progress = value.coerceIn(0f, 1f)
        invalidate()
    }

    // ── Drawing ───────────────────────────────────────────────────────────────

    override fun onDraw(canvas: Canvas) {
        val w        = width.toFloat()
        val h        = height.toFloat()
        val diameter = h                               // dots are as tall as the view
        val radius   = diameter / 2f

        // Distribute remaining width evenly as gaps between dots
        val gapTotal = (w - dotCount * diameter).coerceAtLeast(0f)
        val gap      = if (dotCount > 1) gapTotal / (dotCount - 1) else 0f

        val litCount = (progress * dotCount).toInt()

        for (i in 0 until dotCount) {
            val cx    = radius + i * (diameter + gap)
            val cy    = h / 2f
            // Draw at 82% of the half-cell so dots don't touch
            val paint = if (i < litCount) litPaint else unlitPaint
            canvas.drawCircle(cx, cy, radius * 0.82f, paint)
        }
    }
}
