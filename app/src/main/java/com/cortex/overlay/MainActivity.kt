package com.cortex.overlay

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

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
            text = "২. তালিকা থেকে Quotex বাছুন"
            setOnClickListener { pickApp() }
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

    private fun pickApp() {
        val pm = packageManager
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(main, 0)
            .map { it.loadLabel(pm).toString() to it.activityInfo.packageName }
            .filter { it.second != packageName }
            .sortedBy { it.first.lowercase() }
        val names = apps.map { "${it.first}\n${it.second}" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Quotex অ্যাপটা বাছুন")
            .setItems(names) { _, i ->
                prefs().edit().putString("target", apps[i].second).apply()
                refresh()
            }
            .show()
    }

    private fun refresh() {
        val t = prefs().getString("target", null)
        status.text = if (t == null) "অ্যাপ এখনো সিলেক্ট করা হয়নি"
        else "সিলেক্ট করা অ্যাপ: $t"
    }
}
