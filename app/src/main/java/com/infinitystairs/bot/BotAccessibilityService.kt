package com.infinitystairs.bot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class BotAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    /**
     * Вызывается только после завершения калибровки координат кнопок и алгоритма.
     * На стартовом этапе автоматические касания намеренно не запускаются.
     */
    fun tap(x: Float, y: Float, onFinished: (Boolean) -> Unit) {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 35))
            .build()
        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) { onFinished(true) }
            override fun onCancelled(gestureDescription: GestureDescription?) { onFinished(false) }
        }, null)
    }
}
