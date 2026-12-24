package com.keel.domain

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Block rules are data, and decide() is one pure function over them.
 * Time is always passed in: no clock, no zone, no Android types here.
 */

@Serializable
@JvmInline
value class BlockGroupId(val value: String) {
    override fun toString(): String = value
}

/** What a group blocks. One app package or one website host. */
@Serializable
sealed interface BlockTarget {
    @Serializable
    @SerialName("app")
    data class App(val packageName: String) : BlockTarget {
        init {
            require(packageName.isNotBlank()) { "packageName must not be blank" }
        }
    }

    @Serializable
    @SerialName("website")
    data class Website(val host: String) : BlockTarget {
        init {
            require(host.isNotBlank()) { "host must not be blank" }
        }
    }
}

/** When a group is active. Outside its schedule an app is never blocked by it. */
@Serializable
sealed interface BlockSchedule {
    fun isActive(at: LocalDateTime): Boolean

    @Serializable
    @SerialName("always")
    data object Always : BlockSchedule {
        override fun isActive(at: LocalDateTime): Boolean = true
    }

    @Serializable
    @SerialName("days")
    data class Days(
        @Serializable(with = DayOfWeekSetSerializer::class) val days: Set<DayOfWeek>,
    ) : BlockSchedule {
        init {
            require(days.isNotEmpty()) { "days must not be empty" }
        }

        override fun isActive(at: LocalDateTime): Boolean = at.dayOfWeek in days
    }

    /**
     * A time window on the chosen days, e.g. Fri 22:00 to 02:00. When [start]
     * is after [end] the window crosses midnight and [days] means the day it
     * starts on, so Saturday 01:00 is still inside Friday's window.
     */
    @Serializable
    @SerialName("window")
    data class Window(
        @Serializable(with = DayOfWeekSetSerializer::class) val days: Set<DayOfWeek>,
        @Serializable(with = LocalTimeSerializer::class) val start: LocalTime,
        @Serializable(with = LocalTimeSerializer::class) val end: LocalTime,
    ) : BlockSchedule {
        init {
            require(days.isNotEmpty()) { "days must not be empty" }
            require(start != end) { "an empty window is never active; omit the group instead" }
        }

        override fun isActive(at: LocalDateTime): Boolean {
            val time = at.toLocalTime()
            val day = at.dayOfWeek
            return if (start < end) {
                day in days && time >= start && time < end
            } else {
                (day in days && time >= start) || (day.previous() in days && time < end)
            }
        }
    }
}

private fun DayOfWeek.previous(): DayOfWeek =
    if (this == DayOfWeek.MONDAY) DayOfWeek.SUNDAY else DayOfWeek.of(value - 1)

/** What the user must do before a group stops blocking. */
@Serializable
sealed interface UnlockRule {
    val habits: Set<HabitId>

    fun isSatisfied(done: Set<HabitId>): Boolean

    /** How many more habits are needed. Zero when satisfied. */
    fun habitsLeft(done: Set<HabitId>): Int

    @Serializable
    @SerialName("all")
    data class All(override val habits: Set<HabitId>) : UnlockRule {
        init {
            require(habits.isNotEmpty()) { "name at least one habit" }
        }

        override fun isSatisfied(done: Set<HabitId>): Boolean = done.containsAll(habits)
        override fun habitsLeft(done: Set<HabitId>): Int = (habits - done).size
    }

    @Serializable
    @SerialName("any_of")
    data class AnyOf(override val habits: Set<HabitId>, val needed: Int) : UnlockRule {
        init {
            require(habits.isNotEmpty()) { "name at least one habit" }
            require(needed in 1..habits.size) { "needed must fit the habits" }
        }

        private fun doneCount(done: Set<HabitId>): Int = done.count { it in habits }
        override fun isSatisfied(done: Set<HabitId>): Boolean = doneCount(done) >= needed
        override fun habitsLeft(done: Set<HabitId>): Int = (needed - doneCount(done)).coerceAtLeast(0)
    }

    @Serializable
    @SerialName("one")
    data class One(val habit: HabitId) : UnlockRule {
        override val habits: Set<HabitId> get() = setOf(habit)
        override fun isSatisfied(done: Set<HabitId>): Boolean = habit in done
        override fun habitsLeft(done: Set<HabitId>): Int = if (habit in done) 0 else 1
    }
}

/** How hard a group is to loosen. S4 (emergency pass) always exists on top of these. */
@Serializable
enum class Strictness {
    /** S1: block screen can be dismissed after a short wait. */
    Soft,
    /** S2: loosening the group waits 1 to 72 h; tightening is instant. */
    Firm,
    /** S3: S2 plus optional uninstall protection (device admin). */
    Locked,
}

/** One named set of targets with one schedule and one unlock rule. */
@Serializable
data class BlockGroup(
    val id: BlockGroupId,
    val name: String,
    val targets: Set<BlockTarget>,
    val schedule: BlockSchedule = BlockSchedule.Always,
    val unlock: UnlockRule,
    val strictness: Strictness = Strictness.Firm,
) {
    init {
        require(name.isNotBlank()) { "name must not be blank" }
        require(targets.isNotEmpty()) { "block at least one target" }
    }
}
