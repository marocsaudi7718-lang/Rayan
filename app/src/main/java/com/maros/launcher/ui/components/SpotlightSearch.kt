package com.maros.launcher.ui.components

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maros.launcher.model.BuiltInApp
import com.maros.launcher.model.IconStyle
import com.maros.launcher.model.InstalledApp
import com.maros.launcher.model.NoteItem
import com.maros.launcher.ui.theme.MarColors
import java.math.BigDecimal
import java.math.MathContext
import java.net.URLEncoder
import java.time.LocalTime

@Composable
fun SpotlightSearchOverlay(
    installedApps: List<InstalledApp>,
    notes: List<NoteItem>,
    iconStyle: IconStyle,
    onOpenBuiltIn: (BuiltInApp) -> Unit,
    onLaunchInstalled: (InstalledApp) -> Unit,
    onSearchWeb: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val p = MarColors.palette
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val trimmed = query.trim()
    val matchedBuiltIn = remember(trimmed) {
        if (trimmed.isEmpty()) BuiltInApp.entries
        else BuiltInApp.entries.filter { it.label.contains(trimmed, ignoreCase = true) }
    }
    val matchedInstalled = remember(trimmed, installedApps) {
        if (trimmed.isEmpty()) installedApps.take(8)
        else installedApps.filter {
            it.label.contains(trimmed, ignoreCase = true) ||
                it.packageName.contains(trimmed, ignoreCase = true)
        }
    }
    val matchedNotes = remember(trimmed, notes) {
        if (trimmed.isEmpty()) emptyList()
        else notes.filter {
            it.title.contains(trimmed, ignoreCase = true) || it.body.contains(trimmed, ignoreCase = true)
        }.take(4)
    }
    val quickMath = remember(trimmed) { tryQuickMath(trimmed) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { }
        ) {
            // Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xE6161D28))
                    .border(0.75.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text("Search apps, notes, math, web…", color = Color.White.copy(alpha = 0.5f), fontSize = 15.sp)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                        cursorBrush = SolidColor(p.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Clear",
                        tint = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { query = "" }
                    )
                } else {
                    Text(
                        "Cancel",
                        color = p.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { onDismiss() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (quickMath != null) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xE6161D28))
                                .border(0.75.dp, p.accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                                .clickable { onDismiss(); onOpenBuiltIn(BuiltInApp.CALCULATOR) }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(p.accent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Calculate, contentDescription = null, tint = p.accent)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(trimmed, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                                Text("= $quickMath", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (matchedBuiltIn.isNotEmpty() || matchedInstalled.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xDD141A24))
                                .border(0.75.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(20.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("APPLICATIONS", color = Color.White.copy(alpha = 0.55f), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                            val rowBuiltIn = matchedBuiltIn.take(4)
                            if (rowBuiltIn.isNotEmpty()) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    rowBuiltIn.forEach { app ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onDismiss(); onOpenBuiltIn(app) }
                                        ) {
                                            BuiltInAppIcon(app, iconStyle, p.accent, 48.dp, LocalTime.now())
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(app.label, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    repeat((4 - rowBuiltIn.size).coerceAtLeast(0)) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                            matchedInstalled.take(6).forEach { app ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onDismiss(); onLaunchInstalled(app) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    InstalledAppIcon(app, iconStyle, p.accent, 36.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(app.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }

                if (matchedNotes.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xDD141A24))
                                .border(0.75.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(20.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("NOTES", color = Color.White.copy(alpha = 0.55f), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                            matchedNotes.forEach { n ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onDismiss(); onOpenBuiltIn(BuiltInApp.NOTES) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.NoteAlt, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(n.title.ifBlank { "Untitled" }, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                                        Text(n.body.lineSequence().firstOrNull() ?: "", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                if (trimmed.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xE6161D28))
                                .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                                .clickable {
                                    val encoded = URLEncoder.encode(trimmed, "UTF-8")
                                    onDismiss()
                                    onSearchWeb("https://duckduckgo.com/?q=$encoded")
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(p.accent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Public, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Search \"$trimmed\" in Safari", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

private fun tryQuickMath(input: String): String? {
    val clean = input.replace("×", "*").replace("÷", "/").replace(" ", "")
    if (clean.length < 3 || !clean.any { it in "+-*/" }) return null
    val regex = Regex("^(-?\\d+(?:\\.\\d+)?)([+\\-*/])(-?\\d+(?:\\.\\d+)?)$")
    val match = regex.matchEntire(clean) ?: return null
    return try {
        val a = BigDecimal(match.groupValues[1])
        val op = match.groupValues[2]
        val b = BigDecimal(match.groupValues[3])
        val res = when (op) {
            "+" -> a.add(b, MathContext.DECIMAL64)
            "-" -> a.subtract(b, MathContext.DECIMAL64)
            "*" -> a.multiply(b, MathContext.DECIMAL64)
            "/" -> if (b.compareTo(BigDecimal.ZERO) == 0) return null else a.divide(b, MathContext.DECIMAL64)
            else -> return null
        }
        res.stripTrailingZeros().toPlainString()
    } catch (_: Exception) {
        null
    }
}
