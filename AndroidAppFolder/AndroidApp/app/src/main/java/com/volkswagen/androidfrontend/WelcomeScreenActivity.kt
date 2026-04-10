package com.volkswagen.androidfrontend

import android.content.Intent
import android.os.Bundle
//import android.widget.ImageButton
import androidx.activity.ComponentActivity

import android.widget.Button
//import android.widget.SeekBar
//import android.widget.Switch

/*
 Welcome Screen,
 this is the first screen users will see when logging into the app for the first time
 */
public class WelcomeScreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcomescreen)

        findViewById<Button>(R.id.registerMeButton).setOnClickListener {
            val intent = Intent(this, EmContactActivity::class.java)
            startActivity(intent)
        }




    }
}
