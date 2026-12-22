package com.example.permissions_app.utilities

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.BatteryManager
import android.provider.CalendarContract
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat
import java.util.Calendar

class ConditionChecker(private val context: Context) {

    private val battery = context.getSystemService(BatteryManager::class.java)
    private val audio = context.getSystemService(AudioManager::class.java)

    private fun batteryLevel() =
        battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)

    fun isPasswordCorrect(input: String) = input == batteryLevel().toString()

    fun isRotationLocked() = Settings.System.getInt(
        context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0
    ) == 0


    fun isDarkTheme() =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES

    fun areHeadphonesConnected(): Boolean {
        val headphoneTypes = setOf(
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
            AudioDeviceInfo.TYPE_WIRED_HEADSET,
            AudioDeviceInfo.TYPE_USB_HEADSET,
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
        )
        return audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .any { it.type in headphoneTypes }
    }

    fun isSilent() = audio.ringerMode == AudioManager.RINGER_MODE_SILENT

    fun hasEventToday(): Boolean {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR)
            != PackageManager.PERMISSION_GRANTED) return false

        val start = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = start + 24 * 60 * 60 * 1000

        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon().apply {
            ContentUris.appendId(this, start)
            ContentUris.appendId(this, end)
        }.build()

        context.contentResolver.query(
            uri, arrayOf(CalendarContract.Instances.TITLE), null, null, null
        )?.use { return it.count > 0 }
        return false
    }
    fun logConditions(typed: String) {
        val tag = "CONDITIONS"
        Log.d(tag, "Battery level: ${batteryLevel()}%  (typed: '$typed')")
        Log.d(tag, "Auto-rotate locked: ${isRotationLocked()}")
        Log.d(tag, "Dark theme: ${isDarkTheme()}")
        Log.d(tag, "Audio outputs: " + audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .joinToString { "${it.productName} (type ${it.type})" })
        Log.d(tag, "Ringer mode: ${audio.ringerMode}  (0 = silent, 1 = vibrate, 2 = normal)")
        Log.d(tag, "------------------------------")
    }
}