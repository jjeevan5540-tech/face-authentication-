package com.example.biometric

import java.util.ArrayDeque
import java.util.concurrent.ConcurrentHashMap

/**
 * Multi-frame consensus tracker and debounce engine for enrolled-only biometric attendance.
 *
 * Design Goals:
 * 1. DETECT every face in a frame.
 * 2. RECOGNIZE / MATCH against enrolled employee embeddings only.
 * 3. ACT (log attendance / confirm name) ONLY when a match clears the threshold across N consecutive frames.
 * 4. DISCARD unenrolled / unknown faces in-memory (no crop saved, no embedding stored, no log row written).
 * 5. DEBOUNCE repeat logging (prevent re-marking attendance for someone lingering in front of camera).
 */
data class FrameMatchStatus(
    val status: MatchStatusType, // CONFIRMED, PENDING, UNENROLLED, DEBOUNCED, NO_FACE
    val employeeCode: String? = null,
    val employeeName: String? = null,
    val confidence: Float = 0f,
    val consensusCount: Int = 0,
    val requiredConsensus: Int = 5,
    val debounceRemainingSeconds: Long = 0,
    val message: String = ""
)

enum class MatchStatusType {
    CONFIRMED,
    PENDING,
    UNENROLLED,
    DEBOUNCED,
    NO_FACE
}

class MultiFrameConsensusTracker(
    var consensusFrames: Int = 5,
    var debounceDurationMillis: Long = 30 * 60 * 1000L // 30 minutes default
) {
    private val votes: MutableList<String?> = mutableListOf()
    private val lastLoggedMap: ConcurrentHashMap<String, Long> = ConcurrentHashMap()

    @Synchronized
    fun addVote(employeeCode: String?) {
        if (votes.size >= consensusFrames) {
            votes.removeAt(0)
        }
        votes.add(employeeCode)
    }

    @Synchronized
    fun getConsensus(): String? {
        if (votes.size < consensusFrames) return null
        val first = votes.firstOrNull() ?: return null
        val allSame = votes.all { it == first }
        return if (allSame) first else null
    }

    @Synchronized
    fun getConsensusCount(candidateCode: String?): Int {
        if (candidateCode == null) return 0
        return votes.count { it == candidateCode }
    }

    @Synchronized
    fun reset() {
        votes.clear()
    }

    fun isDebounced(employeeCode: String, now: Long = System.currentTimeMillis()): Boolean {
        val lastLogged = lastLoggedMap[employeeCode] ?: return false
        return (now - lastLogged) < debounceDurationMillis
    }

    fun getDebounceRemainingSeconds(employeeCode: String, now: Long = System.currentTimeMillis()): Long {
        val lastLogged = lastLoggedMap[employeeCode] ?: return 0L
        val diff = debounceDurationMillis - (now - lastLogged)
        return if (diff > 0) diff / 1000L else 0L
    }

    fun markAttendanceLogged(employeeCode: String, timestamp: Long = System.currentTimeMillis()) {
        lastLoggedMap[employeeCode] = timestamp
    }

    /**
     * Evaluates a candidate match in the current frame and returns a comprehensive [FrameMatchStatus].
     */
    @Synchronized
    fun evaluateFrame(
        candidateCode: String?,
        candidateName: String?,
        confidence: Float,
        isFaceDetected: Boolean,
        now: Long = System.currentTimeMillis()
    ): FrameMatchStatus {
        if (!isFaceDetected) {
            reset()
            return FrameMatchStatus(
                status = MatchStatusType.NO_FACE,
                message = "No face in frame"
            )
        }

        // Add vote for current frame (null if unenrolled / no match)
        addVote(candidateCode)

        // Case 1: Unenrolled or below similarity threshold
        if (candidateCode == null) {
            return FrameMatchStatus(
                status = MatchStatusType.UNENROLLED,
                employeeCode = null,
                employeeName = null,
                confidence = 0f,
                consensusCount = 0,
                requiredConsensus = consensusFrames,
                message = "Unknown Face (Unenrolled - Discarded in memory)"
            )
        }

        // Case 2: Debounce check (already logged recently)
        if (isDebounced(candidateCode, now)) {
            val remainingSec = getDebounceRemainingSeconds(candidateCode, now)
            val remainingMin = (remainingSec / 60).coerceAtLeast(1)
            return FrameMatchStatus(
                status = MatchStatusType.DEBOUNCED,
                employeeCode = candidateCode,
                employeeName = candidateName,
                confidence = confidence,
                consensusCount = getConsensusCount(candidateCode),
                requiredConsensus = consensusFrames,
                debounceRemainingSeconds = remainingSec,
                message = "${candidateName ?: candidateCode} already logged (Debounce active: ${remainingMin}m left)"
            )
        }

        val confirmedCode = getConsensus()
        val currentCount = getConsensusCount(candidateCode)

        // Case 3: Consensus confirmed across N consecutive frames
        return if (confirmedCode != null && confirmedCode == candidateCode) {
            FrameMatchStatus(
                status = MatchStatusType.CONFIRMED,
                employeeCode = candidateCode,
                employeeName = candidateName,
                confidence = confidence,
                consensusCount = consensusFrames,
                requiredConsensus = consensusFrames,
                message = "Consensus Confirmed: ${candidateName ?: candidateCode} (${(confidence * 100).toInt()}%)"
            )
        } else {
            // Case 4: Candidate matched this frame, pending consensus
            FrameMatchStatus(
                status = MatchStatusType.PENDING,
                employeeCode = candidateCode,
                employeeName = candidateName,
                confidence = confidence,
                consensusCount = currentCount,
                requiredConsensus = consensusFrames,
                message = "Verifying ${candidateName ?: candidateCode}... ($currentCount/$consensusFrames frames)"
            )
        }
    }
}
