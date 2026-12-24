package com.maros.launcher.ui.apps

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.ImageReader
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.HandlerThread
import android.provider.MediaStore
import android.view.Surface
import android.view.TextureView
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.maros.launcher.ui.components.HomeBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun CameraApp(onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }

    var useFront by remember { mutableStateOf(false) }
    var flashOn by remember { mutableStateOf(false) }
    var showGrid by remember { mutableStateOf(true) }
    var mode by remember { mutableStateOf("PHOTO") }
    var timerSec by remember { mutableIntStateOf(0) }
    var countdown by remember { mutableIntStateOf(0) }
    var flashOverlay by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var showGallery by remember { mutableStateOf(false) }

    val photosDir = remember { File(context.filesDir, "mar_photos").apply { mkdirs() } }
    val photos = remember {
        mutableStateListOf<File>().apply {
            addAll(photosDir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList())
        }
    }

    val controller = remember { Camera2Holder(context) }

    DisposableEffect(Unit) {
        onDispose { controller.close() }
    }

    fun triggerCapture() {
        scope.launch {
            if (timerSec > 0) {
                for (c in timerSec downTo 1) {
                    countdown = c
                    delay(1000L)
                }
                countdown = 0
            }
            flashOverlay = true
            delay(90L)
            flashOverlay = false
            val target = File(photosDir, "MAR_${System.currentTimeMillis()}.jpg")
            controller.capture(
                outputFile = target,
                flash = flashOn,
                onSaved = {
                    photos.add(0, target)
                    Toast.makeText(context, "Photo saved", Toast.LENGTH_SHORT).show()
                },
                onError = {
                    Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    if (showGallery) {
        MiniGalleryOverlay(
            photos = photos,
            onSaveToDevice = { file -> saveToMediaStore(context, file) },
            onDelete = { file ->
                file.delete()
                photos.remove(file)
                if (photos.isEmpty()) showGallery = false
            },
            onClose = { showGallery = false }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Camera viewfinder surface or polished fallback
        if (hasPermission && cameraError == null) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    TextureView(ctx).apply {
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                                controller.open(this@apply, useFront) { err -> cameraError = err }
                            }
                            override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {}
                            override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                                controller.close()
                                return true
                            }
                            override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
                        }
                    }
                },
                update = { tv ->
                    if (tv.isAvailable && controller.currentFront != useFront) {
                        controller.open(tv, useFront) { err -> cameraError = err }
                    }
                }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF0E141D), Color(0xFF1A222E), Color(0xFF080A0F)))),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(54.dp))
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (!hasPermission) "Camera Access Needed" else "Live Camera Unavailable",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = cameraError ?: "Grant permission to use the live viewfinder and capture photos.",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 13.sp
                    )
                    if (!hasPermission) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF14B8A6))
                                .clickable { permLauncher.launch(Manifest.permission.CAMERA) }
                                .padding(horizontal = 20.dp, vertical = 11.dp)
                        ) {
                            Text("Enable Camera", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Rule of thirds grid
        if (showGrid) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Color.White.copy(alpha = 0.22f)
                drawLine(c, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), 1f)
                drawLine(c, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), 1f)
                drawLine(c, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), 1f)
                drawLine(c, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), 1f)
            }
        }

        // Shutter white flash
        AnimatedVisibility(visible = flashOverlay, enter = fadeIn(tween(40)), exit = fadeOut(tween(120))) {
            Box(modifier = Modifier.fillMaxSize().background(Color.White))
        }

        // Countdown display
        if (countdown > 0) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("$countdown", color = Color.White, fontSize = 84.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Top controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .background(Color.Black.copy(alpha = 0.40f))
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (flashOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                contentDescription = "Flash",
                tint = if (flashOn) Color(0xFFF59E0B) else Color.White,
                modifier = Modifier.size(24.dp).clickable { flashOn = !flashOn }
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable { timerSec = when (timerSec) { 0 -> 3; 3 -> 10; else -> 0 } }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(Icons.Rounded.Timer, contentDescription = "Timer", tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (timerSec == 0) "Off" else "${timerSec}s", color = Color.White, fontSize = 12.sp)
            }
            Icon(
                Icons.Rounded.GridOn,
                contentDescription = "Grid",
                tint = if (showGrid) Color(0xFF14B8A6) else Color.White,
                modifier = Modifier.size(22.dp).clickable { showGrid = !showGrid }
            )
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Close",
                tint = Color.White,
                modifier = Modifier.size(24.dp).clickable { onClose() }
            )
        }

        // Bottom controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.62f))
                .padding(top = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("PORTRAIT", "PHOTO", "SQUARE").forEach { m ->
                    val active = mode == m
                    Text(
                        m,
                        color = if (active) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        letterSpacing = 1.sp,
                        modifier = Modifier
                            .padding(horizontal = 14.dp)
                            .clickable { mode = m }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mini gallery preview thumbnail
                val latestBmp = remember(photos.firstOrNull()?.absolutePath) {
                    photos.firstOrNull()?.let { BitmapFactory.decodeFile(it.absolutePath) }
                }
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clickable { if (photos.isNotEmpty()) showGallery = true },
                    contentAlignment = Alignment.Center
                ) {
                    if (latestBmp != null) {
                        Image(
                            bitmap = latestBmp.asImageBitmap(),
                            contentDescription = "Gallery",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
                    }
                }

                // Shutter button
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .border(3.5.dp, Color.White, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(enabled = hasPermission && cameraError == null && countdown == 0) {
                            triggerCapture()
                        }
                )

                // Flip camera
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { useFront = !useFront },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Cameraswitch, contentDescription = "Switch camera", tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            HomeBar(onGoHome = onClose, lightTint = true)
        }
    }
}

