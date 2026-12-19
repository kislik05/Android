//package com.example.recallapp.ui.screens.workout
//
//import android.app.Application
//import android.app.NotificationChannel
//import android.app.NotificationManager
//import android.content.Context
//import android.os.Build
//import androidx.core.app.NotificationCompat
//import androidx.lifecycle.AndroidViewModel
//import androidx.lifecycle.viewModelScope
//import kotlinx.coroutines.Job
//import kotlinx.coroutines.delay
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.flow.update
//import kotlinx.coroutines.launch
//
//class WorkoutTimerViewModel(application: Application) : AndroidViewModel(application) {
//
//    private val _uiState = MutableStateFlow(WorkoutTimerUiState())
//    val uiState: StateFlow<WorkoutTimerUiState> = _uiState.asStateFlow()
//
//    private var timerJob: Job? = null
//
//    companion object {
//        const val CHANNEL_ID = "workout_timer_channel"
//        const val NOTIFICATION_ID = 1001
//    }
//
//    init {
//        createNotificationChannel()
//    }
//
//    private fun createNotificationChannel() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            val name = "Workout Timer Notifications"
//            val descriptionText = "Notifies when your workout timer completes"
//            val importance = NotificationManager.IMPORTANCE_HIGH
//            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
//                description = descriptionText
//            }
//            val notificationManager =
//                getApplication<Application>().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//            notificationManager.createNotificationChannel(channel)
//        }
//    }
//
//    fun onPermissionResult(isGranted: Boolean) {
//        _uiState.update {
//            it.copy(
//                hasNotificationPermission = isGranted,
//                permissionRequested = true
//            )
//        }
//    }
//
//    fun setTotalSeconds(seconds: Int) {
//        if (_uiState.value.status == TimerStatus.RUNNING || _uiState.value.status == TimerStatus.LOADING) return
//        _uiState.update {
//            it.copy(
//                totalSeconds = seconds,
//                timeLeftSeconds = seconds,
//                status = TimerStatus.IDLE
//            )
//        }
//    }
//
//    /**
//     * Defense Requirement 4: Double-tap Protection.
//     * Prevents starting multiple parallel timer jobs if the user rapidly clicks "Start".
//     */
//    fun startTimer() {
//        val currentState = _uiState.value
//        if (timerJob?.isActive == true || currentState.status == TimerStatus.RUNNING || currentState.status == TimerStatus.LOADING) {
//            return
//        }
//
//        if (currentState.status == TimerStatus.FINISHED || currentState.status == TimerStatus.ERROR) {
//            _uiState.update { it.copy(timeLeftSeconds = it.totalSeconds) }
//        }
//
//        _uiState.update { it.copy(status = TimerStatus.RUNNING, errorMessage = null) }
//
//        timerJob = viewModelScope.launch {
//            try {
//                while (_uiState.value.timeLeftSeconds > 0) {
//                    delay(1000L)
//                    _uiState.update { state ->
//                        state.copy(timeLeftSeconds = state.timeLeftSeconds - 1)
//                    }
//                }
//                _uiState.update { it.copy(status = TimerStatus.FINISHED) }
//
//                // Defense Requirement 2: Say "Yes" - Send notification upon completion
//                sendNotification()
//            } catch (e: Exception) {
//                _uiState.update {
//                    it.copy(
//                        status = TimerStatus.ERROR,
//                        errorMessage = e.message ?: "Timer execution failed."
//                    )
//                }
//            }
//        }
//    }
//
//    fun pauseTimer() {
//        if (_uiState.value.status == TimerStatus.RUNNING) {
//            timerJob?.cancel()
//            _uiState.update { it.copy(status = TimerStatus.PAUSED) }
//        }
//    }
//
//    fun resetTimer() {
//        timerJob?.cancel()
//        _uiState.update {
//            it.copy(
//                timeLeftSeconds = it.totalSeconds,
//                status = TimerStatus.IDLE,
//                errorMessage = null
//            )
//        }
//    }
//
//    /**
//     * Defense Requirement 5: Break It (Simulate Failure).
//     * Transitions state: LOADING -> ERROR with Retry option.
//     */
//    fun triggerSimulatedError() {
//        timerJob?.cancel()
//        _uiState.update { it.copy(status = TimerStatus.LOADING, errorMessage = null) }
//        viewModelScope.launch {
//            delay(800L) // Simulate brief loading before failure
//            _uiState.update {
//                it.copy(
//                    status = TimerStatus.ERROR,
//                    errorMessage = "Simulated Workout Timer Fault! Hardware sensor / coroutine disconnected."
//                )
//            }
//        }
//    }
//
//    fun retry() {
//        timerJob?.cancel()
//        _uiState.update {
//            it.copy(
//                timeLeftSeconds = it.totalSeconds,
//                status = TimerStatus.IDLE,
//                errorMessage = null
//            )
//        }
//    }
//
//    private fun sendNotification() {
//        if (!_uiState.value.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            // Defense Requirement 1: Say "No" - App handles missing notification permission gracefully
//            return
//        }
//
//        val context = getApplication<Application>()
//        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
//            .setSmallIcon(android.R.drawable.ic_dialog_info)
//            .setContentTitle("Workout Completed! 🏋️‍♂️")
//            .setContentText("Great job! Your timer of ${_uiState.value.totalSeconds}s has finished.")
//            .setPriority(NotificationCompat.PRIORITY_HIGH)
//            .setAutoCancel(true)
//
//        val notificationManager =
//            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//        notificationManager.notify(NOTIFICATION_ID, builder.build())
//    }
//}
