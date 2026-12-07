package com.zion830.threedollars.utils

import android.content.Context
import android.graphics.PointF
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.FrameLayout

interface OnMapTouchListener {
    fun onTouch()

    fun onFingerUp() {
    }
}

class TouchableWrapper @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    private val onTouchListener: OnMapTouchListener? = null
) : FrameLayout(context, attrs, defStyleAttr) {

    var lastTouchDownPoint: PointF? = null
        private set

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        val result = super.dispatchTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastTouchDownPoint = PointF(event.x, event.y)
                onTouchListener?.onTouch()
            }
            MotionEvent.ACTION_UP -> {
                onTouchListener?.onFingerUp()
            }
        }

        return result
    }
}
