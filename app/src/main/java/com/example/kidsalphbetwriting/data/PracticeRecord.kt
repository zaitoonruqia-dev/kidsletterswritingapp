package com.ruqiazaitoon.kidsalphbetwriting.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "practice_history")
data class PracticeRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val letter: String,
    val timestamp: Long = System.currentTimeMillis()
)
