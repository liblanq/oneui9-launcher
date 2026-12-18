package com.oneui.launcher.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import androidx.palette.graphics.Palette

object PaletteEngine {

    /**
     * Extracts a dominant accent color from the current wallpaper
     * for One UI 9 style Color Palette icon tinting.
     */
    fun extractWallpaperAccent(context: Context, fallbackHex: String = "#007AFF"): Int {
        return runCatching {
            val wallpaperManager = WallpaperManager.getInstance(context)
            val drawable = wallpaperManager.drawable as? BitmapDrawable ?: return Color.parseColor(fallbackHex)
            val palette = Palette.from(drawable.bitmap).generate()
            palette.getVibrantColor(
                palette.getDominantColor(Color.parseColor(fallbackHex))
            )
        }.getOrElse {
            runCatching { Color.parseColor(fallbackHex) }.getOrDefault(0xFF007AFF.toInt())
        }
    }
}
