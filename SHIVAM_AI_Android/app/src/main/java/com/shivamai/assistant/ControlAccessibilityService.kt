package com.shivamai.assistant

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class ControlAccessibilityService : AccessibilityService() {
    companion object { var instance: ControlAccessibilityService? = null }
    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    fun swipeUp() {
        val p = Path().apply { moveTo(550f, 1500f); lineTo(550f, 450f) }
        val g = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(p, 80, 450)).build()
        dispatchGesture(g, null, null)
    }
    override fun onDestroy() { instance = null; super.onDestroy() }
}
