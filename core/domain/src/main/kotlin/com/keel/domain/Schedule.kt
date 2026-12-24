package com.keel.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * When a habit is expected.
 *
 * [isDueOn] takes the dates already done so that quota schedules (N per week) can
 * answer honestly. Dates are always local dates supplied by the caller; the domain
 * never reads a clock or a time zone, so DST and travel cannot change a result.
 */
@Serializable
sealed interface Schedule {

    fun isDueOn(date: LocalDate, done: Set<LocalDate>): Boolean

    @Serializable
    @SerialName("daily")
    data object Daily : Schedule {
        override fun isDueOn(date: LocalDate, done: Set<LocalDate>): Boolean = true
    }

    @Serializable
    @SerialName("weekdays")
    data class Weekdays(
        @Serializable(with = DayOfWeekSetSerializer::class)
        val days: Set<DayOfWeek>,
    ) : Schedule {
        override fun isDueOn(date: LocalDate, done: Set<LocalDate>): Boolean = date.dayOfWeek in days
    }

    /**
     * N times in each ISO week (Monday to Sunday). Due on every day of the week
     * until the quota is met, so the user may do it early.
     */
    @Serializable
    @SerialName("per_week")
    data class PerWeek(val times: Int) : Schedule {
        init {
            require(times > 0) { "times must be positive" }
        }

        override fun isDueOn(date: LocalDate, done: Set<LocalDate>): Boolean =
            done.count { it in weekOf(date) } < times
    }

    /**
     * Every N days counting from [anchor]. The anchor itself is a due day.
     * Days before the anchor are never due.
     */
    @Serializable
    @SerialName("every_n_days")
    data class EveryNDays(
        val n: Int,
        @Serializable(with = LocalDateSerializer::class)
        val anchor: LocalDate,
    ) : Schedule {
        init {
            require(n > 0) { "n must be positive" }
        }

        override fun isDueOn(date: LocalDate, done: Set<LocalDate>): Boolean {
            val days = ChronoUnit.DAYS.between(anchor, date)
            return days >= 0 && days % n == 0L
        }
    }
}

/** Monday to Sunday week containing [date]. */
fun weekOf(date: LocalDate): ClosedRange<LocalDate> {
    val monday = date.minusDays((date.dayOfWeek.value - 1).toLong())
    return monday..monday.plusDays(6)
}
