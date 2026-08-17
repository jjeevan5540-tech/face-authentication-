from pydantic_settings import BaseSettings
from typing import List

class Settings(BaseSettings):
    PROJECT_NAME: str = "Vervenest Face Auth API"
    API_V1_STR: str = "/api/v1"
    SECRET_KEY: str = "supersecretvervenestproductionkey2026"
    ACCESS_TOKEN_EXPIRE_MINUTES: int = 480
    DATABASE_URL: str = "sqlite:///./vervenest_face_auth.db"

    # Biometric Policy
    FACE_MATCH_THRESHOLD: float = 0.75
    LIVENESS_MIN_SCORE: float = 0.80
    OFFICE_LATITUDE: float = 12.9716
    OFFICE_LONGITUDE: float = 77.5946
    ALLOWED_GEOFENCE_RADIUS_METERS: float = 50.0

    ALLOWED_ORIGINS: List[str] = ["*"]

    class Config:
        case_sensitive = True
        env_file = ".env"

settings = Settings()
