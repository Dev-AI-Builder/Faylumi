package app.faylumi.core.common

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

enum class GreetingPeriod {
    MORNING,
    AFTERNOON,
    EVENING
}

/**
 * Pure Kotlin helper for time-of-day greetings and localized date labels.
 * Easy to unit test without Android framework dependencies.
 */
object DateGreeting {
    fun periodFor(time: LocalTime): GreetingPeriod = when (time.hour) {
        in 5..11 -> GreetingPeriod.MORNING
        in 12..16 -> GreetingPeriod.AFTERNOON
        else -> GreetingPeriod.EVENING
    }

    fun formatFullDate(date: LocalDate, locale: Locale = Locale.getDefault()): String {
        val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)
        return date.format(formatter)
    }
}
