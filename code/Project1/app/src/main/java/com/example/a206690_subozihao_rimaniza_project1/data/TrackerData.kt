package com.example.a206690_subozihao_rimaniza_project1.data

/**
 * Lab 4 - Task 2 (data class).
 * One object models everything the app knows about the tracker: who the user is
 * and where they are against their goal. Because it is immutable, the ViewModel
 * can hand it to any screen and every screen sees the same numbers.
 */
data class TrackerData(
    val name: String,
    val matric: String,
    val dailyGoal: Int,
    val totalSteps: Int
) {
    val progress: Float
        get() = if (dailyGoal <= 0) 0f else (totalSteps.toFloat() / dailyGoal).coerceIn(0f, 1f)

    val calories: Int
        get() = (totalSteps * 0.064).toInt()

    val activeMinutes: Int
        get() = 45 + ((totalSteps - 8450).coerceAtLeast(0) / 120)

    val remaining: Int
        get() = (dailyGoal - totalSteps).coerceAtLeast(0)
}

/** One row in the history list. Two fields is the minimum the lab asks for. */
data class DailyRecord(
    val day: String,
    val steps: Int,
    val note: String
)
