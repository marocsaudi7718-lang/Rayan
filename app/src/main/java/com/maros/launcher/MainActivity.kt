package com.maros.launcher

import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.maros.launcher.data.AppRepository
import com.maros.launcher.data.DeviceStatus
import com.maros.launcher.model.ActiveTimerState
import com.maros.launcher.model.BuiltInApp
import com.maros.launcher.model.InstalledApp
import com.maros.launcher.model.ThemeMode
import com.maros.launcher.model.WallpaperPreset
import com.maros.launcher.ui.apps.CalculatorApp
import com.maros.launcher.ui.apps.CameraApp
import com.maros.launcher.ui.apps.ClockApp
import com.maros.launcher.ui.apps.MessagesApp
import com.maros.launcher.ui.apps.NotesApp
import com.maros.launcher.ui.apps.SafariApp
import com.maros.launcher.ui.apps.SettingsApp
import com.maros.launcher.ui.apps.wallpaperDrawable
import com.maros.launcher.ui.components.ControlCenterOverlay
import com.maros.launcher.ui.components.HomePagerView
import com.maros.launcher.ui.components.MarStatusBar
import com.maros.launcher.ui.components.SpotlightSearchOverlay
import com.maros.launcher.ui.theme.MarOsTheme
import kotlinx.coroutines.delay
import java.time.LocalDateTime

class MainActivity : ComponentActivity() {

    private val roleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = (application as MarOsApp).store

