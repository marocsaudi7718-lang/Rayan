package com.maros.launcher.ui.apps

import android.content.Intent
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maros.launcher.model.NoteItem
import com.maros.launcher.ui.components.AppTopBar
import com.maros.launcher.ui.components.HomeBar
import com.maros.launcher.ui.components.SectionHeader
import com.maros.launcher.ui.theme.MarColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun NotesApp(
    notes: List<NoteItem>,
    onUpsert: (NoteItem) -> Unit,
    onDelete: (String) -> Unit,
    onClose: () -> Unit
) {
    val p = MarColors.palette
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }

    val activeNote = notes.firstOrNull { it.id == editingId }

    if (activeNote != null) {
        var title by remember(activeNote.id) { mutableStateOf(activeNote.title) }
        var body by remember(activeNote.id) { mutableStateOf(activeNote.body) }
        var pinned by remember(activeNote.id) { mutableStateOf(activeNote.isPinned) }

        fun saveBack() {
            onUpsert(
                activeNote.copy(
                    title = title,
                    body = body,
                    isPinned = pinned,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(p.appBackground)
        ) {
            AppTopBar(
                title = "Note",
                subtitle = "${body.split(Regex("\\s+")).count { it.isNotBlank() }} words",
                onBack = {
                    saveBack()
                    editingId = null
                },
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconActionBtn(Icons.Rounded.CheckBox, "Add checklist") {
                            body = if (body.isEmpty() || body.endsWith("\n")) "${body}☐ " else "$body\n☐ "
                            saveBack()
                        }
                        IconActionBtn(
                            Icons.Rounded.PushPin,
                            "Pin",
                            active = pinned
                        ) {
                            pinned = !pinned
                            saveBack()
                        }
                        IconActionBtn(Icons.Rounded.Share, "Share") {
                            saveBack()
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, title)
                                putExtra(Intent.EXTRA_TEXT, "$title\n\n$body".trim())
                            }
                            runCatching { context.startActivity(Intent.createChooser(share, "Share Note")) }
                        }
                        IconActionBtn(Icons.Rounded.DeleteOutline, "Delete", tint = p.danger) {
                            onDelete(activeNote.id)
                            editingId = null
                        }
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (title.isEmpty()) {
                        Text("Title", color = p.textMuted, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    BasicTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            saveBack()
                        },
                        textStyle = TextStyle(color = p.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold),
                        cursorBrush = SolidColor(p.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Updated ${formatTime(activeNote.updatedAt)}",
                    color = p.textMuted,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    if (body.isEmpty()) {
                        Text("Start writing or tap the checklist icon…", color = p.textMuted, fontSize = 16.sp)
                    }
                    BasicTextField(
                        value = body,
                        onValueChange = {
                            body = it
                            saveBack()
                        },
                        textStyle = TextStyle(color = p.textPrimary, fontSize = 16.sp, lineHeight = 24.sp),
                        cursorBrush = SolidColor(p.accent),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            HomeBar(onGoHome = {
                saveBack()
                onClose()
            })
        }
        return
    }

    val filtered = remember(notes, search) {
        val q = search.trim()
        notes.filter {
            q.isEmpty() || it.title.contains(q, ignoreCase = true) || it.body.contains(q, ignoreCase = true)
        }.sortedByDescending { it.updatedAt }
    }
    val pinnedNotes = filtered.filter { it.isPinned }
    val otherNotes = filtered.filterNot { it.isPinned }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.appBackground)
    ) {
        AppTopBar(
            title = "Notes",
            subtitle = "${notes.size} notes",
            onBack = onClose,
            trailing = {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(p.accent)
                        .clickable {
                            val newNote = NoteItem(
                                id = UUID.randomUUID().toString(),
                                title = "",
                                body = "",
                                updatedAt = System.currentTimeMillis()
                            )
                            onUpsert(newNote)
                            editingId = newNote.id
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New note", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(p.cardBackground)
                .border(0.75.dp, p.divider, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = p.textMuted, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (search.isEmpty()) Text("Search notes", color = p.textMuted, fontSize = 14.sp)
                BasicTextField(
                    value = search,
                    onValueChange = { search = it },
                    singleLine = true,
                    textStyle = TextStyle(color = p.textPrimary, fontSize = 14.sp),
                    cursorBrush = SolidColor(p.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            if (pinnedNotes.isNotEmpty()) {
                item { SectionHeader("Pinned") }
                items(pinnedNotes, key = { it.id }) { note ->
                    NoteRowCard(note, onClick = { editingId = note.id }, onDelete = { onDelete(note.id) })
                }
            }
            if (otherNotes.isNotEmpty()) {
                item { SectionHeader("Notes") }
                items(otherNotes, key = { it.id }) { note ->
                    NoteRowCard(note, onClick = { editingId = note.id }, onDelete = { onDelete(note.id) })
                }
            }
            if (filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No matching notes. Tap + to create one.", color = p.textMuted, fontSize = 14.sp)
                    }
                }
            }
        }

        HomeBar(onGoHome = onClose)
    }
}

@Composable
private fun NoteRowCard(note: NoteItem, onClick: () -> Unit, onDelete: () -> Unit) {
    val p = MarColors.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(p.cardBackground)
            .border(0.75.dp, p.divider, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (note.isPinned) {
                    Icon(Icons.Rounded.PushPin, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    note.title.ifBlank { "Untitled Note" },
                    color = p.textPrimary,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                note.body.lineSequence().firstOrNull()?.take(100) ?: "Empty note",
                color = p.textSecondary,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(formatTime(note.updatedAt), color = p.textMuted, fontSize = 11.5.sp)
        }
        Icon(
            Icons.Rounded.DeleteOutline,
            contentDescription = "Delete",
            tint = p.textMuted,
            modifier = Modifier
                .size(20.dp)
                .clickable { onDelete() }
        )
    }
}

@Composable
private fun IconActionBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    active: Boolean = false,
    tint: Color? = null,
    onClick: () -> Unit
) {
    val p = MarColors.palette
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (active) p.accent else p.cardElevated)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = desc,
            tint = tint ?: if (active) Color.White else p.textPrimary,
            modifier = Modifier.size(18.dp)
        )
    }
}

private fun formatTime(millis: Long): String =
    SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(millis))
