package com.example.domain.usecase

import android.content.Context
import android.graphics.Bitmap
import com.example.biometric.FaceEmbedding
import com.example.biometric.FaceMatcher
import com.example.biometric.FaceQualityChecker
import com.example.biometric.LivenessEngine
import com.example.data.model.AttendanceEntity
import com.example.data.model.AuditLogEntity
import com.example.data.model.EmployeeEntity
import com.example.data.repository.FaceAuthRepository
import com.example.domain.AttendanceStateMachine
import com.example.location.LocationEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AuthParams(
    val bitmap: Bitmap?,
    val imageBase64: String,
    val authType: String, // "CHECK_IN" or "CHECK_OUT"
    val backendUrl: String = "",
    val isLiveServerMode: Boolean = false,
    val isLivenessEnabled: Boolean = true,
    val isGeoFenceEnabled: Boolean = true,
    val overrideEmployeeCode: String? = null
)

class AuthenticateFaceUseCase(private val repository: FaceAuthRepository) {

    suspend operator fun invoke(params: AuthParams): Result<AttendanceEntity> = withContext(Dispatchers.IO) {
        repository.processFaceAuthentication(
            bitmap = params.bitmap,
            imageBase64 = params.imageBase64,
            authType = params.authType,
            backendUrl = params.backendUrl,
            isLiveServerMode = params.isLiveServerMode,
            isLivenessEnabled = params.isLivenessEnabled,
            isGeoFenceEnabled = params.isGeoFenceEnabled,
            overrideEmployeeCode = params.overrideEmployeeCode
        )
    }
}
