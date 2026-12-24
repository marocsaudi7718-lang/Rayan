package com.maros.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maros.launcher.model.DeviceTelemetry
import com.maros.launcher.model.NoteItem
import com.maros.launcher.ui.theme.MarColors
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ClockCalendarWidget(
    now: LocalDateTime,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = MarColors.palette
    GlassCard(
        modifier = modifier
            .height(148.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = now.format(DateTimeFormatter.ofPattern("EEEE", Locale.getDefault())).uppercase(),
                color = p.accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = now.format(DateTimeFormatter.ofPattern("HH:mm")),
                color = p.homeText,
                fontSize = 36.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-1.2).sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = now.format(DateTimeFormatter.ofPattern("MMM d, yyyy")),
                color = p.homeSubtext,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun DeviceHealthWidget(
    telemetry: DeviceTelemetry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = MarColors.palette
    val batSweep = (telemetry.batteryPercent / 100f) * 360f
    val ramFrac = if (telemetry.ramTotalGb > 0f) (telemetry.ramUsedGb / telemetry.ramTotalGb).coerceIn(0f, 1f) else 0.4f

    GlassCard(
        modifier = modifier
            .height(148.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("SYSTEM", color = p.homeSubtext, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                Icon(
                    imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = null,
                    tint = if (telemetry.isCharging) Color(0xFF4ADE80) else p.accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.size(58.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(58.dp)) {
                        val stroke = 6.dp.toPx()
                        val inset = stroke / 2f
                        val s = Size(this.size.width - stroke, this.size.height - stroke)
                        drawArc(
                            color = p.homeText.copy(alpha = 0.14f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = s,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = if (telemetry.isCharging) Color(0xFF22C55E) else p.accent,
                            startAngle = -90f,
                            sweepAngle = batSweep,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = s,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        "${telemetry.batteryPercent}%",
                        color = p.homeText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "RAM ${(ramFrac * 100).toInt()}%",
                        color = p.homeText,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "%.1f/%.0f GB".format(telemetry.storageUsedGb, telemetry.storageTotalGb),
                        color = p.homeSubtext,
                        fontSize = 10.5.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                if (telemetry.isCharging) "Charging smoothly" else "Mar OS 11.5 ready",
                color = p.homeSubtext,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun QuickNoteWidget(
    note: NoteItem?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = MarColors.palette
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF59E0B).copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.NoteAlt, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(15.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("PINNED NOTE", color = p.homeSubtext, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = note?.title?.ifBlank { "New Note" } ?: "Tap to write a note",
                color = p.homeText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = note?.body?.lineSequence()?.firstOrNull()?.take(90) ?: "Keep checklists, quick ideas, and reminders close at hand.",
                color = p.homeSubtext,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun WorldClockStripWidget(
    zones: List<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = MarColors.palette
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("WORLD CLOCK", color = p.homeSubtext, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                zones.take(3).forEach { zoneId ->
                    val zdt = runCatching { ZonedDateTime.now(ZoneId.of(zoneId)) }.getOrNull()
                    val city = zoneId.substringAfterLast("/").replace("_", " ")
                    Column {
                        Text(city, color = p.homeSubtext, fontSize = 12.sp, maxLines = 1)
                        Text(
                            text = zdt?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "--:--",
                            color = p.homeText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StorageBarWidget(
    telemetry: DeviceTelemetry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = MarColors.palette
    val frac = if (telemetry.storageTotalGb > 0f) (telemetry.storageUsedGb / telemetry.storageTotalGb).coerceIn(0.03f, 1f) else 0.35f
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Storage, contentDescription = null, tint = p.accent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("STORAGE", color = p.homeSubtext, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                }
                Text(
                    "%.1f GB free".format((telemetry.storageTotalGb - telemetry.storageUsedGb).coerceAtLeast(0f)),
                    color = p.homeText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(p.homeText.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(frac)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(p.accent)
                )
            }
        }
    }
}
