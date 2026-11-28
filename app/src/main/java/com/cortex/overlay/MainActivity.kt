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

    private fun prefs() = getSharedPreferences("cortex", MODE_PRIVATE)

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
            text = "২. Quotex সিলেক্ট করুন"
            setOnClickListener { selectLast() }
        }
        val b3 = Button(this).apply {
            text = "সিলেকশন মুছুন"
            setOnClickListener {
                prefs().edit().remove("target").apply()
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

    private fun selectLast() {
        val last = prefs().getString("last", null)
        if (last == null || last.contains("launcher") || last.contains("systemui")) {
            Toast.makeText(
                this,
                "আগে Accessibility চালু করে Quotex খুলুন, তারপর Recents থেকে এখানে ফিরে আসুন",
                Toast.LENGTH_LONG
            ).show()
            return
        }
        prefs().edit().putString("target", last).apply()
        refresh()
    }

    private fun refresh() {
        val t = prefs().getString("target", null)
        status.text = if (t == null) "Quotex এখনো সিলেক্ট করা হয়নি"
        else "সিলেক্ট করা অ্যাপ: $t"
    }
}
