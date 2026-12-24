package com.maros.launcher.ui.apps

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maros.launcher.model.ActiveTimerState
import com.maros.launcher.model.AlarmItem
import com.maros.launcher.ui.components.AppTopBar
import com.maros.launcher.ui.components.HomeBar
import com.maros.launcher.ui.components.MarToggle
import com.maros.launcher.ui.theme.MarColors
import kotlinx.coroutines.delay
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

private val CURATED_ZONES = listOf(
    "Africa/Casablanca",
    "Europe/London",
    "Europe/Paris",
    "Europe/Madrid",
    "America/New_York",
    "America/Los_Angeles",
    "Asia/Dubai",
    "Asia/Riyadh",
    "Asia/Tokyo",
    "Australia/Sydney"
)

@Composable
fun ClockApp(
    alarms: List<AlarmItem>,
    worldCities: List<String>,
    timerState: ActiveTimerState,
    onUpsertAlarm: (AlarmItem) -> Unit,
    onDeleteAlarm: (String) -> Unit,
    onToggleCity: (String) -> Unit,
    onSetTimerTotal: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onClose: () -> Unit
) {
    val p = MarColors.palette
    var tab by remember { mutableStateOf(0) } // 0=World, 1=Alarms, 2=Stopwatch, 3=Timer
    var showAddAlarm by remember { mutableStateOf(false) }
    var showAddCity by remember { mutableStateOf(false) }

    // Stopwatch state
    var swRunning by remember { mutableStateOf(false) }
    var swAccumMs by remember { mutableLongStateOf(0L) }
    var swStartMs by remember { mutableLongStateOf(0L) }
    var swDisplayMs by remember { mutableLongStateOf(0L) }
    val laps = remember { mutableStateListOf<Long>() }

    LaunchedEffect(swRunning) {
        if (swRunning) {
            swStartMs = System.nanoTime() / 1_000_000L
            while (swRunning) {
                swDisplayMs = swAccumMs + ((System.nanoTime() / 1_000_000L) - swStartMs)
                delay(31L)
            }
        }
    }

    var nowTick by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowTick = ZonedDateTime.now()
            delay(1000L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.appBackground)
    ) {
        AppTopBar(
            title = listOf("World Clock", "Alarms", "Stopwatch", "Timer")[tab],
            onBack = onClose,
            trailing = {
                if (tab == 0 || tab == 1) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(p.accent)
                            .clickable { if (tab == 0) showAddCity = true else showAddAlarm = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (tab) {
                0 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(worldCities, key = { it }) { zoneId ->
                        val zdt = runCatching { ZonedDateTime.now(ZoneId.of(zoneId)) }.getOrNull() ?: nowTick
                        val city = zoneId.substringAfterLast("/").replace("_", " ")
                        val offsetDiffHrs = (zdt.offset.totalSeconds - nowTick.offset.totalSeconds) / 3600
                        val diffLabel = when {
                            offsetDiffHrs == 0 -> "Same time"
                            offsetDiffHrs > 0 -> "+${offsetDiffHrs}h"
                            else -> "${offsetDiffHrs}h"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(p.cardBackground)
                                .border(0.75.dp, p.divider, RoundedCornerShape(20.dp))
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(diffLabel, color = p.textMuted, fontSize = 12.sp)
                                Text(city, color = p.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    zdt.format(DateTimeFormatter.ofPattern("HH:mm")),
                                    color = p.textPrimary,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Light
                                )
                                if (worldCities.size > 1) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove",
                                        tint = p.textMuted,
                                        modifier = Modifier.size(18.dp).clickable { onToggleCity(zoneId) }
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(alarms, key = { it.id }) { alarm ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(p.cardBackground)
                                .border(0.75.dp, p.divider, RoundedCornerShape(20.dp))
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "%02d:%02d".format(alarm.hour, alarm.minute),
                                    color = if (alarm.enabled) p.textPrimary else p.textMuted,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Light
                                )
                                Text(alarm.label, color = p.textSecondary, fontSize = 13.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MarToggle(checked = alarm.enabled, onCheckedChange = { onUpsertAlarm(alarm.copy(enabled = it)) })
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete",
                                    tint = p.textMuted,
                                    modifier = Modifier.size(19.dp).clickable { onDeleteAlarm(alarm.id) }
                                )
                            }
                        }
                    }
                }

                2 -> Column(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        formatStopwatch(swDisplayMs),
                        color = p.textPrimary,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-1).sp
                    )
                    Spacer(modifier = Modifier.height(28.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        RoundControlBtn(
                            label = if (swRunning) "Lap" else "Reset",
                            color = p.cardElevated,
                            tint = p.textPrimary
                        ) {
                            if (swRunning) laps.add(0, swDisplayMs)
                            else {
                                swAccumMs = 0L
                                swDisplayMs = 0L
                                laps.clear()
                            }
                        }
                        RoundControlBtn(
                            label = if (swRunning) "Pause" else "Start",
                            color = if (swRunning) Color(0xFFEF4444) else p.accent,
                            tint = Color.White
                        ) {
                            if (swRunning) {
                                swAccumMs = swDisplayMs
                                swRunning = false
                            } else {
                                swRunning = true
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        items(laps.size) { idx ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Lap ${laps.size - idx}", color = p.textSecondary, fontSize = 14.sp)
                                Text(formatStopwatch(laps[idx]), color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                3 -> Column(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val progress = if (timerState.totalSeconds > 0) {
                        timerState.remainingSeconds.toFloat() / timerState.totalSeconds.toFloat()
                    } else 0f

                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.size(216.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(216.dp)) {
                            val stroke = 10.dp.toPx()
                            val inset = stroke / 2f
                            val s = Size(size.width - stroke, size.height - stroke)
                            drawArc(p.cardElevated, 0f, 360f, false, Offset(inset, inset), s, style = Stroke(stroke, cap = StrokeCap.Round))
                            drawArc(p.accent, -90f, progress * 360f, false, Offset(inset, inset), s, style = Stroke(stroke, cap = StrokeCap.Round))
                        }
                        Text(
                            formatTimer(timerState.remainingSeconds),
                            color = p.textPrimary,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Light
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(60 to "1m", 180 to "3m", 300 to "5m", 600 to "10m", 900 to "15m").forEach { (secs, label) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (timerState.totalSeconds == secs && !timerState.running) p.accent.copy(alpha = 0.2f) else p.cardBackground)
                                    .border(0.75.dp, p.divider, RoundedCornerShape(14.dp))
                                    .clickable { onSetTimerTotal(secs) }
                                    .padding(horizontal = 13.dp, vertical = 9.dp)
                            ) {
                                Text(label, color = p.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        RoundControlBtn("Reset", p.cardElevated, p.textPrimary) { onResetTimer() }
                        RoundControlBtn(
                            label = if (timerState.running) "Pause" else "Start",
                            color = if (timerState.running) Color(0xFFF59E0B) else p.accent,
                            tint = Color.White
                        ) { onToggleTimer() }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Live countdown syncs into the Mar Island pill on Home", color = p.textMuted, fontSize = 12.sp)
                }
            }
        }

        // Bottom Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(p.cardBackground)
                .border(0.5.dp, p.divider, RoundedCornerShape(0.dp))
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ClockTabItem(Icons.Rounded.Public, "World", tab == 0) { tab = 0 }
            ClockTabItem(Icons.Rounded.Alarm, "Alarms", tab == 1) { tab = 1 }
            ClockTabItem(Icons.Rounded.Flag, "Stopwatch", tab == 2) { tab = 2 }
            ClockTabItem(Icons.Rounded.Timer, "Timer", tab == 3) { tab = 3 }
        }
        HomeBar(onGoHome = onClose)
    }

    if (showAddAlarm) {
        var hour by remember { mutableStateOf("08") }
        var minute by remember { mutableStateOf("00") }
        var label by remember { mutableStateOf("Alarm") }
        AlertDialog(
            onDismissRequest = { showAddAlarm = false },
            title = { Text("New Alarm") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(hour, { hour = it.filter(Char::isDigit).take(2) }, label = { Text("Hour") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(minute, { minute = it.filter(Char::isDigit).take(2) }, label = { Text("Min") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(label, { label = it }, label = { Text("Label") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val h = (hour.toIntOrNull() ?: 8).coerceIn(0, 23)
                    val m = (minute.toIntOrNull() ?: 0).coerceIn(0, 59)
                    onUpsertAlarm(AlarmItem(UUID.randomUUID().toString(), h, m, label.ifBlank { "Alarm" }, true))
                    showAddAlarm = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddAlarm = false }) { Text("Cancel") } }
        )
    }

    if (showAddCity) {
        AlertDialog(
            onDismissRequest = { showAddCity = false },
            title = { Text("World Cities") },
            text = {
                LazyColumn(modifier = Modifier.height(260.dp)) {
                    items(CURATED_ZONES) { z ->
                        val active = worldCities.contains(z)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleCity(z) }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(z.substringAfterLast("/").replace("_", " "))
                            Text(if (active) "Added" else "Add", color = if (active) p.accent else p.textMuted, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAddCity = false }) { Text("Done") } }
        )
    }
}

@Composable
private fun ClockTabItem(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    val p = MarColors.palette
    val color = if (active) p.accent else p.textMuted
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }.padding(horizontal = 12.dp, vertical = 2.dp)
    ) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(21.dp))
        Text(label, color = color, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun RoundControlBtn(label: String, color: Color, tint: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(78.dp)
            .clip(CircleShape)
            .background(color)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = tint, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatStopwatch(ms: Long): String {
    val mins = (ms / 60_000L)
    val secs = (ms / 1_000L) % 60L
    val centis = (ms / 10L) % 100L
    return "%02d:%02d.%02d".format(mins, secs, centis)
}

private fun formatTimer(sec: Int): String {
    val s = sec.coerceAtLeast(0)
    return "%02d:%02d".format(s / 60, s % 60)
}
