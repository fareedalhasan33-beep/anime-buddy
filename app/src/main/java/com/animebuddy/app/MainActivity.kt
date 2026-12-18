
package com.animebuddy.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color

class MainActivity : Activity() {

    private lateinit var itachi: CheckBox
    private lateinit var kakashi: CheckBox
    private lateinit var goku: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 40, 30, 40)
            setBackgroundColor(Color.rgb(15, 12, 25))
        }

        val title = TextView(this).apply {
            text = "ANIME BUDDY"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "اختر شخصياتك المفضلة 🥷"
            textSize = 18f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 25)
        }

        itachi = createCheckBox("إيتاتشي 🔴", true)
        kakashi = createCheckBox("كاكاشي ⚡", false)
        goku = createCheckBox("غوكو 🔥", false)

        val info = TextView(this).apply {
            text = "يمكنك اختيار جميع الشخصيات معاً!"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 20, 0, 20)
        }

        val start = Button(this).apply {
            text = "تشغيل الشخصيات 🔥"

            setOnClickListener {

                val selected = ArrayList<String>()

                if (itachi.isChecked) selected.add("itachi")
                if (kakashi.isChecked) selected.add("kakashi")
                if (goku.isChecked) selected.add("goku")

                if (selected.isEmpty()) {
                    Toast.makeText(
                        this@MainActivity,
                        "اختر شخصية أولاً",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val permissionIntent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(permissionIntent)
                    return@setOnClickListener
                }

                val serviceIntent = Intent(
                    this@MainActivity,
                    BuddyOverlayService::class.java
                )

                serviceIntent.putStringArrayListExtra(
                    "characters",
                    selected
                )

                startService(serviceIntent)

                Toast.makeText(
                    this@MainActivity,
                    "تم تشغيل الشخصيات!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val stop = Button(this).apply {
            text = "إيقاف الشخصيات"

            setOnClickListener {
                stopService(
                    Intent(
                        this@MainActivity,
                        BuddyOverlayService::class.java
                    )
                )
            }
        }

        screen.addView(title)
        screen.addView(subtitle)
        screen.addView(itachi)
        screen.addView(kakashi)
        screen.addView(goku)
        screen.addView(info)
        screen.addView(start)
        screen.addView(stop)

        setContentView(screen)
    }

    private fun createCheckBox(
        label: String,
        checked: Boolean
    ): CheckBox {
        return CheckBox(this).apply {
            text = label
            textSize = 18f
            setTextColor(Color.WHITE)
            isChecked = checked
        }
    }
}
