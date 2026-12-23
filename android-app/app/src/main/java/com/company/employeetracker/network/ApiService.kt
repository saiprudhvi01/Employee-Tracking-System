package com.company.employeetracker.network

import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("/api/device/register")
    suspend fun registerDevice(@Body request: DeviceRegistrationRequest): Response<TokenResponse>

    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<TokenResponse>
    
    @POST("/api/tracking/start")
    suspend fun startTracking(): Response<TrackingStartResponse>

    @POST("/api/device/status")
    suspend fun reportDeviceStatus(@Body request: DeviceStatusUpdate): Response<Map<String, String>>
    
    @POST("/api/tracking/stop")
    suspend fun stopTracking(@Query("reason") reason: String = "SHIFT_END"): Response<TrackingStopResponse>
    
    @POST("/api/location/update")
    suspend fun updateLocation(@Body point: LocationPoint): Response<LocationUpdateResponse>
    
    @POST("/api/location/bulk-upload")
    suspend fun bulkUpload(@Body points: List<LocationPoint>): Response<BulkUploadResponse>
}

data class DeviceRegistrationRequest(val device_id: String, val full_name: String)
data class DeviceStatusUpdate(val device_status: String)

data class BulkUploadResponse(
    val acked_ids: List<String>,
    val count: Int
)
