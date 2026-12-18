package com.oneui.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.util.Xml
import org.xmlpull.v1.XmlPullParser

data class AppInfo(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: Drawable
)

class AppRepository(private val context: Context) {

    fun loadLaunchableApps(iconPackPackage: String = ""): List<AppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = pm.queryIntentActivities(intent, 0)
        val packMap = if (iconPackPackage.isNotBlank()) parseAppFilter(pm, iconPackPackage) else emptyMap()
        val packRes = if (iconPackPackage.isNotBlank()) {
            runCatching { pm.getResourcesForApplication(iconPackPackage) }.getOrNull()
        } else null

        return resolveInfos
            .filter { it.activityInfo.packageName != context.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val componentKey = "ComponentInfo{$pkg/$act}"
                val customDrawable = packMap[componentKey]?.let { drawableName ->
                    packRes?.let { res ->
                        val resId = res.getIdentifier(drawableName, "drawable", iconPackPackage)
                        if (resId != 0) runCatching { res.getDrawable(resId, null) }.getOrNull() else null
                    }
                }
                AppInfo(
                    label = info.loadLabel(pm).toString(),
                    packageName = pkg,
                    activityName = act,
                    icon = customDrawable ?: info.loadIcon(pm)
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    fun launchApp(app: AppInfo) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setClassName(app.packageName, app.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    /**
     * Parses standard icon-pack appfilter.xml so real One UI 9 icon packs
     * can replace stock Tecno/Infinix icons cleanly instead of just rescaling.
     */
    private fun parseAppFilter(pm: PackageManager, iconPackPkg: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        runCatching {
            val res = pm.getResourcesForApplication(iconPackPkg)
            val resId = res.getIdentifier("appfilter", "xml", iconPackPkg)
            val parser: XmlPullParser = if (resId != 0) {
                res.getXml(resId)
            } else {
                val assetStream = res.assets.open("appfilter.xml")
                Xml.newPullParser().apply { setInput(assetStream, "UTF-8") }
            }
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == "item") {
                    val component = parser.getAttributeValue(null, "component")
                    val drawable = parser.getAttributeValue(null, "drawable")
                    if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                        map[component] = drawable
                    }
                }
                event = parser.next()
            }
        }
        return map
    }
}
