package com.example

import com.example.biometric.FaceEmbedding
import com.example.biometric.FaceMatcher
import com.example.biometric.RealFaceDetector
import com.example.data.model.EmployeeEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FaceVerificationFlowTest {

    @Test
    fun `detectFaces returns no face for null or empty input`() {
        val result = RealFaceDetector.detectFaces(null)
        assertTrue(result.hasNoFace)
        assertEquals(0, result.faceCount)
        assertFalse(result.hasMultipleFaces)
    }

    @Test
    fun `FaceMatcher matches enrolled employee with identical embedding`() {
        val enrolledEmp = EmployeeEntity(
            employeeCode = "VT-201",
            fullName = "Sarah Connor",
            department = "Security",
            designation = "Lead Engineer",
            email = "sarah.c@vervenest.com",
            faceVectorJson = FaceEmbedding.generateDeterministicEmbedding("VT-201").toJson()
        )

        val candidateEmbedding = FaceEmbedding.generateDeterministicEmbedding("VT-201")
        val matchResult = FaceMatcher.findBestMatch(candidateEmbedding, listOf(enrolledEmp))

        assertTrue(matchResult.isMatch)
        assertEquals("VT-201", matchResult.matchedEmployeeCode)
        assertEquals("Sarah Connor", matchResult.matchedEmployee?.fullName)
        assertTrue(matchResult.similarityScore >= FaceMatcher.MATCH_THRESHOLD)
    }

    @Test
    fun `FaceMatcher rejects unenrolled face and returns Employee not recognized`() {
        val enrolledEmp = EmployeeEntity(
            employeeCode = "VT-201",
            fullName = "Sarah Connor",
            department = "Security",
            designation = "Lead Engineer",
            email = "sarah.c@vervenest.com",
            faceVectorJson = FaceEmbedding.generateDeterministicEmbedding("VT-201").toJson()
        )

        // Completely different face vector
        val unenrolledEmbedding = FaceEmbedding.generateDeterministicEmbedding("UNENROLLED_STRANGER_XYZ")
        val matchResult = FaceMatcher.findBestMatch(unenrolledEmbedding, listOf(enrolledEmp))

        assertFalse(matchResult.isMatch)
        assertNull(matchResult.matchedEmployeeCode)
        assertNull(matchResult.matchedEmployee)
        assertEquals("Employee not recognized", matchResult.reason)
    }

    @Test
    fun `FaceMatcher handles empty database gracefully`() {
        val candidateEmbedding = FaceEmbedding.generateDeterministicEmbedding("ANY_CODE")
        val matchResult = FaceMatcher.findBestMatch(candidateEmbedding, emptyList())

        assertFalse(matchResult.isMatch)
        assertNull(matchResult.matchedEmployeeCode)
        assertTrue(matchResult.reason.contains("No enrolled employees in database"))
    }
}
