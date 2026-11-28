package com.cortex.overlay

import android.accessibilityservice.AccessibilityService
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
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
    private var ignored: Set<String> = emptySet()

    override fun onServiceConnected() {
        super.onServiceConnected()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val home = packageManager
            .resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName
        ignored = setOfNotNull(packageName, home, "com.android.systemui")
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent) {
        if (e.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = e.packageName?.toString() ?: return
        if (pkg.contains("inputmethod") || pkg.contains("keyboard")) return
        if (pkg in ignored) {
            hide()
            return
        }
        val p = getSharedPreferences("cortex", MODE_PRIVATE)
        p.edit().putString("last", pkg).apply()
        if (pkg == p.getString("target", null)) show() else hide()
    }

    private fun show() {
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
        v.setOnTouchListener { _, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    sx = lp.x; sy = lp.y
                    tx = ev.rawX; ty = ev.rawY
                    moved = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (ev.rawX - tx).toInt()
                    val dy = (ev.rawY - ty).toInt()
                    if (abs(dx) > 10 || abs(dy) > 10) moved = true
                    lp.x = sx + dx
                    lp.y = sy + dy
                    manager.updateViewLayout(v, lp)
                }
                MotionEvent.ACTION_UP -> if (!moved) onTap()
            }
            true
        }
        manager.addView(v, lp)
        bubble = v
    }

    private fun hide() {
        val v = bubble ?: return
        try { wm?.removeView(v) } catch (_: Exception) {}
        bubble = null
    }

    private fun onTap() {
        Toast.makeText(this, "বিশ্লেষণ পরের ধাপে যোগ হবে", Toast.LENGTH_SHORT).show()
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        hide()
        super.onDestroy()
    }
}

// Manifest-এ নাম আছে বলে রাখা ফাঁকা ক্লাস, কিছু করে না
class OverlayService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
}
