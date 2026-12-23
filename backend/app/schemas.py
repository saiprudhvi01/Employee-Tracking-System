from datetime import datetime
from typing import List, Optional, Literal
from pydantic import BaseModel, ConfigDict, Field

class LoginRequest(BaseModel):
    identifier: str
    password: str
    role: str = "EMPLOYEE"

class DeviceRegisterRequest(BaseModel):
    device_id: str = Field(..., min_length=8, max_length=64)
    full_name: str = Field(..., min_length=1, max_length=120)

class DeviceStatusUpdate(BaseModel):
    device_status: Literal["TRACKING_ACTIVE", "GPS_DISABLED", "PERMISSION_DENIED"]

class TokenResponse(BaseModel):
    access_token: str
    refresh_token: str
    token_type: str = "bearer"
    role: str
    user_id: int
    name: str

class LocationPointIn(BaseModel):
    client_point_id: str = Field(..., max_length=64)
    latitude: float = Field(..., ge=-90, le=90)
    longitude: float = Field(..., ge=-180, le=180)
    accuracy: Optional[float] = None
    speed: Optional[float] = None
    bearing: Optional[float] = None
    altitude: Optional[float] = None
    battery_pct: Optional[int] = Field(None, ge=0, le=100)
    connectivity_status: Optional[str] = "ONLINE"
    permission_status: Optional[str] = "GRANTED"
    device_status: Optional[str] = "TRACKING_ACTIVE"
    recorded_at: datetime
    session_id: Optional[int] = None

class BulkLocationIn(BaseModel):
    points: List[LocationPointIn] = Field(..., max_length=500)

class MedianLocationPointIn(BaseModel):
    model_config = ConfigDict(populate_by_name=True, extra="ignore")

    timestamp: float = Field(..., gt=0)
    latitude: float = Field(..., ge=-90, le=90)
    longitude: float = Field(..., ge=-180, le=180)
    altitude: Optional[float] = None
    horizontal_accuracy: Optional[float] = Field(None, alias="horizontalAccuracy")
    speed: Optional[float] = None
    bearing: Optional[float] = None

class MedianLocationBatchIn(BaseModel):
    locations: List[MedianLocationPointIn] = Field(..., max_length=500)

class EmployeeCreate(BaseModel):
    employee_code: str
    full_name: str
    email: Optional[str] = None
    password: str
    department: Optional[str] = None
    shift_start_hour: str = "09:00"
    shift_end_hour: str = "18:00"
