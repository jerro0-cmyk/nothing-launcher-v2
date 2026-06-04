// app/src/main/java/com/nothing/launcher/widget/NothingWidgetHostView.kt
package com.nothing.launcher.widget

import android.appwidget.AppWidgetHostView
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/**
 * [AppWidgetHostView] subclass that wraps any third-party widget in the
 * Nothing OS visual frame:
 *
 *   • Black (#000) rounded-rectangle background (12 dp corner radius)
 *   • Subtle white border (10% opacity)
 *   • Optional greyscale [ColorMatrixColorFilter] applied as a hardware layer
 *     so colour widgets look more at home in the monochrome launcher
 *
 * The background and clip are drawn in [dispatchDraw] rather than [onDraw]
 * so they always appear behind the hosted widget's content.
 *
 * Mono filter toggle
 * ------------------
 *   hostView.monoFilter = true    // apply greyscale
 *   hostView.monoFilter = false   // restore colour
 */
class NothingWidgetHostView(context: Context) : AppWidgetHostView(context) {

    // ── Paints ────────────────────────────────────────────────────────────────

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        style = Paint.Style.FILL
    }

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color       = Color.argb(25, 255, 255, 255)
        style       = Paint.Style.STROKE
        strokeWidth = 1.5f * resources.displayMetrics.density
    }

    // ── Geometry ──────────────────────────────────────────────────────────────

    private val bgRect   = RectF()
    private val clipPath = Path()

    private val cornerPx: Float
        get() = CORNER_DP * resources.displayMetrics.density

    // ── Mono filter ───────────────────────────────────────────────────────────

    /**
     * When true, a hardware layer with a greyscale [ColorMatrixColorFilter] is
     * applied to this view, desaturating the entire hosted widget.
     */
    var monoFilter: Boolean = false
        set(value) {
            field = value
            val filter = if (value) {
                ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
            } else null
            setLayerType(LAYER_TYPE_HARDWARE, Paint().apply { colorFilter = filter })
        }

    // ── Layout ────────────────────────────────────────────────────────────────

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val pad = 2f * resources.displayMetrics.density    // 2 dp inner inset
        bgRect.set(pad, pad, w - pad, h - pad)

        clipPath.reset()
        clipPath.addRoundRect(bgRect, cornerPx, cornerPx, Path.Direction.CW)
    }

    // ── Drawing ───────────────────────────────────────────────────────────────

    override fun dispatchDraw(canvas: Canvas) {
        // Background
        canvas.drawRoundRect(bgRect, cornerPx, cornerPx, bgPaint)
        // Border
        canvas.drawRoundRect(bgRect, cornerPx, cornerPx, borderPaint)
        // Clip children to rounded rect so widget content stays inside
        canvas.clipPath(clipPath)
        super.dispatchDraw(canvas)
    }

    companion object {
        private const val CORNER_DP = 12f
    }
}
