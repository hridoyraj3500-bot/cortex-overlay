package com.cortex.overlay

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }
        status = TextView(this).apply { textSize = 16f }
        val b1 = Button(this).apply {
            text = "১. Accessibility চালু করুন"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        val b2 = Button(this).apply {
            text = "২. বৃত্ত দেখান"
            setOnClickListener {
                val s = QuotexWatcher.instance
                if (s == null) {
                    Toast.makeText(
                        this@MainActivity,
                        "আগে Accessibility-তে Cortex Overlay চালু করুন",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    s.showBubble()
                }
                refresh()
            }
        }
        val b3 = Button(this).apply {
            text = "৩. বৃত্ত লুকান"
            setOnClickListener {
                QuotexWatcher.instance?.hideBubble()
                refresh()
            }
        }
        box.addView(status)
        box.addView(b1)
        box.addView(b2)
        box.addView(b3)
        setContentView(box)
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val s = QuotexWatcher.instance
        status.text = when {
            s == null -> "সার্ভিস বন্ধ আছে (Accessibility চালু করুন)"
            s.isShowing() -> "সার্ভিস চালু, বৃত্ত দেখা যাচ্ছে"
            else -> "সার্ভিস চালু, বৃত্ত লুকানো"
        }
    }
}
