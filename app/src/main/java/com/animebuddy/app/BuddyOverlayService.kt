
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
    private val buddies = mutableListOf<Buddy>()

    private inner class Buddy(
        val name: String,
        val poses: IntArray,
        val messages: Array<String>,
        val root: LinearLayout,
        val character: ImageView,
        val bubble: TextView,
        val params: WindowManager.LayoutParams
    ) {
        var poseIndex = 0
        var characterWidth = 150
        var characterHeight = 180

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false
        var multiTouch = false
        var pinching = false

        var initialDistance = 0f
        var initialWidth = 150
        var initialHeight = 180
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        removeAllBuddies()

        val selected = intent?.getStringArrayListExtra("characters")
            ?: arrayListOf("itachi")

        selected.take(2).forEachIndexed { index, name ->
            when (name) {
                "itachi" -> createBuddy("itachi", index)
                "kakashi" -> createBuddy("kakashi", index)
            }
        }

        return START_NOT_STICKY
    }

    private fun createBuddy(name: String, index: Int) {

        val poses: IntArray
        val messages: Array<String>

        if (name == "kakashi") {

            poses = intArrayOf(
                R.drawable.kakashi_idle,
                R.drawable.kakashi_walking,
                R.drawable.kakashi_sitting,
                R.drawable.kakashi_sleeping,
                R.drawable.kakashi_happy,
                R.drawable.kakashi_angry,
                R.drawable.kakashi_thinking,
                R.drawable.kakashi_surprised,
                R.drawable.kakashi_tired,
                R.drawable.kakashi_sharingan,
                R.drawable.kakashi_arms_crossed,
                R.drawable.kakashi_hands_together,
                R.drawable.kakashi_sighing,
                R.drawable.kakashi_love,
                R.drawable.kakashi_lying_sleep,
                R.drawable.kakashi_walk_away,
                R.drawable.kakashi_chidori,
                R.drawable.kakashi_akatsuki_pose,
                R.drawable.kakashi_book_pose
            )

            messages = arrayOf(
                "أنا هنا! ⚡",
                "خلينا نتحرك!",
                "استراحة صغيرة.",
                "وقت النوم 😴",
                "ممتاز!",
                "لا تختبر صبري!",
                "خليني أفكر...",
                "ماذا؟!",
                "أنا تعبان.",
                "الشارينغان! 🔴",
                "أنا هادئ.",
                "ركز معي!",
                "آه...",
                "❤️",
                "تصبح على خير!",
                "إلى اللقاء!",
                "تشيدوري! ⚡",
                "الأكاتسوكي!",
                "وقت القراءة 📖"
            )

        } else {

            poses = intArrayOf(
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

            messages = arrayOf(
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
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(4, 4, 4, 4)
            setBackgroundColor(Color.TRANSPARENT)
        }

        val character = ImageView(this).apply {
            setImageResource(poses[0])
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
        }

        root.addView(
            character,
            LinearLayout.LayoutParams(dp(150), dp(180))
        )

        val bubble = TextView(this).apply {
            text = messages[0]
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

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(20 + index * 165)
            y = dp(200 + index * 70)
        }

        val buddy = Buddy(
            name, poses, messages, root,
            character, bubble, params
        )

        buddies.add(buddy)

        wm.addView(root, params)

        root.setOnTouchListener { _, event ->

            when (event.actionMasked) {

                MotionEvent.ACTION_DOWN -> {
                    buddy.startX = params.x
                    buddy.startY = params.y
                    buddy.touchX = event.rawX
                    buddy.touchY = event.rawY
                    buddy.moved = false
                    buddy.multiTouch = false
                    buddy.pinching = false
                    true
                }

                MotionEvent.ACTION_POINTER_DOWN -> {
                    if (event.pointerCount >= 2) {
                        buddy.multiTouch = true
                        buddy.pinching = true
                        buddy.moved = true

                        buddy.initialDistance = distance(event)
                        buddy.initialWidth = buddy.characterWidth
                        buddy.initialHeight = buddy.characterHeight
                    }
                    true
                }

                MotionEvent.ACTION_MOVE -> {

                    if (buddy.pinching && event.pointerCount >= 2) {

                        val newDistance = distance(event)

                        if (buddy.initialDistance > 0f) {

                            val scale =
                                newDistance / buddy.initialDistance

                            buddy.characterWidth =
                                (buddy.initialWidth * scale)
                                    .toInt().coerceIn(80, 300)

                            buddy.characterHeight =
                                (buddy.initialHeight * scale)
                                    .toInt().coerceIn(96, 360)

                            updateCharacterSize(buddy)

                            try {
                                wm.updateViewLayout(root, params)
                            } catch (_: Exception) {}
                        }

                    } else if (!buddy.multiTouch) {

                        val dx = event.rawX - buddy.touchX
                        val dy = event.rawY - buddy.touchY

                        if (abs(dx) > dp(5) || abs(dy) > dp(5)) {
                            buddy.moved = true
                        }

                        params.x = buddy.startX + dx.toInt()
                        params.y = buddy.startY + dy.toInt()

                        try {
                            wm.updateViewLayout(root, params)
                        } catch (_: Exception) {}
                    }

                    true
                }

                MotionEvent.ACTION_POINTER_UP -> {
                    buddy.pinching = false
                    true
                }

                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL -> {

                    if (event.actionMasked == MotionEvent.ACTION_UP &&
                        !buddy.moved && !buddy.multiTouch) {

                        buddy.poseIndex =
                            (buddy.poseIndex + 1) % buddy.poses.size

                        character.setImageResource(
                            buddy.poses[buddy.poseIndex]
                        )

                        bubble.text =
                            buddy.messages[buddy.poseIndex]
                    }

                    buddy.pinching = false
                    true
                }

                else -> true
            }
        }
    }

    private fun updateCharacterSize(buddy: Buddy) {

        val layout = buddy.character.layoutParams

        layout.width = dp(buddy.characterWidth)
        layout.height = dp(buddy.characterHeight)

        buddy.character.layoutParams = layout
    }

    private fun distance(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f

        val dx = event.getX(0) - event.getX(1)
        val dy = event.getY(0) - event.getY(1)

        return sqrt(dx * dx + dy * dy)
    }

    private fun removeAllBuddies() {
        buddies.forEach { buddy ->
            try {
                wm.removeView(buddy.root)
            } catch (_: Exception) {}
        }
        buddies.clear()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        removeAllBuddies()
        super.onDestroy()
    }
}
