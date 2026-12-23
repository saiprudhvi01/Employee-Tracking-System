package com.company.employeetracker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.net.Uri
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.company.employeetracker.network.DeviceRegistrationRequest
import com.company.employeetracker.network.RetrofitClient
import com.company.employeetracker.network.TokenManager
import com.company.employeetracker.service.LocationForegroundService
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView
    private lateinit var startButton: Button
    private lateinit var employeeNameInput: EditText
    private var pendingStart = false

    private companion object {
        private const val PERMISSION_REQUEST_CODE = 1001
        private val FOREGROUND_PERMISSIONS = buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
        }.toTypedArray()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        TokenManager.init(this)
        statusText = findViewById(R.id.statusText)
        startButton = findViewById(R.id.startButton)
        employeeNameInput = findViewById(R.id.employeeNameInput)
        startButton.setOnClickListener {
            pendingStart = true
            continuePermissionFlow()
        }
        lifecycleScope.launch {
            if (TokenManager.isLoggedIn()) {
                employeeNameInput.setText(TokenManager.getUserName().orEmpty())
                statusText.text = "Location sharing is enabled. Tracking runs while permission remains granted."
                startButton.text = "Resume tracking"
            }
        }
    }

    private fun checkPermissions(): Boolean = foregroundPermissionsGranted() && backgroundPermissionGranted()

    private fun foregroundPermissionsGranted(): Boolean = FOREGROUND_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }

    private fun backgroundPermissionGranted(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun continuePermissionFlow() {
        if (!foregroundPermissionsGranted()) {
            ActivityCompat.requestPermissions(this, FOREGROUND_PERMISSIONS, PERMISSION_REQUEST_CODE)
            return
        }
        if (!backgroundPermissionGranted()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Toast.makeText(this, "Set Location access to Allow all the time to keep sharing in the background", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            } else {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION), PERMISSION_REQUEST_CODE)
            }
            return
        }
        pendingStart = false
        startTracking()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (foregroundPermissionsGranted() && permissions.contains(Manifest.permission.ACCESS_BACKGROUND_LOCATION) && !backgroundPermissionGranted()) {
                pendingStart = false
                Toast.makeText(this, "Allow all the time location access to enable background sharing", Toast.LENGTH_LONG).show()
            } else if (foregroundPermissionsGranted()) continuePermissionFlow()
            else {
                pendingStart = false
                Toast.makeText(this, "Location and notification permissions are needed for continuous sharing", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (pendingStart && checkPermissions()) {
            pendingStart = false
            startTracking()
        }
    }

    private fun startTracking() {
        lifecycleScope.launch {
            try {
                val fullName = employeeNameInput.text.toString().trim()
                if (fullName.isBlank()) error("Enter the employee name")
                val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
                    ?: error("Could not identify this device")
                val registration = RetrofitClient.apiService.registerDevice(
                    DeviceRegistrationRequest(deviceId, fullName)
                )
                if (!registration.isSuccessful || registration.body() == null) {
                    error("Device registration failed (${registration.code()})")
                }
                val user = registration.body()!!
                TokenManager.saveTokens(user.access_token, user.refresh_token, user.user_id.toString(), user.name)

                val response = RetrofitClient.apiService.startTracking()
                if (!response.isSuccessful || response.body() == null) error("Could not start tracking (${response.code()})")
                val intent = Intent(this@MainActivity, LocationForegroundService::class.java).apply {
                    action = LocationForegroundService.ACTION_START
                    putExtra(LocationForegroundService.EXTRA_SESSION_ID, response.body()!!.session_id)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
                statusText.text = "Location sharing is active. The ongoing Android notification shows when tracking is running."
                startButton.text = "Save name / tracking active"
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Tracking could not start: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
