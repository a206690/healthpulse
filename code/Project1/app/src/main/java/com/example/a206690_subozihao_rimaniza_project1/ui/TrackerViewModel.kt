package com.example.a206690_subozihao_rimaniza_project1.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.example.a206690_subozihao_rimaniza_project1.data.DailyRecord
import com.example.a206690_subozihao_rimaniza_project1.data.TrackerData

/**
 * Lab 4 - Task 2 (ViewModel).
 *
 * The ViewModel owns the data. Screens never hold their own copy, they observe
 * these StateFlows, so the same numbers appear on every screen and they survive
 * a configuration change (rotating the device) because the ViewModel outlives
 * the activity.
 */
class   TrackerViewModel : ViewModel() {

    private val _data = MutableStateFlow(
        TrackerData(
            name = "Subo Zihao",
            matric = "A206690",
            dailyGoal = 10000,
            totalSteps = 8450
        )
    )
    val data: StateFlow<TrackerData> = _data.asStateFlow()

    private val _records = MutableStateFlow(
        listOf(
            DailyRecord("Monday, 3 Nov", 9120, "Walked to class"),
            DailyRecord("Sunday, 2 Nov", 7480, "Rest day"),
            DailyRecord("Saturday, 1 Nov", 11240, "Morning run"),
            DailyRecord("Friday, 31 Oct", 8930, "Library and back")
        )
    )
    val records: StateFlow<List<DailyRecord>> = _records.asStateFlow()

    /** Called by the Home screen's Add Steps button. */
    fun addSteps(added: Int) {
        if (added <= 0) return
        _data.update { it.copy(totalSteps = it.totalSteps + added) }
        _records.update { list ->
            listOf(DailyRecord("Today (just now)", added, "Added from the tracker")) + list
        }
    }

    /** Called by the Log activity form: appends one record to the list. */
    fun addRecord(day: String, steps: Int, note: String) {
        if (steps <= 0) return
        _records.update { list -> listOf(DailyRecord(day, steps, note)) + list }
    }

    /** Called by the Profile screen. */
    fun setGoal(goal: Int) {
        if (goal > 0) _data.update { it.copy(dailyGoal = goal) }
    }

    fun setName(name: String) {
        if (name.isNotBlank()) _data.update { it.copy(name = name.trim()) }
    }
}
