package com.maros.launcher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maros.launcher.model.ActiveTimerState
import com.maros.launcher.model.DeviceTelemetry
import com.maros.launcher.ui.theme.MarColors
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun MarStatusBar(
    time: LocalTime,
    telemetry: DeviceTelemetry,
    showDynamicPill: Boolean,
    timerState: ActiveTimerState,
    onOpenControlCenter: () -> Unit,
    onOpenClock: () -> Unit,
    onToggleTimer: () -> Unit
) {
    val p = MarColors.palette
    var pillExpanded by remember { mutableStateOf(false) }
    val timeLabel = remember(time.hour, time.minute) {
        time.format(DateTimeFormatter.ofPattern("HH:mm"))
    }
    val hasActiveTimer = timerState.running || timerState.remainingSeconds < timerState.totalSeconds

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = timeLabel,
                color = p.homeText,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onOpenClock() }
                    .padding(vertical = 2.dp, horizontal = 4.dp)
            )

            if (showDynamicPill) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(if (pillExpanded) 26.dp else 999.dp))
                        .background(Color(0xFF0A0D12))
                        .border(0.6.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(if (pillExpanded) 26.dp else 999.dp))
                        .animateContentSize(spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow))
                        .clickable { pillExpanded = !pillExpanded }
                        .padding(
                            horizontal = if (pillExpanded) 14.dp else if (hasActiveTimer || telemetry.isFlashlightOn) 12.dp else 18.dp,
                            vertical = if (pillExpanded) 10.dp else 6.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(targetState = pillExpanded, label = "pillMode") { expanded ->
                        if (!expanded) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (hasActiveTimer) {
                                    Icon(
                                        Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = p.accent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = formatTimerShort(timerState.remainingSeconds),
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                } else if (telemetry.isFlashlightOn) {
                                    Icon(
                                        Icons.Rounded.FlashlightOn,
                                        contentDescription = null,
                                        tint = Color(0xFFF59E0B),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Torch",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(p.accent)
                                    )
                                    Text(
                                        text = "Mar 11.5",
                                        color = Color.White.copy(alpha = 0.88f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        letterSpacing = 0.2.sp
                                    )
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Column {
                                    Text(
                                        text = if (hasActiveTimer) "Timer" else "Mar OS 11.5",
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = if (hasActiveTimer) formatTimerShort(timerState.remainingSeconds) else "${telemetry.batteryPercent}% ${if (telemetry.isCharging) "Charging" else "Ready"}",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (hasActiveTimer) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(p.accent.copy(alpha = 0.25f))
                                            .clickable { onToggleTimer() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (timerState.running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Toggle timer",
                                            tint = p.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .clickable {
                                            pillExpanded = false
                                            onOpenControlCenter()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "Control Center",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenControlCenter() }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                if (telemetry.mobileConnected || !telemetry.wifiConnected) {
                    Icon(
                        imageVector = Icons.Rounded.SignalCellularAlt,
                        contentDescription = null,
                        tint = p.homeText,
                        modifier = Modifier.size(15.dp)
                    )
                }
                if (telemetry.wifiConnected) {
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = p.homeText,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Icon(
                    imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = null,
                    tint = if (telemetry.isCharging) Color(0xFF22C55E) else p.homeText,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${telemetry.batteryPercent}",
                    color = p.homeText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun formatTimerShort(totalSec: Int): String {
    val s = totalSec.coerceAtLeast(0)
    val m = s / 60
    val r = s % 60
    return "%02d:%02d".format(m, r)
}
