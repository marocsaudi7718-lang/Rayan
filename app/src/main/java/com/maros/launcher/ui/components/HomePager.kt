package com.maros.launcher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maros.launcher.model.AppCategory
import com.maros.launcher.model.BuiltInApp
import com.maros.launcher.model.DeviceTelemetry
import com.maros.launcher.model.InstalledApp
import com.maros.launcher.model.LauncherSettings
import com.maros.launcher.model.NoteItem
import com.maros.launcher.ui.theme.MarColors
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

sealed interface HomeEntry {
    val id: String
    val label: String

    data class BuiltIn(val app: BuiltInApp) : HomeEntry {
        override val id: String get() = app.id
        override val label: String get() = app.label
    }

    data class External(val app: InstalledApp) : HomeEntry {
        override val id: String get() = app.key
        override val label: String get() = app.label
    }
}

@Composable
fun HomePagerView(
    now: LocalDateTime,
    settings: LauncherSettings,
    telemetry: DeviceTelemetry,
    installedApps: List<InstalledApp>,
    notes: List<NoteItem>,
    worldCities: List<String>,
    onOpenBuiltIn: (BuiltInApp) -> Unit,
    onLaunchInstalled: (InstalledApp) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onToggleDockPin: (String) -> Unit,
    onMoveOrder: (String, Int) -> Unit,
    onAppInfo: (String) -> Unit,
    onUninstall: (String) -> Unit
) {
    val p = MarColors.palette
    var contextTarget by remember { mutableStateOf<HomeEntry?>(null) }

    val allEntries = remember(installedApps, settings.customOrder) {
        val base = BuiltInApp.entries.map { HomeEntry.BuiltIn(it) } +
            installedApps.map { HomeEntry.External(it) }
        if (settings.customOrder.isEmpty()) base
        else {
            val rank = settings.customOrder.withIndex().associate { it.value to it.index }
            base.sortedBy { rank[it.id] ?: Int.MAX_VALUE }
        }
    }

    val dockEntries = remember(settings.dockIds, allEntries) {
        settings.dockIds.mapNotNull { id -> allEntries.firstOrNull { it.id == id } }.take(4)
    }

    val perPage = (settings.grid.columns * settings.grid.rows).coerceAtLeast(16)
    // First home page reserves 2 rows for the smart widget header
    val firstHomeCapacity = (settings.grid.columns * (settings.grid.rows - 2)).coerceAtLeast(8)
    val pagedApps = remember(allEntries, firstHomeCapacity, perPage) {
        if (allEntries.isEmpty()) listOf(emptyList())
        else {
            val pages = mutableListOf<List<HomeEntry>>()
            pages.add(allEntries.take(firstHomeCapacity))
            var idx = firstHomeCapacity
            while (idx < allEntries.size) {
                pages.add(allEntries.subList(idx, (idx + perPage).coerceAtMost(allEntries.size)))
                idx += perPage
            }
            pages
        }
    }

    // Pages: [0 = Today, 1..pagedApps.size = Home grids, last = App Library]
    val totalPages = 1 + pagedApps.size + 1
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { totalPages })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var accumulated = 0f
                detectVerticalDragGestures(
                    onDragStart = { accumulated = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        accumulated += dragAmount
                        if (accumulated > 110f) {
                            accumulated = 0f
                            onOpenSearch()
                        }
                    }
                )
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                when (page) {
                    0 -> TodaySummaryPage(
                        now = now,
                        telemetry = telemetry,
                        pinnedNote = notes.firstOrNull { it.isPinned } ?: notes.firstOrNull(),
                        worldCities = worldCities,
                        onOpenClock = { onOpenBuiltIn(BuiltInApp.CLOCK) },
                        onOpenSettings = { onOpenBuiltIn(BuiltInApp.SETTINGS) },
                        onOpenNotes = { onOpenBuiltIn(BuiltInApp.NOTES) },
                        onOpenControlCenter = onOpenControlCenter
                    )

                    totalPages - 1 -> AppLibraryPage(
                        installedApps = installedApps,
                        iconStyle = settings.iconStyle,
                        accent = p.accent,
                        onOpenBuiltIn = onOpenBuiltIn,
                        onLaunchInstalled = onLaunchInstalled,
                        onLongPress = { contextTarget = it }
                    )

                    else -> {
                        val gridIndex = page - 1
                        val items = pagedApps.getOrElse(gridIndex) { emptyList() }
                        HomeGridPage(
                            isPrimaryHome = gridIndex == 0,
                            now = now,
                            telemetry = telemetry,
                            entries = items,
                            settings = settings,
                            onOpenBuiltIn = onOpenBuiltIn,
                            onLaunchInstalled = onLaunchInstalled,
                            onLongPress = { contextTarget = it }
                        )
                    }
                }
            }

            // Search Pill & Page Dots
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(totalPages) { i ->
                        val active = pagerState.currentPage == i
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 18.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) p.homeText else p.homeText.copy(alpha = 0.34f)
                                )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(p.glassSurface.copy(alpha = 0.55f))
                        .border(0.65.dp, p.glassBorder, CircleShape)
                        .clickable { onOpenSearch() }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", tint = p.homeText.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
                        Text("Search", color = p.homeText.copy(alpha = 0.88f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Floating Frosted Glass Dock
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                val dockColor = if (p.isDark) {
                    Color(0xFF0E141E).copy(alpha = settings.dockGlassAlpha.coerceIn(0.18f, 0.72f) + 0.14f)
                } else {
                    Color.White.copy(alpha = settings.dockGlassAlpha.coerceIn(0.22f, 0.78f) + 0.25f)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(dockColor)
                        .border(0.85.dp, p.glassBorder, RoundedCornerShape(30.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockEntries.forEach { entry ->
                        DockIconSlot(
                            entry = entry,
                            settings = settings,
                            now = now,
                            onClick = {
                                when (entry) {
                                    is HomeEntry.BuiltIn -> onOpenBuiltIn(entry.app)
                                    is HomeEntry.External -> onLaunchInstalled(entry.app)
                                }
                            },
                            onLongPress = { contextTarget = entry }
                        )
                    }
                }
            }
        }

        // Long-Press Context Menu
        contextTarget?.let { target ->
            AppContextOverlay(
                entry = target,
                isPinnedInDock = settings.dockIds.contains(target.id),
                onDismiss = { contextTarget = null },
                onOpen = {
                    contextTarget = null
                    when (target) {
                        is HomeEntry.BuiltIn -> onOpenBuiltIn(target.app)
                        is HomeEntry.External -> onLaunchInstalled(target.app)
                    }
                },
                onToggleDock = {
                    onToggleDockPin(target.id)
                    contextTarget = null
                },
                onMoveEarlier = {
                    onMoveOrder(target.id, -1)
                    contextTarget = null
                },
                onMoveLater = {
                    onMoveOrder(target.id, 1)
                    contextTarget = null
                },
                onInfo = {
                    if (target is HomeEntry.External) onAppInfo(target.app.packageName)
                    contextTarget = null
                },
                onUninstall = {
                    if (target is HomeEntry.External) onUninstall(target.app.packageName)
                    contextTarget = null
                }
            )
        }
    }
}

