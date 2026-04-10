package com.volkswagen.androidfrontend
import kotlinx.coroutines.*
/*
SAFE WALK: displaying initial timer for when safe walk is enabled and triggered
 */
class RouteTimer {
    private var timerJob: Job? = null
    private var elapsedTime: Long = 0
    private var timerScope: CoroutineScope? = null

    fun startTimer() {
        // stop existing timer if one is running when startTimer is called
        if (timerJob?.isActive == true) {
            return
        }
        timerScope = CoroutineScope(Dispatchers.Main)
        elapsedTime = 0
        timerJob = timerScope?.launch {
            while (true) {
                delay(1000)
                elapsedTime++
            }
        }
    }
    fun stopTimer(){
        timerJob?.cancel()
        timerScope?.cancel()
        timerJob = null
        timerScope = null
        elapsedTime = 0
    }
    fun resetTimer(){
        elapsedTime = 0
    }
    fun getTimeElapsed(): Int {
        return elapsedTime.toInt()
    }
    fun addTime(minutes: Long) {
        elapsedTime -= minutes * 60000
        if (elapsedTime < 0) {
            elapsedTime = 0
        }
    }
}