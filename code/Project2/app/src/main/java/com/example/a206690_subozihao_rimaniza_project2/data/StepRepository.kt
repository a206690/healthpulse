package com.example.a206690_subozihao_rimaniza_project2.data

import com.example.a206690_subozihao_rimaniza_project2.data.local.StepRecordDao
import com.example.a206690_subozihao_rimaniza_project2.data.local.StepRecordEntity
import kotlinx.coroutines.flow.Flow

/**
 * Lab 5 - Part 2 (4) Repository.
 *
 * Sits between the ViewModel and the DAO. The ViewModel never sees Room, and the
 * DAO never sees the UI. If the storage changes later, only this file changes.
 */
class StepRepository(private val dao: StepRecordDao) {

    val records: Flow<List<StepRecordEntity>> = dao.getAll()

    suspend fun add(day: String, steps: Int, note: String) {
        if (steps <= 0) return
        dao.insert(StepRecordEntity(day = day, steps = steps, note = note))
    }

    suspend fun remove(record: StepRecordEntity) =
        dao.deleteByContent(record.day, record.steps, record.note)

    suspend fun clear() = dao.deleteAll()

    suspend fun count(): Int = dao.count()
}
