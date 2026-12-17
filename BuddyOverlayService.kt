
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
    private lateinit var character: ImageView
    private lateinit var bubble: TextView

    private var poseIndex = 0
    private var startX = 0
    private var startY = 0
    private var touchX = 0f
    private var touchY = 0f
    private var moved = false

    private val poses = intArrayOf(
        R.drawable.itachi_idle,
        R.drawable.itachi_walking,
        R.drawable.itachi_sitting,
        R.drawable.itachi_sleeping,
        R.drawable.itachi_happy,
        R.drawable.itachi_angry,
        R.drawable.itachi_thinking,
        R.drawable.itachi_surprised,
        R.drawable.itachi_tired,
        R.drawable.itachi_sharingan,
        R.drawable.itachi_arms_crossed,
        R.drawable.itachi_hands_together,
        R.drawable.itachi_sighing,
        R.drawable.itachi_love,
        R.drawable.itachi_lying_sleep
    )

    private val messages = arrayOf(
        "يلا نلعب؟ 🔥",
        "أنا أمشي الآن!",
        "خليني أرتاح 😴",
        "تصبح على خير!",
        "ممتاز! 👍",
        "لا تغضبني! 😠",
        "خليني أفكر...",
        "ماذا؟! 😳",
        "أنا تعبان...",
        "الشارينغان! 🔴",
        "أنا هادئ.",
        "ركز معي!",
        "آه...",
        "❤️",
        "وقت النوم!"
    )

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

        character = ImageView(this).apply {
            setImageResource(poses[poseIndex])
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
        }

        root.addView(
            character,
            LinearLayout.LayoutParams(dp(150), dp(180))
        )

        bubble = TextView(this).apply {
            text = messages[poseIndex]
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
            )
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
                    moved = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - touchX
                    val dy = event.rawY - touchY

                    if (kotlin.math.abs(dx) > dp(5) ||
                        kotlin.math.abs(dy) > dp(5)) {
                        moved = true
                    }

                    params.x = startX + dx.toInt()
                    params.y = startY + dy.toInt()

                    try {
                        wm.updateViewLayout(root, params)
                    } catch (_: Exception) {}

                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        poseIndex = (poseIndex + 1) % poses.size
                        character.setImageResource(poses[poseIndex])
                        bubble.text = messages[poseIndex]
                    }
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
