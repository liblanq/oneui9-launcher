package com.oneui.launcher.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "oneui_launcher_prefs")

data class LauncherSettings(
    val gridColumns: Int = 4,
    val gridRows: Int = 6,
    val showAppLabels: Boolean = true,
    val paletteEnabled: Boolean = true,
    val customAccentHex: String = "#007AFF",
    val iconPackPackage: String = "",
    // Optional overlays - OFF by default for stability
    val overlayStatusBarEnabled: Boolean = false,
    val overlayNavBarEnabled: Boolean = false,
    val overlayFailSafeTripped: Boolean = false,
    val overlayFailSafeReason: String = ""
)

class LauncherPrefs(private val context: Context) {

    companion object {
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val GRID_ROWS = intPreferencesKey("grid_rows")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val PALETTE_ENABLED = booleanPreferencesKey("palette_enabled")
        val CUSTOM_ACCENT_HEX = stringPreferencesKey("custom_accent_hex")
        val ICON_PACK_PKG = stringPreferencesKey("icon_pack_pkg")
        val OVERLAY_STATUS_BAR = booleanPreferencesKey("overlay_status_bar")
        val OVERLAY_NAV_BAR = booleanPreferencesKey("overlay_nav_bar")
        val OVERLAY_FAIL_SAFE_TRIPPED = booleanPreferencesKey("overlay_fail_safe_tripped")
        val OVERLAY_FAIL_SAFE_REASON = stringPreferencesKey("overlay_fail_safe_reason")
    }

    val settingsFlow: Flow<LauncherSettings> = context.dataStore.data.map { prefs ->
        LauncherSettings(
            gridColumns = prefs[GRID_COLUMNS] ?: 4,
            gridRows = prefs[GRID_ROWS] ?: 6,
            showAppLabels = prefs[SHOW_LABELS] ?: true,
            paletteEnabled = prefs[PALETTE_ENABLED] ?: true,
            customAccentHex = prefs[CUSTOM_ACCENT_HEX] ?: "#007AFF",
            iconPackPackage = prefs[ICON_PACK_PKG] ?: "",
            overlayStatusBarEnabled = prefs[OVERLAY_STATUS_BAR] ?: false,
            overlayNavBarEnabled = prefs[OVERLAY_NAV_BAR] ?: false,
            overlayFailSafeTripped = prefs[OVERLAY_FAIL_SAFE_TRIPPED] ?: false,
            overlayFailSafeReason = prefs[OVERLAY_FAIL_SAFE_REASON] ?: ""
        )
    }

    suspend fun updatePaletteEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PALETTE_ENABLED] = enabled }
    }

    suspend fun updateCustomAccent(hex: String) {
        context.dataStore.edit { it[CUSTOM_ACCENT_HEX] = hex }
    }

    suspend fun updateGridColumns(cols: Int) {
        context.dataStore.edit { it[GRID_COLUMNS] = cols.coerceIn(3, 6) }
    }

    suspend fun updateShowLabels(show: Boolean) {
        context.dataStore.edit { it[SHOW_LABELS] = show }
    }

    suspend fun updateIconPack(pkg: String) {
        context.dataStore.edit { it[ICON_PACK_PKG] = pkg }
    }

    suspend fun setOverlayStatusBar(enabled: Boolean) {
        context.dataStore.edit {
            it[OVERLAY_STATUS_BAR] = enabled
            if (enabled) {
                it[OVERLAY_FAIL_SAFE_TRIPPED] = false
                it[OVERLAY_FAIL_SAFE_REASON] = ""
            }
        }
    }

    suspend fun setOverlayNavBar(enabled: Boolean) {
        context.dataStore.edit {
            it[OVERLAY_NAV_BAR] = enabled
            if (enabled) {
                it[OVERLAY_FAIL_SAFE_TRIPPED] = false
                it[OVERLAY_FAIL_SAFE_REASON] = ""
            }
        }
    }

    suspend fun tripOverlayFailSafe(reason: String) {
        context.dataStore.edit {
            it[OVERLAY_STATUS_BAR] = false
            it[OVERLAY_NAV_BAR] = false
            it[OVERLAY_FAIL_SAFE_TRIPPED] = true
            it[OVERLAY_FAIL_SAFE_REASON] = reason
        }
    }
}
