package com.example.domain.usecase

import android.graphics.Bitmap
import com.example.biometric.FaceEmbedding
import com.example.biometric.FaceQualityChecker
import com.example.biometric.LivenessEngine
import com.example.data.model.EmployeeEntity
import com.example.data.repository.FaceAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class EnrollmentParams(
    val code: String,
    val name: String,
    val department: String,
    val designation: String,
    val email: String,
    val photoBase64: String = "",
    val customBitmap: Bitmap? = null,
    val backendUrl: String = "",
    val isLiveServerMode: Boolean = false
)

class EnrollEmployeeUseCase(private val repository: FaceAuthRepository) {

    suspend operator fun invoke(params: EnrollmentParams): Result<EmployeeEntity> = withContext(Dispatchers.IO) {
        if (params.code.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Employee code cannot be blank."))
        }
        if (params.name.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Employee name cannot be blank."))
        }

        // Validate face quality if bitmap provided
        if (params.customBitmap != null) {
            val quality = FaceQualityChecker.evaluateQuality(params.customBitmap)
            if (!quality.isAcceptable) {
                return@withContext Result.failure(IllegalStateException("Enrollment rejected: ${quality.reason}"))
            }
        }

        repository.registerEmployee(
            code = params.code.trim().uppercase(),
            name = params.name.trim(),
            dept = params.department.trim(),
            designation = params.designation.trim(),
            email = params.email.trim(),
            photoBase64 = params.photoBase64,
            backendUrl = params.backendUrl,
            isLiveServerMode = params.isLiveServerMode,
            customBitmap = params.customBitmap
        )
    }
}
