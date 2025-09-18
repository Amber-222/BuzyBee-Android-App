package com.example.buzybee_jess

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class intro_screen_two : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_intro_screen_two)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
//Buttons to move between screens
        val btnSkip = findViewById<Button>(R.id.btnSkip_Cat)
        val btnNext = findViewById<Button>(R.id.btnNext_Cat)

        //Skip Btn
        btnSkip.setOnClickListener {
            val intent = Intent(this,login::class.java)
            startActivity(intent)
            finish()

        }
//Next Btn
        btnNext.setOnClickListener{
            val intent = Intent(this, intro_screen_three::class.java)
            startActivity(intent)
        }
    }



    }
