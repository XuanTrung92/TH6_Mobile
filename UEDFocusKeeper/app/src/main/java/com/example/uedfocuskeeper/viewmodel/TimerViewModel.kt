package com.example.uedfocuskeeper.viewmodel

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.uedfocuskeeper.data.StudySessionDao
import com.example.uedfocuskeeper.service.TimerService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import androidx.core.content.ContextCompat

enum class TimerStatus { IDLE, RUNNING, PAUSED }

class TimerViewModel(private val studySessionDao: StudySessionDao) : ViewModel() {

    private val _courseName = MutableStateFlow("")
    val courseName: StateFlow<String> = _courseName.asStateFlow()

    private val _totalTimeInSeconds = MutableStateFlow(25 * 60)
    val totalTimeInSeconds: StateFlow<Int> = _totalTimeInSeconds.asStateFlow()

    private val _timeLeftInSeconds = MutableStateFlow(25 * 60)
    val timeLeftInSeconds: StateFlow<Int> = _timeLeftInSeconds.asStateFlow()

    private val _timerStatus = MutableStateFlow(TimerStatus.IDLE)
    val timerStatus: StateFlow<TimerStatus> = _timerStatus.asStateFlow()

    private val _finishEvent = MutableSharedFlow<String>()
    val finishEvent = _finishEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            TimerService.timeLeftFlow.collect { time ->
                if (TimerService.isRunningFlow.value) {
                    _timeLeftInSeconds.value = time
                    // Nếu thời gian về 0, cập nhật trạng thái UI
                    if (time == 0 && _timerStatus.value == TimerStatus.RUNNING) {
                        handleSessionFinished()
                    }
                }
            }
        }
    }

    fun updateCourseName(name: String) { _courseName.value = name }

    fun updateTotalTime(minutes: Int) {
        val seconds = minutes * 60
        _totalTimeInSeconds.value = seconds
        if (_timerStatus.value == TimerStatus.IDLE) {
            _timeLeftInSeconds.value = seconds
        }
    }

    fun startTimer(context: Context) {
        if (_courseName.value.isBlank()) return
        _timerStatus.value = TimerStatus.RUNNING
        val intent = Intent(context, TimerService::class.java).apply {
            action = "START"
            putExtra("DURATION", _timeLeftInSeconds.value)
            putExtra("COURSE_NAME", _courseName.value)
        }
        ContextCompat.startForegroundService(context, intent)
    }

    fun pauseTimer(context: Context) {
        _timerStatus.value = TimerStatus.PAUSED
        context.startService(Intent(context, TimerService::class.java).apply { action = "STOP" })
    }

    fun resetTimer(context: Context) {
        _timerStatus.value = TimerStatus.IDLE
        _timeLeftInSeconds.value = _totalTimeInSeconds.value
        context.startService(Intent(context, TimerService::class.java).apply { action = "STOP" })
    }

    private fun handleSessionFinished() {
        val finalCourseName = _courseName.value
        _timerStatus.value = TimerStatus.IDLE
        _timeLeftInSeconds.value = _totalTimeInSeconds.value

        // ViewModel không gọi insertSession nữa vì Service đã làm việc đó
        viewModelScope.launch {
            _finishEvent.emit("Chúc mừng! Bạn đã hoàn thành phiên học: $finalCourseName")
        }
    }
}

class TimerViewModelFactory(private val dao: StudySessionDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TimerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TimerViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}