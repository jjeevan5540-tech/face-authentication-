package com.example

import com.example.biometric.FaceEmbedding
import com.example.biometric.FaceMatcher
import com.example.data.model.EmployeeEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FaceMatcherTest {

    @Test
    fun `identical face embeddings return 1_0 similarity`() {
        val emb1 = FaceEmbedding.generateDeterministicEmbedding("VT-101")
        val emb2 = FaceEmbedding.generateDeterministicEmbedding("VT-101")

        val sim = emb1.cosineSimilarity(emb2)
        assertEquals(1.0f, sim, 0.001f)
    }

    @Test
    fun `distinct employee embeddings have distinct vectors`() {
        val emb1 = FaceEmbedding.generateDeterministicEmbedding("VT-101")
        val emb2 = FaceEmbedding.generateDeterministicEmbedding("VT-102")

        val sim = emb1.cosineSimilarity(emb2)
        assertTrue("Different employee codes should have different embeddings (sim=$sim)", sim < 0.95f)
    }

    @Test
    fun `matching against empty employee list returns no match`() {
        val candidate = FaceEmbedding.generateDeterministicEmbedding("VT-UNKNOWN")
        val result = FaceMatcher.findBestMatch(candidate, emptyList())

        assertFalse(result.isMatch)
        assertNull(result.matchedEmployeeCode)
        assertNull(result.matchedEmployee)
    }

    @Test
    fun `matching against enrolled employee returns valid match when similarity exceeds threshold`() {
        val enrolled = listOf(
            EmployeeEntity(
                employeeCode = "VT-101",
                fullName = "Rajesh Sharma",
                department = "Engineering",
                designation = "Lead Architect",
                email = "rajesh@vervenest.com",
                faceVectorJson = FaceEmbedding.generateDeterministicEmbedding("VT-101").toJson()
            ),
            EmployeeEntity(
                employeeCode = "VT-102",
                fullName = "Ananya Verma",
                department = "AI Research",
                designation = "ML Engineer",
                email = "ananya@vervenest.com",
                faceVectorJson = FaceEmbedding.generateDeterministicEmbedding("VT-102").toJson()
            )
        )

        val candidate = FaceEmbedding.generateDeterministicEmbedding("VT-101")
        val result = FaceMatcher.findBestMatch(candidate, enrolled)

        assertTrue("Expected biometric match for VT-101", result.isMatch)
        assertEquals("VT-101", result.matchedEmployeeCode)
        assertEquals("Rajesh Sharma", result.matchedEmployee?.fullName)
        assertTrue(result.similarityScore >= FaceMatcher.MATCH_THRESHOLD)
    }
}
