package com.oneui.launcher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import com.oneui.launcher.data.AppRepository
import com.oneui.launcher.data.LauncherPrefs
import com.oneui.launcher.data.LauncherSettings
import com.oneui.launcher.data.PaletteEngine
import com.oneui.launcher.service.OneUiOverlayService
import com.oneui.launcher.service.OverlayWatchdog
import com.oneui.launcher.ui.AppDrawer
import com.oneui.launcher.ui.HomeScreen
import com.oneui.launcher.ui.SettingsScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var prefs: LauncherPrefs
    private lateinit var repo: AppRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = LauncherPrefs(this)
        repo = AppRepository(this)

        setContent {
            val settings by prefs.settingsFlow.collectAsState(initial = LauncherSettings())
            var screen by remember { mutableStateOf("home") }
            val apps = remember(settings.iconPackPackage) {
                repo.loadLaunchableApps(settings.iconPackPackage)
            }
            val accentColor = remember(settings.paletteEnabled, settings.customAccentHex) {
                if (settings.paletteEnabled) {
                    Color(PaletteEngine.extractWallpaperAccent(this, settings.customAccentHex))
                } else {
                    Color(0xFF007AFF)
                }
            }

            // Sync optional overlay service safely
            LaunchedEffect(settings.overlayStatusBarEnabled, settings.overlayNavBarEnabled) {
                syncOverlayService(settings.overlayStatusBarEnabled, settings.overlayNavBarEnabled)
            }

            when (screen) {
                "drawer" -> AppDrawer(
                    apps = apps,
                    settings = settings,
                    accentColor = accentColor,
                    onLaunchApp = { repo.launchApp(it) },
                    onClose = { screen = "home" }
                )
                "settings" -> SettingsScreen(
                    settings = settings,
                    onTogglePalette = { lifecycleScope.launch { prefs.updatePaletteEnabled(it) } },
                    onToggleLabels = { lifecycleScope.launch { prefs.updateShowLabels(it) } },
                    onChangeGridColumns = { lifecycleScope.launch { prefs.updateGridColumns(it) } },
                    onChangeIconPack = { lifecycleScope.launch { prefs.updateIconPack(it) } },
                    onToggleStatusBarOverlay = { enabled ->
                        if (enabled && !Settings.canDrawOverlays(this@MainActivity)) {
                            openOverlayPermissionSettings()
                        } else {
                            lifecycleScope.launch { prefs.setOverlayStatusBar(enabled) }
                        }
                    },
                    onToggleNavBarOverlay = { enabled ->
                        if (enabled && !Settings.canDrawOverlays(this@MainActivity)) {
                            openOverlayPermissionSettings()
                        } else {
                            lifecycleScope.launch { prefs.setOverlayNavBar(enabled) }
                        }
                    },
                    onBack = { screen = "home" }
                )
                else -> HomeScreen(
                    apps = apps,
                    settings = settings,
                    accentColor = accentColor,
                    onLaunchApp = { repo.launchApp(it) },
                    onOpenDrawer = { screen = "drawer" },
                    onOpenSettings = { screen = "settings" }
                )
            }
        }
    }

    private fun syncOverlayService(statusBar: Boolean, navBar: Boolean) {
        if (!statusBar && !navBar) {
            stopService(Intent(this, OneUiOverlayService::class.java))
            return
        }
        if (!Settings.canDrawOverlays(this)) {
            OverlayWatchdog.triggerImmediateShutoff(this, "Overlay permission not granted.")
            return
        }
        runCatching {
            val intent = Intent(this, OneUiOverlayService::class.java).apply {
                putExtra("status_bar", statusBar)
                putExtra("nav_bar", navBar)
            }
            startService(intent)
        }.onFailure { err ->
            OverlayWatchdog.triggerImmediateShutoff(this, err.message ?: "Failed to start overlay")
        }
    }

    private fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        runCatching { startActivity(intent) }
    }
}
