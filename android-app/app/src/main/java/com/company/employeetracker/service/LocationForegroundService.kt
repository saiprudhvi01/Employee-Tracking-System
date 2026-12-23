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
import com.company.employeetracker.network.DeviceStatusUpdate
import com.company.employeetracker.network.TokenManager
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
    private var updatesRequested = false
    private var statusMonitorJob: Job? = null
    private var lastReportedDeviceStatus: String? = null

    companion object {
        const val CHANNEL_ID = "employee_tracking_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "ACTION_START"
        const val EXTRA_SESSION_ID = "EXTRA_SESSION_ID"
        const val ACTION_LOCATION_UPDATE = "com.company.employeetracker.LOCATION_UPDATE"
    }

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)
        TokenManager.init(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_START || intent == null) {
            val suppliedSessionId = intent?.getIntExtra(EXTRA_SESSION_ID, -1) ?: -1
            activeSessionId = suppliedSessionId.takeIf { it > 0 }
                ?: getSharedPreferences("tracking_state", Context.MODE_PRIVATE).getInt("session_id", -1).takeIf { it > 0 }
            if (suppliedSessionId > 0) {
                getSharedPreferences("tracking_state", Context.MODE_PRIVATE).edit()
                    .putInt("session_id", suppliedSessionId).putBoolean("active", true).apply()
            }
            startForeground(NOTIFICATION_ID, buildNotification("Location sharing is active. Android shows this notification while tracking."))
            serviceScope.launch {
                TokenManager.refreshCachedToken()
                beginLocationUpdates()
                startStatusMonitor()
            }
        }
        return START_STICKY
    }

    private fun beginLocationUpdates() {
        if (updatesRequested) return
        val hasFine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!hasFine) {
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
                val fixIntent = Intent(ACTION_LOCATION_UPDATE).apply {
                    setPackage(packageName)
                    putExtra("latitude", loc.latitude)
                    putExtra("longitude", loc.longitude)
                    putExtra("accuracy", loc.accuracy)
                    putExtra("time", loc.time)
                }
                getSharedPreferences("tracking_state", Context.MODE_PRIVATE).edit()
                    .putLong("last_latitude_bits", java.lang.Double.doubleToRawLongBits(loc.latitude))
                    .putLong("last_longitude_bits", java.lang.Double.doubleToRawLongBits(loc.longitude))
                    .putFloat("last_accuracy", loc.accuracy)
                    .putLong("last_fix_time", loc.time)
                    .apply()
                sendBroadcast(fixIntent)
                serviceScope.launch { sendOrQueueLocation(payload) }
            }
        }

        fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
        updatesRequested = true
    }

    private fun buildNotification(text: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Employee Tracker")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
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

    private fun startStatusMonitor() {
        statusMonitorJob?.cancel()
        statusMonitorJob = serviceScope.launch {
            while (isActive) {
                val hasFine = ContextCompat.checkSelfPermission(
                    this@LocationForegroundService,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED
                val status = when {
                    !hasFine -> "PERMISSION_DENIED"
                    !isGpsEnabled() -> "GPS_DISABLED"
                    else -> "TRACKING_ACTIVE"
                }
                if (status != lastReportedDeviceStatus) {
                    try {
                        val response = RetrofitClient.apiService.reportDeviceStatus(DeviceStatusUpdate(status))
                        if (response.isSuccessful) {
                            lastReportedDeviceStatus = status
                            val message = when (status) {
                                "GPS_DISABLED" -> "Location is off on this device. Turn on GPS to resume sharing."
                                "PERMISSION_DENIED" -> "Location permission was removed. Sharing is paused."
                                else -> "Location sharing is active. Android shows this notification while tracking."
                            }
                            getSystemService(NotificationManager::class.java)
                                .notify(NOTIFICATION_ID, buildNotification(message))
                        }
                    } catch (_: Exception) {
                        // Retry the current status on the next monitoring interval.
                    }
                }
                delay(15_000L)
            }
        }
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

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        if (::locationCallback.isInitialized) fusedClient.removeLocationUpdates(locationCallback)
        serviceScope.cancel()
        super.onDestroy()
    }
}
