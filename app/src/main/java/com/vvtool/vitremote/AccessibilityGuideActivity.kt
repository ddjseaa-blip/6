package com.vvtool.vitremote

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/** Plain-language disclosure shown before the user is sent to Android Accessibility settings. */
class AccessibilityGuideActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (resources.displayMetrics.density * 22).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(0xff101a29.toInt())
        }
        root.addView(TextView(this).apply {
            text = "Enable Accessibility"
            textSize = 25f
            setTextColor(0xffffffff.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Why this permission is needed"
            textSize = 17f
            setTextColor(0xff8dbbff.toInt())
            setPadding(0, pad, 0, pad / 2)
        })
        root.addView(TextView(this).apply {
            text = AppPilotPrefs.accessibilityDisclosure(this@AccessibilityGuideActivity)
            textSize = 15f
            setTextColor(0xffe5edf8.toInt())
            setLineSpacing(4f, 1.05f)
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(TextView(this).apply {
            text = "You must enable the service yourself in Android Settings. The exact menu names differ by phone maker. Find Downloaded apps / Installed services / vitRemote, then switch it on. You can return here if you need these instructions again."
            textSize = 13f
            setTextColor(0xffaabbd0.toInt())
            setPadding(0, pad, 0, pad)
        })
        val enable = Button(this).apply {
            text = "I understand — open Accessibility settings"
            setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                } catch (_: Exception) {
                    Toast.makeText(this@AccessibilityGuideActivity, "Open Settings and search for Accessibility", Toast.LENGTH_LONG).show()
                }
            }
        }
        root.addView(enable, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(Button(this).apply {
            text = "EXIT APP"
            setOnClickListener { finishAffinity() }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        // Once the device owner enables the service in Android Settings, return to vitRemote.
        if (isAccessibilityEnabled()) finish()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // There is no dismiss/skip path: leaving this screen exits vitRemote.
        finishAffinity()
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val component = android.content.ComponentName(this, RemoteService::class.java)
        return enabled.split(':').any {
            android.content.ComponentName.unflattenFromString(it) == component
        }
    }
}
