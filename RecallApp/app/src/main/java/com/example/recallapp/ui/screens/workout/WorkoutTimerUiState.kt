package com.example.recallapp.ui.screens.workout

enum class TimerStatus {
    IDLE,
    LOADING,
    RUNNING,
    PAUSED,
    FINISHED,
    ERROR
}

data class WorkoutTimerUiState(
    val totalSeconds: Int = 30,
    val timeLeftSeconds: Int = 30,
    val status: TimerStatus = TimerStatus.IDLE,
    val hasNotificationPermission: Boolean = false,
    val permissionRequested: Boolean = false,
    val errorMessage: String? = null
)
