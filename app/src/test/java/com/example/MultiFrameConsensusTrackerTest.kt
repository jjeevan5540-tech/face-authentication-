package com.example

import com.example.biometric.MatchStatusType
import com.example.biometric.MultiFrameConsensusTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MultiFrameConsensusTrackerTest {

    private lateinit var tracker: MultiFrameConsensusTracker

    @Before
    fun setup() {
        tracker = MultiFrameConsensusTracker(
            consensusFrames = 5,
            debounceDurationMillis = 30 * 60 * 1000L
        )
    }

    @Test
    fun testConsensusReachedOnlyAfterNFrames() {
        // Frames 1 to 4: Pending
        for (i in 1..4) {
            val status = tracker.evaluateFrame(
                candidateCode = "VT-101",
                candidateName = "Rajesh Sharma",
                confidence = 0.95f,
                isFaceDetected = true
            )
            assertEquals(MatchStatusType.PENDING, status.status)
            assertEquals(i, status.consensusCount)
            assertEquals(5, status.requiredConsensus)
            assertNull(tracker.getConsensus())
        }

        // Frame 5: Consensus Confirmed
        val finalStatus = tracker.evaluateFrame(
            candidateCode = "VT-101",
            candidateName = "Rajesh Sharma",
            confidence = 0.95f,
            isFaceDetected = true
        )
        assertEquals(MatchStatusType.CONFIRMED, finalStatus.status)
        assertEquals(5, finalStatus.consensusCount)
        assertEquals("VT-101", tracker.getConsensus())
    }

    @Test
    fun testConsensusBreaksOnUnenrolledFrame() {
        // 3 consecutive match votes
        tracker.addVote("VT-101")
        tracker.addVote("VT-101")
        tracker.addVote("VT-101")

        // 1 unenrolled / null vote
        tracker.addVote(null)

        // 1 match vote
        tracker.addVote("VT-101")

        assertNull("Consensus should fail if any frame in window is null/different", tracker.getConsensus())
    }

    @Test
    fun testUnenrolledFaceIsDiscardedInMemory() {
        val status = tracker.evaluateFrame(
            candidateCode = null,
            candidateName = null,
            confidence = 0f,
            isFaceDetected = true
        )
        assertEquals(MatchStatusType.UNENROLLED, status.status)
        assertNull(status.employeeCode)
        assertNull(tracker.getConsensus())
    }

    @Test
    fun testDebouncePreventsRepeatLogging() {
        val now = 1000000000000L
        tracker.markAttendanceLogged("VT-101", now)

        assertTrue(tracker.isDebounced("VT-101", now + 5000L))

        val status = tracker.evaluateFrame(
            candidateCode = "VT-101",
            candidateName = "Rajesh Sharma",
            confidence = 0.96f,
            isFaceDetected = true,
            now = now + 60000L // 1 minute later
        )

        assertEquals(MatchStatusType.DEBOUNCED, status.status)
        assertTrue(status.debounceRemainingSeconds > 0)

        // After 31 minutes, debounce expires
        assertFalse(tracker.isDebounced("VT-101", now + (31 * 60 * 1000L)))
    }
}
