package com.volkswagen.androidfrontend

import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.mapbox.navigation.base.trip.model.RouteProgress
import com.mapbox.navigation.base.trip.model.RouteProgressState
import com.mapbox.navigation.core.trip.session.RouteProgressObserver
import com.mapbox.navigation.base.trip.model.RouteProgressState.COMPLETE
import com.mapbox.navigation.base.trip.model.RouteProgressState.OFF_ROUTE
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.volkswagen.androidfrontend.RouteTimer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
SAFE WALK: for keeping progress of user on route
 */
interface TripProgressListener {
    fun onTriggerWarning()
    fun onArrivedSafely()
}
enum class RouteStateCheck {
    ON_ROUTE,
    OFF_ROUTE
}
class SafeWalkTripProgress(private val activity: MainActivity) {
    private val routeTimer = RouteTimer()
    private var listener: TripProgressListener? = null
    private var hasArrived = false
    private var timerStarted = false
    private var isOffRoute = false
    private var offRouteJob: Job? = null
    var global_state: RouteStateCheck = RouteStateCheck.ON_ROUTE
    fun setTripProgressListener(listener: TripProgressListener) {
        this.listener = listener
    }
    fun checkTimeElapsed(timeElapsed : Long, timeRemaining : Long) {
        if (timeElapsed > timeRemaining + 30) {
            listener?.onTriggerWarning()
        }
    }

    fun offRouteAlert(){
        if (isOffRoute){
            listener?.onTriggerWarning()
        }
    }

    fun arrivedSafely() {
        if (hasArrived){
            listener?.onArrivedSafely()
        }
    }

    // Update trip progress based on route progress
    fun updateTripProgress(routeProgress: RouteProgress) {
        var state: RouteProgressState = routeProgress.currentState
        if (state == OFF_ROUTE) {

            offRouteJob = CoroutineScope(Dispatchers.Default).launch {
                delay(10000) // 10 seconds

                if (state == OFF_ROUTE) {
                   Log.d("OffRoute",state.toString())
                    isOffRoute = true
                    offRouteAlert()
                } else {
                    Log.d("OffRoute", "Back on route")
                    // Perform actions if back ON_ROUTE
                }
            }
        }
        if (!timerStarted) {
            routeTimer.startTimer()
            timerStarted = true
        }
        val distanceRemaining = routeProgress.distanceRemaining
        val timeRemaining = routeProgress.durationRemaining
        val totalMinutes = timeRemaining / 60
        val hoursRemaining = totalMinutes / 60
        val minutesRemaining = totalMinutes % 60

        val timeRemainingText = activity.findViewById<TextView>(R.id.safewalk_time_remaining)
        val etaTextView = activity.findViewById<TextView>(R.id.safewalk_eta)
        val etaMillis = System.currentTimeMillis() + (routeProgress.durationRemaining * 1000)
        val formattedEta = formatEta(etaMillis.toLong())
        etaTextView.text = "$formattedEta"
        val timeElapsed = routeTimer.getTimeElapsed()
        Log.d("SafeWalkTripProgress", "Time Elapsed: $timeElapsed, Time Remaining: $timeRemaining")
        checkTimeElapsed(timeElapsed.toLong(), timeRemaining.toLong())

        if (hoursRemaining.toInt() > 0) {
            timeRemainingText.text = String.format("%d hr %d min (%.1f mi) remaining", hoursRemaining.toInt(), minutesRemaining.toInt(), distanceRemaining / 1609.34)
        } else if (distanceRemaining > 10) {
            timeRemainingText.text = String.format("%d min (%.1f mi) remaining", minutesRemaining.toInt(), distanceRemaining / 1609.34)
        } else if (state == COMPLETE) {
            hasArrived = true
            arrivedSafely()
        }
    }

    // Format ETA time
    private fun formatEta(timeMillis: Long): String {
        val date = Date(timeMillis)
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        return sdf.format(date)
    }

    // Update timer display
    fun updateTimerDisplay(minutes: Long, seconds: Long) {
        val timeRemainingText = activity.findViewById<TextView>(R.id.safewalk_time_remaining)
        timeRemainingText.text = String.format("%d min %d sec remaining", minutes, seconds)

        val walkingLogo = activity.findViewById<ImageView>(R.id.safewalk_walking_logo)
        walkingLogo.visibility = View.VISIBLE

        val waitingText = activity.findViewById<TextView>(R.id.safewalk_waiting_text)
        waitingText.visibility = View.VISIBLE

        val etaTextView = activity.findViewById<TextView>(R.id.safewalk_eta)
        val etaMillis = System.currentTimeMillis() + (minutes * 60000)
        val formattedEta = formatEta(etaMillis)
        etaTextView.text = "$formattedEta"
    }
}