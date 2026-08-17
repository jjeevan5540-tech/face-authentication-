package com.example.domain.usecase

import android.graphics.Bitmap
import com.example.biometric.LivenessEngine
import com.example.biometric.LivenessResult

class VerifyLivenessUseCase(private val livenessEngine: LivenessEngine) {

    operator fun invoke(
        bitmap: Bitmap?,
        isChallengeRequested: Boolean = true,
        challengeCompleted: Boolean = true
    ): LivenessResult {
        return livenessEngine.evaluateLiveness(
            bitmap = bitmap,
            isChallengeRequested = isChallengeRequested,
            activeChallengeCompleted = challengeCompleted
        )
    }
}
