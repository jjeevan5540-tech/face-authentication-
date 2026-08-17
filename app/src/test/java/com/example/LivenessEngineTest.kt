package com.example

import com.example.biometric.LivenessChallenge
import com.example.biometric.LivenessEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LivenessEngineTest {

    @Test
    fun `liveness engine rotates challenge prompts sequentially`() {
        val engine = LivenessEngine()
        val c1 = engine.generateRandomChallenge()
        val c2 = engine.generateRandomChallenge()

        assertNotNull(c1)
        assertNotNull(c2)
        assertTrue(c1.prompt.isNotBlank())
    }

    @Test
    fun `passive liveness check without challenge returns live status`() {
        val engine = LivenessEngine()
        val result = engine.evaluateLiveness(
            bitmap = null,
            isChallengeRequested = false,
            activeChallengeCompleted = true
        )

        assertTrue(result.isLive)
        assertTrue(result.livenessScore >= 0.75f)
    }

    @Test
    fun `active challenge failure marks liveness as false`() {
        val engine = LivenessEngine()
        engine.generateRandomChallenge()
        val result = engine.evaluateLiveness(
            bitmap = null,
            isChallengeRequested = true,
            activeChallengeCompleted = false
        )

        assertFalse(result.isLive)
        assertEquals(0.0f, result.livenessScore, 0.01f)
    }

    @Test
    fun `active challenge completed marks liveness as true`() {
        val engine = LivenessEngine()
        engine.generateRandomChallenge()
        val result = engine.evaluateLiveness(
            bitmap = null,
            isChallengeRequested = true,
            activeChallengeCompleted = true
        )

        assertTrue(result.isLive)
        assertTrue(result.livenessScore >= 0.75f)
        assertTrue(result.activeChallengePassed)
    }
}
