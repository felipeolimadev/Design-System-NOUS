package com.nous.designsystem.ui.glass

/**
 * Experimental online frame policy. One-frame delay allows adjacent duplicate
 * deliveries to be reconciled before they affect pressure. Missing or conflicting
 * deadlines are unknown, never replaced by the refresh-period estimate.
 * A dropped callback or out-of-order identity breaks consecutive evidence.
 * Keep the highest observed identity across these breaks: stale deliveries
 * must not become a new streak before an explicit reset.
 */
internal class DeadlinePressure {
    data class Frame(val identity: Long, val total: Long, val deadline: Long)
    data class Decision(val pressured: Boolean, val late: Boolean?)
    private var pending: Frame? = null
    private var conflict = false
    private var highestIdentity = 0L
    private var slow = 0
    private var fast = 0
    var pressured = false
        private set

    fun offer(frame: Frame, dropped: Int = 0): Decision {
        if (dropped > 0 || frame.identity <= 0) {
            highestIdentity = maxOf(highestIdentity, frame.identity)
            return discardEvidence()
        }
        val previous = pending
        if (previous != null && frame.identity == previous.identity) {
            if (frame != previous) conflict = true
            return Decision(pressured, null)
        }
        if (frame.identity <= highestIdentity) return discardEvidence()
        highestIdentity = frame.identity
        if (previous == null) {
            pending = frame
            return Decision(pressured, null)
        }
        val valid = !conflict && previous.total > 0 && previous.deadline > 0
        pending = frame
        conflict = false
        if (!valid) {
            breakStreak()
            return Decision(pressured, null)
        }
        val late = previous.total >= previous.deadline
        if (late) {
            fast = 0
            slow = (slow + 1).coerceAtMost(4)
            if (slow >= 4) pressured = true
        } else {
            slow = 0
            fast = (fast + 1).coerceAtMost(12)
            if (fast >= 12) pressured = false
        }
        return Decision(pressured, late)
    }

    private fun discardEvidence(): Decision {
        pending = null
        conflict = false
        breakStreak()
        return Decision(pressured, null)
    }

    private fun breakStreak() { slow = 0; fast = 0 }

    fun reset() {
        highestIdentity = 0L
        pending = null
        conflict = false
        breakStreak()
        pressured = false
    }
}
