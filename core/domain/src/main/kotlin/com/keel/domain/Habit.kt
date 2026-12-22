package com.keel.domain

@JvmInline
value class HabitId(val value: String)

data class Habit(
    val id: HabitId,
    val name: String,
)
