package com.maros.launcher.ui.apps

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maros.launcher.model.ChatMessage
import com.maros.launcher.model.ChatThread
import com.maros.launcher.model.DeviceTelemetry
import com.maros.launcher.ui.components.AppTopBar
import com.maros.launcher.ui.components.HomeBar
import com.maros.launcher.ui.theme.MarColors
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun MessagesApp(
    threads: List<ChatThread>,
    telemetry: DeviceTelemetry,
    onUpdateThreads: (List<ChatThread>) -> Unit,
    onClose: () -> Unit
) {
    val p = MarColors.palette
    val context = LocalContext.current
    var activeThreadId by remember { mutableStateOf<String?>(null) }
    var showCompose by remember { mutableStateOf(false) }

    val activeThread = threads.firstOrNull { it.id == activeThreadId }

    if (activeThread != null) {
        var draft by remember(activeThread.id) { mutableStateOf("") }
        var reactTargetId by remember { mutableStateOf<String?>(null) }
        val listState = rememberLazyListState()

        LaunchedEffect(activeThread.messages.size) {
            if (activeThread.messages.isNotEmpty()) {
                listState.animateScrollToItem(activeThread.messages.lastIndex)
            }
        }

        fun sendMessage() {
            val text = draft.trim()
            if (text.isEmpty()) return
            val now = System.currentTimeMillis()
            val newMsg = ChatMessage(UUID.randomUUID().toString(), text, true, now)
            val reply = if (activeThread.isAssistant) {
                ChatMessage(UUID.randomUUID().toString(), assistantReply(text, telemetry), false, now + 200L)
            } else null

            val updated = threads.map { t ->
                if (t.id == activeThread.id) {
                    t.copy(
                        unread = 0,
                        messages = t.messages + listOfNotNull(newMsg, reply)
                    )
                } else t
            }
            onUpdateThreads(updated)
            draft = ""
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(p.appBackground)
                .imePadding()
        ) {
            AppTopBar(
                title = activeThread.contactName,
                subtitle = activeThread.handle,
                onBack = { activeThreadId = null },
                trailing = {
                    if (!activeThread.isAssistant) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(p.cardElevated)
                                .clickable {
                                    val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("smsto:${Uri.encode(activeThread.handle)}")
                                        putExtra("sms_body", draft)
                                    }
                                    runCatching { context.startActivity(smsIntent) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Sms, contentDescription = "Open system SMS", tint = p.accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(activeThread.messages, key = { it.id }) { msg ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (msg.isFromMe) Alignment.End else Alignment.Start
                    ) {
                        Box {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 280.dp)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = if (msg.isFromMe) 20.dp else 6.dp,
                                            bottomEnd = if (msg.isFromMe) 6.dp else 20.dp
                                        )
                                    )
                                    .background(if (msg.isFromMe) p.accent else p.cardBackground)
                                    .border(
                                        width = if (msg.isFromMe) 0.dp else 0.75.dp,
                                        color = if (msg.isFromMe) Color.Transparent else p.divider,
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { reactTargetId = if (reactTargetId == msg.id) null else msg.id }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    color = if (msg.isFromMe) Color.White else p.textPrimary,
                                    fontSize = 14.5.sp,
                                    lineHeight = 20.sp
                                )
                            }
                            if (msg.reaction != null) {
                                Text(
                                    text = msg.reaction,
                                    fontSize = 13.sp,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(p.cardElevated)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }

                        if (reactTargetId == msg.id) {
                            Row(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clip(CircleShape)
                                    .background(p.cardElevated)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("👍", "❤️", "😂", "✨").forEach { emoji ->
                                    Text(
                                        text = emoji,
                                        fontSize = 16.sp,
                                        modifier = Modifier.clickable {
                                            onUpdateThreads(threads.map { t ->
                                                if (t.id == activeThread.id) {
                                                    t.copy(messages = t.messages.map { m ->
                                                        if (m.id == msg.id) m.copy(reaction = emoji) else m
                                                    })
                                                } else t
                                            })
                                            reactTargetId = null
                                        }
                                    )
                                }
                            }
                        }
                        Text(
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestamp)),
                            color = p.textMuted,
                            fontSize = 10.5.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Input bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(p.cardBackground)
                        .border(0.75.dp, p.divider, RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    if (draft.isEmpty()) Text("Message", color = p.textMuted, fontSize = 15.sp)
                    BasicTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        textStyle = TextStyle(color = p.textPrimary, fontSize = 15.sp),
                        cursorBrush = SolidColor(p.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (draft.isNotBlank()) p.accent else p.cardElevated)
                        .clickable { sendMessage() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Send,
                        contentDescription = "Send",
                        tint = if (draft.isNotBlank()) Color.White else p.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            HomeBar(onGoHome = onClose)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.appBackground)
    ) {
        AppTopBar(
            title = "Messages",
            subtitle = "Local threads & SMS handoff",
            onBack = onClose,
            trailing = {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(p.accent)
                        .clickable { showCompose = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New message", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(threads, key = { it.id }) { thread ->
                val last = thread.messages.lastOrNull()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(p.cardBackground)
                        .border(0.75.dp, p.divider, RoundedCornerShape(20.dp))
                        .clickable {
                            onUpdateThreads(threads.map { if (it.id == thread.id) it.copy(unread = 0) else it })
                            activeThreadId = thread.id
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(if (thread.isAssistant) p.accent else p.cardElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            thread.avatarTag.take(1).uppercase(),
                            color = if (thread.isAssistant) Color.White else p.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(thread.contactName, color = p.textPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold)
                            if (last != null) {
                                Text(
                                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(last.timestamp)),
                                    color = p.textMuted,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                last?.text ?: "No messages yet",
                                color = p.textSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (thread.unread > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(p.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${thread.unread}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
        HomeBar(onGoHome = onClose)
    }

    if (showCompose) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCompose = false },
            title = { Text("New Conversation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Contact name") })
                    OutlinedTextField(phone, { phone = it }, label = { Text("Phone or handle") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val cleanName = name.ifBlank { "New Contact" }
                    val newThread = ChatThread(
                        id = UUID.randomUUID().toString(),
                        contactName = cleanName,
                        handle = phone.ifBlank { "Local Draft" },
                        avatarTag = cleanName.first().uppercase(),
                        unread = 0,
                        isAssistant = false,
                        messages = emptyList()
                    )
                    onUpdateThreads(listOf(newThread) + threads)
                    activeThreadId = newThread.id
                    showCompose = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCompose = false }) { Text("Cancel") } }
        )
    }
}

private fun assistantReply(input: String, telemetry: DeviceTelemetry): String {
    val q = input.lowercase()
    return when {
        q.contains("tip") -> "Tip: Swipe down on the home screen for Spotlight Search — try typing 125*8 right in the search bar!"
        q.contains("time") -> "The current time is ${LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))}."
        q.contains("bat") -> "Your battery is at ${telemetry.batteryPercent}%${if (telemetry.isCharging) " and charging." else "."}"
        q.contains("wall") -> "Open Settings → Wallpaper Studio to switch between Oasis Glass, Atlas Dusk, Pearl Mist, Titanium Arc, or your device wallpaper."
        q.contains("hi") || q.contains("hello") -> "Hey! Welcome to Mar OS 11.5. Ask for \"tips\", \"time\", \"battery\", or \"wallpaper\"."
        else -> "Got it! Note saved in this local thread. Try \"tips\", \"time\", or \"battery\" for quick status info."
    }
}
