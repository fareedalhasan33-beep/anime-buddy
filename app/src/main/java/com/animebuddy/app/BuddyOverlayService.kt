package com.animebuddy.app

import android.app.*
import android.content.*
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.*
import android.view.*
import android.widget.*
import kotlin.random.Random

class BuddyOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var buddy: TextView
    private lateinit var bubble: TextView
    private var sleeping = false
    private var messageIndex = 0

    private val messages = listOf(
        "يلا نلعب؟ 🔥",
        "وينك؟ 👀",
        "طفشت، احكي معي!",
        "أنا أقوى نينجا هون 😎",
        "خلينا نرتاح شوي..."
    )

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showBuddy()
    }

    private fun showBuddy() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= 26)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.START
        params.x = 80
        params.y = 250

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.TRANSPARENT)
        }

        bubble = TextView(this).apply {
            text = "أهلاً! أنا رفيقك 🍥"
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(90, 25, 120))
            setPadding(16, 10, 16, 10)
            visibility = View.GONE
        }

        buddy = TextView(this).apply {
            text = "🥷"
            textSize = 64f
            setTextColor(Color.WHITE)
            setShadowLayer(12f, 0f, 0f, Color.RED)
            setOnClickListener {
                bubble.text = messages[messageIndex % messages.size]
                messageIndex++
                bubble.visibility = View.VISIBLE
            }
            setOnLongClickListener {
                sleeping = !sleeping
                text = if (sleeping) "😴" else "🥷"
                bubble.text = if (sleeping) "تصبح على خير 🌙" else "رجعت! 🔥"
                bubble.visibility = View.VISIBLE
                true
            }
        }

        layout.addView(bubble)
        layout.addView(buddy)

        layout.setOnTouchListener(object : View.OnTouchListener {
            var startX = 0
            var startY = 0
            var touchX = 0f
            var touchY = 0f

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x
                        startY = params.y
                        touchX = event.rawX
                        touchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = startX + (event.rawX - touchX).toInt()
                        params.y = startY + (event.rawY - touchY).toInt()
                        windowManager.updateViewLayout(layout, params)
                        return true
                    }
                }
                return false
            }
        })

        windowManager.addView(layout, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::windowManager.isInitialized) {
            // إزالة الشخصية عند إيقاف الخدمة
        }
    }
}
