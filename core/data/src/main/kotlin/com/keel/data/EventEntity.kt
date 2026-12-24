package com.keel.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * One row per domain event. The log is append-only: rows are never updated.
 * [hlc] is the hybrid logical clock used for ordering and sync; [id] is unique
 * per device, so re-inserting the same event is a no-op.
 */
@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val deviceId: String,
    val hlc: String,
    val schema: Int,
    val type: String,
    val payload: String,
)
