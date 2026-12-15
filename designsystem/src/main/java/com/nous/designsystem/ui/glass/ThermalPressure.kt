package com.nous.designsystem.ui.glass

/** Android thermal status codes 0..6; unknown readings cannot clear pressure. */
internal class ThermalPressure {
    var pressured: Boolean = false
        private set
    var status: Int? = null
        private set
    private var coolSince: Long? = null

    fun update(value: Int, nowMs: Long): Boolean {
        status = value.takeIf { it in 0..6 }
        when {
            value in 3..6 -> {
                pressured = true
                coolSince = null
            }
            value in 0..1 -> {
                if (pressured && coolSince == null) coolSince = nowMs
                recover(nowMs)
            }
            else -> coolSince = null
        }
        return pressured
    }

    fun recover(nowMs: Long): Boolean {
        val since = coolSince
        if (since != null && nowMs >= since && nowMs - since >= RecoveryMs) {
            pressured = false
            coolSince = null
        }
        return pressured
    }

    fun remainingRecoveryMs(nowMs: Long): Long? =
        coolSince?.let { (RecoveryMs - (nowMs - it).coerceAtLeast(0L)).coerceAtLeast(0L) }

    companion object {
        const val RecoveryMs = 5_000L
    }
}
