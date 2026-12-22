package com.example.permissions_app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.permissions_app.databinding.ActivityMainBinding
import com.example.permissions_app.utilities.ConditionChecker


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var checker: ConditionChecker

    private val calendarPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            updateConditions()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        checker = ConditionChecker(this)

        binding.login.setOnClickListener {
            val typed = binding.password.text.toString()
            checker.logConditions(typed)

            val conditionsOk = updateConditions()
            val passwordOk = checker.isPasswordCorrect(typed)

            if (conditionsOk && passwordOk) {
                binding.password.text.clear()
                binding.status.text = ""
                startActivity(Intent(this, WelcomeActivity::class.java))
            } else {
                binding.status.text = getString(R.string.title_denied)
            }
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR)
            != PackageManager.PERMISSION_GRANTED) {
            calendarPermission.launch(Manifest.permission.READ_CALENDAR)
        }


    }

    override fun onResume() {
        super.onResume()
        checker.logConditions(binding.password.text.toString())
        updateConditions()
    }

    // Shows the conditions list and returns true if all of them pass
    private fun updateConditions(): Boolean {
        val checks = listOf(
            R.string.cond_rotation to checker.isRotationLocked(),
            R.string.cond_dark to checker.isDarkTheme(),
            R.string.cond_headphones to checker.areHeadphonesConnected(),
            R.string.cond_silent to checker.isSilent(),
            R.string.cond_event to checker.hasEventToday()
        )
        val lines = checks.joinToString("\n") { (nameRes, ok) ->
            getString(if (ok) R.string.check_passed else R.string.check_failed, getString(nameRes))
        }
        binding.conditions.text = getString(R.string.conditions_title) + "\n" + lines
        return checks.all { it.second }
    }
}