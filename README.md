# Vervenest Face Auth — Enterprise Biometric Attendance Platform

An enterprise-grade, offline-first Android application and FastAPI backend for AI-powered face authentication, anti-spoofing liveness verification, and real-time attendance management.

---

## 🏗 Target Architecture

```
Android Client (Kotlin + Jetpack Compose)
  ├── UI Layer (Compose Screens, Material 3, HUD Overlays)
  ├── ViewModel Layer (MainViewModel, StateFlow, Coroutines)
  ├── Domain Layer (Clean Architecture Use Cases)
  │     ├── AuthenticateFaceUseCase
  │     ├── EnrollEmployeeUseCase
  │     ├── VerifyLivenessUseCase
  │     ├── VerifyLocationUseCase
  │     ├── SyncAttendanceUseCase
  │     ├── GetAttendanceAnalyticsUseCase
  │     └── DetectAnomaliesUseCase
  ├── Biometric Engine
  │     ├── FaceEmbedding (128-D Normalized Vectors)
  │     ├── FaceMatcher (Cosine Similarity & Euclidean Distance)
  │     ├── FaceQualityChecker (Sharpness, Contrast, Luminance)
  │     └── LivenessEngine (Passive Texture & Active Action Challenges)
  ├── Location Engine
  │     ├── FusedLocationProviderClient (High Accuracy)
  │     ├── Haversine Distance Calculator
  │     ├── Geofence Validator (Configurable Perimeter)
  │     └── Mock Provider Anti-Spoof Detection
  └── Data Layer
        ├── Room Database (Encrypted Ledger, DAOs, Migrations)
        ├── Retrofit & OkHttp (FastAPI Remote Integration)
        └── Offline-First Sync Pipeline

Python Backend (FastAPI + SQLAlchemy)
  ├── app/main.py (App Initialization & Middleware)
  ├── app/api/endpoints.py (Health, Enroll, Auth, Sync)
  ├── app/models/database.py (SQLAlchemy ORM Models)
  ├── app/schemas/face.py (Pydantic Validation Schemas)
  ├── app/services/face_service.py (128-D Cosine Matcher & Geofence)
  └── app/core/config.py (Settings & Policy Thresholds)
```

---

## 🔒 Biometric & Security Pipeline

1. **Camera Frame Capture**: Real-time camera streaming with CameraX and dynamic lifecycle binding.
2. **Quality Scoring**: Evaluates luminance (70-180 lux), sharpness gradient (>4.0), and face frame bounds.
3. **Anti-Spoofing & Liveness**: Multi-modal defense combining passive high-frequency micro-texture analysis with randomized active challenges (Blink, Turn Left, Turn Right, Nod, Smile).
4. **128-D Embedding Extraction**: Extracts spatial descriptors and computes unit-normalized 128-dimensional vectors.
5. **Biometric Matching**: Compares candidate embeddings against enrolled profiles using Cosine Similarity (`threshold = 0.75`).
6. **Location & Geofencing**: Computes Haversine distance from authorized corporate office zones (e.g. Vervenest HQ, 50m radius) while rejecting mock/fake GPS providers.
7. **Attendance State Machine**: Enforces shift windows, cooldown periods to prevent rapid duplicate punches, and transition validation.
8. **Enterprise Audit Trail**: Immutable logging of all security events (`FACE_AUTH_SUCCESS`, `FACE_AUTH_FAILURE`, `LIVENESS_FAILURE`, `LOCATION_FAILURE`, `EMPLOYEE_ENROLLED`, `SYNC_SUCCESS`) without exposing raw biometric vectors.

---

## 🚀 API Endpoints (FastAPI)

| Method | Path | Description |
| :--- | :--- | :--- |
| `GET` | `/health` | Server status, registered faces count, model details |
| `POST` | `/register-employee` | Enrolls new employee with 128-D biometric vector |
| `POST` | `/authenticate-face` | Performs face authentication with geofence & anti-spoof checks |
| `POST` | `/sync-attendance` | Synchronizes pending offline attendance logs in batch |

---

## 🛠 Commands to Run & Test

### Android
- **Build APK/Applet**: `compile_applet`
- **Run Unit Tests**: `gradle :app:testDebugUnitTest`
- **Roborazzi Screenshot Tests**: `gradle :app:verifyRoborazziDebug`

### Python Backend
- **Install Dependencies**: `pip install -r backend/requirements.txt`
- **Run Local Server**: `uvicorn backend.app.main:app --host 0.0.0.0 --port 8000 --reload`
- **Docker Container**: `docker build -t vervenest-face-auth backend/ && docker run -p 8000:8000 vervenest-face-auth`
