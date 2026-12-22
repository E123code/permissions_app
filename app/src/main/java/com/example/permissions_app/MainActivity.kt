package com.example.permissions_app
import android.app.AlarmManager
import android.content.Intent
import android.content.res.Configuration
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.permissions_app.databinding.ActivityMainBinding
import java.util.Calendar

class MainActivity : AppCompatActivity() {
    private  lateinit var  binding: ActivityMainBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()

        binding.login.setOnClickListener {
            val conditionsOk = checkConditions()
            val passwordOk = isPasswordCorrect(binding.password.text.toString())

            if (conditionsOk && passwordOk) {
                binding.password.text.clear()
                binding.status.text = ""
                startActivity(Intent(this, WelcomeActivity::class.java))
            } else {
                binding.status.text = getString(R.string.title_denied)
            }
        }

    }

    private fun checkConditions(): Boolean{
        val checks = listOf(
            R.string.cond_rotation to isRotationLocked(),
            R.string.cond_power_save to isPowerSaveOn(),
            R.string.cond_dark to isDarkTheme(),
            R.string.cond_headphones to areHeadphonesConnected(),
            R.string.cond_silent to isSilent(),
            R.string.cond_alarm to isAlarmAtEight()
        )
        val lines = checks.joinToString("\n") { (res, ok) ->
            getString(
                if (ok) R.string.check_passed else R.string.check_failed,
                getString(res)
            )
        }
        binding.conditions.text = getString(R.string.conditions_title) + "\n" + lines
        return checks.all { it.second }
    }

    override fun onResume() {
        super.onResume()
        checkConditions()
    }

    private fun isPasswordCorrect(input: String): Boolean {
        val battery = getSystemService(BatteryManager::class.java)
        val level = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        return input == level.toString()
    }

    private fun isRotationLocked() = Settings.System.getInt(
        contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0
    ) == 0

    private fun isPowerSaveOn() =
        getSystemService(PowerManager::class.java).isPowerSaveMode

    private fun isDarkTheme() =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES

    private fun areHeadphonesConnected(): Boolean {
        val headphoneTypes = setOf(
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
            AudioDeviceInfo.TYPE_WIRED_HEADSET,
            AudioDeviceInfo.TYPE_USB_HEADSET,
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
        )
        return getSystemService(AudioManager::class.java)
            .getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .any { it.type in headphoneTypes }
    }

    private fun isSilent() =
        getSystemService(AudioManager::class.java).ringerMode ==
                AudioManager.RINGER_MODE_SILENT

    private fun isAlarmAtEight(): Boolean {
        val next = getSystemService(AlarmManager::class.java).nextAlarmClock
            ?: return false
        val time = Calendar.getInstance().apply { timeInMillis = next.triggerTime }
        return time.get(Calendar.HOUR_OF_DAY) == 8 && time.get(Calendar.MINUTE) == 0
    }
}