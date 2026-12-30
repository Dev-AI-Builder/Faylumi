package app.faylumi

import app.faylumi.core.common.DateGreeting
import app.faylumi.core.common.GreetingPeriod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

class DateGreetingTest {
    @Test
    fun periodFor_morningHours_returnsMorning() {
        assertEquals(GreetingPeriod.MORNING, DateGreeting.periodFor(LocalTime.of(5, 0)))
        assertEquals(GreetingPeriod.MORNING, DateGreeting.periodFor(LocalTime.of(9, 30)))
        assertEquals(GreetingPeriod.MORNING, DateGreeting.periodFor(LocalTime.of(11, 59)))
    }

    @Test
    fun periodFor_afternoonHours_returnsAfternoon() {
        assertEquals(GreetingPeriod.AFTERNOON, DateGreeting.periodFor(LocalTime.of(12, 0)))
        assertEquals(GreetingPeriod.AFTERNOON, DateGreeting.periodFor(LocalTime.of(16, 59)))
    }

    @Test
    fun periodFor_eveningAndNightHours_returnsEvening() {
        assertEquals(GreetingPeriod.EVENING, DateGreeting.periodFor(LocalTime.of(17, 0)))
        assertEquals(GreetingPeriod.EVENING, DateGreeting.periodFor(LocalTime.of(23, 45)))
        assertEquals(GreetingPeriod.EVENING, DateGreeting.periodFor(LocalTime.of(2, 15)))
    }

    @Test
    fun formatFullDate_includesYearAndMonth() {
        val date = LocalDate.of(2026, 12, 30)
        val formatted = DateGreeting.formatFullDate(date, Locale.ENGLISH)
        assertTrue(formatted.contains("2026"))
        assertTrue(formatted.contains("December"))
    }
}
