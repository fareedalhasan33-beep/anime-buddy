package com.animebuddy.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import kotlin.math.abs

class BuddyOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var buddyView: BuddyView? = null

    override fun onCreate() {
        super.onCreate()
        createNotification()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        if (buddyView == null) {
            buddyView = BuddyView(this)
            val params = WindowManager.LayoutParams(
                190, 230,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                android.graphics.PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                x = 30
                y = 180
            }
            windowManager.addView(buddyView, params)
        }
    }

    private fun createNotification() {
        val channelId = "anime_buddy_running"
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(
                channelId, "Anime Buddy", NotificationManager.IMPORTANCE_LOW))
        }
        val notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION") Notification.Builder(this)
        }.setContentTitle("Anime Buddy")
            .setContentText("رفيقك العائم يعمل")
            .setSmallIcon(android.R.drawable.star_on)
            .setOngoing(true)
            .build()
        startForeground(7, notification)
    }

    override fun onDestroy() {
        buddyView?.let { windowManager.removeView(it) }
        buddyView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private class BuddyView(context: android.content.Context) : View(context) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private var mood = 0
        private var downX = 0f
        private var downY = 0f
        private var startX = 0
        private var startY = 0
        private var dragged = false
        private val wm = context.getSystemService(WINDOW_SERVICE) as WindowManager
        private val params: WindowManager.LayoutParams
            get() = layoutParams as WindowManager.LayoutParams

        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            c.save()
            c.scale(width / 190f, height / 230f)

            // Soft purple glow and shadow
            p.color = 0x553F20A0
            p.style = Paint.Style.FILL
            c.drawOval(RectF(25f, 196f, 165f, 222f), p)

            // Hoodie body
            p.color = Color.rgb(28, 25, 45)
            c.drawRoundRect(RectF(48f, 112f, 142f, 205f), 30f, 30f, p)
            p.color = Color.rgb(104, 62, 190)
            p.strokeWidth = 4f
            p.style = Paint.Style.STROKE
            c.drawArc(RectF(55f, 115f, 135f, 195f), 190f, 160f, false, p)
            p.style = Paint.Style.FILL

            // Neck and face
            p.color = Color.rgb(255, 220, 198)
            c.drawRoundRect(RectF(82f, 95f, 108f, 128f), 10f, 10f, p)
            c.drawOval(RectF(48f, 25f, 143f, 132f), p)

            // Hair silhouette and spikes
            p.color = Color.rgb(24, 20, 35)
            c.drawOval(RectF(43f, 18f, 147f, 105f), p)
            val spikes = arrayOf(
                floatArrayOf(52f,54f,34f,35f), floatArrayOf(70f,39f,57f,12f),
                floatArrayOf(91f,35f,88f,5f), floatArrayOf(112f,38f,132f,13f),
                floatArrayOf(133f,57f,157f,37f), floatArrayOf(48f,78f,30f,69f)
            )
            for (s in spikes) c.drawLine(s[0], s[1], s[2], s[3], p)

            // Eyes
            p.color = Color.rgb(35, 135, 245)
            c.drawOval(RectF(68f, 77f, 83f, 96f), p)
            c.drawOval(RectF(108f, 77f, 123f, 96f), p)
            p.color = Color.WHITE
            c.drawCircle(74f, 82f, 4f, p)
            c.drawCircle(114f, 82f, 4f, p)
            p.color = Color.rgb(60, 35, 50)
            p.strokeWidth = 2.5f
            c.drawLine(68f, 72f, 83f, 70f, p)
            c.drawLine(108f, 70f, 123f, 72f, p)

            // Blush and smile
            p.color = 0x66FF7B91
            c.drawOval(RectF(56f, 96f, 72f, 103f), p)
            c.drawOval(RectF(120f, 96f, 136f, 103f), p)
            p.color = Color.rgb(120, 50, 70)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2f
            c.drawArc(RectF(88f, 94f, 105f, 108f), 15f, 145f, false, p)
            p.style = Paint.Style.FILL

            // Hoodie strings and emblem
            p.color = Color.rgb(190, 160, 255)
            p.strokeWidth = 3f
            c.drawLine(84f, 126f, 82f, 151f, p)
            c.drawLine(106f, 126f, 108f, 151f, p)
            p.textSize = 17f
            p.typeface = Typeface.DEFAULT_BOLD
            c.drawText("✦", 88f, 177f, p)

            // Mood bubble
            p.color = 0xEE211B35.toInt()
            c.drawRoundRect(RectF(12f, 2f, 178f, 28f), 14f, 14f, p)
            p.color = Color.WHITE
            p.textSize = 12f
            p.typeface = Typeface.DEFAULT
            val messages = arrayOf("أهلاً! اسحبني معك ✨", "أنا سعيد اليوم!", "خلينا نرتاح 😴", "جاهز للمغامرة!")
            c.drawText(messages[mood % messages.size], 28f, 20f, p)

            c.restore()
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startX = params.x
                    startY = params.y
                    dragged = false
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downX).toInt()
                    val dy = (event.rawY - downY).toInt()
                    if (abs(dx) + abs(dy) > 8) dragged = true
                    params.x = startX + dx
                    params.y = startY + dy
                    wm.updateViewLayout(this, params)
                    return true
                }
                MotionEvent.ACTION_UP -> {
                    if (!dragged) {
                        mood = (mood + 1) % 4
                        invalidate()
                    }
                    return true
                }
            }
            return true
        }
    }
}
