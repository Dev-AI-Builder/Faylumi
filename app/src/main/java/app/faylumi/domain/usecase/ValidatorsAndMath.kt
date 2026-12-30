package app.faylumi.domain.usecase

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Currency
import java.util.Locale

sealed class ValidationResult {
    data object Valid : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()
}

/**
 * Pure Kotlin validation, calculation, search, and reminder recurrence rules.
 */
object FaylumiLogic {
    const val MAX_IMPORT_BYTES = 10 * 1024 * 1024 // 10 MB

    fun requireNonBlank(value: String, fieldName: String, maxLen: Int = 500): ValidationResult {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return ValidationResult.Invalid("$fieldName is required.")
        if (trimmed.length > maxLen) return ValidationResult.Invalid("$fieldName must be at most $maxLen characters.")
        return ValidationResult.Valid
    }

    /** Parses decimal currency text (e.g. "125.50") into minor units (12550) safely. */
    fun parseMoneyToMinor(raw: String): Long? {
        val cleaned = raw.trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        return try {
            val bd = BigDecimal(cleaned)
            if (bd <= BigDecimal.ZERO) return null
            bd.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact()
        } catch (_: Exception) {
            null
        }
    }

    fun formatMoneyMinor(amountMinor: Long, currencyCode: String = "INR", locale: Locale = Locale.getDefault()): String {
        return try {
            val fmt = NumberFormat.getCurrencyInstance(locale)
            fmt.currency = Currency.getInstance(currencyCode)
            fmt.format(BigDecimal.valueOf(amountMinor).movePointLeft(2))
        } catch (_: Exception) {
            "$currencyCode %.2f".format(amountMinor / 100.0)
        }
    }

    fun remainingBudgetMinor(limitMinor: Long, spentMinor: Long): Long = limitMinor - spentMinor

    fun progressFraction(completed: Int, total: Int): Float {
        if (total <= 0) return 0f
        return (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    }

    fun matchesKeywordQuery(query: String, vararg fields: String): Boolean {
        val normalizedQuery = query.trim().lowercase(Locale.ROOT)
        if (normalizedQuery.isEmpty()) return true
        val tokens = normalizedQuery
            .split(Regex("[^\\p{L}\\p{M}\\p{N}]+"))
            .filter { it.length >= 2 || (normalizedQuery.length == 1 && it.isNotEmpty()) }
        if (tokens.isEmpty()) return true
        val haystack = fields.joinToString(" ").lowercase(Locale.ROOT)
        // Ignore common conversational question prefixes for "What was that?" queries.
        val stopWords = setOf("where", "did", "i", "save", "my", "find", "show", "me", "the", "what", "was", "that")
        val meaningful = tokens.filterNot { it in stopWords }.ifEmpty { tokens }
        return meaningful.all { token -> haystack.contains(token) }
    }

    fun nextReminderEpochMs(currentEpochMs: Long, repeatRule: String, zone: ZoneId = ZoneId.systemDefault()): Long? {
        val zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(currentEpochMs), zone)
        return when (repeatRule.uppercase(Locale.ROOT)) {
            "DAILY" -> zdt.plusDays(1).toInstant().toEpochMilli()
            "WEEKLY" -> zdt.plusWeeks(1).toInstant().toEpochMilli()
            "MONTHLY" -> zdt.plusMonths(1).toInstant().toEpochMilli()
            "YEARLY" -> zdt.plusYears(1).toInstant().toEpochMilli()
            else -> null
        }
    }

    fun isSafeRelativeFilename(rawName: String?): Boolean {
        if (rawName.isNullOrBlank()) return false
        if (rawName.contains("..") || rawName.contains('/') || rawName.contains('\\')) return false
        return true
    }

    fun parseIsoDateOrNull(raw: String?): LocalDate? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        return try {
            LocalDate.parse(trimmed)
        } catch (_: Exception) {
            null
        }
    }
}
