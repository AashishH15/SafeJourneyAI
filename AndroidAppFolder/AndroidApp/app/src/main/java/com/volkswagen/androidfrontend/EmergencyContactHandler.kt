
package com.volkswagen.androidfrontend

import android.media.Image
import com.mapbox.navigation.core.trip.session.RouteProgressObserver
import com.mapbox.navigation.ui.maps.location.NavigationLocationProvider
// Fetching and Drawing a Single Route Imports
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

interface EmergencyContactListener {
    fun onEmergencyContactAlerted()
}
class EmergencyContactHandler(private val activity: MainActivity) {
    private var navigationLocationProvider = NavigationLocationProvider()
    private val ALERT_CONTACT_PERMISSION_REQUEST = 123
    private var listener: EmergencyContactListener? = null
    private var isEmergencyContactAlerted = false
    private var emergencyContactNumber = "1111111111"
    private var emergencyContactName = "Volkswagen Emergency Services"
    private var userName = "Jane Doe"

    fun setEmergencyContactListener(listener: EmergencyContactListener) {
        this.listener = listener
    }

    fun getUserName() : String {
        return userName
    }

    fun setUserName(name : String) {
        userName = name
    }

    fun onAlertEmergencyContact() {
        if (isEmergencyContactAlerted){
            listener?.onEmergencyContactAlerted()
        }
    }
    fun getEmergencyContactName() : String {
        return emergencyContactName
    }
    fun setEmergencyContactName(fullName : String)
    {
        emergencyContactName = fullName
        Log.d("EmergencyContact", emergencyContactName)
    }

    fun getEmergencyContactNumber() : String {
        return emergencyContactNumber
    }
    fun setEmergencyContactNumber(phoneNumber : String) {
        emergencyContactNumber = phoneNumber
        Log.d("EmergencyContact", emergencyContactNumber)
    }


    fun grantContactPermissions() {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            alertEmergencyContact()
        } else {
            ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.CALL_PHONE), ALERT_CONTACT_PERMISSION_REQUEST)
        }
    }

    fun alertEmergencyContact() {
        val phoneIntent = Intent(Intent.ACTION_CALL)
        Log.d("EmergencyContact", getEmergencyContactNumber())
        phoneIntent.setData(Uri.parse("tel:${getEmergencyContactNumber()}"))
        activity.startActivity(phoneIntent)
        isEmergencyContactAlerted = true

        val message = "Hello " + getEmergencyContactName() + ", " + getUserName() + " may be in danger, and has requested to alert you. Their last seen location: " + navigationLocationProvider.lastLocation

        val smsUri = Uri.parse("smsto:${getEmergencyContactNumber()}")
        val smsIntent = Intent(Intent.ACTION_SENDTO, smsUri)

        smsIntent.putExtra("sms_body", message)
        onAlertEmergencyContact()
        Toast.makeText(activity, "Texting emergency contact", Toast.LENGTH_SHORT).show()

    }
}