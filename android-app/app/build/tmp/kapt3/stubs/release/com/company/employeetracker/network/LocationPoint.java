package com.company.employeetracker.network;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b.\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B\u007f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007\u0012\b\u0010\t\u001a\u0004\u0018\u00010\n\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\n\u0012\b\u0010\f\u001a\u0004\u0018\u00010\n\u0012\b\u0010\r\u001a\u0004\u0018\u00010\u0007\u0012\b\u0010\u000e\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u000f\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0010\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0011\u001a\u00020\u0003\u0012\u0006\u0010\u0012\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0013J\t\u0010)\u001a\u00020\u0003H\u00c6\u0003J\t\u0010*\u001a\u00020\u0003H\u00c6\u0003J\t\u0010+\u001a\u00020\u0003H\u00c6\u0003J\t\u0010,\u001a\u00020\u0003H\u00c6\u0003J\t\u0010-\u001a\u00020\u0003H\u00c6\u0003J\u0010\u0010.\u001a\u0004\u0018\u00010\u0005H\u00c6\u0003\u00a2\u0006\u0002\u0010\u001bJ\t\u0010/\u001a\u00020\u0007H\u00c6\u0003J\t\u00100\u001a\u00020\u0007H\u00c6\u0003J\u0010\u00101\u001a\u0004\u0018\u00010\nH\u00c6\u0003\u00a2\u0006\u0002\u0010\u0015J\u0010\u00102\u001a\u0004\u0018\u00010\nH\u00c6\u0003\u00a2\u0006\u0002\u0010\u0015J\u0010\u00103\u001a\u0004\u0018\u00010\nH\u00c6\u0003\u00a2\u0006\u0002\u0010\u0015J\u0010\u00104\u001a\u0004\u0018\u00010\u0007H\u00c6\u0003\u00a2\u0006\u0002\u0010\u0018J\u0010\u00105\u001a\u0004\u0018\u00010\u0005H\u00c6\u0003\u00a2\u0006\u0002\u0010\u001bJ\u009c\u0001\u00106\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\u00072\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\n2\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\n2\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\n2\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\u00072\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u00052\b\b\u0002\u0010\u000f\u001a\u00020\u00032\b\b\u0002\u0010\u0010\u001a\u00020\u00032\b\b\u0002\u0010\u0011\u001a\u00020\u00032\b\b\u0002\u0010\u0012\u001a\u00020\u0003H\u00c6\u0001\u00a2\u0006\u0002\u00107J\u0013\u00108\u001a\u0002092\b\u0010:\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010;\u001a\u00020\u0005H\u00d6\u0001J\t\u0010<\u001a\u00020\u0003H\u00d6\u0001R\u0015\u0010\t\u001a\u0004\u0018\u00010\n\u00a2\u0006\n\n\u0002\u0010\u0016\u001a\u0004\b\u0014\u0010\u0015R\u0015\u0010\r\u001a\u0004\u0018\u00010\u0007\u00a2\u0006\n\n\u0002\u0010\u0019\u001a\u0004\b\u0017\u0010\u0018R\u0015\u0010\u000e\u001a\u0004\u0018\u00010\u0005\u00a2\u0006\n\n\u0002\u0010\u001c\u001a\u0004\b\u001a\u0010\u001bR\u0015\u0010\f\u001a\u0004\u0018\u00010\n\u00a2\u0006\n\n\u0002\u0010\u0016\u001a\u0004\b\u001d\u0010\u0015R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001fR\u0011\u0010\u000f\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b \u0010\u001fR\u0011\u0010\u0011\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b!\u0010\u001fR\u0011\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b\"\u0010#R\u0011\u0010\b\u001a\u00020\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b$\u0010#R\u0011\u0010\u0010\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b%\u0010\u001fR\u0011\u0010\u0012\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b&\u0010\u001fR\u0015\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u00a2\u0006\n\n\u0002\u0010\u001c\u001a\u0004\b\'\u0010\u001bR\u0015\u0010\u000b\u001a\u0004\u0018\u00010\n\u00a2\u0006\n\n\u0002\u0010\u0016\u001a\u0004\b(\u0010\u0015\u00a8\u0006="}, d2 = {"Lcom/company/employeetracker/network/LocationPoint;", "", "client_point_id", "", "session_id", "", "latitude", "", "longitude", "accuracy", "", "speed", "bearing", "altitude", "battery_pct", "connectivity_status", "permission_status", "device_status", "recorded_at", "(Ljava/lang/String;Ljava/lang/Integer;DDLjava/lang/Float;Ljava/lang/Float;Ljava/lang/Float;Ljava/lang/Double;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getAccuracy", "()Ljava/lang/Float;", "Ljava/lang/Float;", "getAltitude", "()Ljava/lang/Double;", "Ljava/lang/Double;", "getBattery_pct", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getBearing", "getClient_point_id", "()Ljava/lang/String;", "getConnectivity_status", "getDevice_status", "getLatitude", "()D", "getLongitude", "getPermission_status", "getRecorded_at", "getSession_id", "getSpeed", "component1", "component10", "component11", "component12", "component13", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "(Ljava/lang/String;Ljava/lang/Integer;DDLjava/lang/Float;Ljava/lang/Float;Ljava/lang/Float;Ljava/lang/Double;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lcom/company/employeetracker/network/LocationPoint;", "equals", "", "other", "hashCode", "toString", "app_release"})
public final class LocationPoint {
    @org.jetbrains.annotations.NotNull
    private final java.lang.String client_point_id = null;
    @org.jetbrains.annotations.Nullable
    private final java.lang.Integer session_id = null;
    private final double latitude = 0.0;
    private final double longitude = 0.0;
    @org.jetbrains.annotations.Nullable
    private final java.lang.Float accuracy = null;
    @org.jetbrains.annotations.Nullable
    private final java.lang.Float speed = null;
    @org.jetbrains.annotations.Nullable
    private final java.lang.Float bearing = null;
    @org.jetbrains.annotations.Nullable
    private final java.lang.Double altitude = null;
    @org.jetbrains.annotations.Nullable
    private final java.lang.Integer battery_pct = null;
    @org.jetbrains.annotations.NotNull
    private final java.lang.String connectivity_status = null;
    @org.jetbrains.annotations.NotNull
    private final java.lang.String permission_status = null;
    @org.jetbrains.annotations.NotNull
    private final java.lang.String device_status = null;
    @org.jetbrains.annotations.NotNull
    private final java.lang.String recorded_at = null;
    
    public LocationPoint(@org.jetbrains.annotations.NotNull
    java.lang.String client_point_id, @org.jetbrains.annotations.Nullable
    java.lang.Integer session_id, double latitude, double longitude, @org.jetbrains.annotations.Nullable
    java.lang.Float accuracy, @org.jetbrains.annotations.Nullable
    java.lang.Float speed, @org.jetbrains.annotations.Nullable
    java.lang.Float bearing, @org.jetbrains.annotations.Nullable
    java.lang.Double altitude, @org.jetbrains.annotations.Nullable
    java.lang.Integer battery_pct, @org.jetbrains.annotations.NotNull
    java.lang.String connectivity_status, @org.jetbrains.annotations.NotNull
    java.lang.String permission_status, @org.jetbrains.annotations.NotNull
    java.lang.String device_status, @org.jetbrains.annotations.NotNull
    java.lang.String recorded_at) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String getClient_point_id() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Integer getSession_id() {
        return null;
    }
    
    public final double getLatitude() {
        return 0.0;
    }
    
    public final double getLongitude() {
        return 0.0;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Float getAccuracy() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Float getSpeed() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Float getBearing() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Double getAltitude() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Integer getBattery_pct() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String getConnectivity_status() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String getPermission_status() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String getDevice_status() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String getRecorded_at() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String component1() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String component10() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String component11() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String component12() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String component13() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Integer component2() {
        return null;
    }
    
    public final double component3() {
        return 0.0;
    }
    
    public final double component4() {
        return 0.0;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Float component5() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Float component6() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Float component7() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Double component8() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Integer component9() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.company.employeetracker.network.LocationPoint copy(@org.jetbrains.annotations.NotNull
    java.lang.String client_point_id, @org.jetbrains.annotations.Nullable
    java.lang.Integer session_id, double latitude, double longitude, @org.jetbrains.annotations.Nullable
    java.lang.Float accuracy, @org.jetbrains.annotations.Nullable
    java.lang.Float speed, @org.jetbrains.annotations.Nullable
    java.lang.Float bearing, @org.jetbrains.annotations.Nullable
    java.lang.Double altitude, @org.jetbrains.annotations.Nullable
    java.lang.Integer battery_pct, @org.jetbrains.annotations.NotNull
    java.lang.String connectivity_status, @org.jetbrains.annotations.NotNull
    java.lang.String permission_status, @org.jetbrains.annotations.NotNull
    java.lang.String device_status, @org.jetbrains.annotations.NotNull
    java.lang.String recorded_at) {
        return null;
    }
    
    @java.lang.Override
    public boolean equals(@org.jetbrains.annotations.Nullable
    java.lang.Object other) {
        return false;
    }
    
    @java.lang.Override
    public int hashCode() {
        return 0;
    }
    
    @java.lang.Override
    @org.jetbrains.annotations.NotNull
    public java.lang.String toString() {
        return null;
    }
}