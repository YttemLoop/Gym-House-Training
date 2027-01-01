package com.yttem.gymhousetraining

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RestTimerEngineTest {
    private class FakeClock(var now: Long = 0L) {
        fun advance(seconds: Int) { now += seconds * 1_000L }
    }

    @Test
    fun timerPolicyUsesMostSpecificAvailableSetting() {
        val settings = RestTimerSettings(
            globalSeconds = 90,
            planSeconds = mapOf("strength" to 120),
            exerciseSeconds = mapOf("row" to 150)
        )

        assertEquals(90, RestTimerPolicy.resolve(settings))
        assertEquals(120, RestTimerPolicy.resolve(settings, planId = "strength"))
        assertEquals(150, RestTimerPolicy.resolve(settings, "strength", "row"))
        assertEquals(45, RestTimerPolicy.resolve(settings, "strength", "row", 45))
    }

    @Test
    fun timerCanBePausedAndResumedWithoutCountingPausedTime() {
        val clock = FakeClock()
        val timer = RestTimerEngine { clock.now }

        timer.start(90)
        clock.advance(30)
        assertEquals(60, timer.pause().remainingSeconds)

        clock.advance(300)
        assertEquals(RestTimerStatus.PAUSED, timer.snapshot().status)
        assertEquals(60, timer.snapshot().remainingSeconds)

        timer.resume()
        clock.advance(10)
        assertEquals(50, timer.snapshot().remainingSeconds)
    }

    @Test
    fun extensionAddsTimeToCurrentRemainingDuration() {
        val clock = FakeClock()
        val timer = RestTimerEngine { clock.now }

        timer.start(60)
        clock.advance(20)
        assertEquals(70, timer.addTime(30).remainingSeconds)
    }

    @Test
    fun reachingZeroCompletesTimerButDoesNotAdvanceWorkout() {
        val clock = FakeClock()
        val timer = RestTimerEngine { clock.now }

        timer.start(15)
        clock.advance(15)
        assertEquals(RestTimerStatus.COMPLETED, timer.snapshot().status)
        assertEquals(0, timer.snapshot().remainingSeconds)
        assertTrue(timer.shouldPlayAlert())
    }

    @Test
    fun completedTimerCanShowOvertimeAndSnoozeAlert() {
        val clock = FakeClock()
        val timer = RestTimerEngine { clock.now }

        timer.start(10)
        clock.advance(12)
        assertEquals(RestTimerStatus.OVERTIME, timer.snapshot().status)
        assertEquals(2, timer.snapshot().overtimeSeconds)

        timer.delayAlert(30)
        assertFalse(timer.shouldPlayAlert())
        clock.advance(29)
        assertFalse(timer.shouldPlayAlert())
        clock.advance(1)
        assertTrue(timer.shouldPlayAlert())
    }

    @Test
    fun extendingAfterZeroStartsANewRestCountdown() {
        val clock = FakeClock()
        val timer = RestTimerEngine { clock.now }

        timer.start(5)
        clock.advance(5)
        timer.snapshot()
        assertEquals(RestTimerStatus.RUNNING, timer.addTime(30).status)
        assertEquals(30, timer.snapshot().remainingSeconds)
    }

    @Test
    fun runningTimerRestoresFromWallClockDeadline() {
        val clock = FakeClock(5_000L)
        val timer = RestTimerEngine { clock.now }

        val restored = timer.restore(
            persistedStatus = RestTimerStatus.RUNNING,
            remainingSeconds = 60,
            deadlineEpochMillis = 70_000L,
            nowEpochMillis = 40_000L
        )
        assertEquals(RestTimerStatus.RUNNING, restored.status)
        assertEquals(30, restored.remainingSeconds)

        clock.advance(10)
        assertEquals(20, timer.snapshot().remainingSeconds)
    }

    @Test
    fun expiredRunningTimerRestoresAsOvertime() {
        val clock = FakeClock(9_000L)
        val timer = RestTimerEngine { clock.now }

        val restored = timer.restore(
            persistedStatus = RestTimerStatus.RUNNING,
            remainingSeconds = 30,
            deadlineEpochMillis = 50_000L,
            nowEpochMillis = 53_000L
        )
        assertEquals(RestTimerStatus.OVERTIME, restored.status)
        assertEquals(3, restored.overtimeSeconds)
    }

    @Test
    fun pausedTimerRestoresWithoutCountingTimeAway() {
        val clock = FakeClock(2_000L)
        val timer = RestTimerEngine { clock.now }

        val restored = timer.restore(
            persistedStatus = RestTimerStatus.PAUSED,
            remainingSeconds = 45,
            deadlineEpochMillis = null,
            nowEpochMillis = 500_000L
        )
        clock.advance(120)
        assertEquals(RestTimerStatus.PAUSED, restored.status)
        assertEquals(45, timer.snapshot().remainingSeconds)
    }

    @Test
    fun zeroSecondsDisablesCountdown() {
        val clock = FakeClock()
        val timer = RestTimerEngine { clock.now }

        assertEquals(RestTimerStatus.IDLE, timer.start(0).status)
        clock.advance(600)
        assertEquals(RestTimerStatus.IDLE, timer.snapshot().status)
    }
}
