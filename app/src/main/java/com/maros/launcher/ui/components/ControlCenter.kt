package com.maros.launcher.ui.components

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maros.launcher.model.BuiltInApp
import com.maros.launcher.model.DeviceTelemetry
import com.maros.launcher.ui.theme.MarColors

@Composable
fun ControlCenterOverlay(
    telemetry: DeviceTelemetry,
    brightness: Float,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleTorch: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenBuiltIn: (BuiltInApp) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val p = MarColors.palette

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { },
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Control Center",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            // Connectivity + Status row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ControlGlassPanel(modifier = Modifier.weight(1f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            RoundQuickButton(
                                icon = Icons.Rounded.Wifi,
                                label = "Wi-Fi",
                                active = telemetry.wifiConnected,
                                activeColor = p.accent,
                                modifier = Modifier.weight(1f)
                            ) {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            }
                            RoundQuickButton(
                                icon = Icons.Rounded.SignalCellularAlt,
                                label = "Cellular",
                                active = telemetry.mobileConnected,
                                activeColor = Color(0xFF22C55E),
                                modifier = Modifier.weight(1f)
                            ) {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_DATA_ROAMING_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            RoundQuickButton(
                                icon = Icons.Rounded.Bluetooth,
                                label = "Bluetooth",
                                active = false,
                                activeColor = Color(0xFF3B82F6),
                                modifier = Modifier.weight(1f)
                            ) {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            }
                            RoundQuickButton(
                                icon = Icons.Rounded.AirplanemodeActive,
                                label = "Airplane",
                                active = false,
                                activeColor = Color(0xFFF59E0B),
                                modifier = Modifier.weight(1f)
                            ) {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            }
                        }
                    }
                }

                ControlGlassPanel(modifier = Modifier.weight(1f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("MAR OS 11.5", color = Color.White.copy(alpha = 0.6f), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                        Text(
                            text = "${telemetry.batteryPercent}%",
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (telemetry.isCharging) "Charging now" else "Battery level",
                            color = if (telemetry.isCharging) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.72f),
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SmallActionChip(
                                icon = if (telemetry.isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                                label = "Torch",
                                active = telemetry.isFlashlightOn,
                                activeColor = Color(0xFFF59E0B),
                                modifier = Modifier.weight(1f)
                            ) { onToggleTorch() }
                            SmallActionChip(
                                icon = if (p.isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                label = if (p.isDark) "Dark" else "Light",
                                active = true,
                                activeColor = p.accent,
                                modifier = Modifier.weight(1f)
                            ) { onToggleTheme() }
                        }
                    }
                }
            }

            // Brightness & Volume Sliders
            ControlGlassPanel(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Brightness6, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Slider(
                            value = brightness,
                            onValueChange = onBrightnessChange,
                            valueRange = 0.08f..1f,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color.White,
                                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                            )
                        )
                        Text("${(brightness * 100).toInt()}%", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, modifier = Modifier.width(38.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Slider(
                            value = telemetry.volumePercent,
                            onValueChange = onVolumeChange,
                            valueRange = 0f..1f,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = p.accent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                            )
                        )
                        Text("${(telemetry.volumePercent * 100).toInt()}%", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, modifier = Modifier.width(38.dp))
                    }
                }
            }

            // Quick App Launch Tiles
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickLaunchTile(Icons.Rounded.Calculate, "Calc", Modifier.weight(1f)) {
                    onDismiss(); onOpenBuiltIn(BuiltInApp.CALCULATOR)
                }
                QuickLaunchTile(Icons.Rounded.NoteAlt, "Notes", Modifier.weight(1f)) {
                    onDismiss(); onOpenBuiltIn(BuiltInApp.NOTES)
                }
                QuickLaunchTile(Icons.Rounded.Timer, "Clock", Modifier.weight(1f)) {
                    onDismiss(); onOpenBuiltIn(BuiltInApp.CLOCK)
                }
                QuickLaunchTile(Icons.Rounded.CameraAlt, "Camera", Modifier.weight(1f)) {
                    onDismiss(); onOpenBuiltIn(BuiltInApp.CAMERA)
                }
                QuickLaunchTile(Icons.Rounded.Settings, "Prefs", Modifier.weight(1f)) {
                    onDismiss(); onOpenBuiltIn(BuiltInApp.SETTINGS)
                }
            }
        }
    }
}

@Composable
private fun ControlGlassPanel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0xCC161C26))
            .border(0.75.dp, Color.White.copy(alpha = 0.16f), shape)
            .padding(14.dp)
    ) { content() }
}

@Composable
private fun RoundQuickButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (active) activeColor else Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SmallActionChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) activeColor else Color.White.copy(alpha = 0.14f))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun QuickLaunchTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color(0xCC161C26))
            .border(0.75.dp, Color.White.copy(alpha = 0.14f), shape)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
        Text(label, color = Color.White.copy(alpha = 0.82f), fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
    }
}
