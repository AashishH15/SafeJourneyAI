package com.volkswagen.androidfrontend

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import android.os.CountDownTimer
import android.util.Log
/*
Adding time after warning alert and user has added more time
 */
class AddTimeTimer : ViewModel() {
    private val _timerState = MutableStateFlow(TimerState())
    val timerState: StateFlow<TimerState> = _timerState

    private var countdownTimer: CountDownTimer? = null

    data class TimerState(
        val minutes: Long = 0,
        val seconds: Long = 0,
        val isTimerRunning: Boolean = false,
        val finished: Boolean = false,
    )

    fun startTimer(addedMinutes: Int) {
        val addedMillis = addedMinutes * 60 * 1000L

        countdownTimer?.cancel() // Cancel any previous timer

        countdownTimer = object : CountDownTimer(addedMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsRemaining = millisUntilFinished / 1000
                val minutes = secondsRemaining / 60
                val seconds = secondsRemaining % 60

                viewModelScope.launch(Dispatchers.Main) {
                    _timerState.value = TimerState(minutes, seconds, true, false)
                    Log.d("Countdown", "Remaining: $minutes:$seconds")
                }
            }

            override fun onFinish() {
                viewModelScope.launch(Dispatchers.Main) {
                    _timerState.value = TimerState(0, 0, false, true)
                    Log.d("Countdown", "Countdown finished!")
                }
                countdownTimer = null
            }
        }.start()
    }

    fun cancelTimer() {
        countdownTimer?.cancel()
        countdownTimer = null
        viewModelScope.launch(Dispatchers.Main) {
            _timerState.value = TimerState(0, 0, false, false)
        }

    }
}