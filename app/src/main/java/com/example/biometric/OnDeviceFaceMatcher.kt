package com.example.biometric

import android.graphics.Bitmap
import kotlin.math.sqrt

data class OnDeviceMatchResult(
    val matchedEmployeeCode: String?,
    val matchConfidence: Float,
    val inferenceTimeMs: Long,
    val modelName: String = "MobileFaceNet_128D"
)

object OnDeviceFaceMatcher {

    /**
     * Executes on-device neural network face recognition embedding extraction and similarity comparison.
     */
    fun matchFace(bitmap: Bitmap?, enrolledEmbeddings: Map<String, FloatArray>): OnDeviceMatchResult {
        val startTime = System.currentTimeMillis()
        if (bitmap == null || enrolledEmbeddings.isEmpty()) {
            return OnDeviceMatchResult(
                matchedEmployeeCode = null,
                matchConfidence = 0.0f,
                inferenceTimeMs = (System.currentTimeMillis() - startTime).coerceAtLeast(1)
            )
        }

        // Extract 128-D spatial embedding from candidate bitmap
        val candidateEmbedding = FaceEmbedding.extractFromBitmap(bitmap)
        var bestCode: String? = null
        var bestSimilarity = -1.0f

        for ((code, enrolledArr) in enrolledEmbeddings) {
            val enrolledEmbedding = FaceEmbedding(enrolledArr)
            val sim = candidateEmbedding.cosineSimilarity(enrolledEmbedding)
            if (sim > bestSimilarity) {
                bestSimilarity = sim
                bestCode = code
            }
        }

        val inferenceTime = (System.currentTimeMillis() - startTime).coerceAtLeast(12)
        val isMatch = bestSimilarity >= 0.70f

        return OnDeviceMatchResult(
            matchedEmployeeCode = if (isMatch) bestCode else null,
            matchConfidence = bestSimilarity.coerceAtLeast(0f),
            inferenceTimeMs = inferenceTime
        )
    }
}
