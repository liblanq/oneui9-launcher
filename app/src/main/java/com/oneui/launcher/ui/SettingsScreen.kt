package com.oneui.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oneui.launcher.data.LauncherSettings

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    onTogglePalette: (Boolean) -> Unit,
    onToggleLabels: (Boolean) -> Unit,
    onChangeGridColumns: (Int) -> Unit,
    onChangeIconPack: (String) -> Unit,
    onToggleStatusBarOverlay: (Boolean) -> Unit,
    onToggleNavBarOverlay: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    var iconPackInput by remember(settings.iconPackPackage) { mutableStateOf(settings.iconPackPackage) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1117))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("One UI 9 Settings", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Icons & Color Palette", color = Color(0xFF7CB7FF), fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))

        SettingSwitchRow(
            title = "Apply wallpaper color palette to icons",
            checked = settings.paletteEnabled,
            onCheckedChange = onTogglePalette
        )
        SettingSwitchRow(
            title = "Show app labels",
            checked = settings.showAppLabels,
            onCheckedChange = onToggleLabels
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text("Grid columns: ${settings.gridColumns}", color = Color.White, fontSize = 14.sp)
        Slider(
            value = settings.gridColumns.toFloat(),
            onValueChange = { onChangeGridColumns(it.toInt()) },
            valueRange = 3f..6f,
            steps = 2
        )

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = iconPackInput,
            onValueChange = {
                iconPackInput = it
                onChangeIconPack(it.trim())
            },
            label = { Text("Icon Pack Package Name (appfilter.xml)") },
            placeholder = { Text("e.g. com.oneui.iconpack") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text("Optional System Overlays (Fail-Safe Enabled)", color = Color(0xFF7CB7FF), fontWeight = FontWeight.Medium)
        Text(
            "OFF by default. If an overlay ever glitches, lags, or crashes on HiOS/XOS, the watchdog turns it off immediately.",
            color = Color.LightGray,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        SettingSwitchRow(
            title = "Optional Status Bar Overlay",
            checked = settings.overlayStatusBarEnabled,
            onCheckedChange = onToggleStatusBarOverlay
        )
        SettingSwitchRow(
            title = "Optional Navigation Bar Pill",
            checked = settings.overlayNavBarEnabled,
            onCheckedChange = onToggleNavBarOverlay
        )

        if (settings.overlayFailSafeTripped) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF3E1D1D))) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Fail-Safe Auto-Disabled Overlay", color = Color(0xFFFF9B9B), fontWeight = FontWeight.Bold)
                    Text(settings.overlayFailSafeReason, color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Color.White, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
