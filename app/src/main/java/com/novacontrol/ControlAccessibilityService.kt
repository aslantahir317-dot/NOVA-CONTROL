package com.novacontrol

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/** Permission-gated foundation. No screen reading or automatic/remote actions. */
class ControlAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally no-op: future actions must be visible and user-initiated.
    }
    override fun onInterrupt() = Unit
}
