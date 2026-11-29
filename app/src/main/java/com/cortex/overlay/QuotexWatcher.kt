package com.cortex.overlay

import android.accessibilityservice.AccessibilityService
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class QuotexWatcher : AccessibilityService() {
    private var wm: WindowManager? = null
    private var bubble: TextView? = null

    companion object {
        var instance: QuotexWatcher? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        instance = this
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent) {}

    override fun onInterrupt() {}

    fun isShowing(): Boolean = bubble != null

    fun showBubble() {
        if (bubble != null) return
        val manager = wm ?: return
        val size = 160
        val v = TextView(this).apply {
            text = "AI"
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            textSize = 20f
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#1B1F3B"))
                setStroke(6, Color.parseColor("#2ECC71"))
            }
        }
        val lp = WindowManager.LayoutParams(
            size, size,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40
            y = 400
        }
        var sx = 0
        var sy = 0
        var tx = 0f
        var ty = 0f
        var moved = false
        var downAt = 0L
        v.setOnTouchListener { _, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    sx = lp.x; sy = lp.y
                    tx = ev.rawX; ty = ev.rawY
                    moved = false
                    downAt = System.currentTimeMillis()
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (ev.rawX - tx).toInt()
                    val dy = (ev.rawY - ty).toInt()
                    if (abs(dx) > 10 || abs(dy) > 10) moved = true
                    lp.x = sx + dx
                    lp.y = sy + dy
                    manager.updateViewLayout(v, lp)
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        val held = System.currentTimeMillis() - downAt
                        if (held > 2000) hideBubble() else onTap()
                    }
                }
            }
            true
        }
        manager.addView(v, lp)
        bubble = v
    }

    fun hideBubble() {
        val v = bubble ?: return
        try { wm?.removeView(v) } catch (_: Exception) {}
        bubble = null
    }

    private fun onTap() {
        Toast.makeText(this, "বিশ্লেষণ পরের ধাপে যোগ হবে", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        hideBubble()
        instance = null
        super.onDestroy()
    }
}

// Manifest-এ নাম আছে বলে রাখা ফাঁকা ক্লাস, কিছু করে না
class OverlayService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
}
