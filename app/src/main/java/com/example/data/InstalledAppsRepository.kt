package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class InstalledAppsRepository(private val context: Context) {

    companion object {
        const val HERE_WEGO_PACKAGE = "com.here.app.maps"
    }

    private val iconCache = mutableMapOf<String, ImageBitmap>()

    suspend fun loadLaunchableApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val myPkg = context.packageName
        val seen = mutableSetOf<String>()
        val result = mutableListOf<AppEntry>()

        for (info in resolveInfos) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == myPkg || !seen.add(pkg)) continue

            val label = try {
                info.loadLabel(pm).toString().ifBlank { pkg }
            } catch (_: Exception) {
                pkg
            }

            val isSystem = try {
                val appInfo = info.activityInfo.applicationInfo
                (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            } catch (_: Exception) {
                false
            }

            val icon = iconCache[pkg] ?: runCatching {
                val drawable = info.loadIcon(pm)
                drawableToImageBitmap(drawable, 128)
            }.getOrNull()?.also { iconCache[pkg] = it }

            val category = classifyApp(pkg, label, isSystem)
            result.add(
                AppEntry(
                    packageName = pkg,
                    label = label,
                    icon = icon,
                    category = category,
                    isSystemApp = isSystem,
                )
            )
        }

        result.sortedBy { it.label.lowercase() }
    }

    fun pickSmartDefaults(apps: List<AppEntry>): SmartDefaults {
        val byPkg = apps.associateBy { it.packageName }

        // Prioritize HERE WeGo first per user's Neta V II head unit setup!
        val navPkg = if (HERE_WEGO_PACKAGE in byPkg) {
            HERE_WEGO_PACKAGE
        } else {
            apps.firstOrNull { app ->
                val p = app.packageName.lowercase()
                val l = app.label.lowercase()
                p.contains("here") || p.contains("maps") || p.contains("waze") || l.contains("map")
            }?.packageName ?: HERE_WEGO_PACKAGE
        }

        val musicKeywords = listOf("spotify", "music", "joox", "ytmusic", "youtube", "soundcloud", "radio", "fm", "vlc", "media", "audio", "podcast")
        val phoneKeywords = listOf("dialer", "telecom", "phone", "call", "contact")
        val browserKeywords = listOf("chrome", "browser", "firefox", "edge")
        val settingsKeywords = listOf("settings")

        fun findBest(keywords: List<String>, exclude: Set<String> = emptySet()): String? {
            return apps.firstOrNull { app ->
                app.packageName !in exclude && keywords.any { kw ->
                    app.packageName.lowercase().contains(kw) || app.label.lowercase().contains(kw)
                }
            }?.packageName
        }

        val musicPkg = findBest(musicKeywords, exclude = setOf(navPkg))
        val phonePkg = findBest(phoneKeywords, exclude = setOfNotNull(navPkg, musicPkg))
        val browserPkg = findBest(browserKeywords, exclude = setOfNotNull(navPkg, musicPkg, phonePkg))
        val settingsPkg = findBest(settingsKeywords, exclude = setOfNotNull(navPkg, musicPkg, phonePkg, browserPkg))

        val dockList = mutableListOf<String>()
        listOfNotNull(navPkg.takeIf { it in byPkg }, musicPkg, phonePkg, settingsPkg).forEach {
            if (it in byPkg && dockList.size < 4) dockList.add(it)
        }
        if (dockList.size < 4) {
            apps.forEach { app ->
                if (app.packageName !in dockList && dockList.size < 4) dockList.add(app.packageName)
            }
        }

        val homeList = mutableListOf<String>()
        listOfNotNull(navPkg.takeIf { it in byPkg }, musicPkg, browserPkg, phonePkg, settingsPkg).forEach {
            if (it in byPkg && homeList.size < 8) homeList.add(it)
        }
        apps.forEach { app ->
            if (app.packageName !in homeList && homeList.size < 8) homeList.add(app.packageName)
        }

        return SmartDefaults(
            homePinned = homeList,
            dockPinned = dockList,
            navPackage = navPkg,
            musicPackage = musicPkg ?: "",
        )
    }

    fun launchApp(packageName: String): Boolean {
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                context.startActivity(launchIntent)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    fun launchGeoInHereWeGo(
        lat: Double?,
        lon: Double?,
        query: String? = null,
        fallbackNavPackage: String = HERE_WEGO_PACKAGE,
    ): Boolean {
        val uri = when {
            lat != null && lon != null && !query.isNullOrBlank() ->
                Uri.parse(String.format(Locale.US, "geo:%.5f,%.5f?q=%s", lat, lon, Uri.encode(query)))
            lat != null && lon != null ->
                Uri.parse(String.format(Locale.US, "geo:%.5f,%.5f?q=%.5f,%.5f", lat, lon, lat, lon))
            !query.isNullOrBlank() ->
                Uri.parse("geo:0,0?q=${Uri.encode(query)}")
            else -> null
        }

        // 1) Try HERE WeGo directly
        if (uri != null) {
            val hereOk = runCatching {
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage(HERE_WEGO_PACKAGE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }.isSuccess
            if (hereOk) return true
        }
        if (launchApp(HERE_WEGO_PACKAGE)) return true

        // 2) Try user-configured navigation package
        if (fallbackNavPackage.isNotBlank() && fallbackNavPackage != HERE_WEGO_PACKAGE) {
            if (uri != null) {
                val customOk = runCatching {
                    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                        setPackage(fallbackNavPackage)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }.isSuccess
                if (customOk) return true
            }
            if (launchApp(fallbackNavPackage)) return true
        }

        // 3) Try generic geo: chooser
        if (uri != null) {
            return runCatching {
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }.isSuccess
        }
        return false
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openSystemSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openLocationSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openHomeLauncherPicker() {
        val opened = runCatching {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
        if (!opened) openSystemSettings()
    }

    fun openAccessibilitySettings() {
        val opened = runCatching {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
        if (!opened) openSystemSettings()
    }

    fun openVoiceAssistant(): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VOICE_COMMAND).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
    }

    private fun classifyApp(pkg: String, label: String, isSystem: Boolean): AppCategory {
        val text = "${pkg.lowercase()} ${label.lowercase()}"
        val driveMediaTokens = listOf(
            "here", "map", "waze", "nav", "gps", "music", "spotify", "youtube", "ytmusic",
            "radio", "joox", "vlc", "audio", "media", "video", "netflix", "podcast",
            "auto", "car", "ev", "charge", "plugshare", "eaanywhere", "camera", "gallery", "photo"
        )
        return when {
            driveMediaTokens.any { text.contains(it) } -> AppCategory.DRIVE_MEDIA
            isSystem -> AppCategory.SYSTEM
            else -> AppCategory.ALL
        }
    }

    private fun drawableToImageBitmap(drawable: Drawable, sizePx: Int): ImageBitmap {
        if (drawable is BitmapDrawable) {
            val bmp = drawable.bitmap
            if (bmp != null && !bmp.isRecycled &&
                (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || bmp.config != Bitmap.Config.HARDWARE)
            ) {
                val scaled = Bitmap.createScaledBitmap(bmp, sizePx, sizePx, true)
                return scaled.asImageBitmap()
            }
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }

    data class SmartDefaults(
        val homePinned: List<String>,
        val dockPinned: List<String>,
        val navPackage: String,
        val musicPackage: String,
    )
}
