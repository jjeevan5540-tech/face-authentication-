package com.example.biometric

import com.example.data.model.EmployeeEntity
import java.util.Locale

data class MatchResult(
    val matchedEmployeeCode: String?,
    val matchedEmployee: EmployeeEntity?,
    val similarityScore: Float, // Cosine similarity e.g. 0.884f
    val isMatch: Boolean,
    val confidencePercent: Float, // 0.0 to 100.0%
    val reason: String
)

object FaceMatcher {
    /**
     * Minimum cosine similarity threshold required to match an employee face biometrically.
     * High enough to reject unenrolled/different faces, while allowing natural lighting variations.
     */
    const val MATCH_THRESHOLD = 0.70f

    fun findBestMatch(
        candidateEmbedding: FaceEmbedding,
        enrolledEmployees: List<EmployeeEntity>
    ): MatchResult {
        if (enrolledEmployees.isEmpty()) {
            return MatchResult(
                matchedEmployeeCode = null,
                matchedEmployee = null,
                similarityScore = 0f,
                isMatch = false,
                confidencePercent = 0f,
                reason = "No enrolled employees in database. Please enroll an employee first."
            )
        }

        var bestMatchEmp: EmployeeEntity? = null
        var maxSimilarity = -1.0f

        for (employee in enrolledEmployees) {
            // Compare against all enrolled reference face embeddings for this employee (multi-angle / multi-sample gallery)
            val enrolledVectors = FaceEmbedding.parseAllEmbeddings(employee.faceVectorJson)
            for (enrolledVector in enrolledVectors) {
                val sim = candidateEmbedding.cosineSimilarity(enrolledVector)
                if (sim > maxSimilarity) {
                    maxSimilarity = sim
                    bestMatchEmp = employee
                }
            }
        }

        if (bestMatchEmp == null) {
            return MatchResult(
                matchedEmployeeCode = null,
                matchedEmployee = null,
                similarityScore = 0f,
                isMatch = false,
                confidencePercent = 0f,
                reason = "Employee not recognized"
            )
        }

        val isMatch = maxSimilarity >= MATCH_THRESHOLD
        val confidencePercent = (maxSimilarity * 100f).coerceIn(0f, 100f)

        val reason = if (isMatch) {
            "Biometric Match Found: ${bestMatchEmp.fullName} (${String.format(Locale.US, "%.1f", confidencePercent)}% Similarity)"
        } else {
            "Employee not recognized"
        }

        return MatchResult(
            matchedEmployeeCode = if (isMatch) bestMatchEmp.employeeCode else null,
            matchedEmployee = if (isMatch) bestMatchEmp else null,
            similarityScore = maxSimilarity.coerceAtLeast(0f),
            isMatch = isMatch,
            confidencePercent = confidencePercent,
            reason = reason
        )
    }
}
