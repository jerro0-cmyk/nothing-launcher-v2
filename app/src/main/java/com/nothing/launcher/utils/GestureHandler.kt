// app/src/main/java/com/nothing/launcher/utils/GestureHandler.kt
package com.nothing.launcher.utils

import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs

/**
 * [View.OnTouchListener] that recognises three gestures on the home-screen
 * root view and delegates them to a [Callback].
 *
 * Detected gestures
 * -----------------
 *  Swipe UP      → [Callback.onSwipeUp]   (open app drawer)
 *  Swipe DOWN    → [Callback.onSwipeDown] (expand notification shade)
 *  Double tap    → [Callback.onDoubleTap] (snap to default page)
 *
 * Swipe detection requires:
 *  • Vertical travel  ≥ [SWIPE_MIN_DISTANCE] px
 *  • Vertical velocity ≥ [SWIPE_MIN_VELOCITY] px/s
 *  • Vertical component > horizontal component (prevents diagonal mis-fires)
 *
 * Usage:
 *   binding.root.setOnTouchListener(
 *       GestureHandler(this, object : GestureHandler.Callback { ... })
 *   )
 */
class GestureHandler(
    context: Context,
    private val callback: Callback
) : View.OnTouchListener {

    interface Callback {
        fun onSwipeUp()
        fun onSwipeDown()
        fun onDoubleTap()
    }

    private val detector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {

            override fun onDoubleTap(e: MotionEvent): Boolean {
                callback.onDoubleTap()
                return true
            }

            override fun onFling(
                e1: MotionEvent?,
                e2: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                val start = e1 ?: return false
                val diffX = e2.x - start.x
                val diffY = e2.y - start.y

                // Require vertical dominance — reject diagonal swipes
                if (abs(diffY) <= abs(diffX)) return false
                if (abs(diffY) < SWIPE_MIN_DISTANCE) return false
                if (abs(velocityY) < SWIPE_MIN_VELOCITY) return false

                if (diffY < 0) callback.onSwipeUp() else callback.onSwipeDown()
                return true
            }

            // Required so onDoubleTap fires correctly
            override fun onDown(e: MotionEvent): Boolean = true
        }
    )

    override fun onTouch(v: View, event: MotionEvent): Boolean {
        val consumed = detector.onTouchEvent(event)
        // Ensure accessibility / click events still reach the view
        if (!consumed && event.action == MotionEvent.ACTION_UP) {
            v.performClick()
        }
        return consumed
    }

    companion object {
        private const val SWIPE_MIN_DISTANCE = 120f    // pixels
        private const val SWIPE_MIN_VELOCITY = 200f    // pixels/second
    }
}
