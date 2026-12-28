package com.yttem.gymhousetraining

/**
 * Pure Kotlin rest-timer domain logic. The UI supplies a monotonic clock
 * (Android: SystemClock.elapsedRealtime) and renders snapshots.
 * It deliberately never advances a workout or starts the next set.
 */
enum class RestTimerStatus { IDLE, RUNNING, PAUSED, COMPLETED, OVERTIME, INTERRUPTED }

data class RestTimerSettings(
    val globalSeconds: Int = 90,
    val planSeconds: Map<String, Int> = emptyMap(),
    val exerciseSeconds: Map<String, Int> = emptyMap()
)

object RestTimerPolicy {
    const val MIN_SECONDS = 0
    const val MAX_SECONDS = 600

    fun resolve(
        settings: RestTimerSettings,
        planId: String? = null,
        exerciseId: String? = null,
        oneOffSeconds: Int? = null
    ): Int {
        val selected = oneOffSeconds
            ?: exerciseId?.let(settings.exerciseSeconds::get)
            ?: planId?.let(settings.planSeconds::get)
            ?: settings.globalSeconds
        return selected.coerceIn(MIN_SECONDS, MAX_SECONDS)
    }
}

data class RestTimerSnapshot(
    val status: RestTimerStatus,
    val remainingSeconds: Int,
    val overtimeSeconds: Int,
    val alertSnoozedUntilMillis: Long?
) {
    val isRunning: Boolean get() = status == RestTimerStatus.RUNNING
    val isFinished: Boolean get() = status == RestTimerStatus.COMPLETED || status == RestTimerStatus.OVERTIME
}

class RestTimerEngine(private val monotonicNowMillis: () -> Long) {
    private var status = RestTimerStatus.IDLE
    private var remainingMillis = 0L
    private var anchorMillis: Long? = null
    private var completedAtMillis: Long? = null
    private var alertSnoozedUntilMillis: Long? = null

    fun start(durationSeconds: Int): RestTimerSnapshot {
        require(durationSeconds in RestTimerPolicy.MIN_SECONDS..RestTimerPolicy.MAX_SECONDS)
        alertSnoozedUntilMillis = null
        completedAtMillis = null
        if (durationSeconds == 0) {
            status = RestTimerStatus.IDLE
            remainingMillis = 0L
            anchorMillis = null
        } else {
            status = RestTimerStatus.RUNNING
            remainingMillis = durationSeconds * 1_000L
            anchorMillis = monotonicNowMillis()
        }
        return snapshot()
    }

    fun pause(): RestTimerSnapshot {
        settleRunningTimer()
        if (status == RestTimerStatus.RUNNING) {
            status = RestTimerStatus.PAUSED
            anchorMillis = null
        }
        return snapshot()
    }

    fun resume(): RestTimerSnapshot {
        if (status == RestTimerStatus.PAUSED && remainingMillis > 0L) {
            status = RestTimerStatus.RUNNING
            anchorMillis = monotonicNowMillis()
        }
        return snapshot()
    }

    /** Adds time to the remaining rest, including after the timer reached zero. */
    fun addTime(seconds: Int): RestTimerSnapshot {
        require(seconds in 1..600)
        settleRunningTimer()
        remainingMillis = (if (status == RestTimerStatus.RUNNING || status == RestTimerStatus.PAUSED) {
            remainingMillis
        } else {
            0L
        }) + seconds * 1_000L
        completedAtMillis = null
        alertSnoozedUntilMillis = null
        status = if (anchorMillis == null) RestTimerStatus.PAUSED else RestTimerStatus.RUNNING
        if (status == RestTimerStatus.RUNNING) anchorMillis = monotonicNowMillis()
        return snapshot()
    }

    /**
     * Delays the alert after the countdown has completed. It does not restart
     * the countdown, start a set, or change the completed/overtime state.
     */
    fun delayAlert(seconds: Int): RestTimerSnapshot {
        require(seconds in 1..600)
        settleRunningTimer()
        if (status == RestTimerStatus.COMPLETED || status == RestTimerStatus.OVERTIME) {
            alertSnoozedUntilMillis = monotonicNowMillis() + seconds * 1_000L
        }
        return snapshot()
    }

    fun shouldPlayAlert(): Boolean {
        settleRunningTimer()
        if (status != RestTimerStatus.COMPLETED && status != RestTimerStatus.OVERTIME) return false
        val snoozedUntil = alertSnoozedUntilMillis ?: return true
        return monotonicNowMillis() >= snoozedUntil
    }

    fun finish(): RestTimerSnapshot {
        status = RestTimerStatus.IDLE
        remainingMillis = 0L
        anchorMillis = null
        completedAtMillis = null
        alertSnoozedUntilMillis = null
        return snapshot()
    }

    fun markInterrupted(): RestTimerSnapshot {
        settleRunningTimer()
        status = RestTimerStatus.INTERRUPTED
        anchorMillis = null
        return snapshot()
    }

    fun snapshot(): RestTimerSnapshot {
        settleRunningTimer()
        val remainingSeconds = if (status == RestTimerStatus.RUNNING || status == RestTimerStatus.PAUSED) {
            ceilSeconds(remainingMillis)
        } else 0
        val overtimeSeconds = if (status == RestTimerStatus.OVERTIME) {
            (((monotonicNowMillis() - (completedAtMillis ?: monotonicNowMillis())).coerceAtLeast(0L)) / 1_000L).toInt()
        } else 0
        return RestTimerSnapshot(status, remainingSeconds, overtimeSeconds, alertSnoozedUntilMillis)
    }

    private fun settleRunningTimer() {
        if (status != RestTimerStatus.RUNNING) return
        val anchor = anchorMillis ?: return
        val elapsed = (monotonicNowMillis() - anchor).coerceAtLeast(0L)
        remainingMillis -= elapsed
        anchorMillis = monotonicNowMillis()
        if (remainingMillis <= 0L) {
            completedAtMillis = anchor + (remainingMillis + elapsed).coerceAtLeast(0L)
            remainingMillis = 0L
            anchorMillis = null
            status = RestTimerStatus.COMPLETED
        }
    }

    private fun ceilSeconds(millis: Long): Int =
        ((millis.coerceAtLeast(0L) + 999L) / 1_000L).toInt()
}
