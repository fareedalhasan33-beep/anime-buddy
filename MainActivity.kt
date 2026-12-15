package com.animebuddy.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val purple = Color.rgb(139, 92, 246)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 10, 22)
        window.navigationBarColor = Color.rgb(12, 10, 22)
        showHome()
    }

    private fun showHome() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(Color.rgb(12, 10, 22))
        }

        val title = TextView(this).apply {
            text = "✦ Anime Buddy"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "رفيقك الأنمي على شاشة هاتفك"
            textSize = 17f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 36)
        }
        page.addView(title)
        page.addView(subtitle)

        val preview = TextView(this).apply {
            text = "٩(｡•́‿•̀｡)۶\n\nمرحباً! أنا رفيقك الجديد"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(16, 24, 16, 36)
        }
        page.addView(preview)

        val start = makeButton("تشغيل الرفيق العائم")
        start.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                val i = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName"))
                startActivity(i)
            } else {
                startService(Intent(this, BuddyOverlayService::class.java))
                status.text = "الرفيق يعمل الآن فوق التطبيقات ✨"
            }
        }
        page.addView(start)

        val stop = makeButton("إيقاف الرفيق")
        stop.setOnClickListener {
            stopService(Intent(this, BuddyOverlayService::class.java))
            status.text = "تم إيقاف الرفيق"
        }
        page.addView(stop)

        val instructions = TextView(this).apply {
            text = "طريقة الاستخدام:\n1) اضغط تشغيل الرفيق.\n2) اسمح بالظهور فوق التطبيقات.\n3) ارجع للتطبيق واضغط تشغيل مرة ثانية.\n4) اسحب الشخصية بإصبعك، واضغط عليها لتغيير الحركة."
            textSize = 15f
            setTextColor(Color.LTGRAY)
            setPadding(4, 30, 4, 12)
        }
        page.addView(instructions)

        status = TextView(this).apply {
            text = "الحالة: متوقف"
            textSize = 14f
            setTextColor(Color.rgb(190, 160, 255))
            setPadding(0, 16, 0, 0)
        }
        page.addView(status)
        setContentView(page)
    }

    private lateinit var status: TextView

    private fun makeButton(label: String) = Button(this).apply {
        text = label
        textSize = 16f
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(purple)
        val p = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        p.setMargins(0, 10, 0, 10)
        layoutParams = p
    }
}
