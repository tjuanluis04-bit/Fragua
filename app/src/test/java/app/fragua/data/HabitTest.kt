package app.fragua.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class HabitTest {
    private val zone: ZoneId = ZoneId.of("UTC")

    // 2026-01-05 es lunes.
    private val monday: LocalDate = LocalDate.of(2026, 1, 5)

    private fun habit(
        days: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7),
        done: Set<String> = emptySet(),
    ) = Habit(
        id = "h",
        name = "Leer",
        packageName = "x.y",
        appLabel = "Y",
        hour = 7,
        minute = 30,
        days = days,
        done = done,
    )

    private fun at(date: LocalDate, hour: Int, minute: Int): ZonedDateTime =
        date.atTime(hour, minute).atZone(zone)

    @Test
    fun nextTriggerIsTodayWhenStillAhead() {
        assertEquals(at(monday, 7, 30), habit().nextTrigger(at(monday, 6, 0)))
    }

    @Test
    fun nextTriggerIsTomorrowWhenAlreadyPassed() {
        assertEquals(at(monday.plusDays(1), 7, 30), habit().nextTrigger(at(monday, 8, 0)))
    }

    @Test
    fun nextTriggerSkipsDaysThatDoNotApply() {
        // Solo lunes (1) y viernes (5); desde el martes toca el viernes.
        val h = habit(days = setOf(1, 5))
        assertEquals(at(monday.plusDays(4), 7, 30), h.nextTrigger(at(monday.plusDays(1), 12, 0)))
    }

    @Test
    fun nextTriggerIsStrictlyAfterNow() {
        assertEquals(at(monday.plusDays(1), 7, 30), habit().nextTrigger(at(monday, 7, 30)))
    }

    @Test
    fun noDaysMeansNoTrigger() {
        assertNull(habit(days = emptySet()).nextTrigger(at(monday, 0, 0)))
    }

    @Test
    fun nextPendingSkipsDaysAlreadyDone() {
        val h = habit(done = setOf(monday.toString()))
        assertEquals(at(monday.plusDays(1), 7, 30), h.nextPending(at(monday, 6, 0)))
    }

    @Test
    fun streakCountsConsecutiveScheduledDays() {
        val h = habit(done = setOf(monday.toString(), monday.minusDays(1).toString(), monday.minusDays(2).toString()))
        assertEquals(3, h.streak(monday))
    }

    @Test
    fun streakStaysAliveWhileTodayIsStillOpen() {
        val h = habit(done = setOf(monday.minusDays(1).toString(), monday.minusDays(2).toString()))
        assertEquals(2, h.streak(monday))
    }

    @Test
    fun streakBreaksOnMissedScheduledDay() {
        val h = habit(done = setOf(monday.toString(), monday.minusDays(2).toString()))
        assertEquals(1, h.streak(monday))
    }

    @Test
    fun daysThatDoNotApplyNeverBreakTheStreak() {
        // Lunes y miércoles; el martes no toca.
        val wednesday = monday.plusDays(2)
        val h = habit(days = setOf(1, 3), done = setOf(wednesday.toString(), monday.toString()))
        assertEquals(2, h.streak(wednesday))
    }

    @Test
    fun withDoneAddsAndRemovesADay() {
        val marked = habit().withDone(monday, true)
        assertTrue(marked.isDoneOn(monday))
        assertFalse(marked.withDone(monday, false).isDoneOn(monday))
    }

    @Test
    fun dayMasksRoundTrip() {
        assertEquals(ALL_DAYS, maskOf(daysOf(ALL_DAYS)))
        assertEquals(setOf(1, 2, 3, 4, 5), daysOf(WEEKDAYS))
        assertEquals(setOf(6, 7), daysOf(WEEKEND))
    }
}
