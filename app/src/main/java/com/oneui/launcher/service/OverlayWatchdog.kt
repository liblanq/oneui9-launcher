package com.oneui.launcher.service

import android.content.Context
import android.content.Intent
import com.oneui.launcher.data.LauncherPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Automatic fail-safe kill switch for the optional status bar / nav bar overlays.
 * If an overlay ever throws, fails to attach, lags/hooks, or crashes on HiOS/XOS,
 * this immediately stops the service and flips the setting OFF.
 */
object OverlayWatchdog {

    fun triggerImmediateShutoff(context: Context, reason: String) {
        runCatching {
            context.stopService(Intent(context, OneUiOverlayService::class.java))
        }
        CoroutineScope(Dispatchers.IO).launch {
            LauncherPrefs(context).tripOverlayFailSafe(reason)
        }
    }
}
