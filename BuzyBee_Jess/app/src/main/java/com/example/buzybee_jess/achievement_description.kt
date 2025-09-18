package com.example.buzybee_jess

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView

class achievement_description : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var btnBack_achievements : ImageButton



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_achievement_description)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        btnBack_achievements = findViewById(R.id.btnBack_achievements)

        btnBack_achievements.setOnClickListener {
           val intent = Intent(this, achievements::class.java)
           startActivity(intent)
       }

        val title = intent.getStringExtra("BEE_TITLE")
        val description = intent.getStringExtra("BEE_DESCRIPTION")
        val imageResId = intent.getIntExtra("BEE_IMAGE", R.drawable.stop_bee) // Fallback image

        val titleView = findViewById<TextView>(R.id.title)
        val descriptionView = findViewById<TextView>(R.id.description)
        val imageView = findViewById<ImageView>(R.id.beeCover)

        titleView.text = title
        descriptionView.text = description
        imageView.setImageResource(imageResId)
    }



}