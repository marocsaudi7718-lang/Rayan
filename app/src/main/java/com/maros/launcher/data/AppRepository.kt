package com.maros.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import com.maros.launcher.model.AppCategory
import com.maros.launcher.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppRepository {

    suspend fun loadInstalledApps(context: Context): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val myPkg = context.packageName
        val sizePx = (context.resources.displayMetrics.density * 64).toInt().coerceIn(96, 192)

        resolveInfos
            .filter { it.activityInfo.packageName != myPkg }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg
                val appInfo = info.activityInfo.applicationInfo
                val category = classify(pkg, label, appInfo)
                val iconBitmap = runCatching { drawableToBitmap(info.loadIcon(pm), sizePx) }.getOrNull()
                InstalledApp(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    category = category,
                    icon = iconBitmap
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    private fun classify(pkg: String, label: String, appInfo: ApplicationInfo): AppCategory {
        val lower = "$pkg ${label.lowercase()}"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.COMMUNICATION
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
                ApplicationInfo.CATEGORY_MAPS,
                ApplicationInfo.CATEGORY_NEWS -> return AppCategory.UTILITIES
            }
        }
        return when {
            lower.containsAny("whatsapp", "telegram", "signal", "messenger", "instagram", "facebook", "snapchat", "tiktok", "discord", "twitter", "x.", "phone", "dialer", "sms", "mms", "contacts", "mail", "gmail", "outlook") ->
                AppCategory.COMMUNICATION
            lower.containsAny("youtube", "spotify", "music", "netflix", "gallery", "photos", "camera", "video", "vlc", "podcast", "audio", "radio") ->
                AppCategory.MEDIA
            lower.containsAny("docs", "sheets", "slides", "drive", "notion", "calendar", "note", "office", "pdf", "keep", "tasks", "todo", "slack", "teams", "zoom") ->
                AppCategory.PRODUCTIVITY
            lower.containsAny("game", "pubg", "roblox", "minecraft", "chess", "candy", "clash", "brawl", "epic", "unity") ->
                AppCategory.GAMES
            lower.containsAny("settings", "calc", "clock", "map", "browser", "chrome", "firefox", "brave", "files", "weather", "translate", "bank", "pay", "store", "vending") ->
                AppCategory.UTILITIES
            else -> AppCategory.OTHER
        }
    }

    private fun String.containsAny(vararg tokens: String): Boolean = tokens.any { this.contains(it) }

    private fun drawableToBitmap(drawable: Drawable, size: Int): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, size, size)
        drawable.draw(canvas)
        return bmp
    }

    fun launchApp(context: Context, app: InstalledApp) {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(fallback) }
            } else {
                Toast.makeText(context, "Unable to open ${app.label}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun openAppInfo(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun uninstallApp(context: Context, packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
