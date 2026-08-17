package com.example.domain.usecase

import android.content.Context
import com.example.location.LocationEngine
import com.example.location.LocationVerificationResult

class VerifyLocationUseCase(private val context: Context) {

    operator fun invoke(
        overrideLat: Double? = null,
        overrideLng: Double? = null
    ): LocationVerificationResult {
        return LocationEngine.verifyLocation(
            context = context,
            overrideLat = overrideLat,
            overrideLng = overrideLng
        )
    }
}
