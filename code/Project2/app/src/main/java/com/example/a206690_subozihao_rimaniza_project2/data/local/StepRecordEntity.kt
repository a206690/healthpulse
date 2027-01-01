package com.example.a206690_subozihao_rimaniza_project2.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Lab 5 - Part 2 (1) Entity.
 *
 * One row of the "records" table. Room needs a primary key; autoGenerate lets
 * SQLite hand out the id so two records on the same day do not collide.
 */
@Entity(tableName = "records")
data class StepRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val day: String,
    val steps: Int,
    val note: String
)
