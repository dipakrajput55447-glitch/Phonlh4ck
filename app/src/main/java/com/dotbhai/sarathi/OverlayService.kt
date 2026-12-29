package com.dotbhai.sarathi

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.TextView

class OverlayService : Service() {
    companion object {
        const val MODE_BLACK = "black"
        const val MODE_BLOCK = "block"
        fun start(ctx: Context, mode: String) {
            val i = Intent(ctx, OverlayService::class.java).putExtra("mode", mode)
            if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i) else ctx.startService(i)
        }
        fun stop(ctx: Context) { ctx.stopService(Intent(ctx, OverlayService::class.java)) }
    }

    private var overlay: View? = null
    private lateinit var wm: WindowManager

    override fun onBind(intent: Intent?): IBinder? = null
    override fun onCreate() { super.onCreate(); wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showOverlay(intent?.getStringExtra("mode") ?: MODE_BLACK)
        return START_STICKY
    }

    private fun showOverlay(mode: String) {
        removeOverlay()
        val type = if (Build.VERSION.SDK_INT >= 26)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.CENTER
        val v = if (mode == MODE_BLACK) {
            View(this).apply { setBackgroundColor(Color.BLACK) }
        } else {
            TextView(this).apply {
                setBackgroundColor(Color.BLACK)
                setTextColor(Color.WHITE)
                text = "Device temporarily locked by administrator"
                textSize = 18f
                gravity = Gravity.CENTER
            }
        }
        wm.addView(v, lp)
        overlay = v
    }

    private fun removeOverlay() {
        overlay?.let { try { wm.removeView(it) } catch (e: Exception) {} }
        overlay = null
    }

    override fun onDestroy() { removeOverlay(); super.onDestroy() }
}
