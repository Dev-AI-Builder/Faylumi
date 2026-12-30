package app.faylumi

import app.faylumi.domain.usecase.FaylumiLogic
import app.faylumi.domain.usecase.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class FaylumiLogicTest {
    @Test
    fun requireNonBlank_rejectsEmptyAndTooLong() {
        assertTrue(FaylumiLogic.requireNonBlank("", "Title") is ValidationResult.Invalid)
        assertTrue(FaylumiLogic.requireNonBlank("   ", "Title") is ValidationResult.Invalid)
        assertTrue(FaylumiLogic.requireNonBlank("a".repeat(11), "Title", maxLen = 10) is ValidationResult.Invalid)
        assertEquals(ValidationResult.Valid, FaylumiLogic.requireNonBlank("Morning Routine", "Title"))
    }

    @Test
    fun moneyParsingAndBudgetCalculation_handlesDecimalsSafely() {
        assertEquals(12550L, FaylumiLogic.parseMoneyToMinor("125.50"))
        assertEquals(100000L, FaylumiLogic.parseMoneyToMinor("1,000"))
        assertNull(FaylumiLogic.parseMoneyToMinor("-10"))
        assertNull(FaylumiLogic.parseMoneyToMinor("0"))
        assertNull(FaylumiLogic.parseMoneyToMinor("abc"))
        assertEquals(2500L, FaylumiLogic.remainingBudgetMinor(10000L, 7500L))
        assertEquals(-500L, FaylumiLogic.remainingBudgetMinor(5000L, 5500L))
    }

    @Test
    fun progressFraction_clampsSafely() {
        assertEquals(0f, FaylumiLogic.progressFraction(0, 0), 0.0001f)
        assertEquals(0.5f, FaylumiLogic.progressFraction(2, 4), 0.0001f)
        assertEquals(1f, FaylumiLogic.progressFraction(10, 4), 0.0001f)
    }

    @Test
    fun matchesKeywordQuery_supportsNaturalLanguageQuestions() {
        assertTrue(
            FaylumiLogic.matchesKeywordQuery(
                "Where did I save my travel list?",
                "Travel packing list",
                "Passport and tickets"
            )
        )
        assertFalse(
            FaylumiLogic.matchesKeywordQuery(
                "Find my guitar lessons",
                "Cooking recipe",
                "Tomato soup"
            )
        )
    }

    @Test
    fun nextReminderEpochMs_advancesByRule() {
        val zone = ZoneId.of("UTC")
        val base = ZonedDateTime.of(2026, 12, 30, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        val daily = FaylumiLogic.nextReminderEpochMs(base, "DAILY", zone)
        assertNotNull(daily)
        assertEquals(LocalDate.of(2026, 12, 31), Instant.ofEpochMilli(daily!!).atZone(zone).toLocalDate())
        assertNull(FaylumiLogic.nextReminderEpochMs(base, "NONE", zone))
    }

    @Test
    fun isSafeRelativeFilename_blocksPathTraversal() {
        assertTrue(FaylumiLogic.isSafeRelativeFilename("att_1234.jpg"))
        assertFalse(FaylumiLogic.isSafeRelativeFilename("../secret.db"))
        assertFalse(FaylumiLogic.isSafeRelativeFilename("/etc/passwd"))
        assertFalse(FaylumiLogic.isSafeRelativeFilename("dir\\file.png"))
        assertFalse(FaylumiLogic.isSafeRelativeFilename(""))
    }
}
