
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
    private lateinit var bubble: TextView

    private val messages = listOf(
        "يلا نلعب؟ 🔥",
        "وينك؟ 👀",
        "أنا جاهز!",
        "خلينا نرقص! 🎵",
        "وقت الراحة 😴",
        "لا تتأخر!"
    )

    private var messageIndex = 0
    private var startX = 0
    private var startY = 0
    private var touchX = 0f
    private var touchY = 0f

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
            setPadding(4, 4, 4, 4)
            setBackgroundColor(Color.TRANSPARENT)
        }

        val image = ImageView(this).apply {
            setImageResource(R.drawable.itachi_buddy)
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
            background = null
        }

        root.addView(
            image,
            LinearLayout.LayoutParams(
                dp(150),
                dp(180)
            )
        )

        bubble = TextView(this).apply {
            text = messages[messageIndex]
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(9), dp(14), dp(9))

            background = GradientDrawable().apply {
                setColor(Color.rgb(35, 25, 45))
                cornerRadius = dp(20).toFloat()
                setStroke(dp(1), Color.rgb(150, 100, 220))
            }
        }

        root.addView(
            bubble,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(5)
            }
        )

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(30)
            y = dp(200)
        }

        wm.addView(root, params)

        root.setOnTouchListener { _, event ->
            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - touchX).toInt()
                    params.y = startY + (event.rawY - touchY).toInt()

                    try {
                        wm.updateViewLayout(root, params)
                    } catch (_: Exception) {}

                    true
                }

                MotionEvent.ACTION_UP -> {
                    messageIndex = (messageIndex + 1) % messages.size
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
            } catch (_: Exception) {}
        }
        super.onDestroy()
    }
}
