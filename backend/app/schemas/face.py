from pydantic import BaseModel, EmailStr
from typing import List, Optional
from datetime import datetime

class FaceAuthRequest(BaseModel):
    image_base64: str
    auth_type: str = "CHECK_IN"
    office_code: str = "VERVENEST_HQ"
    latitude: float = 12.9716
    longitude: float = 77.5946
    liveness_verified: bool = True

class FaceAuthResponse(BaseModel):
    success: bool
    employee_code: Optional[str] = None
    full_name: Optional[str] = None
    department: Optional[str] = None
    confidence: float = 0.0
    liveness_score: float = 0.0
    distance_meters: float = 0.0
    message: str = ""
    timestamp: int = 0

class RegisterEmployeeRequest(BaseModel):
    employee_code: str
    full_name: str
    department: str
    designation: str
    email: str
    image_base64: str = ""
    face_vector_json: str = ""

class RegisterEmployeeResponse(BaseModel):
    success: bool
    message: str
    employee_code: Optional[str] = None

class SyncRecord(BaseModel):
    local_id: int
    employee_code: str
    type: str
    timestamp: int
    confidence_score: float
    liveness_score: float

class SyncAttendanceRequest(BaseModel):
    records: List[SyncRecord]

class SyncAttendanceResponse(BaseModel):
    success: bool
    synced_count: int
    message: str

class BackendHealthResponse(BaseModel):
    status: str
    server_type: str
    ai_model: str
    version: str
    registered_faces: int
