package com.animebuddy.app

import android.app.*
import android.content.*
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.*
import android.view.*
import android.widget.*
import kotlin.math.abs

class BuddyOverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var root: LinearLayout
    private lateinit var character: TextView
    private lateinit var bubble: TextView

    private var scale = 1f
    private var messageIndex = 0

    private val messages = listOf(
        "يلا نلعب؟ 🔥",
        "وينك؟ 👀",
        "أنا جاهز!",
        "خلينا نرقص 💃",
        "وقت الراحة 😴"
    )

    private val characters = listOf(
        "🥷 إيتاتشي",
        "🕷️ سبايدرمان",
        "🧑 بيتر باركر",
        "🌀 غوجو",
        "⚡ كاكاشي",
        "🔥 غوكو"
    )

    private var selected = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createBuddy()
    }

    private fun createBuddy() {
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

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(10, 10, 10, 10)
        }

        bubble = TextView(this).apply {
            text = "أهلاً! أنا رفيقك ❤️"
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(85, 25, 130))
            setPadding(16, 10, 16, 10)
        }

        character = TextView(this).apply {
            text = "🥷"
            textSize = 65f
            setTextColor(Color.WHITE)
            setShadowLayer(14f, 0f, 0f, Color.RED)

            setOnClickListener {
                bubble.text = messages[messageIndex % messages.size]
                messageIndex++
            }

            setOnLongClickListener {
                showCharacterPicker()
                true
            }
        }

        root.addView(bubble)
        root.addView(character)

        root.setOnTouchListener(object : View.OnTouchListener {
            var downX = 0f
            var downY = 0f
            var startX = 0
            var startY = 0
            var moved = false

            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = e.rawX
                        downY = e.rawY
                        startX = params.x
                        startY = params.y
                        moved = false
                        return true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val dx = e.rawX - downX
                        val dy = e.rawY - downY

                        if (abs(dx) > 8 || abs(dy) > 8) moved = true

                        params.x = startX + dx.toInt()
                        params.y = startY + dy.toInt()
                        wm.updateViewLayout(root, params)
                        return true
                    }

                    MotionEvent.ACTION_UP -> {
                        return moved
                    }
                }
                return true
            }
        })

        wm.addView(root, params)
    }

    private fun showCharacterPicker() {
        val names = characters.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("اختر شخصيتك")
            .setItems(names) { _, which ->
                selected = which
                character.text = when (selected) {
                    0 -> "🥷"
                    1 -> "🕷️"
                    2 -> "🧑"
                    3 -> "🌀"
                    4 -> "⚡"
                    else -> "🔥"
                }
                bubble.text = "اخترت ${characters[selected]}"
            }
            .setNegativeButton("إلغاء", null)
            .create()
            .window?.setType(
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            )
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::root.isInitialized) {
            try {
                wm.removeView(root)
            } catch (_: Exception) {}
        }
    }
}package com.animebuddy.app

import android.app.*
import android.content.*
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.*
import android.view.*
import android.widget.*
import kotlin.math.abs

class BuddyOverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var root: LinearLayout
    private lateinit var character: TextView
    private lateinit var bubble: TextView

    private var scale = 1f
    private var messageIndex = 0

    private val messages = listOf(
        "يلا نلعب؟ 🔥",
        "وينك؟ 👀",
        "أنا جاهز!",
        "خلينا نرقص 💃",
        "وقت الراحة 😴"
    )

    private val characters = listOf(
        "🥷 إيتاتشي",
        "🕷️ سبايدرمان",
        "🧑 بيتر باركر",
        "🌀 غوجو",
        "⚡ كاكاشي",
        "🔥 غوكو"
    )

    private var selected = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createBuddy()
    }

    private fun createBuddy() {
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

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(10, 10, 10, 10)
        }

        bubble = TextView(this).apply {
            text = "أهلاً! أنا رفيقك ❤️"
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(85, 25, 130))
            setPadding(16, 10, 16, 10)
        }

        character = TextView(this).apply {
            text = "🥷"
            textSize = 65f
            setTextColor(Color.WHITE)
            setShadowLayer(14f, 0f, 0f, Color.RED)

            setOnClickListener {
                bubble.text = messages[messageIndex % messages.size]
                messageIndex++
            }

            setOnLongClickListener {
                showCharacterPicker()
                true
            }
        }

        root.addView(bubble)
        root.addView(character)

        root.setOnTouchListener(object : View.OnTouchListener {
            var downX = 0f
            var downY = 0f
            var startX = 0
            var startY = 0
            var moved = false

            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = e.rawX
                        downY = e.rawY
                        startX = params.x
                        startY = params.y
                        moved = false
                        return true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val dx = e.rawX - downX
                        val dy = e.rawY - downY

                        if (abs(dx) > 8 || abs(dy) > 8) moved = true

                        params.x = startX + dx.toInt()
                        params.y = startY + dy.toInt()
                        wm.updateViewLayout(root, params)
                        return true
                    }

                    MotionEvent.ACTION_UP -> {
                        return moved
                    }
                }
                return true
            }
        })

        wm.addView(root, params)
    }

    private fun showCharacterPicker() {
        val names = characters.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("اختر شخصيتك")
            .setItems(names) { _, which ->
                selected = which
                character.text = when (selected) {
                    0 -> "🥷"
                    1 -> "🕷️"
                    2 -> "🧑"
                    3 -> "🌀"
                    4 -> "⚡"
                    else -> "🔥"
                }
                bubble.text = "اخترت ${characters[selected]}"
            }
            .setNegativeButton("إلغاء", null)
            .create()
            .window?.setType(
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            )
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::root.isInitialized) {
            try {
                wm.removeView(root)
            } catch (_: Exception) {}
        }
    }
}
