// app/src/main/java/com/nothing/launcher/utils/GestureHandler.kt
package com.nothing.launcher.utils

import android.content.Context
import android.util.Log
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
                Log.d("GestureHandler", "Double tap detected")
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

                Log.d("GestureHandler", "Fling: diffY=$diffY diffX=$diffX velY=$velocityY velX=$velocityX")

                // Require vertical dominance — reject diagonal swipes
                if (abs(diffY) <= abs(diffX)) {
                    Log.d("GestureHandler", "Rejected: diagonal swipe")
                    return false
                }
                if (abs(diffY) < SWIPE_MIN_DISTANCE) {
                    Log.d("GestureHandler", "Rejected: distance too small")
                    return false
                }
                if (abs(velocityY) < SWIPE_MIN_VELOCITY) {
                    Log.d("GestureHandler", "Rejected: velocity too low")
                    return false
                }

                if (diffY < 0) {
                    Log.d("GestureHandler", "Swipe UP detected")
                    callback.onSwipeUp()
                } else {
                    Log.d("GestureHandler", "Swipe DOWN detected")
                    callback.onSwipeDown()
                }
                return true
            }

            // Required so onDoubleTap fires correctly
            override fun onDown(e: MotionEvent): Boolean = true
        }
    )

    override fun onTouch(v: View, event: MotionEvent): Boolean {
        val consumed = detector.onTouchEvent(event)
        if (event.action == MotionEvent.ACTION_DOWN) {
            Log.d("GestureHandler", "Touch detected at (${event.x}, ${event.y})")
        }
        // Don't block touch events — allow ViewPager2 to handle swipes
        return consumed
    }

    companion object {
        private const val SWIPE_MIN_DISTANCE = 120f    // pixels
        private const val SWIPE_MIN_VELOCITY = 200f    // pixels/second
    }
}
