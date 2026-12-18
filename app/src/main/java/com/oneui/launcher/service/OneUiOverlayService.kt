package com.oneui.launcher.service

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager

class OneUiOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var statusBarView: View? = null
    private var navBarView: View? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            OverlayWatchdog.triggerImmediateShutoff(this, "Overlay permission revoked or missing.")
            stopSelf()
            return START_NOT_STICKY
        }

        val showStatus = intent?.getBooleanExtra("status_bar", false) ?: false
        val showNav = intent?.getBooleanExtra("nav_bar", false) ?: false

        // Heartbeat watchdog: if rendering throws or stalls, shut off immediately
        val startTime = System.currentTimeMillis()
        try {
            windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
            removeOverlays()
            if (showStatus) attachStatusBarOverlay()
            if (showNav) attachNavBarOverlay()

            val elapsed = System.currentTimeMillis() - startTime
            if (elapsed > 250L) {
                throw IllegalStateException("Overlay attach lagged (${elapsed}ms); auto-disabled to prevent hooks.")
            }
        } catch (t: Throwable) {
            removeOverlays()
            OverlayWatchdog.triggerImmediateShutoff(this, t.message ?: "Unknown overlay glitch")
            stopSelf()
            return START_NOT_STICKY
        }

        return START_NOT_STICKY
    }

    private fun attachStatusBarOverlay() {
        val wm = windowManager ?: return
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            dpToPx(28),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        }

        val bar = View(this).apply {
            setBackgroundColor(Color.parseColor("#22000000"))
        }
        statusBarView = bar
        wm.addView(bar, params)
    }

    private fun attachNavBarOverlay() {
        val wm = windowManager ?: return
        val params = WindowManager.LayoutParams(
            dpToPx(132),
            dpToPx(5),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = dpToPx(8)
        }

        val pill = View(this).apply {
            setBackgroundColor(Color.parseColor("#CCFFFFFF"))
        }
        navBarView = pill
        wm.addView(pill, params)
    }

    private fun removeOverlays() {
        mainHandler.post {
            runCatching { statusBarView?.let { windowManager?.removeViewImmediate(it) } }
            runCatching { navBarView?.let { windowManager?.removeViewImmediate(it) } }
            statusBarView = null
            navBarView = null
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        removeOverlays()
        super.onDestroy()
    }
}
