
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
import android.widget.LinearLayout
import android.widget.TextView

class BuddyOverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var root: LinearLayout
    private lateinit var params: WindowManager.LayoutParams

    private lateinit var character: TextView
    private lateinit var bubble: TextView

    private var selected = 0
    private var messageIndex = 0

    private val characters = listOf(
        "🥷", "🕷️", "🧑", "🌀", "⚡", "🔥"
    )

    private val messages = listOf(
        "يلا نلعب؟ 🔥",
        "وينك؟ 👀",
        "أنا جاهز!",
        "خلينا نرقص 💃",
        "وقت الراحة 😴"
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
            setPadding(12, 12, 12, 12)
            background = roundedBackground(
                Color.rgb(35, 25, 55), 24
            )
        }

        character = TextView(this).apply {
            text = characters[selected]
            textSize = 52f
            gravity = Gravity.CENTER
            setPadding(12, 4, 12, 4)
        }

        bubble = TextView(this).apply {
            text = messages[messageIndex]
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(12, 8, 12, 8)
        }

        root.addView(character)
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
        enableDragging()
    }

    private fun enableDragging() {
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        var moved = false
        var downTime = 0L

        root.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startX = params.x
                    startY = params.y
                    moved = false
                    downTime = System.currentTimeMillis()
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downX
                    val dy = event.rawY - downY

                    if (kotlin.math.abs(dx) > 8 ||
                        kotlin.math.abs(dy) > 8
                    ) {
                        moved = true
                    }

                    params.x = startX + dx.toInt()
                    params.y = startY + dy.toInt()

                    try {
                        wm.updateViewLayout(root, params)
                    } catch (_: Exception) {
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        val duration =
                            System.currentTimeMillis() - downTime

                        if (duration > 500) {
                            selected = (selected + 1) % characters.size
                            character.text = characters[selected]
                        } else {
                            messageIndex =
                                (messageIndex + 1) % messages.size
                            bubble.text = messages[messageIndex]
                        }
                    }
                    true
                }

                else -> true
            }
        }
    }

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            setStroke(2, Color.rgb(150, 100, 220))
        }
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
