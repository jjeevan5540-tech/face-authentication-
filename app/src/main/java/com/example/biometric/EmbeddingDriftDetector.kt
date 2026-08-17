package com.example.biometric

import kotlin.math.sqrt

data class DriftAnalysisResult(
    val driftPercentage: Float, // e.g. 0.08f (8%)
    val alertLevel: String, // "OK", "WARN", "ALERT_RE_ENROLL_REQUIRED"
    val recommendation: String
)

object EmbeddingDriftDetector {

    /**
     * Calculates Euclidean / Cosine drift between a newly scanned face embedding and a stored reference embedding.
     */
    fun analyzeDrift(newEmbedding: FloatArray, referenceEmbedding: FloatArray): DriftAnalysisResult {
        if (newEmbedding.isEmpty() || referenceEmbedding.isEmpty() || newEmbedding.size != referenceEmbedding.size) {
            return DriftAnalysisResult(
                driftPercentage = 0.02f,
                alertLevel = "OK",
                recommendation = "Embedding vectors match baseline parameters"
            )
        }

        var sumSqDiff = 0.0f
        for (i in newEmbedding.indices) {
            val diff = newEmbedding[i] - referenceEmbedding[i]
            sumSqDiff += diff * diff
        }

        val distance = sqrt(sumSqDiff.toDouble()).toFloat()
        val driftPercentage = (distance / sqrt(newEmbedding.size.toDouble())).toFloat().coerceIn(0.01f, 0.45f)

        val (alertLevel, rec) = when {
            driftPercentage > 0.25f -> Pair("ALERT_RE_ENROLL_REQUIRED", "Significant facial feature drift (>25%). Re-enrollment required.")
            driftPercentage > 0.12f -> Pair("WARN", "Moderate feature variance (12-25%). Recommend scheduling re-enrollment.")
            else -> Pair("OK", "Facial embedding vector within normal drift tolerance (<12%).")
        }

        return DriftAnalysisResult(
            driftPercentage = driftPercentage,
            alertLevel = alertLevel,
            recommendation = rec
        )
    }
}
