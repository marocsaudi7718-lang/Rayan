package com.maros.launcher.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import com.maros.launcher.model.DeviceTelemetry

object DeviceStatus {

    fun snapshot(context: Context, torchState: Boolean): DeviceTelemetry {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val batteryPct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val net = cm?.activeNetwork
        val caps = net?.let { cm.getNetworkCapabilities(it) }
        val wifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val mobile = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalGb = memInfo.totalMem / 1_073_741_824f
        val usedGb = ((memInfo.totalMem - memInfo.availMem).coerceAtLeast(0L)) / 1_073_741_824f

        val stat = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val sTotal = stat?.let { (it.blockCountLong * it.blockSizeLong) / 1_073_741_824f } ?: 0f
        val sAvail = stat?.let { (it.availableBlocksLong * it.blockSizeLong) / 1_073_741_824f } ?: 0f

        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val volMax = audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 1
        val volCur = audio?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0

        return DeviceTelemetry(
            batteryPercent = batteryPct,
            isCharging = charging,
            wifiConnected = wifi,
            mobileConnected = mobile,
            ramUsedGb = usedGb,
            ramTotalGb = totalGb,
            storageUsedGb = (sTotal - sAvail).coerceAtLeast(0f),
            storageTotalGb = sTotal,
            volumePercent = volCur.toFloat() / volMax.toFloat(),
            isFlashlightOn = torchState
        )
    }

    fun setMediaVolume(context: Context, fraction: Float) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * max).toInt()
        runCatching { audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0) }
    }

    fun setTorch(context: Context, enabled: Boolean): Boolean {
        return try {
            val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = manager.cameraIdList.firstOrNull { id ->
                val chars = manager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                    chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            } ?: return false
            manager.setTorchMode(cameraId, enabled)
            true
        } catch (_: Exception) {
            false
        }
    }
}
