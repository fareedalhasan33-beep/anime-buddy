
package com.animebuddy.app

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class BuddyOverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var root: LinearLayout
    private lateinit var params: WindowManager.LayoutParams

    private val messages = listOf(
        "يلا نلعب؟ 🔥",
        "وينك؟ 👀",
        "أنا جاهز!",
        "خلينا نرقص!",
        "وقت الراحة 😴"
    )

    private var messageIndex = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createBuddy()
    }

    private fun createBuddy() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(8, 8, 8, 8)
            background = GradientDrawable().apply {
                setColor(Color.rgb(25, 20, 38))
                cornerRadius = 22f
                setStroke(2, Color.rgb(150, 100, 220))
            }
        }

        val image = ImageView(this).apply {
            setImageResource(R.drawable.itachi_buddy)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        root.addView(
            image,
            LinearLayout.LayoutParams(
                dp(125),
                dp(155)
            )
        )

        val bubble = TextView(this).apply {
            text = messages[messageIndex]
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 8, 10, 8)
        }

        root.addView(bubble)

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30
            y = 200
        }

        wm.addView(root, params)

        root.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    params.x = event.rawX.toInt() - dp(65)
                    params.y = event.rawY.toInt() - dp(80)
                    try {
                        wm.updateViewLayout(root, params)
                    } catch (_: Exception) {
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    messageIndex =
                        (messageIndex + 1) % messages.size
                    bubble.text = messages[messageIndex]
                    true
                }

                else -> true
            }
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        if (::root.isInitialized) {
            try {
                wm.removeView(root)
            } catch (_: Exception) {
            }
        }
        super.onDestroy()
    }
}
