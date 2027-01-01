package com.example.a206690_subozihao_rimaniza_project2.ui

import com.example.a206690_subozihao_rimaniza_project2.data.cloud.CommunityRecord
import com.example.a206690_subozihao_rimaniza_project2.data.remote.AirQualityCurrent

/**
 * Project 2 - UI state for the two network pillars.
 *
 * The ViewModel publishes one of these sealed classes; the screen only has to
 * draw the four cases (idle, loading, success, error). Keeping the network call
 * in the ViewModel means the result survives rotation.
 */
sealed interface AirUiState {
    data object Idle : AirUiState
    data object Loading : AirUiState
    data class Success(val current: AirQualityCurrent) : AirUiState
    data class Error(val message: String) : AirUiState
}

sealed interface CloudUiState {
    data object Idle : CloudUiState
    data class Working(val message: String) : CloudUiState
    data class Done(val message: String, val items: List<CommunityRecord> = emptyList()) : CloudUiState
    data class Error(val message: String) : CloudUiState
}
