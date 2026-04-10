package com.volkswagen.androidfrontend

import android.content.Intent
import android.os.Bundle
//import android.widget.ImageButton
import androidx.activity.ComponentActivity

import android.widget.Button
//import android.widget.SeekBar
//import android.widget.Switch


/*
 This is the screen that allows the user to input their emergency contact information
 */
public class EmContactActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_emergency_contact)


        findViewById<Button>(R.id.continueButton).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

    }
}
