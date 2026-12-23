from datetime import datetime
from sqlalchemy import (
    Column, Integer, String, Float, Boolean, DateTime, ForeignKey, Text, Index, UniqueConstraint
)
from app.database import Base

class Employee(Base):
    __tablename__ = "employees"
    id = Column(Integer, primary_key=True, index=True)
    employee_code = Column(String(50), unique=True, nullable=False, index=True)
    full_name = Column(String(120), nullable=False)
    email = Column(String(120), unique=True, nullable=True)
    password_hash = Column(String(255), nullable=False)
    department = Column(String(80), nullable=True)
    shift_start_hour = Column(String(5), default="09:00")
    shift_end_hour = Column(String(5), default="18:00")
    is_active = Column(Boolean, default=True)
    created_at = Column(DateTime, default=datetime.utcnow)

class Administrator(Base):
    __tablename__ = "administrators"
    id = Column(Integer, primary_key=True, index=True)
    username = Column(String(80), unique=True, nullable=False, index=True)
    full_name = Column(String(120), nullable=False)
    password_hash = Column(String(255), nullable=False)
    role = Column(String(30), default="ADMIN")
    created_at = Column(DateTime, default=datetime.utcnow)

class TrackingSession(Base):
    __tablename__ = "tracking_sessions"
    id = Column(Integer, primary_key=True, index=True)
    employee_id = Column(Integer, ForeignKey("employees.id", ondelete="CASCADE"), nullable=False, index=True)
    started_at = Column(DateTime, default=datetime.utcnow, nullable=False)
    ended_at = Column(DateTime, nullable=True)
    status = Column(String(30), default="TRACKING_ACTIVE", nullable=False)
    start_reason = Column(String(100), default="SHIFT_START")
    end_reason = Column(String(100), nullable=True)

class LocationHistory(Base):
    __tablename__ = "location_history"
    id = Column(Integer, primary_key=True)
    employee_id = Column(Integer, ForeignKey("employees.id", ondelete="CASCADE"), nullable=False)
    session_id = Column(Integer, ForeignKey("tracking_sessions.id", ondelete="SET NULL"), nullable=True)
    client_point_id = Column(String(64), nullable=False)
    latitude = Column(Float, nullable=False)
    longitude = Column(Float, nullable=False)
    accuracy = Column(Float, nullable=True)
    speed = Column(Float, nullable=True)
    bearing = Column(Float, nullable=True)
    altitude = Column(Float, nullable=True)
    battery_pct = Column(Integer, nullable=True)
    connectivity_status = Column(String(20), nullable=True)
    permission_status = Column(String(30), nullable=True)
    recorded_at = Column(DateTime, nullable=False)
    received_at = Column(DateTime, default=datetime.utcnow)

    __table_args__ = (
        UniqueConstraint("employee_id", "client_point_id", name="uq_emp_client_point"),
        Index("ix_loc_hist_emp_time", "employee_id", "recorded_at"),
        Index("ix_loc_hist_session", "session_id"),
    )

class LatestLocation(Base):
    __tablename__ = "latest_locations"
    employee_id = Column(Integer, ForeignKey("employees.id", ondelete="CASCADE"), primary_key=True)
    session_id = Column(Integer, ForeignKey("tracking_sessions.id", ondelete="SET NULL"), nullable=True)
    latitude = Column(Float, nullable=False)
    longitude = Column(Float, nullable=False)
    accuracy = Column(Float, nullable=True)
    speed = Column(Float, nullable=True)
    bearing = Column(Float, nullable=True)
    altitude = Column(Float, nullable=True)
    battery_pct = Column(Integer, nullable=True)
    connectivity_status = Column(String(20), nullable=True)
    permission_status = Column(String(30), nullable=True)
    recorded_at = Column(DateTime, nullable=False)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow, index=True)

class DeviceStatus(Base):
    __tablename__ = "device_status"
    employee_id = Column(Integer, ForeignKey("employees.id", ondelete="CASCADE"), primary_key=True)
    status = Column(String(40), nullable=False, default="OFFLINE")
    battery_pct = Column(Integer, nullable=True)
    last_heartbeat_at = Column(DateTime, default=datetime.utcnow, index=True)

class Alert(Base):
    __tablename__ = "alerts"
    id = Column(Integer, primary_key=True, index=True)
    employee_id = Column(Integer, ForeignKey("employees.id", ondelete="CASCADE"), nullable=False, index=True)
    alert_type = Column(String(40), nullable=False)
    message = Column(Text, nullable=False)
    is_resolved = Column(Boolean, default=False)
    created_at = Column(DateTime, default=datetime.utcnow, index=True)

class AuditLog(Base):
    __tablename__ = "audit_logs"
    id = Column(Integer, primary_key=True, index=True)
    actor_type = Column(String(20), nullable=False)
    actor_id = Column(Integer, nullable=False)
    action = Column(String(100), nullable=False)
    details = Column(Text, nullable=True)
    created_at = Column(DateTime, default=datetime.utcnow, index=True)
