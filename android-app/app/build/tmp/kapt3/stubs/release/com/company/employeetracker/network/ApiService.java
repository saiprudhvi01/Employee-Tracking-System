package com.company.employeetracker.network;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000^\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\bf\u0018\u00002\u00020\u0001J$\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\u000e\b\u0001\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006H\u00a7@\u00a2\u0006\u0002\u0010\bJ\u001e\u0010\t\u001a\b\u0012\u0004\u0012\u00020\n0\u00032\b\b\u0001\u0010\u000b\u001a\u00020\fH\u00a7@\u00a2\u0006\u0002\u0010\rJ\u001e\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\n0\u00032\b\b\u0001\u0010\u000b\u001a\u00020\u000fH\u00a7@\u00a2\u0006\u0002\u0010\u0010J*\u0010\u0011\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020\u00130\u00120\u00032\b\b\u0001\u0010\u000b\u001a\u00020\u0014H\u00a7@\u00a2\u0006\u0002\u0010\u0015J\u0014\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00170\u0003H\u00a7@\u00a2\u0006\u0002\u0010\u0018J\u001e\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u001a0\u00032\b\b\u0003\u0010\u001b\u001a\u00020\u0013H\u00a7@\u00a2\u0006\u0002\u0010\u001cJ\u001e\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u001e0\u00032\b\b\u0001\u0010\u001f\u001a\u00020\u0007H\u00a7@\u00a2\u0006\u0002\u0010 \u00a8\u0006!"}, d2 = {"Lcom/company/employeetracker/network/ApiService;", "", "bulkUpload", "Lretrofit2/Response;", "Lcom/company/employeetracker/network/BulkUploadResponse;", "points", "", "Lcom/company/employeetracker/network/LocationPoint;", "(Ljava/util/List;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "login", "Lcom/company/employeetracker/network/TokenResponse;", "request", "Lcom/company/employeetracker/network/LoginRequest;", "(Lcom/company/employeetracker/network/LoginRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "registerDevice", "Lcom/company/employeetracker/network/DeviceRegistrationRequest;", "(Lcom/company/employeetracker/network/DeviceRegistrationRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "reportDeviceStatus", "", "", "Lcom/company/employeetracker/network/DeviceStatusUpdate;", "(Lcom/company/employeetracker/network/DeviceStatusUpdate;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "startTracking", "Lcom/company/employeetracker/network/TrackingStartResponse;", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "stopTracking", "Lcom/company/employeetracker/network/TrackingStopResponse;", "reason", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "updateLocation", "Lcom/company/employeetracker/network/LocationUpdateResponse;", "point", "(Lcom/company/employeetracker/network/LocationPoint;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_release"})
public abstract interface ApiService {
    
    @retrofit2.http.POST(value = "/api/device/register")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object registerDevice(@retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.company.employeetracker.network.DeviceRegistrationRequest request, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.company.employeetracker.network.TokenResponse>> $completion);
    
    @retrofit2.http.POST(value = "/api/auth/login")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object login(@retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.company.employeetracker.network.LoginRequest request, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.company.employeetracker.network.TokenResponse>> $completion);
    
    @retrofit2.http.POST(value = "/api/tracking/start")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object startTracking(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.company.employeetracker.network.TrackingStartResponse>> $completion);
    
    @retrofit2.http.POST(value = "/api/device/status")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object reportDeviceStatus(@retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.company.employeetracker.network.DeviceStatusUpdate request, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<java.util.Map<java.lang.String, java.lang.String>>> $completion);
    
    @retrofit2.http.POST(value = "/api/tracking/stop")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object stopTracking(@retrofit2.http.Query(value = "reason")
    @org.jetbrains.annotations.NotNull
    java.lang.String reason, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.company.employeetracker.network.TrackingStopResponse>> $completion);
    
    @retrofit2.http.POST(value = "/api/location/update")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object updateLocation(@retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.company.employeetracker.network.LocationPoint point, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.company.employeetracker.network.LocationUpdateResponse>> $completion);
    
    @retrofit2.http.POST(value = "/api/location/bulk-upload")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object bulkUpload(@retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    java.util.List<com.company.employeetracker.network.LocationPoint> points, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.company.employeetracker.network.BulkUploadResponse>> $completion);
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 3, xi = 48)
    public static final class DefaultImpls {
    }
}