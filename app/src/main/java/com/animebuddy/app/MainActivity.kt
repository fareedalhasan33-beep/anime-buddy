package com.animebuddy.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 40, 30, 40)
            setBackgroundColor(Color.rgb(15, 12, 25))
        }

        val title = TextView(this).apply {
            text = "ANIME BUDDY"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "رفيقك الأنمي موجود معك دائماً 🥷"
            textSize = 17f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 35)
        }

        val start = Button(this).apply {
            text = "تشغيل الشخصية"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity, BuddyOverlayService::class.java))
                } else {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                }
            }
        }

        val stop = Button(this).apply {
            text = "إيقاف الشخصية"
            setOnClickListener {
                stopService(Intent(this@MainActivity, BuddyOverlayService::class.java))
            }
        }

        screen.addView(title)
        screen.addView(subtitle)
        screen.addView(start)
        screen.addView(stop)

        setContentView(screen)
    }
}
