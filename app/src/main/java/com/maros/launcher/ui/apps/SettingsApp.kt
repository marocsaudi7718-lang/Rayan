package com.maros.launcher.ui.apps

import android.app.WallpaperManager
import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maros.launcher.R
import com.maros.launcher.model.AccentPreset
import com.maros.launcher.model.DeviceTelemetry
import com.maros.launcher.model.GridPreset
import com.maros.launcher.model.IconStyle
import com.maros.launcher.model.LauncherSettings
import com.maros.launcher.model.ThemeMode
import com.maros.launcher.model.WallpaperPreset
import com.maros.launcher.ui.components.AppTopBar
import com.maros.launcher.ui.components.HomeBar
import com.maros.launcher.ui.components.MarToggle
import com.maros.launcher.ui.components.SectionHeader
import com.maros.launcher.ui.theme.MarColors

@Composable
fun SettingsApp(
    settings: LauncherSettings,
    telemetry: DeviceTelemetry,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onResetLayout: () -> Unit,
    onRequestDefaultHome: () -> Unit,
    onClose: () -> Unit
) {
    val p = MarColors.palette
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.appBackground)
    ) {
        AppTopBar(title = "Settings", subtitle = "Mar OS 11.5 Preferences", onBack = onClose)

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            // Identity Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(p.cardBackground)
                        .border(0.75.dp, p.divider, RoundedCornerShape(22.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.mar_os_badge),
                        contentDescription = "Mar OS 11.5",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mar OS 11.5", color = p.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Custom Home Launcher · Build 11.5.26", color = p.textSecondary, fontSize = 12.5.sp)
                    }
                }
            }

            // Default Launcher Action
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(p.accent.copy(alpha = 0.14f))
                        .border(0.75.dp, p.accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                        .clickable { onRequestDefaultHome() }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Home, contentDescription = null, tint = p.accent, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Set as Default Launcher", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("Use Mar OS 11.5 when pressing Home", color = p.textSecondary, fontSize = 12.sp)
                        }
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = p.accent)
                }
            }

            // Wallpapers
            item {
                SectionHeader("Wallpaper Studio")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(WallpaperPreset.entries) { preset ->
                        val selected = settings.wallpaper == preset
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                onUpdate { it.copy(wallpaper = preset) }
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 96.dp, height = 160.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) p.accent else p.divider,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                            ) {
                                val resId = wallpaperDrawable(preset)
                                if (resId != null) {
                                    Image(
                                        painter = painterResource(id = resId),
                                        contentDescription = preset.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.verticalGradient(listOf(Color(0xFF1F2937), Color(0xFF0F172A)))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(30.dp))
                                    }
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(p.accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                preset.title,
                                color = if (selected) p.accent else p.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                    }
                }
                val currentRes = wallpaperDrawable(settings.wallpaper)
                if (currentRes != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Apply \"${settings.wallpaper.title}\" as Android system wallpaper",
                        color = p.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .padding(horizontal = 18.dp, vertical = 4.dp)
                            .clickable {
                                val wm = WallpaperManager.getInstance(context)
                                runCatching {
                                    wm.setResource(currentRes)
                                    Toast.makeText(context, "System wallpaper updated", Toast.LENGTH_SHORT).show()
                                }.onFailure {
                                    Toast.makeText(context, "Could not set system wallpaper", Toast.LENGTH_SHORT).show()
                                }
                            }
                    )
                }
            }

            // Appearance
            item {
                SectionHeader("Appearance")
                SettingsGroupCard {
                    // Theme Mode
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Theme", color = p.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            ThemeMode.entries.forEach { mode ->
                                val active = settings.themeMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (active) p.accent else p.cardElevated)
                                        .clickable { onUpdate { it.copy(themeMode = mode) } }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (mode == ThemeMode.AUTO) "Auto" else mode.label,
                                        color = if (active) Color.White else p.textPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)

                    // Accent Swatches
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Accent Color", color = p.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            AccentPreset.entries.forEach { preset ->
                                val selected = settings.accent == preset
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(preset.color)
                                        .border(if (selected) 3.dp else 0.dp, p.textPrimary, CircleShape)
                                        .clickable { onUpdate { it.copy(accent = preset) } },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)

                    // Icon Style
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Icon Finish", color = p.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            IconStyle.entries.forEach { style ->
                                val active = settings.iconStyle == style
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (active) p.accent else p.cardElevated)
                                        .clickable { onUpdate { it.copy(iconStyle = style) } }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        style.label.replace("Minimal ", ""),
                                        color = if (active) Color.White else p.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Home Grid & Dock
            item {
                SectionHeader("Home Screen & Dock")
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Grid Layout", color = p.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            GridPreset.entries.forEach { grid ->
                                val active = settings.grid == grid
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (active) p.accent else p.cardElevated)
                                        .clickable { onUpdate { it.copy(grid = grid) } }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(grid.id.replace("x", " × "), color = if (active) Color.White else p.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)
                    ToggleRow("Show App Labels", "Display names under home icons", settings.showLabels) { checked ->
                        onUpdate { it.copy(showLabels = checked) }
                    }
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)
                    ToggleRow("Mar Island Pill", "Interactive top status pill", settings.showDynamicPill) { checked ->
                        onUpdate { it.copy(showDynamicPill = checked) }
                    }
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Dock Glass Frost", color = p.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                            Text("${(settings.dockGlassAlpha * 100).toInt()}%", color = p.textSecondary, fontSize = 13.sp)
                        }
                        Slider(
                            value = settings.dockGlassAlpha,
                            onValueChange = { v -> onUpdate { it.copy(dockGlassAlpha = v) } },
                            valueRange = 0.12f..0.70f,
                            colors = SliderDefaults.colors(
                                thumbColor = p.accent,
                                activeTrackColor = p.accent,
                                inactiveTrackColor = p.cardElevated
                            )
                        )
                    }
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onResetLayout()
                                Toast.makeText(context, "Home layout reset", Toast.LENGTH_SHORT).show()
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = p.danger, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Reset Home Layout & Dock", color = p.danger, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Device & System
            item {
                SectionHeader("Device & Storage")
                SettingsGroupCard {
                    InfoRow("Device Model", "${Build.MANUFACTURER} ${Build.MODEL}")
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)
                    InfoRow("Android Version", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)
                    InfoRow("Battery", "${telemetry.batteryPercent}% ${if (telemetry.isCharging) "(Charging)" else ""}")
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)
                    InfoRow("Memory (RAM)", "%.1f GB / %.1f GB".format(telemetry.ramUsedGb, telemetry.ramTotalGb))
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)
                    InfoRow("Storage", "%.1f GB / %.1f GB used".format(telemetry.storageUsedGb, telemetry.storageTotalGb))
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, tint = p.accent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Open Android System Settings", color = p.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = p.textMuted)
                    }
                }
            }

            item {
                SectionHeader("Gesture Guide")
                SettingsGroupCard {
                    InfoRow("Swipe Left / Right", "Today · Home · Apps · Library")
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)
                    InfoRow("Swipe Down on Home", "Spotlight Search & Math")
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)
                    InfoRow("Tap Status / Pill", "Control Center & Live Timer")
                    HorizontalDivider(color = p.divider, thickness = 0.75.dp)
                    InfoRow("Long-Press App Icon", "Pin to Dock, Reorder, Info")
                }
            }
        }

        HomeBar(onGoHome = onClose)
    }
}

fun wallpaperDrawable(preset: WallpaperPreset): Int? = when (preset) {
    WallpaperPreset.OASIS -> R.drawable.wall_oasis
    WallpaperPreset.DUSK -> R.drawable.wall_dusk
    WallpaperPreset.ARCTIC -> R.drawable.wall_arctic
    WallpaperPreset.GRAPHITE -> R.drawable.wall_graphite
    WallpaperPreset.SYSTEM -> null
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    val p = MarColors.palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(p.cardBackground)
            .border(0.75.dp, p.divider, RoundedCornerShape(20.dp))
    ) { content() }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = MarColors.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = p.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = p.textMuted, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        MarToggle(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val p = MarColors.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Text(value, color = p.textSecondary, fontSize = 13.sp)
    }
}
