package com.company.employeetracker.service

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.*
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.company.employeetracker.network.LocationPoint
import com.company.employeetracker.network.RetrofitClient
import com.google.android.gms.location.*
import kotlinx.coroutines.*
import java.io.IOException
import java.time.Instant
import java.util.UUID

class LocationForegroundService : Service() {

    private lateinit var fusedClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var activeSessionId: Int? = null

    companion object {
        const val CHANNEL_ID = "employee_tracking_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val EXTRA_SESSION_ID = "EXTRA_SESSION_ID"
    }

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopTracking()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                activeSessionId = intent.getIntExtra(EXTRA_SESSION_ID, -1).takeIf { it > 0 }
                startForeground(NOTIFICATION_ID, buildNotification("Location tracking is active during your shift."))
                beginLocationUpdates()
            }
        }
        return START_STICKY
    }

    private fun beginLocationUpdates() {
        val hasFine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!hasFine) {
            reportStatus("PERMISSION_DENIED")
            return
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 12_000L)
            .setMinUpdateIntervalMillis(10_000L)
            .setMinUpdateDistanceMeters(5f)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                val battery = getBatteryPercentage()
                val gpsEnabled = isGpsEnabled()
                val payload = mapOf(
                    "client_point_id" to UUID.randomUUID().toString(),
                    "session_id" to activeSessionId,
                    "latitude" to loc.latitude,
                    "longitude" to loc.longitude,
                    "accuracy" to loc.accuracy,
                    "speed" to if (loc.hasSpeed()) loc.speed else null,
                    "bearing" to if (loc.hasBearing()) loc.bearing else null,
                    "altitude" to if (loc.hasAltitude()) loc.altitude else null,
                    "battery_pct" to battery,
                    "device_status" to if (gpsEnabled) "TRACKING_ACTIVE" else "GPS_DISABLED",
                    "recorded_at" to Instant.ofEpochMilli(loc.time).toString()
                )
                serviceScope.launch { sendOrQueueLocation(payload) }
            }
        }

        fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
    }

    private fun stopTracking() {
        if (::locationCallback.isInitialized) fusedClient.removeLocationUpdates(locationCallback)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildNotification(text: String): Notification {
        val stopIntent = Intent(this, LocationForegroundService::class.java).apply { action = ACTION_STOP }
        val stopPending = PendingIntent.getService(
            this, 0, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Employee Tracker")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .addAction(0, "Stop Shift Tracking", stopPending)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Shift Location Tracking", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun isGpsEnabled(): Boolean {
        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }

    private fun getBatteryPercentage(): Int {
        val bm = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }

    private suspend fun sendOrQueueLocation(payload: Map<String, Any?>) {
        try {
            val locationPoint = LocationPoint(
                client_point_id = payload["client_point_id"] as String,
                session_id = payload["session_id"] as? Int,
                latitude = payload["latitude"] as Double,
                longitude = payload["longitude"] as Double,
                accuracy = payload["accuracy"] as? Float,
                speed = payload["speed"] as? Float,
                bearing = payload["bearing"] as? Float,
                altitude = payload["altitude"] as? Double,
                battery_pct = payload["battery_pct"] as? Int,
                connectivity_status = "ONLINE",
                permission_status = "GRANTED",
                device_status = payload["device_status"] as? String ?: "TRACKING_ACTIVE",
                recorded_at = payload["recorded_at"] as String
            )
            
            val response = RetrofitClient.apiService.updateLocation(locationPoint)
            if (response.isSuccessful) {
                // Successfully sent
            } else {
                // Queue for later - store in Room database
                queueLocation(locationPoint)
            }
        } catch (e: IOException) {
            // Network error - queue for later
            val locationPoint = LocationPoint(
                client_point_id = payload["client_point_id"] as String,
                session_id = payload["session_id"] as? Int,
                latitude = payload["latitude"] as Double,
                longitude = payload["longitude"] as Double,
                accuracy = payload["accuracy"] as? Float,
                speed = payload["speed"] as? Float,
                bearing = payload["bearing"] as? Float,
                altitude = payload["altitude"] as? Double,
                battery_pct = payload["battery_pct"] as? Int,
                connectivity_status = "OFFLINE",
                permission_status = "GRANTED",
                device_status = payload["device_status"] as? String ?: "TRACKING_ACTIVE",
                recorded_at = payload["recorded_at"] as String
            )
            queueLocation(locationPoint)
        } catch (e: Exception) {
            // Other errors - still try to queue
            val locationPoint = LocationPoint(
                client_point_id = payload["client_point_id"] as String,
                session_id = payload["session_id"] as? Int,
                latitude = payload["latitude"] as Double,
                longitude = payload["longitude"] as Double,
                accuracy = payload["accuracy"] as? Float,
                speed = payload["speed"] as? Float,
                bearing = payload["bearing"] as? Float,
                altitude = payload["altitude"] as? Double,
                battery_pct = payload["battery_pct"] as? Int,
                connectivity_status = "ERROR",
                permission_status = "GRANTED",
                device_status = payload["device_status"] as? String ?: "TRACKING_ACTIVE",
                recorded_at = payload["recorded_at"] as String
            )
            queueLocation(locationPoint)
        }
    }
    
    private suspend fun queueLocation(point: LocationPoint) {
        // Store in Room database for later upload
        // TODO: Implement Room database integration for offline queue
    }

    private fun reportStatus(status: String) {
        // Update persistent notification & notify backend if connected
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