        setContent {
            LauncherRoot(
                store = store,
                onRequestDefaultHome = { requestDefaultLauncherRole() },
                onBrightnessChange = { level ->
                    val lp = window.attributes
                    lp.screenBrightness = level.coerceIn(0.08f, 1f)
                    window.attributes = lp
                }
            )
        }
    }

    private fun requestDefaultLauncherRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
                return
            }
        }
        runCatching {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        }.onFailure {
            Toast.makeText(this, "Choose Mar OS 11.5 in Android Default Home settings", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
private fun LauncherRoot(
    store: com.maros.launcher.data.LauncherStore,
    onRequestDefaultHome: () -> Unit,
    onBrightnessChange: (Float) -> Unit
) {
    val context = LocalContext.current
    val settings by store.settings.collectAsState()
    val notes by store.notes.collectAsState()
    val alarms by store.alarms.collectAsState()
    val worldCities by store.worldCities.collectAsState()
    val threads by store.threads.collectAsState()
    val bookmarks by store.bookmarks.collectAsState()
    val calcHistory by store.calcHistory.collectAsState()

    var installedApps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var pkgRefreshKey by remember { mutableStateOf(0) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var torchOn by remember { mutableStateOf(false) }
    var telemetry by remember { mutableStateOf(DeviceStatus.snapshot(context, torchOn)) }
    var brightness by remember { mutableFloatStateOf(0.8f) }

    var activeApp by remember { mutableStateOf<BuiltInApp?>(null) }
    var safariLaunchUrl by remember { mutableStateOf<String?>(null) }
    var showControlCenter by remember { mutableStateOf(false) }
    var showSpotlight by remember { mutableStateOf(false) }
    var timerState by remember { mutableStateOf(ActiveTimerState()) }

    // Load installed apps initially and when packages change
    LaunchedEffect(pkgRefreshKey) {
        installedApps = AppRepository.loadInstalledApps(context)
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                pkgRefreshKey++
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        context.registerReceiver(receiver, filter)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    // Live clock & telemetry heartbeat
    LaunchedEffect(torchOn) {
        while (true) {
            now = LocalDateTime.now()
            telemetry = DeviceStatus.snapshot(context, torchOn)
            delay(2000L)
        }
    }

    // Shared countdown timer synced to Mar Island dynamic pill
    LaunchedEffect(timerState.running) {
        while (timerState.running) {
            delay(1000L)
            val next = timerState.remainingSeconds - 1
            if (next <= 0) {
                timerState = timerState.copy(running = false, remainingSeconds = 0)
                Toast.makeText(context, "Mar OS Timer Finished!", Toast.LENGTH_LONG).show()
            } else {
                timerState = timerState.copy(remainingSeconds = next)
            }
        }
    }

    BackHandler(enabled = true) {
        when {
            showControlCenter -> showControlCenter = false
            showSpotlight -> showSpotlight = false
            activeApp != null -> activeApp = null
            else -> { /* Stay on Home screen like a native Android launcher */ }
        }
    }

    MarOsTheme(
        wallpaper = settings.wallpaper,
        mode = settings.themeMode,
        accent = settings.accent
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background Wallpaper Layer
            val wallRes = wallpaperDrawable(settings.wallpaper)
            if (wallRes != null) {
                Image(
                    painter = painterResource(id = wallRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Gentle scrim for crisp icon/label readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                if (settings.wallpaper.isLight) {
                                    listOf(Color.White.copy(alpha = 0.08f), Color.Transparent, Color.White.copy(alpha = 0.14f))
                                } else {
                                    listOf(Color.Black.copy(alpha = 0.22f), Color.Transparent, Color.Black.copy(alpha = 0.30f))
                                }
                            )
                        )
                )
            } else if (settings.wallpaper == WallpaperPreset.SYSTEM) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.10f)))
            }

            // Launcher Home Surface
            Column(modifier = Modifier.fillMaxSize()) {
                MarStatusBar(
                    time = now.toLocalTime(),
                    telemetry = telemetry,
                    showDynamicPill = settings.showDynamicPill,
                    timerState = timerState,
                    onOpenControlCenter = { showControlCenter = true },
                    onOpenClock = { activeApp = BuiltInApp.CLOCK },
                    onToggleTimer = {
                        if (timerState.remainingSeconds == 0) {
                            timerState = timerState.copy(remainingSeconds = timerState.totalSeconds, running = true)
                        } else {
                            timerState = timerState.copy(running = !timerState.running)
                        }
                    }
                )
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    HomePagerView(
                        now = now,
                        settings = settings,
                        telemetry = telemetry,
                        installedApps = installedApps,
                        notes = notes,
                        worldCities = worldCities,
                        onOpenBuiltIn = {
                            if (it == BuiltInApp.SAFARI) safariLaunchUrl = null
                            activeApp = it
                        },
                        onLaunchInstalled = { AppRepository.launchApp(context, it) },
                        onOpenSearch = { showSpotlight = true },
                        onOpenControlCenter = { showControlCenter = true },
                        onToggleDockPin = { id ->
                            store.updateSettings { s ->
                                val cur = s.dockIds.toMutableList()
                                if (cur.contains(id)) cur.remove(id)
                                else if (cur.size < 4) cur.add(id)
                                else {
                                    cur.removeAt(0)
                                    cur.add(id)
                                }
                                s.copy(dockIds = cur)
                            }
                        },
                        onMoveOrder = { id, delta ->
                            val currentIds = (BuiltInApp.entries.map { it.id } + installedApps.map { it.key })
                            store.updateSettings { s ->
                                val ord = (if (s.customOrder.isEmpty()) currentIds else s.customOrder + currentIds.filterNot { it in s.customOrder }).toMutableList()
                                val i = ord.indexOf(id)
                                if (i >= 0) {
                                    val target = (i + delta).coerceIn(0, ord.lastIndex)
                                    val item = ord.removeAt(i)
                                    ord.add(target, item)
                                }
                                s.copy(customOrder = ord)
                            }
                        },
                        onAppInfo = { AppRepository.openAppInfo(context, it) },
                        onUninstall = { AppRepository.uninstallApp(context, it) }
                    )
                }
            }

            // Built-in App Modal Stage with iOS-style zoom transition
            AnimatedVisibility(
                visible = activeApp != null,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.90f, animationSpec = tween(220)),
                exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.92f, animationSpec = tween(180))
            ) {
                when (activeApp) {
                    BuiltInApp.SETTINGS -> SettingsApp(
                        settings = settings,
                        telemetry = telemetry,
                        onUpdate = { store.updateSettings(it) },
                        onResetLayout = { store.resetLayout() },
                        onRequestDefaultHome = onRequestDefaultHome,
                        onClose = { activeApp = null }
                    )
                    BuiltInApp.CALCULATOR -> CalculatorApp(
                        history = calcHistory,
                        onSaveHistory = { e, r -> store.pushCalcHistory(e, r) },
                        onClearHistory = { store.clearCalcHistory() },
                        onClose = { activeApp = null }
                    )
                    BuiltInApp.NOTES -> NotesApp(
                        notes = notes,
                        onUpsert = { store.upsertNote(it) },
                        onDelete = { store.deleteNote(it) },
                        onClose = { activeApp = null }
                    )
                    BuiltInApp.CLOCK -> ClockApp(
                        alarms = alarms,
                        worldCities = worldCities,
                        timerState = timerState,
                        onUpsertAlarm = { store.upsertAlarm(it) },
                        onDeleteAlarm = { store.deleteAlarm(it) },
                        onToggleCity = { store.toggleWorldCity(it) },
                        onSetTimerTotal = { sec ->
                            timerState = ActiveTimerState(running = false, totalSeconds = sec, remainingSeconds = sec)
                        },
                        onToggleTimer = {
                            if (timerState.remainingSeconds == 0) {
                                timerState = timerState.copy(remainingSeconds = timerState.totalSeconds, running = true)
                            } else {
                                timerState = timerState.copy(running = !timerState.running)
                            }
                        },
                        onResetTimer = {
                            timerState = timerState.copy(running = false, remainingSeconds = timerState.totalSeconds)
                        },
                        onClose = { activeApp = null }
                    )
                    BuiltInApp.MESSAGES -> MessagesApp(
                        threads = threads,
                        telemetry = telemetry,
                        onUpdateThreads = { store.updateThreads(it) },
                        onClose = { activeApp = null }
                    )
                    BuiltInApp.SAFARI -> SafariApp(
                        initialUrl = safariLaunchUrl,
                        bookmarks = bookmarks,
                        onAddBookmark = {
                            store.addBookmark(it)
                            Toast.makeText(context, "Bookmarked ${it.title}", Toast.LENGTH_SHORT).show()
                        },
                        onClose = { activeApp = null }
                    )
                    BuiltInApp.CAMERA -> CameraApp(
                        onClose = { activeApp = null }
                    )
                    null -> Unit
                }
            }

            // Control Center Overlay
            AnimatedVisibility(
                visible = showControlCenter,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(160))
            ) {
                ControlCenterOverlay(
                    telemetry = telemetry,
                    brightness = brightness,
                    onBrightnessChange = {
                        brightness = it
                        onBrightnessChange(it)
                    },
                    onVolumeChange = {
                        DeviceStatus.setMediaVolume(context, it)
                        telemetry = telemetry.copy(volumePercent = it)
                    },
                    onToggleTorch = {
                        val next = !torchOn
                        if (DeviceStatus.setTorch(context, next)) {
                            torchOn = next
                            telemetry = telemetry.copy(isFlashlightOn = next)
                        } else {
                            Toast.makeText(context, "Flashlight unavailable on this device", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onToggleTheme = {
                        val next = when (settings.themeMode) {
                            ThemeMode.DARK -> ThemeMode.LIGHT
                            ThemeMode.LIGHT -> ThemeMode.DARK
                            ThemeMode.AUTO -> if (settings.wallpaper.isLight) ThemeMode.DARK else ThemeMode.LIGHT
                        }
                        store.updateSettings { it.copy(themeMode = next) }
                    },
                    onOpenBuiltIn = {
                        if (it == BuiltInApp.SAFARI) safariLaunchUrl = null
                        activeApp = it
                    },
                    onDismiss = { showControlCenter = false }
                )
            }

            // Spotlight Search Overlay
            AnimatedVisibility(
                visible = showSpotlight,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(150))
            ) {
                SpotlightSearchOverlay(
                    installedApps = installedApps,
                    notes = notes,
                    iconStyle = settings.iconStyle,
                    onOpenBuiltIn = {
                        if (it == BuiltInApp.SAFARI) safariLaunchUrl = null
                        activeApp = it
                    },
                    onLaunchInstalled = { AppRepository.launchApp(context, it) },
                    onSearchWeb = { url ->
                        safariLaunchUrl = url
                        activeApp = BuiltInApp.SAFARI
                    },
                    onDismiss = { showSpotlight = false }
                )
            }
        }
    }
}
