// app/src/main/java/com/nothing/launcher/ui/NothingIconView.kt
package com.nothing.launcher.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.drawable.toBitmap

/**
 * Custom [View] that renders an app icon in the Nothing OS aesthetic.
 *
 * Visual anatomy
 * --------------
 *   ┌─────────────────────────────────┐  ← cell (match_parent square)
 *   │   ╔═════════════════════╗       │
 *   │   ║  Black squircle bg  ║  4%   │  ← padding from cell edge
 *   │   ║   ┌─────────────┐   ║       │
 *   │   ║   │  App icon   │   ║  18%  │  ← icon inset from squircle edge
 *   │   ║   └─────────────┘   ║       │
 *   │   ╚═════════════════════╝       │
 *   └─────────────────────────────────┘
 *
 * Corner radius: 28% of squircle width — matches Nothing OS spec exactly.
 *
 * Mono mode
 * ---------
 * When [setAppIcon] is called with [isMono] = true, the icon bitmap is
 * converted to a white silhouette on a transparent background:
 *   1. Desaturate via [ColorMatrix]
 *   2. Pixel-threshold: alpha > 60 → white, else transparent
 * The result is cached in [processedBitmap] and reused until [setAppIcon]
 * is called again.
 *
 * Threading: [setAppIcon] must be called on the main thread.
 */
class NothingIconView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // ── Paints ────────────────────────────────────────────────────────────────

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        style = Paint.Style.FILL
    }

    /** Subtle 12% white border — gives the squircle a slight lift on wallpapers. */
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color  = Color.argb(30, 255, 255, 255)
        style  = Paint.Style.STROKE
        strokeWidth = 1f
    }

    private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isFilterBitmap = true
    }

    // ── Geometry ──────────────────────────────────────────────────────────────

    private val bgRect   = RectF()
    private val iconRect = RectF()

    /** 28% corner radius fraction per Nothing OS design spec. */
    private val cornerFraction = 0.28f

    // ── Icon state ────────────────────────────────────────────────────────────

    private var rawBitmap:       Bitmap? = null
    private var processedBitmap: Bitmap? = null    // cached mono result
    private var isMono = false

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Set the icon to display.
     *
     * @param icon   Drawable from [PackageManager] — may be null while loading.
     * @param isMono If true, convert the icon to a white mono silhouette.
     */
    fun setAppIcon(icon: Drawable?, isMono: Boolean) {
        rawBitmap       = icon?.toBitmap(BITMAP_SIZE, BITMAP_SIZE, Bitmap.Config.ARGB_8888)
        this.isMono     = isMono
        processedBitmap = null   // invalidate cache on every call
        invalidate()
    }

    // ── Layout ────────────────────────────────────────────────────────────────

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val size = minOf(w, h).toFloat()
        val cx   = w / 2f
        val cy   = h / 2f
        val half = size / 2f
        val pad  = size * 0.04f           // 4% cell padding

        bgRect.set(cx - half + pad, cy - half + pad,
                   cx + half - pad, cy + half - pad)

        val inset = bgRect.width() * 0.18f   // 18% icon inset from squircle edge
        iconRect.set(bgRect.left  + inset, bgRect.top    + inset,
                     bgRect.right - inset, bgRect.bottom - inset)
    }

    // ── Drawing ───────────────────────────────────────────────────────────────

    override fun onDraw(canvas: Canvas) {
        val r = bgRect.width() * cornerFraction

        // 1. Squircle background
        canvas.drawRoundRect(bgRect, r, r, bgPaint)

        // 2. Subtle border
        canvas.drawRoundRect(bgRect, r, r, borderPaint)

        // 3. Icon
        val raw = rawBitmap ?: return
        val bmp = if (isMono) {
            processedBitmap ?: toMonoSilhouette(raw).also { processedBitmap = it }
        } else raw

        val src = Rect(0, 0, bmp.width, bmp.height)
        canvas.drawBitmap(bmp, src, iconRect, iconPaint)
    }

    // ── Mono conversion ───────────────────────────────────────────────────────

    /**
     * Converts [source] to a white-on-transparent silhouette.
     *
     * Step 1 — desaturate with a [ColorMatrix].
     * Step 2 — pixel threshold: alpha > 60 → `Color.WHITE`, else transparent.
     *
     * The threshold eliminates anti-aliased fringe pixels that would show as
     * grey dots on a black background.
     */
    private fun toMonoSilhouette(source: Bitmap): Bitmap {
        val w   = source.width
        val h   = source.height
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val cvs = Canvas(out)

        // Desaturate
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(
                ColorMatrix().apply { setSaturation(0f) }
            )
        }
        cvs.drawBitmap(source, 0f, 0f, paint)

        // Threshold pass — operate on raw pixel array for performance
        val pixels = IntArray(w * h)
        out.getPixels(pixels, 0, w, 0, 0, w, h)
        for (i in pixels.indices) {
            pixels[i] = if ((pixels[i] ushr 24) > 60) Color.WHITE else Color.TRANSPARENT
        }
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }

    companion object {
        /**
         * Fixed bitmap resolution for all icons.
         * 192 px gives a sharp render at up to 3× density (64 dp icon at xxxhdpi).
         * The canvas scales it down to fit [iconRect] so we never over-allocate.
         */
        private const val BITMAP_SIZE = 192
    }
}
