package com.ruqiazaitoon.kidsalphbetwriting.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PracticeDao {
    @Insert
    suspend fun insertRecord(record: PracticeRecord)

    @Query("SELECT * FROM practice_history ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<PracticeRecord>>
}