@Composable
private fun TodaySummaryPage(
    now: LocalDateTime,
    telemetry: DeviceTelemetry,
    pinnedNote: NoteItem?,
    worldCities: List<String>,
    onOpenClock: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenControlCenter: () -> Unit
) {
    val p = MarColors.palette
    val greeting = when (now.hour) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
            Text(
                text = now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())).uppercase(),
                color = p.homeSubtext,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.9.sp
            )
            Text(
                text = greeting,
                color = p.homeText,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp
            )
        }

        WorldClockStripWidget(zones = worldCities, onClick = onOpenClock)
        QuickNoteWidget(note = pinnedNote, onClick = onOpenNotes)
        StorageBarWidget(telemetry = telemetry, onClick = onOpenSettings)

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenControlCenter() },
            shape = RoundedCornerShape(24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("QUICK CONTROLS", color = p.homeSubtext, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    Text("Open Control Center", color = p.homeText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("Battery ${telemetry.batteryPercent}%", color = p.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun HomeGridPage(
    isPrimaryHome: Boolean,
    now: LocalDateTime,
    telemetry: DeviceTelemetry,
    entries: List<HomeEntry>,
    settings: LauncherSettings,
    onOpenBuiltIn: (BuiltInApp) -> Unit,
    onLaunchInstalled: (InstalledApp) -> Unit,
    onLongPress: (HomeEntry) -> Unit
) {
    val cols = settings.grid.columns
    val iconSize = if (cols >= 5) 50.dp else 58.dp
    val rows = remember(entries, cols) { entries.chunked(cols) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isPrimaryHome) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ClockCalendarWidget(
                    now = now,
                    onClick = { onOpenBuiltIn(BuiltInApp.CLOCK) },
                    modifier = Modifier.weight(1f)
                )
                DeviceHealthWidget(
                    telemetry = telemetry,
                    onClick = { onOpenBuiltIn(BuiltInApp.SETTINGS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    rowItems.forEach { entry ->
                        AppGridCell(
                            entry = entry,
                            settings = settings,
                            iconSize = iconSize,
                            now = now,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                when (entry) {
                                    is HomeEntry.BuiltIn -> onOpenBuiltIn(entry.app)
                                    is HomeEntry.External -> onLaunchInstalled(entry.app)
                                }
                            },
                            onLongPress = { onLongPress(entry) }
                        )
                    }
                    repeat((cols - rowItems.size).coerceAtLeast(0)) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppGridCell(
    entry: HomeEntry,
    settings: LauncherSettings,
    iconSize: androidx.compose.ui.unit.Dp,
    now: LocalDateTime,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val p = MarColors.palette
    Column(
        modifier = modifier
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
                onLongClick = onLongPress
            )
            .padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (entry) {
            is HomeEntry.BuiltIn -> BuiltInAppIcon(
                app = entry.app,
                style = settings.iconStyle,
                accent = p.accent,
                size = iconSize,
                currentTime = now.toLocalTime()
            )
            is HomeEntry.External -> InstalledAppIcon(
                app = entry.app,
                style = settings.iconStyle,
                accent = p.accent,
                size = iconSize
            )
        }
        if (settings.showLabels) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = entry.label,
                color = p.homeText,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockIconSlot(
    entry: HomeEntry,
    settings: LauncherSettings,
    now: LocalDateTime,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val p = MarColors.palette
    Box(
        modifier = Modifier.combinedClickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
            onLongClick = onLongPress
        )
    ) {
        when (entry) {
            is HomeEntry.BuiltIn -> BuiltInAppIcon(entry.app, settings.iconStyle, p.accent, 56.dp, now.toLocalTime())
            is HomeEntry.External -> InstalledAppIcon(entry.app, settings.iconStyle, p.accent, 56.dp)
        }
    }
}

@Composable
private fun AppLibraryPage(
    installedApps: List<InstalledApp>,
    iconStyle: com.maros.launcher.model.IconStyle,
    accent: Color,
    onOpenBuiltIn: (BuiltInApp) -> Unit,
    onLaunchInstalled: (InstalledApp) -> Unit,
    onLongPress: (HomeEntry) -> Unit
) {
    val p = MarColors.palette
    var filter by remember { mutableStateOf("") }

    val grouped = remember(installedApps, filter) {
        val q = filter.trim()
        val builtIns = BuiltInApp.entries
            .filter { q.isEmpty() || it.label.contains(q, ignoreCase = true) }
            .map { HomeEntry.BuiltIn(it) }
        val externals = installedApps
            .filter { q.isEmpty() || it.label.contains(q, ignoreCase = true) }
            .groupBy { it.category }

        buildList {
            if (builtIns.isNotEmpty()) add(AppCategory.MAR_SUITE to builtIns)
            externals.entries.sortedBy { it.key.ordinal }.forEach { (cat, list) ->
                add(cat to list.map { HomeEntry.External(it) })
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "App Library",
                color = p.homeText,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = p.homeSubtext, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (filter.isEmpty()) {
                            Text("Filter App Library", color = p.homeSubtext, fontSize = 14.sp)
                        }
                        BasicTextField(
                            value = filter,
                            onValueChange = { filter = it },
                            singleLine = true,
                            textStyle = TextStyle(color = p.homeText, fontSize = 14.sp),
                            cursorBrush = SolidColor(accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (filter.isNotEmpty()) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = p.homeSubtext,
                            modifier = Modifier.size(16.dp).clickable { filter = "" }
                        )
                    }
                }
            }
        }

        items(grouped.size) { index ->
            val (category, items) = grouped[index]
            GlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(category.title, color = p.homeText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("${items.size}", color = p.homeSubtext, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    items.chunked(4).forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            row.forEach { entry ->
                                AppGridCell(
                                    entry = entry,
                                    settings = LauncherSettings(iconStyle = iconStyle, showLabels = true),
                                    iconSize = 50.dp,
                                    now = LocalDateTime.now(),
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        when (entry) {
                                            is HomeEntry.BuiltIn -> onOpenBuiltIn(entry.app)
                                            is HomeEntry.External -> onLaunchInstalled(entry.app)
                                        }
                                    },
                                    onLongPress = { onLongPress(entry) }
                                )
                            }
                            repeat((4 - row.size).coerceAtLeast(0)) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun AppContextOverlay(
    entry: HomeEntry,
    isPinnedInDock: Boolean,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onToggleDock: () -> Unit,
    onMoveEarlier: () -> Unit,
    onMoveLater: () -> Unit,
    onInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.50f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(264.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xEE181F2B))
                .border(0.75.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(24.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { }
                .padding(vertical = 10.dp)
        ) {
            Text(
                text = entry.label,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            ContextMenuRow(Icons.Rounded.OpenInNew, "Open App", Color.White, onOpen)
            ContextMenuRow(Icons.Rounded.Dock, if (isPinnedInDock) "Remove from Dock" else "Pin to Dock", Color.White, onToggleDock)
            ContextMenuRow(Icons.Rounded.ArrowBack, "Move Earlier", Color.White, onMoveEarlier)
            ContextMenuRow(Icons.Rounded.ArrowForward, "Move Later", Color.White, onMoveLater)
            if (entry is HomeEntry.External) {
                ContextMenuRow(Icons.Rounded.Info, "App Info", Color.White, onInfo)
                ContextMenuRow(Icons.Rounded.DeleteOutline, "Uninstall", Color(0xFFF87171), onUninstall)
            }
        }
    }
}

@Composable
private fun ContextMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = tint, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Icon(icon, contentDescription = null, tint = tint.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
    }
}
