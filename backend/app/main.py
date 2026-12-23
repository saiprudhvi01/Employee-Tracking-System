import asyncio
import json
import time
from datetime import datetime, timedelta, timezone
import secrets
from pathlib import Path
from typing import Optional
from urllib.parse import urlencode
from urllib.request import Request as URLRequest, urlopen
from fastapi import FastAPI, Depends, HTTPException, WebSocket, WebSocketDisconnect, Request, Query
from fastapi.responses import FileResponse
from fastapi.middleware.cors import CORSMiddleware
from sqlalchemy.orm import Session
from sqlalchemy.dialects.postgresql import insert as pg_insert
from slowapi import Limiter, _rate_limit_exceeded_handler
from slowapi.util import get_remote_address
from slowapi.errors import RateLimitExceeded

from app.config import settings
from app.database import get_db, Base, engine
from app import models, schemas, security
from app.ws_manager import ws_manager

def displayed_device_status(device_status: Optional[models.DeviceStatus], now: Optional[datetime] = None) -> str:
    if device_status is None:
        return "OFFLINE"
    current_time = now or datetime.utcnow()
    if (
        device_status.status == "TRACKING_ACTIVE"
        and device_status.last_heartbeat_at is not None
        and (current_time - device_status.last_heartbeat_at).total_seconds() > settings.STALE_THRESHOLD_SECONDS
    ):
        return "OFFLINE"
    return device_status.status


def utc_naive(value: datetime) -> datetime:
    """Store and compare client timestamps consistently with DateTime columns."""
    if value.tzinfo is not None:
        return value.astimezone(timezone.utc).replace(tzinfo=None)
    return value


_geocode_cache: dict[tuple[float, float], str] = {}
_geocode_lock = asyncio.Lock()
_geocode_last_request = 0.0

Base.metadata.create_all(bind=engine)

limiter = Limiter(key_func=get_remote_address)
app = FastAPI(title="Employee Live Location Tracking API", version="1.0.0")
app.state.limiter = limiter
app.add_exception_handler(RateLimitExceeded, _rate_limit_exceeded_handler)

