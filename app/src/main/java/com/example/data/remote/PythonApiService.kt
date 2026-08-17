package com.example.data.remote

import com.squareup.moshi.Json
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Request and Response Data Classes
data class FaceAuthRequest(
    @field:Json(name = "image_base64") val imageBase64: String,
    @field:Json(name = "auth_type") val authType: String = "CHECK_IN", // CHECK_IN or CHECK_OUT
    @field:Json(name = "office_code") val officeCode: String = "VERVENEST_HQ",
    @field:Json(name = "latitude") val latitude: Double = 12.9716,
    @field:Json(name = "longitude") val longitude: Double = 77.5946,
    @field:Json(name = "liveness_verified") val livenessVerified: Boolean = true
)

data class FaceAuthResponse(
    @field:Json(name = "success") val success: Boolean,
    @field:Json(name = "employee_code") val employeeCode: String? = null,
    @field:Json(name = "full_name") val fullName: String? = null,
    @field:Json(name = "department") val department: String? = null,
    @field:Json(name = "confidence") val confidence: Float = 0.0f,
    @field:Json(name = "liveness_score") val livenessScore: Float = 0.99f,
    @field:Json(name = "distance_meters") val distanceMeters: Float = 12.5f,
    @field:Json(name = "message") val message: String = "",
    @field:Json(name = "timestamp") val timestamp: Long = System.currentTimeMillis()
)

data class RegisterEmployeeRequest(
    @field:Json(name = "employee_code") val employeeCode: String,
    @field:Json(name = "full_name") val fullName: String,
    @field:Json(name = "department") val department: String,
    @field:Json(name = "designation") val designation: String,
    @field:Json(name = "email") val email: String,
    @field:Json(name = "image_base64") val imageBase64: String,
    @field:Json(name = "face_vector_json") val faceVectorJson: String = ""
)

data class SyncRecord(
    @field:Json(name = "local_id") val localId: Long,
    @field:Json(name = "employee_code") val employeeCode: String,
    @field:Json(name = "type") val type: String,
    @field:Json(name = "timestamp") val timestamp: Long,
    @field:Json(name = "confidence_score") val confidenceScore: Float,
    @field:Json(name = "liveness_score") val livenessScore: Float
)

data class SyncAttendanceRequest(
    @field:Json(name = "records") val records: List<SyncRecord>
)

data class SyncAttendanceResponse(
    @field:Json(name = "success") val success: Boolean,
    @field:Json(name = "synced_count") val syncedCount: Int,
    @field:Json(name = "message") val message: String
)

data class RegisterEmployeeResponse(
    @field:Json(name = "success") val success: Boolean,
    @field:Json(name = "message") val message: String,
    @field:Json(name = "employee_code") val employeeCode: String? = null
)

data class BackendHealthResponse(
    @field:Json(name = "status") val status: String = "ONLINE",
    @field:Json(name = "server_type") val serverType: String = "Python FastAPI / Flask",
    @field:Json(name = "ai_model") val aiModel: String = "DeepFace / OpenCV / dlib",
    @field:Json(name = "version") val version: String = "1.0.0",
    @field:Json(name = "registered_faces") val registeredFaces: Int = 0
)

interface PythonApiService {
    @POST("authenticate-face")
    suspend fun authenticateFace(@Body request: FaceAuthRequest): Response<FaceAuthResponse>

    @POST("register-employee")
    suspend fun registerEmployee(@Body request: RegisterEmployeeRequest): Response<RegisterEmployeeResponse>

    @POST("sync-attendance")
    suspend fun syncAttendance(@Body request: SyncAttendanceRequest): Response<SyncAttendanceResponse>

    @GET("health")
    suspend fun checkHealth(): Response<BackendHealthResponse>
}

