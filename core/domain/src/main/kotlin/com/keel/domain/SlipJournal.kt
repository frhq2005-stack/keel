package com.keel.domain

import java.time.LocalDate
import kotlinx.serialization.Serializable

/** One logged slip: when, what set it off, how it felt. Mood is optional. */
@Serializable
data class SlipRecord(
    val habitId: HabitId,
    @Serializable(with = LocalDateSerializer::class) val date: LocalDate,
    val minuteOfDay: Int,
    val trigger: SlipTrigger = SlipTrigger.UNKNOWN,
    val mood: SlipMood? = null,
) {
    init {
        require(minuteOfDay in 0..1439) { "minuteOfDay must be 0..1439" }
    }
}

enum class SlipTrigger { UNKNOWN, BOREDOM, STRESS, TIREDNESS, PHONE, SOCIAL, HABIT, OTHER }

enum class SlipMood { CALM, ANXIOUS, SAD, ANGRY, NUMB, HAPPY }

enum class HourBand { NIGHT, MORNING, AFTERNOON, EVENING }

fun bandOf(minuteOfDay: Int): HourBand {
    val hour = minuteOfDay.coerceIn(0, 1439) / 60
    return when {
        hour >= 22 || hour < 6 -> HourBand.NIGHT
        hour < 12 -> HourBand.MORNING
        hour < 18 -> HourBand.AFTERNOON
        else -> HourBand.EVENING
    }
}

/** Counts for one week, so the UI can say what pattern it sees without inventing one. */
data class WeeklyPattern(
    val total: Int,
    val byTrigger: Map<SlipTrigger, Int>,
    val byBand: Map<HourBand, Int>,
) {
    val mostCommonTrigger: SlipTrigger? get() = byTrigger.maxByOrNull { it.value }?.key
    val nightSlips: Int get() = byBand[HourBand.NIGHT] ?: 0
}

/** Slips in the Monday-to-Sunday week starting at [weekStart]. */
fun weeklyPattern(entries: List<SlipRecord>, weekStart: LocalDate): WeeklyPattern {
    val week = weekStart..weekStart.plusDays(6)
    val inWeek = entries.filter { it.date in week }
    return WeeklyPattern(
        total = inWeek.size,
        byTrigger = inWeek.groupingBy { it.trigger }.eachCount(),
        byBand = inWeek.groupingBy { bandOf(it.minuteOfDay) }.eachCount(),
    )
}