@Composable
private fun MiniGalleryOverlay(
    photos: List<File>,
    onSaveToDevice: (File) -> Unit,
    onDelete: (File) -> Unit,
    onClose: () -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    val current = photos.getOrNull(index.coerceIn(0, (photos.size - 1).coerceAtLeast(0)))
    val bmp = remember(current?.absolutePath) { current?.let { BitmapFactory.decodeFile(it.absolutePath) } }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "Captured Photo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(26.dp).clickable { onClose() })
            Text("${index + 1} / ${photos.size}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                current?.let { f ->
                    Icon(Icons.Rounded.SaveAlt, contentDescription = "Save to gallery", tint = Color.White, modifier = Modifier.size(24.dp).clickable { onSaveToDevice(f) })
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = Color(0xFFF87171), modifier = Modifier.size(24.dp).clickable { onDelete(f) })
                }
            }
        }
        if (photos.size > 1) {
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 44.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text("Prev", color = Color.White, modifier = Modifier.clickable { if (index > 0) index-- })
                Text("Next", color = Color.White, modifier = Modifier.clickable { if (index < photos.lastIndex) index++ })
            }
        }
    }
}

private fun saveToMediaStore(context: Context, file: File) {
    runCatching {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, file.name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MarOS115")
            }
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return
        context.contentResolver.openOutputStream(uri)?.use { out ->
            file.inputStream().use { it.copyTo(out) }
        }
        Toast.makeText(context, "Saved to Photos/MarOS115", Toast.LENGTH_SHORT).show()
    }.onFailure {
        Toast.makeText(context, "Unable to export photo", Toast.LENGTH_SHORT).show()
    }
}

private class Camera2Holder(private val context: Context) {
    private var thread: HandlerThread? = null
    private var handler: Handler? = null
    private var device: CameraDevice? = null
    private var session: CameraCaptureSession? = null
    private var reader: ImageReader? = null
    var currentFront: Boolean = false
        private set

    @SuppressLint("MissingPermission")
    fun open(textureView: TextureView, front: Boolean, onError: (String) -> Unit) {
        close()
        currentFront = front
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val targetFacing = if (front) CameraCharacteristics.LENS_FACING_FRONT else CameraCharacteristics.LENS_FACING_BACK
        val cameraId = runCatching {
            manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING) == targetFacing
            } ?: manager.cameraIdList.firstOrNull()
        }.getOrNull()

        if (cameraId == null) {
            onError("No camera sensor detected on this device.")
            return
        }

        val t = HandlerThread("MarCamera2").apply { start() }
        thread = t
        val h = Handler(t.looper)
        handler = h

        val imgReader = ImageReader.newInstance(1280, 960, ImageFormat.JPEG, 2)
        reader = imgReader

        runCatching {
            manager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                override fun onOpened(cam: CameraDevice) {
                    device = cam
                    val st = textureView.surfaceTexture ?: return
                    st.setDefaultBufferSize(1280, 960)
                    val previewSurface = Surface(st)
                    val req = cam.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                        addTarget(previewSurface)
                    }
                    @Suppress("DEPRECATION")
                    cam.createCaptureSession(
                        listOf(previewSurface, imgReader.surface),
                        object : CameraCaptureSession.StateCallback() {
                            override fun onConfigured(s: CameraCaptureSession) {
                                session = s
                                runCatching { s.setRepeatingRequest(req.build(), null, h) }
                            }
                            override fun onConfigureFailed(s: CameraCaptureSession) {
                                onError("Camera preview session failed.")
                            }
                        },
                        h
                    )
                }

                override fun onDisconnected(cam: CameraDevice) {
                    cam.close()
                    device = null
                }

                override fun onError(cam: CameraDevice, error: Int) {
                    cam.close()
                    device = null
                    onError("Camera error ($error).")
                }
            }, h)
        }.onFailure {
            onError("Unable to open camera hardware.")
        }
    }

    fun capture(outputFile: File, flash: Boolean, onSaved: () -> Unit, onError: (String) -> Unit) {
        val cam = device ?: run { onError("Camera not ready"); return }
        val s = session ?: run { onError("Session not ready"); return }
        val r = reader ?: return
        val h = handler ?: return

        r.setOnImageAvailableListener({ ir ->
            val img = ir.acquireLatestImage() ?: return@setOnImageAvailableListener
            runCatching {
                val buf = img.planes[0].buffer
                val bytes = ByteArray(buf.remaining())
                buf.get(bytes)
                outputFile.writeBytes(bytes)
                Handler(context.mainLooper).post { onSaved() }
            }.onFailure {
                Handler(context.mainLooper).post { onError("Save failed") }
            }.also {
                img.close()
            }
        }, h)

        runCatching {
            val req = cam.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE).apply {
                addTarget(r.surface)
                set(CaptureRequest.FLASH_MODE, if (flash) CaptureRequest.FLASH_MODE_TORCH else CaptureRequest.FLASH_MODE_OFF)
            }.build()
            s.capture(req, null, h)
        }.onFailure { onError("Capture failed") }
    }

    fun close() {
        runCatching { session?.close() }
        runCatching { device?.close() }
        runCatching { reader?.close() }
        runCatching { thread?.quitSafely() }
        session = null; device = null; reader = null; thread = null; handler = null
    }
}
