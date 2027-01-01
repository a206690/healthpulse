package com.example.a206690_subozihao_rimaniza_project2.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a206690_subozihao_rimaniza_project2.data.DailyRecord
import com.example.a206690_subozihao_rimaniza_project2.data.StepRepository
import com.example.a206690_subozihao_rimaniza_project2.data.TrackerData
import com.example.a206690_subozihao_rimaniza_project2.data.cloud.FirestoreRepository
import com.example.a206690_subozihao_rimaniza_project2.data.local.AppDatabase
import com.example.a206690_subozihao_rimaniza_project2.data.local.StepRecordEntity
import com.example.a206690_subozihao_rimaniza_project2.data.remote.AirQualityService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Project 2 - one ViewModel for the whole app.
 *
 * Pillars:
 *   1. Room      : repository + records + data (from Lab 5)
 *   2. REST API  : refreshAirQuality() -> AirUiState (Retrofit, Open-Meteo)
 *   3. Firestore : syncToCloud() / loadCommunity() -> CloudUiState
 *   4. Sensor    : the Motion screen owns the SensorEventListener and calls
 *                  addRecord() when the user saves the counted steps.
 *
 * Network calls live here (viewModelScope), so a rotation does not cancel them
 * and every screen sees the same state.
 */
class TrackerViewModel(app: Application) : AndroidViewModel(app) {

    private val repository: StepRepository
    private val firestore: FirestoreRepository

    init {
        val dao = AppDatabase.getInstance(app).recordDao()
        repository = StepRepository(dao)
        firestore = FirestoreRepository(app)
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

    // ------------------------------------------------------------------ REST --
    private val _airState = MutableStateFlow<AirUiState>(AirUiState.Idle)
    val airState: StateFlow<AirUiState> = _airState.asStateFlow()

    /**
     * Calls GET /v1/air-quality with the UKM Bangi coordinates. The response is
     * converted to AirQualityResponse by Gson, then to the four numbers shown
     * on the Environment screen.
     */
    fun refreshAirQuality() {
        viewModelScope.launch {
            _airState.value = AirUiState.Loading
            try {
                val response = AirQualityService.api.current(BANGI_LAT, BANGI_LON)
                val current = response.current
                _airState.value = if (current != null) {
                    AirUiState.Success(current)
                } else {
                    AirUiState.Error("The API returned no current values.")
                }
            } catch (e: Exception) {
                _airState.value = AirUiState.Error(e.message ?: "Network error")
            }
        }
    }

    // ------------------------------------------------------------------ CLOUD -
    private val _cloudState = MutableStateFlow<CloudUiState>(CloudUiState.Idle)
    val cloudState: StateFlow<CloudUiState> = _cloudState.asStateFlow()

    /** True when google-services.json was present at build time. */
    val cloudAvailable: Boolean get() = firestore.available

    /** Uploads the whole Room list to community_records in Firestore. */
    fun syncToCloud() {
        viewModelScope.launch {
            _cloudState.value = CloudUiState.Working("Uploading ${records.value.size} records ...")
            try {
                val n = firestore.pushRecords(_profile.value.matric, records.value)
                _cloudState.value = CloudUiState.Done("Synced $n records to Firestore.")
            } catch (e: Exception) {
                _cloudState.value = CloudUiState.Error(e.message ?: "Firestore error")
            }
        }
    }

    /** Reads the newest documents of the shared community collection. */
    fun loadCommunity() {
        viewModelScope.launch {
            _cloudState.value = CloudUiState.Working("Loading community feed ...")
            try {
                val items = firestore.fetchCommunity()
                _cloudState.value = CloudUiState.Done("Loaded ${items.size} community records.", items)
            } catch (e: Exception) {
                _cloudState.value = CloudUiState.Error(e.message ?: "Firestore error")
            }
        }
    }

    // ---------------------------------------------------------------- RECORDS -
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

    companion object {
        /** UKM Bangi, Selangor - the location used by the Environment screen. */
        const val BANGI_LAT = 2.9236
        const val BANGI_LON = 101.7747
    }
}
