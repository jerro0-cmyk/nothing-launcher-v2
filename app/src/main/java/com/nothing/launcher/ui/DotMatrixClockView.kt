// app/src/main/java/com/nothing/launcher/ui/DotMatrixClockView.kt
package com.nothing.launcher.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import java.util.Calendar

/**
 * Canvas-drawn dot-matrix clock — the signature Nothing OS widget element.
 *
 * Each digit is a 3-column × 5-row grid of filled circles.  "Lit" dots are
 * [litColor] (default white); "unlit" dots are [unlitColor] (default 16%
 * white — barely visible on a black background).
 *
 * Layout: [H][H][:][M][M]   (24-hour or 12-hour, see [use24Hour])
 *
 * Sizing
 * ------
 * The View height drives all geometry.  The 5-row dot grid plus inter-row
 * gaps are fitted into the full height; width is calculated to centre the
 * assembled display.  This means you can control the size entirely via
 * `android:layout_height` in XML.
 *
 * Auto-tick
 * ---------
 * The view registers a [BroadcastReceiver] for [Intent.ACTION_TIME_TICK]
 * in [onAttachedToWindow] and unregisters in [onDetachedFromWindow].
 * No external timer setup is needed.
 */
class DotMatrixClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // ── Public configuration ──────────────────────────────────────────────────

    var use24Hour: Boolean = true
        set(v) { field = v; invalidate() }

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

    // ── 3×5 Dot-matrix digit definitions (row-major, 0 = unlit, 1 = lit) ─────

    private val digitDots = arrayOf(
        //   col: 0 1 2
        intArrayOf(1,1,1, 1,0,1, 1,0,1, 1,0,1, 1,1,1),   // 0
        intArrayOf(0,1,0, 1,1,0, 0,1,0, 0,1,0, 1,1,1),   // 1
        intArrayOf(1,1,1, 0,0,1, 0,1,1, 1,0,0, 1,1,1),   // 2
        intArrayOf(1,1,1, 0,0,1, 0,1,1, 0,0,1, 1,1,1),   // 3
        intArrayOf(1,0,1, 1,0,1, 1,1,1, 0,0,1, 0,0,1),   // 4
        intArrayOf(1,1,1, 1,0,0, 1,1,1, 0,0,1, 1,1,1),   // 5
        intArrayOf(1,1,1, 1,0,0, 1,1,1, 1,0,1, 1,1,1),   // 6
        intArrayOf(1,1,1, 0,0,1, 0,1,0, 0,1,0, 0,1,0),   // 7
        intArrayOf(1,1,1, 1,0,1, 1,1,1, 1,0,1, 1,1,1),   // 8
        intArrayOf(1,1,1, 1,0,1, 1,1,1, 0,0,1, 1,1,1)    // 9
    )

    /** Colon — 1-dot-wide column; rows 1 and 3 are lit. */
    private val colonDots = intArrayOf(0, 1, 0, 1, 0)

    // ── Computed geometry (set in onSizeChanged) ──────────────────────────────

    private var dotStep    = 0f    // centre-to-centre distance between adjacent dots
    private var dotRadius  = 0f    // drawn circle radius (slightly < dotStep / 2)
    private var digitWidth = 0f    // 3 * dotStep
    private var startX     = 0f    // left edge of H1
    private var startY     = 0f    // top edge of row 0

    // ── Time tick receiver ────────────────────────────────────────────────────

    private val tickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) { invalidate() }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        context.registerReceiver(tickReceiver, IntentFilter(Intent.ACTION_TIME_TICK))
        invalidate()   // draw immediately with current time
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        try { context.unregisterReceiver(tickReceiver) } catch (_: Exception) {}
    }

    // ── Sizing ────────────────────────────────────────────────────────────────

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        // Fit 5 rows + 4 inter-row gaps (gap = 30% of step) into height
        dotStep    = h / (5f + 4f * 0.30f)
        dotRadius  = dotStep * 0.38f
        digitWidth = 3f * dotStep

        // Full display width: 4 digits + 1 colon (1 col wide) + 4 inter-glyph gaps (1 step each)
        val colonWidth  = dotStep
        val glyphGap    = dotStep
        val totalWidth  = 4f * digitWidth + colonWidth + 4f * glyphGap

        startX = (w - totalWidth) / 2f
        startY = (h - 5f * dotStep) / 2f
    }

    // ── Drawing ───────────────────────────────────────────────────────────────

    override fun onDraw(canvas: Canvas) {
        val cal  = Calendar.getInstance()
        val hour = if (use24Hour) {
            cal.get(Calendar.HOUR_OF_DAY)
        } else {
            cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
        }
        val min    = cal.get(Calendar.MINUTE)
        val digits = intArrayOf(hour / 10, hour % 10, min / 10, min % 10)

        var x = startX
        for (i in 0..3) {
            drawDigit(canvas, digits[i], x)
            x += digitWidth + dotStep          // advance past digit + gap

            if (i == 1) {
                drawColon(canvas, x)
                x += dotStep + dotStep         // advance past colon-width + gap
            }
        }
    }

    private fun drawDigit(canvas: Canvas, digit: Int, left: Float) {
        val dots = digitDots[digit.coerceIn(0, 9)]
        for (row in 0..4) {
            for (col in 0..2) {
                val cx = left    + col * dotStep + dotStep / 2f
                val cy = startY  + row * dotStep + dotStep / 2f
                val paint = if (dots[row * 3 + col] == 1) litPaint else unlitPaint
                canvas.drawCircle(cx, cy, dotRadius, paint)
            }
        }
    }

    private fun drawColon(canvas: Canvas, left: Float) {
        val cx = left + dotStep / 2f
        for (row in 0..4) {
            val cy    = startY + row * dotStep + dotStep / 2f
            val paint = if (colonDots[row] == 1) litPaint else unlitPaint
            canvas.drawCircle(cx, cy, dotRadius, paint)
        }
    }
}
