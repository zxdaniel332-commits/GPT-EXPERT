package com.gptexpert.panel

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.view.WindowManager.LayoutParams
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class FloatingPanelService : Service() {

    private lateinit var manager: WindowManager
    private var floatingView: View? = null
    private var expanded = false

    override fun onCreate() {
        super.onCreate()

        manager = getSystemService(WINDOW_SERVICE)
            as WindowManager

        createFloatingIcon()
    }

    private fun createFloatingIcon() {

        val icon = Button(this).apply {
            text = "GPT"
            textSize = 14f
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFFCC0000.toInt())

            setOnClickListener {
                if (expanded) {
                    createFloatingIcon()
                } else {
                    createExpandedPanel()
                }
            }
        }

        showView(icon, 100, 55)
    }

    private fun createExpandedPanel() {

        expanded = true

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 18, 22, 18)
            setBackgroundColor(0xEE151515.toInt())
        }

        val title = TextView(this).apply {
            text = "GPT EXPERT"
            textSize = 23f
            setTextColor(0xFFFF3030.toInt())
        }

        panel.addView(title)

        addButton(panel, "AIM TRAINER")
        addButton(panel, "ESP SIMULATOR")
        addButton(panel, "PERFORMANCE")
        addButton(panel, "TOUCH CONTROLS")

        addButton(panel, "MINIMIZE") {
            createFloatingIcon()
        }

        addButton(panel, "CLOSE") {
            stopSelf()
        }

        showView(panel, 280, 400)
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        action: (() -> Unit)? = null
    ) {
        val button = Button(this).apply {
            text = label
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFFB00000.toInt())

            setOnClickListener {
                action?.invoke()
            }
        }

        parent.addView(button)
    }

    private fun showView(
        view: View,
        width: Int,
        height: Int
    ) {
        floatingView?.let {
            manager.removeView(it)
        }

        val params = LayoutParams(
            width,
            height,
            LayoutParams.TYPE_APPLICATION_OVERLAY,
            LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 20
            y = 180
        }

        manager.addView(view, params)
        floatingView = view
    }

    override fun onDestroy() {
        floatingView?.let {
            manager.removeView(it)
        }

        floatingView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
