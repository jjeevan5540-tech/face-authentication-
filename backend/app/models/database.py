from sqlalchemy import create_engine, Column, Integer, String, Float, Boolean, DateTime, Text
from sqlalchemy.orm import declarative_base, sessionmaker
from datetime import datetime
from app.core.config import settings

engine = create_engine(settings.DATABASE_URL, connect_args={"check_same_thread": False} if "sqlite" in settings.DATABASE_URL else {})
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)
Base = declarative_base()

class EmployeeModel(Base):
    __tablename__ = "employees"

    id = Column(Integer, primary_key=True, index=True)
    employee_code = Column(String(50), unique=True, index=True, nullable=False)
    full_name = Column(String(100), nullable=False)
    department = Column(String(50), nullable=False)
    designation = Column(String(50), nullable=False)
    email = Column(String(100), unique=True, index=True, nullable=False)
    face_embedding = Column(Text, nullable=False) # JSON encoded 128-D vector
    embedding_version = Column(String(20), default="1.0-vervenest")
    status = Column(String(20), default="ACTIVE")
    created_at = Column(DateTime, default=datetime.utcnow)

class AttendanceModel(Base):
    __tablename__ = "attendance_logs"

    id = Column(Integer, primary_key=True, index=True)
    employee_code = Column(String(50), index=True, nullable=False)
    employee_name = Column(String(100), nullable=False)
    department = Column(String(50), nullable=False)
    timestamp = Column(DateTime, default=datetime.utcnow, index=True)
    type = Column(String(20), nullable=False) # CHECK_IN / CHECK_OUT
    confidence_score = Column(Float, default=0.0)
    liveness_score = Column(Float, default=0.0)
    distance_meters = Column(Float, default=0.0)
    latitude = Column(Float, default=0.0)
    longitude = Column(Float, default=0.0)
    verification_method = Column(String(50), default="FACE_BIOMETRIC_3D")
    status = Column(String(20), default="ON_TIME")
    sync_status = Column(String(20), default="SYNCED")

class AuditLogModel(Base):
    __tablename__ = "audit_logs"

    id = Column(Integer, primary_key=True, index=True)
    event_type = Column(String(50), index=True, nullable=False)
    employee_code = Column(String(50), default="")
    details = Column(Text, default="")
    severity = Column(String(20), default="INFO")
    timestamp = Column(DateTime, default=datetime.utcnow, index=True)

Base.metadata.create_all(bind=engine)

def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
