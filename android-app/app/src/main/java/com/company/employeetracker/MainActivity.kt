package com.company.employeetracker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.company.employeetracker.network.RetrofitClient
import com.company.employeetracker.network.TokenManager
import com.company.employeetracker.service.LocationForegroundService
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private lateinit var loginButton: Button
    private lateinit var logoutButton: Button
    private lateinit var employeeCodeInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginContainer: android.view.View
    private lateinit var trackingContainer: android.view.View
    
    private var sessionId: Int? = null
    
    private companion object {
        private const val PERMISSION_REQUEST_CODE = 1001
        private val REQUIRED_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION,
                Manifest.permission.FOREGROUND_SERVICE,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION,
                Manifest.permission.FOREGROUND_SERVICE
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        TokenManager.init(this)
        
        statusText = findViewById(R.id.statusText)
        startButton = findViewById(R.id.startButton)
        stopButton = findViewById(R.id.stopButton)
        loginButton = findViewById(R.id.loginButton)
        logoutButton = findViewById(R.id.logoutButton)
        employeeCodeInput = findViewById(R.id.employeeCodeInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginContainer = findViewById(R.id.loginContainer)
        trackingContainer = findViewById(R.id.trackingContainer)
        
        loginButton.setOnClickListener {
            login()
        }
        
        logoutButton.setOnClickListener {
            logout()
        }
        
        startButton.setOnClickListener {
            if (checkPermissions()) {
                startTracking()
            } else {
                requestPermissions()
            }
        }
        
        stopButton.setOnClickListener {
            stopTracking()
        }
        
        checkLoginStatus()
    }
    
    private fun checkLoginStatus() {
        lifecycleScope.launch {
            if (TokenManager.isLoggedIn()) {
                showTrackingUI()
            } else {
                showLoginUI()
            }
        }
    }
    
    private fun showLoginUI() {
        loginContainer.visibility = android.view.View.VISIBLE
        trackingContainer.visibility = android.view.View.GONE
    }
    
    private fun showTrackingUI() {
        loginContainer.visibility = android.view.View.GONE
        trackingContainer.visibility = android.view.View.VISIBLE
        lifecycleScope.launch {
            val userName = TokenManager.getUserName()
            statusText.text = "Welcome, $userName\nStatus: Not Tracking"
        }
    }
    
    private fun login() {
        val employeeCode = employeeCodeInput.text.toString()
        val password = passwordInput.text.toString()
        
        if (employeeCode.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter employee code and password", Toast.LENGTH_SHORT).show()
            return
        }
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.login(
                    com.company.employeetracker.network.LoginRequest(
                        identifier = employeeCode,
                        password = password,
                        role = "EMPLOYEE"
                    )
                )
                
                if (response.isSuccessful && response.body() != null) {
                    val tokenResponse = response.body()!!
                    TokenManager.saveTokens(
                        tokenResponse.access_token,
                        tokenResponse.refresh_token,
                        tokenResponse.user_id.toString(),
                        tokenResponse.name
                    )
                    showTrackingUI()
                    Toast.makeText(this@MainActivity, "Login successful", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity, "Login failed: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Login error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun logout() {
        lifecycleScope.launch {
            TokenManager.clearTokens()
            showLoginUI()
            Toast.makeText(this@MainActivity, "Logged out", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun checkPermissions(): Boolean {
        return REQUIRED_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }
    
    private fun requestPermissions() {
        ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, PERMISSION_REQUEST_CODE)
    }
    
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                startTracking()
            } else {
                Toast.makeText(this, "Permissions required for location tracking", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    private fun startTracking() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.startTracking()
                if (response.isSuccessful && response.body() != null) {
                    sessionId = response.body()!!.session_id
                    val intent = Intent(this@MainActivity, LocationForegroundService::class.java).apply {
                        action = LocationForegroundService.ACTION_START
                        putExtra(LocationForegroundService.EXTRA_SESSION_ID, sessionId ?: 1)
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(intent)
                    } else {
                        startService(intent)
                    }
                    statusText.text = "Tracking Active"
                    Toast.makeText(this@MainActivity, "Location tracking started", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity, "Failed to start tracking", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun stopTracking() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.stopTracking()
                if (response.isSuccessful) {
                    val intent = Intent(this@MainActivity, LocationForegroundService::class.java).apply {
                        action = LocationForegroundService.ACTION_STOP
                    }
                    startService(intent)
                    sessionId = null
                    statusText.text = "Tracking Stopped"
                    Toast.makeText(this@MainActivity, "Location tracking stopped", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
