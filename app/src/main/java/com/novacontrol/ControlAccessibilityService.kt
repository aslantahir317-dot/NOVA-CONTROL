package com.novacontrol

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.view.accessibility.AccessibilityEvent

/**
 * Visible, user-operated accessibility controls.
 * No remote command channel, screen recording, keylogging, or background automation.
 */
class ControlAccessibilityService : AccessibilityService() {
    private var windowManager: WindowManager? = null
    private var panel: LinearLayout? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        showPanel()
    }

    private fun showPanel() {
        if (panel != null) return
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 8, 8, 8)
            setBackgroundColor(0xEE18213F.toInt())
        }

        fun addControl(label: String, run: () -> Unit) {
            box.addView(Button(this).apply {
                text = label
                textSize = 12f
                setOnClickListener { run() }
            })
        }

        addControl("NOVA ↑") { swipe(0.78f, 0.30f, 0.78f, 0.72f) }
        addControl("NOVA ↓") { swipe(0.78f, 0.72f, 0.78f, 0.30f) }
        addControl("Orta noktaya dokun") {
            val dm = resources.displayMetrics
            tap(dm.widthPixels / 2f, dm.heightPixels / 2f)
        }
        addControl("Paneli kapat") { hidePanel() }

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 12
            y = 140
        }

        panel = box
        windowManager?.addView(box, params)
    }

    private fun tap(x: Float, y: Float) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
        val path = Path().apply { moveTo(x, y); lineTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 80))
            .build()
        dispatchGesture(gesture, null, null)
    }

    private fun swipe(x1: Float, y1: Float, x2: Float, y2: Float) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
        val dm = resources.displayMetrics
        val path = Path().apply {
            moveTo(dm.widthPixels * x1, dm.heightPixels * y1)
            lineTo(dm.widthPixels * x2, dm.heightPixels * y2)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 450))
            .build()
        dispatchGesture(gesture, null, null)
    }

    private fun hidePanel() {
        panel?.let { view -> windowManager?.removeView(view) }
        panel = null
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        hidePanel()
        super.onDestroy()
    }
}
