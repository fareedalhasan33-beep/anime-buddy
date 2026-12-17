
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
import kotlin.math.abs
import kotlin.math.sqrt

class BuddyOverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var root: LinearLayout
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var character: ImageView
    private lateinit var bubble: TextView

    private var poseIndex = 0
    private var characterWidth = 150
    private var characterHeight = 180

    private var startX = 0
    private var startY = 0
    private var touchX = 0f
    private var touchY = 0f
    private var moved = false
    private var pinching = false

    private var initialDistance = 0f
    private var initialWidth = 150
    private var initialHeight = 180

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

        root.addView(character)

        updateCharacterSize()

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

            when (event.actionMasked) {

                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    pinching = false
                    true
                }

                MotionEvent.ACTION_POINTER_DOWN -> {
                    if (event.pointerCount >= 2) {
                        pinching = true
                        moved = true
                        initialDistance = distance(event)
                        initialWidth = characterWidth
                        initialHeight = characterHeight
                    }
                    true
                }

                MotionEvent.ACTION_MOVE -> {

                    if (pinching && event.pointerCount >= 2) {

                        val newDistance = distance(event)

                        if (initialDistance > 0f) {
                            val scale = newDistance / initialDistance

                            characterWidth = (initialWidth * scale)
                                .toInt()
                                .coerceIn(80, 300)

                            characterHeight = (initialHeight * scale)
                                .toInt()
                                .coerceIn(96, 360)

                            updateCharacterSize()

                            try {
                                wm.updateViewLayout(root, params)
                            } catch (_: Exception) {}
                        }

                    } else if (!pinching) {

                        val dx = event.rawX - touchX
                        val dy = event.rawY - touchY

                        if (abs(dx) > dp(5) || abs(dy) > dp(5)) {
                            moved = true
                        }

                        params.x = startX + dx.toInt()
                        params.y = startY + dy.toInt()

                        try {
                            wm.updateViewLayout(root, params)
                        } catch (_: Exception) {}
                    }

                    true
                }

                MotionEvent.ACTION_POINTER_UP -> {
                    pinching = false
                    true
                }

                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL -> {

                    if (!moved && !pinching &&
                        event.actionMasked == MotionEvent.ACTION_UP) {

                        poseIndex = (poseIndex + 1) % poses.size
                        character.setImageResource(poses[poseIndex])
                        bubble.text = messages[poseIndex]
                    }

                    pinching = false
                    true
                }

                else -> true
            }
        }
    }

    private fun updateCharacterSize() {
        val size = character.layoutParams
            ?: LinearLayout.LayoutParams(
                dp(characterWidth),
                dp(characterHeight)
            )

        size.width = dp(characterWidth)
        size.height = dp(characterHeight)

        character.layoutParams = size
    }

    private fun distance(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f

        val dx = event.getX(0) - event.getX(1)
        val dy = event.getY(0) - event.getY(1)

        return sqrt(dx * dx + dy * dy)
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
