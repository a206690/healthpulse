package com.example.a206690_subozihao_rimaniza_lab5.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a206690_subozihao_rimaniza_lab5.data.DailyRecord
import com.example.a206690_subozihao_rimaniza_lab5.data.StepRepository
import com.example.a206690_subozihao_rimaniza_lab5.data.TrackerData
import com.example.a206690_subozihao_rimaniza_lab5.data.local.AppDatabase
import com.example.a206690_subozihao_rimaniza_lab5.data.local.StepRecordEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Lab 5 - Part 2 (5) ViewModel + Coroutines.
 *
 * The profile (name, goal) is still in memory - it is not part of the lab's
 * persistence requirement. Everything about the records now comes from Room:
 * the list, and the total, which is derived by summing the rows. That way the
 * home card can never disagree with the history list.
 */
class TrackerViewModel(app: Application) : AndroidViewModel(app) {

    private val repository: StepRepository

    init {
        val dao = AppDatabase.getInstance(app).recordDao()
        repository = StepRepository(dao)
    }

    /** Records straight from the database. Re-emits whenever the table changes. */
    val records: StateFlow<List<DailyRecord>> = repository.records
        .map { rows -> rows.map { DailyRecord(it.day, it.steps, it.note) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /** Only the editable profile lives in memory; totalSteps is ignored here. */
    private val _profile = MutableStateFlow(
        TrackerData(name = "Subo Zihao", matric = "A206690", dailyGoal = 10000, totalSteps = 0)
    )

    /** UI state = profile from memory + total computed from the database. */
    val data: StateFlow<TrackerData> =
        combine(_profile, records) { profile, rows ->
            profile.copy(totalSteps = rows.sumOf { it.steps })
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = _profile.value
        )

    /** Called by the Log activity form. Writes to Room, not to a list in memory. */
    fun addRecord(day: String, steps: Int, note: String) {
        if (steps <= 0) return
        viewModelScope.launch { repository.add(day, steps, note) }
    }

    fun deleteRecord(record: DailyRecord) {
        viewModelScope.launch {
            repository.remove(
                StepRecordEntity(day = record.day, steps = record.steps, note = record.note)
            )
        }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clear() }
    }

    fun setGoal(goal: Int) {
        if (goal > 0) _profile.update { it.copy(dailyGoal = goal) }
    }

    fun setName(name: String) {
        if (name.isNotBlank()) _profile.update { it.copy(name = name.trim()) }
    }
}
