package com.company.employeetracker.network

data class LoginRequest(
    val identifier: String,
    val password: String,
    val role: String = "EMPLOYEE"
)

data class TokenResponse(
    val access_token: String,
    val refresh_token: String,
    val role: String,
    val user_id: Int,
    val name: String
)

data class LocationPoint(
    val client_point_id: String,
    val session_id: Int?,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float?,
    val speed: Float?,
    val bearing: Float?,
    val altitude: Double?,
    val battery_pct: Int?,
    val connectivity_status: String = "ONLINE",
    val permission_status: String = "GRANTED",
    val device_status: String = "TRACKING_ACTIVE",
    val recorded_at: String
)

data class TrackingStartResponse(
    val session_id: Int,
    val status: String
)

data class TrackingStopResponse(
    val status: String
)

data class LocationUpdateResponse(
    val status: String,
    val ack_id: String
)
