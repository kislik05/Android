package com.example.recallapp.ui.screens.workout

import android.app.Application
import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WorkoutTimerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(WorkoutTimerUiState())
    val uiState: StateFlow<WorkoutTimerUiState> = _uiState.asStateFlow()

    private val scheduler = WorkoutTimerScheduler(application)

    private val preferences = application.getSharedPreferences(
        TimerAlarmReceiver.PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private var timerJob: Job? = null
    private var endTimeMillis = 0L

    companion object {
        const val CHANNEL_ID = "workout_timer_channel"
        const val NOTIFICATION_ID = 1001
    }

    init {
        restoreTimer()
    }

    private fun saveTimer(
        status: TimerStatus,
        totalSeconds: Int,
        remainingSeconds: Int,
        endTime: Long
    ) {
        preferences.edit()
            .putString(TimerAlarmReceiver.KEY_STATUS, status.name)
            .putInt(TimerAlarmReceiver.KEY_TOTAL_SECONDS, totalSeconds)
            .putInt(TimerAlarmReceiver.KEY_REMAINING_SECONDS, remainingSeconds)
            .putLong(TimerAlarmReceiver.KEY_END_TIME, endTime)
            .apply()
    }

    private fun restoreTimer() {
        val savedStatus = preferences.getString(
            TimerAlarmReceiver.KEY_STATUS,
            TimerStatus.IDLE.name
        )

        val totalSeconds = preferences.getInt(
            TimerAlarmReceiver.KEY_TOTAL_SECONDS,
            30
        )

        val remainingSeconds = preferences.getInt(
            TimerAlarmReceiver.KEY_REMAINING_SECONDS,
            totalSeconds
        )

        endTimeMillis = preferences.getLong(
            TimerAlarmReceiver.KEY_END_TIME,
            0L
        )

        when (savedStatus) {
            TimerStatus.RUNNING.name -> {
                val remainingMillis =
                    endTimeMillis - SystemClock.elapsedRealtime()

                if (remainingMillis <= 0L) {
                    scheduler.cancel()

                    saveTimer(
                        TimerStatus.FINISHED,
                        totalSeconds,
                        0,
                        0L
                    )

                    _uiState.value = WorkoutTimerUiState(
                        totalSeconds = totalSeconds,
                        timeLeftSeconds = 0,
                        status = TimerStatus.FINISHED
                    )
                } else {
                    val seconds =
                        ((remainingMillis + 999L) / 1000L).toInt()

                    _uiState.value = WorkoutTimerUiState(
                        totalSeconds = totalSeconds,
                        timeLeftSeconds = seconds,
                        status = TimerStatus.RUNNING
                    )

                    startTicker()
                }
            }

            TimerStatus.PAUSED.name -> {
                _uiState.value = WorkoutTimerUiState(
                    totalSeconds = totalSeconds,
                    timeLeftSeconds = remainingSeconds,
                    status = TimerStatus.PAUSED
                )
            }

            TimerStatus.FINISHED.name -> {
                _uiState.value = WorkoutTimerUiState(
                    totalSeconds = totalSeconds,
                    timeLeftSeconds = 0,
                    status = TimerStatus.FINISHED
                )
            }

            else -> {
                _uiState.value = WorkoutTimerUiState(
                    totalSeconds = totalSeconds,
                    timeLeftSeconds = remainingSeconds,
                    status = TimerStatus.IDLE
                )
            }
        }
    }

    fun onPermissionResult(isGranted: Boolean) {
        _uiState.update {
            it.copy(
                hasNotificationPermission = isGranted,
                permissionRequested = true
            )
        }
    }

    fun setTotalSeconds(seconds: Int) {
        if (seconds <= 0) return

        val current = _uiState.value

        if (current.status == TimerStatus.RUNNING ||
            current.status == TimerStatus.LOADING
        ) return

        timerJob?.cancel()
        scheduler.cancel()

        endTimeMillis = 0L

        saveTimer(
            TimerStatus.IDLE,
            seconds,
            seconds,
            0L
        )

        _uiState.update {
            it.copy(
                totalSeconds = seconds,
                timeLeftSeconds = seconds,
                status = TimerStatus.IDLE,
                errorMessage = null
            )
        }
    }

    fun startTimer() {
        val current = _uiState.value

        if (current.status == TimerStatus.RUNNING ||
            current.status == TimerStatus.LOADING
        ) return

        timerJob?.cancel()

        val seconds = when (current.status) {
            TimerStatus.FINISHED,
            TimerStatus.ERROR -> current.totalSeconds

            else -> current.timeLeftSeconds
        }

        if (seconds <= 0) return

        endTimeMillis =
            SystemClock.elapsedRealtime() + seconds * 1000L

        scheduler.schedule(endTimeMillis)

        saveTimer(
            TimerStatus.RUNNING,
            current.totalSeconds,
            seconds,
            endTimeMillis
        )

        _uiState.update {
            it.copy(
                timeLeftSeconds = seconds,
                status = TimerStatus.RUNNING,
                errorMessage = null
            )
        }

        startTicker()
    }

    private fun startTicker() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            while (true) {
                val remainingMillis =
                    endTimeMillis - SystemClock.elapsedRealtime()

                if (remainingMillis <= 0L) {
                    _uiState.update {
                        it.copy(
                            timeLeftSeconds = 0,
                            status = TimerStatus.FINISHED
                        )
                    }
                    break
                }

                val remainingSeconds =
                    ((remainingMillis + 999L) / 1000L).toInt()

                _uiState.update {
                    it.copy(timeLeftSeconds = remainingSeconds)
                }

                delay(200L)
            }
        }
    }

    fun pauseTimer() {
        if (_uiState.value.status != TimerStatus.RUNNING) return

        timerJob?.cancel()
        timerJob = null

        scheduler.cancel()

        val remainingMillis =
            (endTimeMillis - SystemClock.elapsedRealtime())
                .coerceAtLeast(0L)

        val remainingSeconds =
            ((remainingMillis + 999L) / 1000L).toInt()

        endTimeMillis = 0L

        saveTimer(
            TimerStatus.PAUSED,
            _uiState.value.totalSeconds,
            remainingSeconds,
            0L
        )

        _uiState.update {
            it.copy(
                timeLeftSeconds = remainingSeconds,
                status = TimerStatus.PAUSED
            )
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        timerJob = null

        scheduler.cancel()
        endTimeMillis = 0L

        val totalSeconds = _uiState.value.totalSeconds

        saveTimer(
            TimerStatus.IDLE,
            totalSeconds,
            totalSeconds,
            0L
        )

        _uiState.update {
            it.copy(
                timeLeftSeconds = it.totalSeconds,
                status = TimerStatus.IDLE,
                errorMessage = null
            )
        }
    }

    fun retry() {
        resetTimer()
    }

    override fun onCleared() {
        // Do not cancel the alarm here.
        // The system alarm must survive ViewModel destruction.
        timerJob?.cancel()
        super.onCleared()
    }
}