app.add_middleware(
    CORSMiddleware,
    allow_origins=[o.strip() for o in settings.ALLOWED_ORIGINS.split(",")],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/", include_in_schema=False)
def dashboard():
    return FileResponse(Path(__file__).parent / "static" / "index.html")

admin_db_generator = get_db()
db = next(admin_db_generator)
try:
    if not db.query(models.Administrator).filter_by(username=settings.ADMIN_USERNAME).first():
        db.add(models.Administrator(
            username=settings.ADMIN_USERNAME,
            full_name="Administrator",
            password_hash=security.hash_password(settings.ADMIN_PASSWORD),
        ))
        db.commit()
finally:
    admin_db_generator.close()

@app.get("/health")
def health_check():
    return {"status": "ok", "timestamp": datetime.utcnow().isoformat()}

@app.post("/api/device/register", response_model=schemas.TokenResponse)
@limiter.limit("30/hour")
def register_device(request: Request, body: schemas.DeviceRegisterRequest, db: Session = Depends(get_db)):
    code = "DEVICE-" + body.device_id
    full_name = body.full_name.strip()
    if not full_name:
        raise HTTPException(status_code=422, detail="Employee name is required")
    employee = db.query(models.Employee).filter_by(employee_code=code).first()
    if employee is None:
        employee = models.Employee(
            employee_code=code,
            full_name=full_name,
            password_hash=security.hash_password(secrets.token_urlsafe(32)),
        )
        db.add(employee)
        db.commit()
        db.refresh(employee)
    elif employee.full_name != full_name:
        employee.full_name = full_name
        db.commit()
    access = security.create_token(
        {"sub": str(employee.id), "role": "EMPLOYEE", "name": employee.full_name},
        timedelta(minutes=settings.ACCESS_TOKEN_EXPIRE_MINUTES), "access",
    )
    refresh = security.create_token(
        {"sub": str(employee.id), "role": "EMPLOYEE"},
        timedelta(days=settings.REFRESH_TOKEN_EXPIRE_DAYS), "refresh",
    )
    return schemas.TokenResponse(
        access_token=access, refresh_token=refresh, role="EMPLOYEE",
        user_id=employee.id, name=employee.full_name,
    )

@app.post("/api/device/status")
async def report_device_status(
    body: schemas.DeviceStatusUpdate,
    user: dict = Depends(security.require_employee),
    db: Session = Depends(get_db),
):
    employee_id = int(user["sub"])
    status = db.query(models.DeviceStatus).filter_by(employee_id=employee_id).first()
    previous_status = status.status if status else None
    if status is None:
        status = models.DeviceStatus(employee_id=employee_id, status=body.device_status)
        db.add(status)
    else:
        status.status = body.device_status
        status.last_heartbeat_at = datetime.utcnow()
    if body.device_status in ("GPS_DISABLED", "PERMISSION_DENIED") and previous_status != body.device_status:
        db.add(models.Alert(
            employee_id=employee_id,
            alert_type=body.device_status,
            message=f"Device reported {body.device_status}",
        ))
    db.commit()
    employee = db.query(models.Employee).filter_by(id=employee_id).first()
    await ws_manager.broadcast({
        "type": "status_change",
        "employee_id": employee_id,
        "employee_code": employee.employee_code if employee else None,
        "full_name": employee.full_name if employee else None,
        "status": body.device_status,
    })
    return {"status": body.device_status}

@app.post("/api/auth/login", response_model=schemas.TokenResponse)
@limiter.limit("10/minute")
def login(request: Request, body: schemas.LoginRequest, db: Session = Depends(get_db)):
    if body.role == "ADMIN":
        admin = db.query(models.Administrator).filter_by(username=body.identifier).first()
        if not admin or not security.verify_password(body.password, admin.password_hash):
            raise HTTPException(status_code=401, detail="Invalid credentials")
        user_id, name, role = admin.id, admin.full_name, "ADMIN"
    else:
        emp = db.query(models.Employee).filter_by(employee_code=body.identifier, is_active=True).first()
        if not emp or not security.verify_password(body.password, emp.password_hash):
            raise HTTPException(status_code=401, detail="Invalid credentials")
        user_id, name, role = emp.id, emp.full_name, "EMPLOYEE"

    access = security.create_token({"sub": str(user_id), "role": role, "name": name},
                                   timedelta(minutes=settings.ACCESS_TOKEN_EXPIRE_MINUTES), "access")
    refresh = security.create_token({"sub": str(user_id), "role": role},
                                    timedelta(days=settings.REFRESH_TOKEN_EXPIRE_DAYS), "refresh")
    db.add(models.AuditLog(actor_type=role, actor_id=user_id, action="LOGIN"))
    db.commit()
    return schemas.TokenResponse(access_token=access, refresh_token=refresh, role=role, user_id=user_id, name=name)

@app.post("/api/auth/refresh")
def refresh_token(token: str):
    payload = security.decode_token(token)
    if payload.get("type") != "refresh":
        raise HTTPException(status_code=401, detail="Invalid refresh token")
    new_access = security.create_token(
        {"sub": payload["sub"], "role": payload["role"]},
        timedelta(minutes=settings.ACCESS_TOKEN_EXPIRE_MINUTES),
        "access",
    )
    return {"access_token": new_access, "token_type": "bearer"}

@app.post("/api/auth/logout")
def logout(user: dict = Depends(security.get_current_user), db: Session = Depends(get_db)):
    db.add(models.AuditLog(actor_type=user["role"], actor_id=int(user["sub"]), action="LOGOUT"))
    db.commit()
    return {"status": "logged_out"}

@app.post("/api/tracking/start")
async def start_tracking(user: dict = Depends(security.require_employee), db: Session = Depends(get_db)):
    emp_id = int(user["sub"])
    session = models.TrackingSession(employee_id=emp_id, status="TRACKING_ACTIVE")
    db.add(session)
    db.merge(models.DeviceStatus(employee_id=emp_id, status="TRACKING_ACTIVE", last_heartbeat_at=datetime.utcnow()))
    db.add(models.AuditLog(actor_type="EMPLOYEE", actor_id=emp_id, action="TRACKING_START"))
    db.commit()
    db.refresh(session)
    await ws_manager.broadcast({"type": "status_change", "employee_id": emp_id, "status": "TRACKING_ACTIVE"})
    return {"session_id": session.id, "status": "TRACKING_ACTIVE"}

@app.post("/api/tracking/stop")
async def stop_tracking(reason: str = "SHIFT_END", user: dict = Depends(security.require_employee), db: Session = Depends(get_db)):
    emp_id = int(user["sub"])
    session = db.query(models.TrackingSession).filter_by(employee_id=emp_id, status="TRACKING_ACTIVE").order_by(models.TrackingSession.id.desc()).first()
    if session:
        session.ended_at = datetime.utcnow()
        session.status = "TRACKING_STOPPED"
        session.end_reason = reason
    db.merge(models.DeviceStatus(employee_id=emp_id, status="TRACKING_STOPPED", last_heartbeat_at=datetime.utcnow()))
    db.add(models.AuditLog(actor_type="EMPLOYEE", actor_id=emp_id, action="TRACKING_STOP", details=reason))
    db.commit()
    await ws_manager.broadcast({"type": "status_change", "employee_id": emp_id, "status": "TRACKING_STOPPED"})
    return {"status": "TRACKING_STOPPED"}

@app.post("/api/location/update")
async def update_location(point: schemas.LocationPointIn, user: dict = Depends(security.require_employee), db: Session = Depends(get_db)):
    emp_id = int(user["sub"])
    recorded_at = utc_naive(point.recorded_at)
    stmt = pg_insert(models.LocationHistory).values(
        employee_id=emp_id, session_id=point.session_id, client_point_id=point.client_point_id,
        latitude=point.latitude, longitude=point.longitude, accuracy=point.accuracy,
        speed=point.speed, bearing=point.bearing, altitude=point.altitude,
        battery_pct=point.battery_pct, connectivity_status=point.connectivity_status,
        permission_status=point.permission_status, recorded_at=recorded_at,
    ).on_conflict_do_nothing(constraint="uq_emp_client_point")
    db.execute(stmt)

    latest = db.query(models.LatestLocation).filter_by(employee_id=emp_id).first()
    if not latest or recorded_at >= latest.recorded_at:
        db.merge(models.LatestLocation(
            employee_id=emp_id, session_id=point.session_id,
            latitude=point.latitude, longitude=point.longitude,
            accuracy=point.accuracy, speed=point.speed, bearing=point.bearing, altitude=point.altitude,
            battery_pct=point.battery_pct, connectivity_status=point.connectivity_status,
            permission_status=point.permission_status, recorded_at=recorded_at, updated_at=datetime.utcnow(),
        ))

    db.merge(models.DeviceStatus(
        employee_id=emp_id, status=point.device_status or "TRACKING_ACTIVE",
        battery_pct=point.battery_pct, last_heartbeat_at=datetime.utcnow()
    ))

    if point.device_status in ("GPS_DISABLED", "PERMISSION_DENIED"):
        db.add(models.Alert(employee_id=emp_id, alert_type=point.device_status,
                            message=f"Device reported {point.device_status} at {recorded_at.isoformat()}"))

    db.commit()
    employee = db.query(models.Employee).filter_by(id=emp_id).first()
    await ws_manager.broadcast({
        "type": "location_update", "employee_id": emp_id,
        "employee_code": employee.employee_code if employee else None,
        "full_name": employee.full_name if employee else None,
        "latitude": point.latitude, "longitude": point.longitude,
        "accuracy": point.accuracy, "battery_pct": point.battery_pct,
        "status": point.device_status, "recorded_at": recorded_at.isoformat(),
    })
    return {"status": "ok", "ack_id": point.client_point_id}

@app.post("/api/location/bulk-upload")
async def bulk_upload(payload: schemas.BulkLocationIn, user: dict = Depends(security.require_employee), db: Session = Depends(get_db)):
    emp_id = int(user["sub"])
    if not payload.points:
        return {"acked_ids": []}
    rows = [{
        "employee_id": emp_id, "session_id": p.session_id, "client_point_id": p.client_point_id,
        "latitude": p.latitude, "longitude": p.longitude, "accuracy": p.accuracy,
        "speed": p.speed, "bearing": p.bearing, "altitude": p.altitude,
        "battery_pct": p.battery_pct, "connectivity_status": p.connectivity_status,
        "permission_status": p.permission_status, "recorded_at": utc_naive(p.recorded_at),
    } for p in payload.points]
    stmt = pg_insert(models.LocationHistory).values(rows).on_conflict_do_nothing(constraint="uq_emp_client_point")
    db.execute(stmt)
    acked_ids = [p.client_point_id for p in payload.points]

    newest = max(payload.points, key=lambda x: utc_naive(x.recorded_at))
    newest_recorded_at = utc_naive(newest.recorded_at)
    latest = db.query(models.LatestLocation).filter_by(employee_id=emp_id).first()
    if not latest or newest_recorded_at >= latest.recorded_at:
        db.merge(models.LatestLocation(
            employee_id=emp_id, session_id=newest.session_id,
            latitude=newest.latitude, longitude=newest.longitude,
            accuracy=newest.accuracy, speed=newest.speed, bearing=newest.bearing, altitude=newest.altitude,
            battery_pct=newest.battery_pct, connectivity_status=newest.connectivity_status,
            permission_status=newest.permission_status, recorded_at=newest_recorded_at,
            updated_at=datetime.utcnow(),
        ))
    db.commit()
    return {"acked_ids": acked_ids, "count": len(acked_ids)}

@app.get("/api/location/latest")
def get_latest_locations(admin: dict = Depends(security.require_admin), db: Session = Depends(get_db)):
    rows = db.query(models.Employee, models.LatestLocation, models.DeviceStatus)\
        .outerjoin(models.LatestLocation, models.Employee.id == models.LatestLocation.employee_id)\
        .outerjoin(models.DeviceStatus, models.Employee.id == models.DeviceStatus.employee_id)\
        .filter(models.Employee.is_active == True).all()
    return [{
        "employee_id": emp.id, "employee_code": emp.employee_code, "full_name": emp.full_name,
        "status": displayed_device_status(ds),
        "battery_pct": loc.battery_pct if loc else (ds.battery_pct if ds else None),
        "latitude": loc.latitude if loc else None, "longitude": loc.longitude if loc else None,
        "accuracy": loc.accuracy if loc else None,
        "recorded_at": loc.recorded_at.isoformat() if loc else None,
        "last_heartbeat_at": ds.last_heartbeat_at.isoformat() if ds else None,
    } for emp, loc, ds in rows]


@app.get("/api/location/reverse-geocode")
async def reverse_geocode_location(
    latitude: float = Query(..., ge=-90, le=90),
    longitude: float = Query(..., ge=-180, le=180),
    admin: dict = Depends(security.require_admin),
):
    """Return a cached nearby OpenStreetMap place label for a GPS point."""
    global _geocode_last_request
    cache_key = (round(latitude, 3), round(longitude, 3))
    if cache_key in _geocode_cache:
        return {"location_name": _geocode_cache[cache_key]}

    async with _geocode_lock:
        if cache_key in _geocode_cache:
            return {"location_name": _geocode_cache[cache_key]}
        wait_seconds = 1.1 - (time.monotonic() - _geocode_last_request)
        if wait_seconds > 0:
            await asyncio.sleep(wait_seconds)

        query = urlencode({
            "format": "jsonv2", "lat": latitude, "lon": longitude,
            "zoom": 16, "addressdetails": 1,
        })
        request = URLRequest(
            f"https://nominatim.openstreetmap.org/reverse?{query}",
            headers={
                "User-Agent": "EmployeeTrackerDashboard/1.0 (https://employee-tracking-system-5pqs.onrender.com/)",
                "Accept": "application/json",
            },
        )
        _geocode_last_request = time.monotonic()
        try:
            def fetch_place_name() -> Optional[str]:
                with urlopen(request, timeout=10) as response:
                    payload = json.load(response)
                return payload.get("display_name")

            location_name = await asyncio.to_thread(fetch_place_name)
        except Exception as exc:
            raise HTTPException(status_code=502, detail="Location name lookup is temporarily unavailable") from exc

        _geocode_cache[cache_key] = location_name or "Place name unavailable"
        return {"location_name": location_name}

@app.get("/api/location/history/{employee_id}")
def get_location_history(employee_id: int, date: str, admin: dict = Depends(security.require_admin), db: Session = Depends(get_db)):
    start = datetime.strptime(date, "%Y-%m-%d")
    end = start + timedelta(days=1)
    pts = db.query(models.LocationHistory)\
        .filter(models.LocationHistory.employee_id == employee_id,
                models.LocationHistory.recorded_at >= start,
                models.LocationHistory.recorded_at < end)\
        .order_by(models.LocationHistory.recorded_at.asc()).all()
    return [{"lat": p.latitude, "lng": p.longitude, "accuracy": p.accuracy,
             "speed": p.speed, "battery_pct": p.battery_pct, "recorded_at": p.recorded_at.isoformat()} for p in pts]

@app.get("/api/employees")
def list_employees(admin: dict = Depends(security.require_admin), db: Session = Depends(get_db)):
    return [{"id": e.id, "employee_code": e.employee_code, "full_name": e.full_name,
             "department": e.department, "shift_start_hour": e.shift_start_hour,
             "shift_end_hour": e.shift_end_hour, "is_active": e.is_active}
            for e in db.query(models.Employee).all()]

@app.post("/api/employees")
def create_employee(body: schemas.EmployeeCreate, admin: dict = Depends(security.require_admin), db: Session = Depends(get_db)):
    if db.query(models.Employee).filter_by(employee_code=body.employee_code).first():
        raise HTTPException(status_code=400, detail="Employee code already exists")
    emp = models.Employee(
        employee_code=body.employee_code, full_name=body.full_name, email=body.email,
        password_hash=security.hash_password(body.password), department=body.department,
        shift_start_hour=body.shift_start_hour, shift_end_hour=body.shift_end_hour,
    )
    db.add(emp)
    db.add(models.AuditLog(actor_type="ADMIN", actor_id=int(admin["sub"]), action="CREATE_EMPLOYEE", details=body.employee_code))
    db.commit()
    db.refresh(emp)
    return {"id": emp.id, "employee_code": emp.employee_code}

@app.get("/api/admin/dashboard")
def dashboard_summary(admin: dict = Depends(security.require_admin), db: Session = Depends(get_db)):
    total = db.query(models.Employee).filter_by(is_active=True).count()
    statuses = db.query(models.DeviceStatus).all()
    displayed_statuses = [displayed_device_status(status) for status in statuses]
    return {
        "total_employees": total,
        "tracking_active": sum(1 for status in displayed_statuses if status == "TRACKING_ACTIVE"),
        "gps_disabled": sum(1 for status in displayed_statuses if status == "GPS_DISABLED"),
        "permission_denied": sum(1 for status in displayed_statuses if status == "PERMISSION_DENIED"),
        "offline": sum(1 for status in displayed_statuses if status == "OFFLINE"),
    }

@app.get("/api/admin/alerts")
def get_alerts(limit: int = 50, admin: dict = Depends(security.require_admin), db: Session = Depends(get_db)):
    rows = db.query(models.Alert).order_by(models.Alert.created_at.desc()).limit(limit).all()
    return [{"id": a.id, "employee_id": a.employee_id, "alert_type": a.alert_type,
             "message": a.message, "is_resolved": a.is_resolved, "created_at": a.created_at.isoformat()} for a in rows]

@app.websocket("/ws/admin/live")
async def websocket_admin(websocket: WebSocket, token: Optional[str] = None):
    if not token:
        await websocket.close(code=1008)
        return
    try:
        payload = security.decode_token(token)
        if payload.get("role") != "ADMIN":
            await websocket.close(code=1008)
            return
    except HTTPException:
        await websocket.close(code=1008)
        return
    await ws_manager.connect(websocket)
    try:
        while True:
            await websocket.receive_text()
    except WebSocketDisconnect:
        ws_manager.disconnect(websocket)
