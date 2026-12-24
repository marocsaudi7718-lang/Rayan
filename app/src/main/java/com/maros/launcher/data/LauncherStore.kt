package com.maros.launcher.data

import android.content.Context
import com.maros.launcher.model.AccentPreset
import com.maros.launcher.model.AlarmItem
import com.maros.launcher.model.BookmarkItem
import com.maros.launcher.model.BuiltInApp
import com.maros.launcher.model.CalcHistoryItem
import com.maros.launcher.model.ChatMessage
import com.maros.launcher.model.ChatThread
import com.maros.launcher.model.GridPreset
import com.maros.launcher.model.IconStyle
import com.maros.launcher.model.LauncherSettings
import com.maros.launcher.model.NoteItem
import com.maros.launcher.model.ThemeMode
import com.maros.launcher.model.WallpaperPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class LauncherStore(context: Context) {
    private val prefs = context.getSharedPreferences("mar_os_11_5_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<LauncherSettings> = _settings.asStateFlow()

    private val _notes = MutableStateFlow(loadNotes())
    val notes: StateFlow<List<NoteItem>> = _notes.asStateFlow()

    private val _alarms = MutableStateFlow(loadAlarms())
    val alarms: StateFlow<List<AlarmItem>> = _alarms.asStateFlow()

    private val _worldCities = MutableStateFlow(loadWorldCities())
    val worldCities: StateFlow<List<String>> = _worldCities.asStateFlow()

    private val _threads = MutableStateFlow(loadThreads())
    val threads: StateFlow<List<ChatThread>> = _threads.asStateFlow()

    private val _bookmarks = MutableStateFlow(loadBookmarks())
    val bookmarks: StateFlow<List<BookmarkItem>> = _bookmarks.asStateFlow()

    private val _calcHistory = MutableStateFlow(loadCalcHistory())
    val calcHistory: StateFlow<List<CalcHistoryItem>> = _calcHistory.asStateFlow()

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        saveSettings(next)
    }

    fun resetLayout() {
        updateSettings {
            it.copy(
                grid = GridPreset.GRID_4X5,
                dockIds = listOf(
                    BuiltInApp.MESSAGES.id,
                    BuiltInApp.SAFARI.id,
                    BuiltInApp.CAMERA.id,
                    BuiltInApp.SETTINGS.id
                ),
                customOrder = emptyList(),
                showLabels = true
            )
        }
    }

    fun upsertNote(note: NoteItem) {
        val current = _notes.value.toMutableList()
        val idx = current.indexOfFirst { it.id == note.id }
        if (idx >= 0) current[idx] = note else current.add(0, note)
        _notes.value = current
        saveNotes(current)
    }

    fun deleteNote(id: String) {
        val next = _notes.value.filterNot { it.id == id }
        _notes.value = next
        saveNotes(next)
    }

    fun upsertAlarm(alarm: AlarmItem) {
        val current = _alarms.value.toMutableList()
        val idx = current.indexOfFirst { it.id == alarm.id }
        if (idx >= 0) current[idx] = alarm else current.add(alarm)
        val sorted = current.sortedWith(compareBy({ it.hour }, { it.minute }))
        _alarms.value = sorted
        saveAlarms(sorted)
    }

    fun deleteAlarm(id: String) {
        val next = _alarms.value.filterNot { it.id == id }
        _alarms.value = next
        saveAlarms(next)
    }

    fun toggleWorldCity(zoneId: String) {
        val current = _worldCities.value.toMutableList()
        if (current.contains(zoneId)) current.remove(zoneId) else current.add(zoneId)
        _worldCities.value = current
        prefs.edit().putString("world_cities", JSONArray(current).toString()).apply()
    }

    fun updateThreads(next: List<ChatThread>) {
        _threads.value = next
        saveThreads(next)
    }

    fun addBookmark(item: BookmarkItem) {
        val clean = _bookmarks.value.filterNot { it.url == item.url } + item
        _bookmarks.value = clean
        saveBookmarks(clean)
    }

    fun removeBookmark(url: String) {
        val clean = _bookmarks.value.filterNot { it.url == url }
        _bookmarks.value = clean
        saveBookmarks(clean)
    }

    fun pushCalcHistory(expression: String, result: String) {
        val entry = CalcHistoryItem(expression, result, System.currentTimeMillis())
        val next = (listOf(entry) + _calcHistory.value).take(40)
        _calcHistory.value = next
        saveCalcHistory(next)
    }

    fun clearCalcHistory() {
        _calcHistory.value = emptyList()
        prefs.edit().remove("calc_history").apply()
    }

    private fun loadSettings(): LauncherSettings {
        val raw = prefs.getString("settings", null) ?: return LauncherSettings()
        return try {
            val o = JSONObject(raw)
            val dockArr = o.optJSONArray("dockIds")
            val dock = if (dockArr != null && dockArr.length() > 0) {
                (0 until dockArr.length()).map { dockArr.getString(it) }
            } else LauncherSettings().dockIds
            val ordArr = o.optJSONArray("customOrder")
            val ord = if (ordArr != null) {
                (0 until ordArr.length()).map { ordArr.getString(it) }
            } else emptyList()
            LauncherSettings(
                wallpaper = WallpaperPreset.fromId(o.optString("wallpaper", "oasis")),
                themeMode = runCatching { ThemeMode.valueOf(o.optString("themeMode", "AUTO")) }.getOrDefault(ThemeMode.AUTO),
                accent = AccentPreset.fromId(o.optString("accent", "oasis")),
                iconStyle = runCatching { IconStyle.valueOf(o.optString("iconStyle", "MAR_GLASS")) }.getOrDefault(IconStyle.MAR_GLASS),
                grid = GridPreset.fromId(o.optString("grid", "4x5")),
                showLabels = o.optBoolean("showLabels", true),
                showDynamicPill = o.optBoolean("showDynamicPill", true),
                dockGlassAlpha = o.optDouble("dockGlassAlpha", 0.28).toFloat().coerceIn(0.10f, 0.70f),
                dockIds = dock,
                customOrder = ord
            )
        } catch (_: Exception) {
            LauncherSettings()
        }
    }

    private fun saveSettings(s: LauncherSettings) {
        val o = JSONObject().apply {
            put("wallpaper", s.wallpaper.id)
            put("themeMode", s.themeMode.name)
            put("accent", s.accent.id)
            put("iconStyle", s.iconStyle.name)
            put("grid", s.grid.id)
            put("showLabels", s.showLabels)
            put("showDynamicPill", s.showDynamicPill)
            put("dockGlassAlpha", s.dockGlassAlpha.toDouble())
            put("dockIds", JSONArray(s.dockIds))
            put("customOrder", JSONArray(s.customOrder))
        }
        prefs.edit().putString("settings", o.toString()).apply()
    }

    private fun loadNotes(): List<NoteItem> {
        val raw = prefs.getString("notes", null)
        if (raw == null) {
            val now = System.currentTimeMillis()
            val defaults = listOf(
                NoteItem(
                    id = "welcome-mar-os",
                    title = "Welcome to Mar OS 11.5",
                    body = "• Swipe left/right to move between Today, Home, your installed apps, and App Library.\n• Swipe down on the home screen to open Spotlight search (try typing 24*15).\n• Tap the top-right status icons to open Control Center.\n• Long-press any app to pin it to the dock, reorder it, or view app info.\n• Open Settings to pick Oasis Glass, Atlas Dusk, Pearl Mist, or Titanium Arc wallpapers.",
                    updatedAt = now,
                    isPinned = true,
                    tagColor = "oasis"
                ),
                NoteItem(
                    id = "starter-checklist",
                    title = "Launcher Setup Checklist",
                    body = "☑ Try the Mar OS dynamic pill\n☐ Choose your favorite wallpaper\n☐ Set Mar OS 11.5 as default home app\n☐ Pin your top 4 apps to the dock",
                    updatedAt = now - 3600_000L,
                    isPinned = false,
                    tagColor = "amber"
                )
            )
            saveNotes(defaults)
            return defaults
        }
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                NoteItem(
                    id = o.getString("id"),
                    title = o.optString("title", ""),
                    body = o.optString("body", ""),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                    isPinned = o.optBoolean("isPinned", false),
                    tagColor = o.optString("tagColor", "oasis")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveNotes(items: List<NoteItem>) {
        val arr = JSONArray()
        items.forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("body", n.body)
                put("updatedAt", n.updatedAt)
                put("isPinned", n.isPinned)
                put("tagColor", n.tagColor)
            })
        }
        prefs.edit().putString("notes", arr.toString()).apply()
    }

    private fun loadAlarms(): List<AlarmItem> {
        val raw = prefs.getString("alarms", null)
        if (raw == null) {
            val defaults = listOf(
                AlarmItem("a1", 7, 30, "Morning Focus", true, setOf(1, 2, 3, 4, 5)),
                AlarmItem("a2", 9, 0, "Weekend Coffee", false, setOf(6, 7))
            )
            saveAlarms(defaults)
            return defaults
        }
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val daysArr = o.optJSONArray("repeatDays") ?: JSONArray()
                val days = (0 until daysArr.length()).map { daysArr.getInt(it) }.toSet()
                AlarmItem(
                    id = o.getString("id"),
                    hour = o.optInt("hour", 7),
                    minute = o.optInt("minute", 0),
                    label = o.optString("label", "Alarm"),
                    enabled = o.optBoolean("enabled", true),
                    repeatDays = days
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveAlarms(items: List<AlarmItem>) {
        val arr = JSONArray()
        items.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("hour", a.hour)
                put("minute", a.minute)
                put("label", a.label)
                put("enabled", a.enabled)
                put("repeatDays", JSONArray(a.repeatDays.toList()))
            })
        }
        prefs.edit().putString("alarms", arr.toString()).apply()
    }

    private fun loadWorldCities(): List<String> {
        val raw = prefs.getString("world_cities", null)
        if (raw == null) {
            return listOf("Africa/Casablanca", "Europe/London", "Europe/Paris", "America/New_York", "Asia/Tokyo")
        }
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.getString(it) }
        } catch (_: Exception) {
            listOf("Africa/Casablanca", "Europe/London", "America/New_York")
        }
    }

    private fun loadThreads(): List<ChatThread> {
        val raw = prefs.getString("threads", null)
        if (raw == null) {
            val now = System.currentTimeMillis()
            val defaults = listOf(
                ChatThread(
                    id = "mar-concierge",
                    contactName = "Mar Assistant",
                    handle = "Local Assistant",
                    avatarTag = "M",
                    unread = 1,
                    isAssistant = true,
                    messages = listOf(
                        ChatMessage(
                            id = UUID.randomUUID().toString(),
                            text = "Welcome to Mar OS 11.5 Messages. This inbox keeps local drafts & quick notes — tap the SMS icon in any chat to hand off directly to your carrier SMS app.",
                            isFromMe = false,
                            timestamp = now - 600_000L
                        ),
                        ChatMessage(
                            id = UUID.randomUUID().toString(),
                            text = "Try replying with \"tips\", \"time\", or \"battery\"!",
                            isFromMe = false,
                            timestamp = now - 540_000L
                        )
                    )
                ),
                ChatThread(
                    id = "demo-friend",
                    contactName = "Rayan",
                    handle = "+212 600 000 000",
                    avatarTag = "R",
                    unread = 0,
                    isAssistant = false,
                    messages = listOf(
                        ChatMessage(
                            id = UUID.randomUUID().toString(),
                            text = "Did you test the new Atlas Dusk wallpaper on Mar OS 11.5?",
                            isFromMe = false,
                            timestamp = now - 7_200_000L
                        ),
                        ChatMessage(
                            id = UUID.randomUUID().toString(),
                            text = "Yes, looks super crisp with the frosted dock.",
                            isFromMe = true,
                            timestamp = now - 7_000_000L,
                            reaction = "👍"
                        )
                    )
                )
            )
            saveThreads(defaults)
            return defaults
        }
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val msgsArr = o.optJSONArray("messages") ?: JSONArray()
                val msgs = (0 until msgsArr.length()).map { j ->
                    val m = msgsArr.getJSONObject(j)
                    ChatMessage(
                        id = m.getString("id"),
                        text = m.optString("text", ""),
                        isFromMe = m.optBoolean("isFromMe", false),
                        timestamp = m.optLong("timestamp", System.currentTimeMillis()),
                        reaction = m.optString("reaction").takeIf { it.isNotBlank() }
                    )
                }
                ChatThread(
                    id = o.getString("id"),
                    contactName = o.optString("contactName", ""),
                    handle = o.optString("handle", ""),
                    avatarTag = o.optString("avatarTag", "C"),
                    unread = o.optInt("unread", 0),
                    isAssistant = o.optBoolean("isAssistant", false),
                    messages = msgs
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveThreads(items: List<ChatThread>) {
        val arr = JSONArray()
        items.forEach { t ->
            val msgs = JSONArray()
            t.messages.forEach { m ->
                msgs.put(JSONObject().apply {
                    put("id", m.id)
                    put("text", m.text)
                    put("isFromMe", m.isFromMe)
                    put("timestamp", m.timestamp)
                    if (m.reaction != null) put("reaction", m.reaction)
                })
            }
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("contactName", t.contactName)
                put("handle", t.handle)
                put("avatarTag", t.avatarTag)
                put("unread", t.unread)
                put("isAssistant", t.isAssistant)
                put("messages", msgs)
            })
        }
        prefs.edit().putString("threads", arr.toString()).apply()
    }

    private fun loadBookmarks(): List<BookmarkItem> {
        val raw = prefs.getString("bookmarks", null)
        if (raw == null) {
            return listOf(
                BookmarkItem("DuckDuckGo", "https://duckduckgo.com", "DDG", 0xFFDE5833),
                BookmarkItem("Wikipedia", "https://www.wikipedia.org", "W", 0xFF3366CC),
                BookmarkItem("GitHub", "https://github.com", "GH", 0xFF24292E),
                BookmarkItem("YouTube", "https://m.youtube.com", "YT", 0xFFE53935),
                BookmarkItem("Weather", "https://wttr.in", "WX", 0xFF0EA5E9),
                BookmarkItem("MDN Docs", "https://developer.mozilla.org", "M", 0xFF14B8A6),
                BookmarkItem("BBC News", "https://www.bbc.com/news", "BBC", 0xFF1F2937),
                BookmarkItem("OpenStreetMap", "https://www.openstreetmap.org", "MAP", 0xFF22C55E)
            )
        }
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                BookmarkItem(
                    title = o.getString("title"),
                    url = o.getString("url"),
                    shortCode = o.optString("shortCode", "W"),
                    accentHex = o.optLong("accentHex", 0xFF14B8A6)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveBookmarks(items: List<BookmarkItem>) {
        val arr = JSONArray()
        items.forEach { b ->
            arr.put(JSONObject().apply {
                put("title", b.title)
                put("url", b.url)
                put("shortCode", b.shortCode)
                put("accentHex", b.accentHex)
            })
        }
        prefs.edit().putString("bookmarks", arr.toString()).apply()
    }

    private fun loadCalcHistory(): List<CalcHistoryItem> {
        val raw = prefs.getString("calc_history", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                CalcHistoryItem(
                    expression = o.getString("expression"),
                    result = o.getString("result"),
                    timestamp = o.optLong("timestamp", 0L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveCalcHistory(items: List<CalcHistoryItem>) {
        val arr = JSONArray()
        items.forEach { c ->
            arr.put(JSONObject().apply {
                put("expression", c.expression)
                put("result", c.result)
                put("timestamp", c.timestamp)
            })
        }
        prefs.edit().putString("calc_history", arr.toString()).apply()
    }
}
