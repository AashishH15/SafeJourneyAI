package com.volkswagen.androidfrontend

import android.content.Intent
import android.os.Bundle
//import android.widget.ImageButton
import androidx.activity.ComponentActivity
import android.widget.Button
import android.widget.SeekBar
import android.widget.Switch

/*
 This is the Settings screen
 */
public class SettingsActivity : ComponentActivity() {
    private var pageToReturnTo: String? = null


    fun setPageToReturnTo(page: String) {
        pageToReturnTo = page
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val safeJourneySwitch = findViewById<Switch>(R.id.safeJourneySwitch)
        val seekBar = findViewById<SeekBar>(R.id.seekBar)

        seekBar.visibility = android.view.View.GONE

        safeJourneySwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                seekBar.visibility = android.view.View.VISIBLE
            }
            else {
                seekBar.visibility = android.view.View.GONE
            }
        }

        findViewById<Button>(R.id.backButton).setOnClickListener {
            /*if (pageToReturnTo == "Search"){
                val intent = Intent(this, SearchByText::class.java)
                startActivity(intent)
            }
            else {
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }*/

            val intent = Intent(this, SearchByText::class.java)
            startActivity(intent)

        }

    }
}
