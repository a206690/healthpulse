package com.example.a206690_subozihao_rimaniza_project2.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Lab 5 - Part 2 (2) DAO.
 *
 * No SQL is written in the ViewModel or the screens - every query lives here.
 * getAll() returns a Flow, so Room re-runs the query and re-emits whenever the
 * table changes. That is what makes the UI update on its own.
 */
@Dao
interface StepRecordDao {

    @Insert
    suspend fun insert(record: StepRecordEntity)

    @Query("SELECT * FROM records ORDER BY id DESC")
    fun getAll(): Flow<List<StepRecordEntity>>

    @Delete
    suspend fun delete(record: StepRecordEntity)

    /** Used by deleteRecord(): the UI only has (day, steps, note), not the row id. */
    @Query("DELETE FROM records WHERE day = :day AND steps = :steps AND note = :note")
    suspend fun deleteByContent(day: String, steps: Int, note: String)

    @Query("DELETE FROM records")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM records")
    suspend fun count(): Int
}
