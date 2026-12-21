package org.mariotaku.twidere.util

import android.graphics.Rect
import android.graphics.Point
import androidx.annotation.UiThread
import android.view.MotionEvent
import android.view.View

/**
 * Created by mariotaku on 16/1/23.
 */
object TwidereViewUtils {

    private val rootRect = Rect()
    private val rootOffset = Point()

    /** Tests a MotionEvent delivered to the root view, as in Activity.dispatchTouchEvent. */
    @UiThread
    fun hitViewInRoot(event: MotionEvent, view: View): Boolean {
        return hitViewInRoot(event.x, event.y, view)
    }

    /** Tests a MotionEvent delivered to a view against another view in the same window. */
    @UiThread
    fun hitView(event: MotionEvent, source: View, target: View): Boolean {
        if (!source.getGlobalVisibleRect(rootRect, rootOffset)) return false
        return hitViewInRoot(event.x + rootOffset.x, event.y + rootOffset.y, target)
    }

    private fun hitViewInRoot(x: Float, y: Float, view: View): Boolean {
        if (!view.isShown || !view.getGlobalVisibleRect(rootRect)) return false
        return x >= rootRect.left && x < rootRect.right &&
                y >= rootRect.top && y < rootRect.bottom
    }
}
