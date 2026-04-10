package com.volkswagen.androidfrontend

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.ComponentActivity

//import android.widget.SeekBar
//import android.widget.Switch

/*
 This screen displays the features information if the user ever wants to refer back to it
 */

public class InfoActivity : ComponentActivity() {
    private var pageToReturnTo: String? = null

    fun setPageToReturnTo(page: String) {
        pageToReturnTo = page
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_infoscreen)

        findViewById<ImageButton>(R.id.closeButton).setOnClickListener {
            /*if (pageToReturnTo == "Search") {
                val intent = Intent(this, SearchByText::class.java)
                startActivity(intent)
            }
            else
            {
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }*/
            val intent = Intent(this, SearchByText::class.java)
            startActivity(intent)
        }




    }
}
