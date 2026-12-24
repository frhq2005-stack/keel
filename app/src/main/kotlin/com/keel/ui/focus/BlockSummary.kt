package com.keel.ui.focus

import com.keel.domain.BlockSchedule
import com.keel.domain.UnlockRule
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

/** Short human summary of what a group requires. Presentation only. */
fun UnlockRule.summary(): String = when (this) {
    is UnlockRule.All -> if (habits.size == 1) "1 habit" else "All ${habits.size} habits"
    is UnlockRule.AnyOf -> "Any $needed of ${habits.size}"
    is UnlockRule.One -> "1 habit"
}

/** Short human summary of when a group is active. Presentation only. */
fun BlockSchedule.summary(): String = when (this) {
    is BlockSchedule.Always -> "Every day"
    is BlockSchedule.Days -> days.sortedBy { it.value }.joinToString(", ") { it.short() }
    is BlockSchedule.Window -> "${start} to ${end} · ${days.sortedBy { it.value }.joinToString(", ") { it.short() }}"
}

private fun DayOfWeek.short(): String =
    getDisplayName(TextStyle.SHORT, Locale.getDefault())
