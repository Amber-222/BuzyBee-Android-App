package com.example.buzybee_jess

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase

val database = Firebase.database //creates global instance of the database for access

class MainActivity : AppCompatActivity() {

    private var backPressedTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //This prevents user to press back on the welcome screen.

        enableEdgeToEdge()
        setContentView(R.layout.activity_main_screen)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //onBackPressed() doesnt work, so I reverted to the error given to me and used the solution with help from the youtube video for double click
        onBackPressedDispatcher.addCallback(this) {
            if(backPressedTime + 2000> System.currentTimeMillis() ) {
                finishAffinity()
            }else{
                Toast.makeText(this@MainActivity, "Press it one more time to fly away", Toast.LENGTH_SHORT).show()
                backPressedTime = System.currentTimeMillis()
            }
        }

        val btnOpen = findViewById<Button>(R.id.btnMainScreen)
        btnOpen.setOnClickListener {
            Log.d("MainActivity", "Button clicked") //DEBUGGING PURPOSES
            val intent = Intent(this, login::class.java)
            Log.d("MainActivity", "Intent created")
            startActivity(intent)
            Log.d("MainActivity", "Redirecting")
        }
    }


}
//Reference
/*https://stackoverflow.com/questions/13640891/prevent-back-button-after-logout-in-android (prevents back button)

https://www.geeksforgeeks.org/exit-from-app-on-double-click-of-back-button-in-android-using-kotlin/
https://github.com/flutter/flutter/issues/109558
https://www.youtube.com/watch?v=NJwvks4B8Y0&ab_channel=Indently
https://stackoverflow.com/questions/57553316/is-it-possible-to-completely-disable-the-back-button-in-android-application/57553441
 */